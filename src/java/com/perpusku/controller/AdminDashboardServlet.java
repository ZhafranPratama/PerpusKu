package com.perpusku.controller;

import com.perpusku.dao.AnalyticsDAO;
import com.perpusku.dao.AnggotaDAO;
import com.perpusku.dao.DendaDAO;
import com.perpusku.dao.KatalogDAO;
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
import java.util.Map;

/**
 * Portal Pustakawan (Admin): CRUD katalog, verifikasi pengembalian, audit denda, dan Chart.js analitik.
 */
@WebServlet(name = "AdminDashboardServlet", urlPatterns = {"/admin/dashboard"})
public class AdminDashboardServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        DBConnection.init(getServletContext());
        HttpSession session = request.getSession(false);
        if (session == null || !"ADMIN".equals(session.getAttribute("role"))) {
            response.sendRedirect(request.getContextPath() + "/login.jsp?role=ADMIN");
            return;
        }

        try {
            List<KatalogItem> catalogList = new KatalogDAO().findAll(null, null);
            List<TransaksiPeminjaman> trxList = new TransaksiDAO().findAll();
            List<Denda> fineList = new DendaDAO().findAll();
            List<Anggota> memberList = new AnggotaDAO().findAll();

            AnalyticsDAO analytics = new AnalyticsDAO();
            Map<String, Integer> monthlyStats = analytics.getMonthlyBorrowingStats();
            Map<String, Integer> memberCompare = analytics.getMemberTypeComparison();
            Map<String, Integer> topItems = analytics.getTopPopularItems(5);

            long activeCount = trxList.stream().filter(t -> "DIPINJAM".equalsIgnoreCase(t.getStatus())).count();
            long overdueCount = trxList.stream().filter(t -> "DIPINJAM".equalsIgnoreCase(t.getStatus()) && t.isTerlambat()).count();
            double totalFinesPaid = fineList.stream().filter(Denda::isLunas).mapToDouble(Denda::getTotal).sum();
            double totalFinesUnpaid = fineList.stream().filter(d -> !d.isLunas()).mapToDouble(Denda::getTotal).sum();

            request.setAttribute("catalogList", catalogList);
            request.setAttribute("trxList", trxList);
            request.setAttribute("fineList", fineList);
            request.setAttribute("memberList", memberList);
            request.setAttribute("monthlyStats", monthlyStats);
            request.setAttribute("memberCompare", memberCompare);
            request.setAttribute("topItems", topItems);
            request.setAttribute("activeCount", activeCount);
            request.setAttribute("overdueCount", overdueCount);
            request.setAttribute("totalFinesPaid", totalFinesPaid);
            request.setAttribute("totalFinesUnpaid", totalFinesUnpaid);
        } catch (Exception e) {
            request.setAttribute("error", "Gagal memuat dashboard pustakawan: " + e.getMessage());
        }
        request.getRequestDispatcher("/admin/dashboard.jsp").forward(request, response);
    }
}
