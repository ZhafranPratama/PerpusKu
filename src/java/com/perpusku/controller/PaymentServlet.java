package com.perpusku.controller;

import com.perpusku.dao.AnggotaDAO;
import com.perpusku.dao.DendaDAO;
import com.perpusku.model.Anggota;
import com.perpusku.model.Denda;
import com.perpusku.model.IMetodePembayaran;
import com.perpusku.model.PembayaranMidtrans;
import com.perpusku.model.PembayaranTunai;
import com.perpusku.model.StrukPembayaranDenda;
import com.perpusku.service.MidtransService;
import com.perpusku.util.DBConnection;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * Controller pembayaran denda.
 * - Anggota  : membayar online lewat PembayaranMidtrans.
 * - Pustakawan: mencatat pembayaran di meja lewat PembayaranTunai.
 * Keduanya memanggil method yang sama: denda.bayar(IMetodePembayaran) — polimorfisme.
 */
@WebServlet(name = "PaymentServlet", urlPatterns = {"/payment"})
public class PaymentServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        DBConnection.init(getServletContext());
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("role") == null) {
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }
        boolean isAdmin = "ADMIN".equals(session.getAttribute("role"));

        try {
            Denda denda = new DendaDAO().findById(request.getParameter("idDenda"));
            if (denda == null || !bolehAkses(session, isAdmin, denda)) {
                throw new IllegalArgumentException("Data denda tidak ditemukan.");
            }

            if (denda.isLunas()) {
                StrukPembayaranDenda struk = denda.cetakStruk();
                if ("MIDTRANS".equals(struk.getMetodePembayaran())) {
                    struk.setMetodePembayaran("Midtrans Snap");
                }
                if ("txt".equalsIgnoreCase(request.getParameter("format"))) {
                    byte[] body = struk.formatTeks().getBytes(StandardCharsets.UTF_8);
                    response.setContentType("text/plain; charset=UTF-8");
                    response.setHeader("Content-Disposition", "attachment; filename=\"" + struk.getNomorStruk() + ".txt\"");
                    response.getOutputStream().write(body);
                    return;
                }
                request.setAttribute("struk", struk);
                request.getRequestDispatcher("/receipt.jsp").forward(request, response);
                return;
            }

            request.setAttribute("denda", denda);
            if (!isAdmin) {
                MidtransService midtrans = new MidtransService(getServletContext());
                request.setAttribute("snap", midtrans.createSnapTransaction(denda));
                request.setAttribute("midtransClientKey", midtrans.getClientKey());
                request.setAttribute("snapJsUrl", midtrans.getSnapJsUrl());
            }
            request.getRequestDispatcher("/payment.jsp").forward(request, response);
        } catch (Exception e) {
            session.setAttribute("flashError", "Gagal membuka pembayaran: " + e.getMessage());
            response.sendRedirect(request.getContextPath() + (isAdmin ? "/admin/dashboard" : "/member/dashboard"));
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        DBConnection.init(getServletContext());
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("role") == null) {
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }
        boolean isAdmin = "ADMIN".equals(session.getAttribute("role"));
        String idDenda = request.getParameter("idDenda");
        String back = isAdmin ? "/admin/dashboard" : "/member/dashboard";

        try {
            DendaDAO dao = new DendaDAO();
            Denda denda = dao.findById(idDenda);
            if (denda == null || !bolehAkses(session, isAdmin, denda)) {
                throw new IllegalArgumentException("Data denda tidak ditemukan.");
            }

            // Pilih objek metode pembayaran sesuai peran
            IMetodePembayaran metode;
            if (isAdmin) {
                double uang = parseUang(request.getParameter("uangDiterima"));
                metode = new PembayaranTunai(uang);
            } else {
                String orderId = request.getParameter("orderId");
                if (orderId == null || !orderId.startsWith("PERPUSKU-" + denda.getIdDenda() + "-")) {
                    throw new IllegalArgumentException("Order ID Midtrans tidak valid untuk denda ini.");
                }
                metode = new PembayaranMidtrans(orderId, request.getParameter("snapToken"),
                        new MidtransService(getServletContext()));
            }

            if (!denda.bayar(metode)) {
                throw new IllegalStateException(isAdmin
                        ? String.format("Uang yang diterima kurang dari tagihan Rp %,.0f.", denda.getTotal())
                        : "Pembayaran belum terkonfirmasi oleh Midtrans (status: "
                          + ((PembayaranMidtrans) metode).getStatusTransaksi() + ").");
            }
            dao.simpanPembayaran(denda);

            StrukPembayaranDenda struk = denda.cetakStruk();
            if (!isAdmin) {
                String kanal = request.getParameter("metode");
                struk.setMetodePembayaran(kanal == null || kanal.trim().isEmpty()
                        ? "Midtrans Snap (QRIS / Virtual Account)" : kanal);
            }
            request.setAttribute("struk", struk);
            if (metode instanceof PembayaranTunai tunai) {
                request.setAttribute("uangDiterima", tunai.getUangDiterima());
                request.setAttribute("kembalian", tunai.hitungKembalian(denda.getTotal()));
            }
            if (!isAdmin) {
                Anggota a = (Anggota) session.getAttribute("anggota");
                session.setAttribute("anggota", new AnggotaDAO().findById(a.getIdAnggota()));
            }
            request.getRequestDispatcher("/receipt.jsp").forward(request, response);
        } catch (Exception e) {
            session.setAttribute("flashError", "Pembayaran gagal: " + e.getMessage());
            response.sendRedirect(request.getContextPath() + back);
        }
    }

    /** Anggota hanya boleh mengakses denda miliknya sendiri. */
    private boolean bolehAkses(HttpSession session, boolean isAdmin, Denda denda) {
        if (isAdmin) {
            return true;
        }
        Anggota a = (Anggota) session.getAttribute("anggota");
        return a != null && a.getIdAnggota().equals(denda.getTransaksi().getAnggota().getIdAnggota());
    }

    private double parseUang(String s) {
        try {
            return Double.parseDouble(s.replaceAll("[^0-9]", ""));
        } catch (Exception e) {
            return 0;
        }
    }
}
