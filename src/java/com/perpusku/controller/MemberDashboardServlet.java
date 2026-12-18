package com.perpusku.controller;

import com.perpusku.dao.AnalyticsDAO;
import com.perpusku.dao.AnggotaDAO;
import com.perpusku.dao.DendaDAO;
import com.perpusku.dao.TransaksiDAO;
import com.perpusku.model.Anggota;
import com.perpusku.model.KatalogItem;
import com.perpusku.model.Denda;
import com.perpusku.model.TransaksiPeminjaman;
import com.perpusku.util.DBConnection;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.List;

/**
 * Portal Anggota (Mahasiswa & Dosen): kuota pinjaman, countdown jatuh tempo H-1,
 * perpanjangan mandiri, rekomendasi Sains Data, dan tagihan denda Midtrans.
 */
@WebServlet(name = "MemberDashboardServlet", urlPatterns = {"/member/dashboard"})
public class MemberDashboardServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        DBConnection.init(getServletContext());
        HttpSession session = request.getSession(false);
        if (session == null || !"ANGGOTA".equals(session.getAttribute("role"))) {
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }

        Anggota sessionAnggota = (Anggota) session.getAttribute("anggota");
        try {
            Anggota fresh = new AnggotaDAO().findById(sessionAnggota.getIdAnggota());
            if (fresh != null) {
                session.setAttribute("anggota", fresh);
                sessionAnggota = fresh;
            }
            TransaksiDAO trxDAO = new TransaksiDAO();
            List<TransaksiPeminjaman> activeLoans = trxDAO.findActiveByAnggota(sessionAnggota.getIdAnggota());
            List<TransaksiPeminjaman> historyLoans = trxDAO.findByAnggota(sessionAnggota.getIdAnggota());
            List<Denda> fines = new DendaDAO().findByAnggota(sessionAnggota.getIdAnggota());
            List<KatalogItem> recommendations = new AnalyticsDAO().getRecommendationsForMember(sessionAnggota, 4);

            request.setAttribute("activeLoans", activeLoans);
            request.setAttribute("historyLoans", historyLoans);
            request.setAttribute("fines", fines);
            request.setAttribute("recommendations", recommendations);
        } catch (Exception e) {
            request.setAttribute("error", "Gagal memuat dashboard anggota: " + e.getMessage());
        }
        request.getRequestDispatcher("/member/dashboard.jsp").forward(request, response);
    }
}
