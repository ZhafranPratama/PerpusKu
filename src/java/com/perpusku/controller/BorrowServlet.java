package com.perpusku.controller;

import com.perpusku.dao.AnggotaDAO;
import com.perpusku.dao.TransaksiDAO;
import com.perpusku.model.Anggota;
import com.perpusku.model.Denda;
import com.perpusku.util.DBConnection;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.Date;
import java.util.List;

/**
 * Controller peminjaman (anggota), perpanjangan (anggota/pustakawan),
 * dan verifikasi pengembalian beserta kondisi koleksi (pustakawan).
 */
@WebServlet(name = "BorrowServlet", urlPatterns = {"/borrow"})
public class BorrowServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        DBConnection.init(getServletContext());
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("role") == null) {
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }

        String role = String.valueOf(session.getAttribute("role"));
        boolean isAdmin = "ADMIN".equals(role);
        String action = request.getParameter("action");
        TransaksiDAO trxDAO = new TransaksiDAO();

        try {
            if ("borrow".equalsIgnoreCase(action)) {
                if (isAdmin) {
                    throw new IllegalStateException("Silakan login sebagai Anggota untuk meminjam.");
                }
                Anggota anggota = (Anggota) session.getAttribute("anggota");
                String idTrx = trxDAO.borrowItem(anggota.getIdAnggota(), request.getParameter("idItem"));
                session.setAttribute("anggota", new AnggotaDAO().findById(anggota.getIdAnggota()));
                session.setAttribute("flashSuccess", "Berhasil meminjam koleksi! Kode transaksi: " + idTrx);

            } else if ("extend".equalsIgnoreCase(action)) {
                String peminta = isAdmin ? null : ((Anggota) session.getAttribute("anggota")).getIdAnggota();
                Date newDue = trxDAO.extendLoan(request.getParameter("idTransaksi"), peminta);
                session.setAttribute("flashSuccess", "Perpanjangan berhasil (+7 hari). Jatuh tempo baru: " + newDue);

            } else if ("return".equalsIgnoreCase(action)) {
                String kondisi = request.getParameter("kondisi");
                if (!isAdmin) {
                    // Anggota mengembalikan sendiri (fitur lama): kondisi dianggap BAIK, hanya transaksi milik sendiri
                    Anggota anggota = (Anggota) session.getAttribute("anggota");
                    com.perpusku.model.TransaksiPeminjaman trx = trxDAO.findById(request.getParameter("idTransaksi"));
                    if (trx == null || !trx.getAnggota().getIdAnggota().equals(anggota.getIdAnggota())) {
                        throw new IllegalStateException("Transaksi tidak ditemukan.");
                    }
                    kondisi = "BAIK";
                }
                Double biaya = parseDouble(request.getParameter("biayaKerusakan"));
                String keterangan = request.getParameter("keteranganKerusakan");
                List<Denda> dendaBaru = trxDAO.returnItem(request.getParameter("idTransaksi"), kondisi, biaya, keterangan);

                if (dendaBaru.isEmpty()) {
                    session.setAttribute("flashSuccess", "Koleksi berhasil dikembalikan tepat waktu.");
                } else {
                    double total = 0;
                    boolean adaKerusakan = false;
                    for (Denda d : dendaBaru) {
                        total += d.getTotal();
                        adaKerusakan |= "KERUSAKAN".equals(d.getPenalti().getJenisPenalti());
                    }
                    session.setAttribute("flashWarning", adaKerusakan
                            ? String.format("Pengembalian tercatat dengan denda kerusakan/keterlambatan: Rp %,.0f. Silakan lunasi melalui Midtrans atau tunai.", total)
                            : String.format("Pengembalian terlambat! Denda tercatat: Rp %,.0f. Silakan lunasi melalui Midtrans.", total));
                }
            }
        } catch (Exception e) {
            session.setAttribute("flashError", e.getMessage());
        }

        if (!isAdmin) {
            try {
                Anggota a = (Anggota) session.getAttribute("anggota");
                session.setAttribute("anggota", new AnggotaDAO().findById(a.getIdAnggota()));
            } catch (Exception ignored) {
            }
        }
        response.sendRedirect(request.getContextPath() + (isAdmin ? "/admin/dashboard" : "/member/dashboard"));
    }

    private Double parseDouble(String s) {
        try {
            return (s == null || s.isBlank()) ? null : Double.valueOf(s.replaceAll("[^0-9.]", ""));
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
