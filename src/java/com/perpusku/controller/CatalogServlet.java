package com.perpusku.controller;

import com.perpusku.dao.AnalyticsDAO;
import com.perpusku.dao.KatalogDAO;
import com.perpusku.model.Buku;
import com.perpusku.model.Jurnal;
import com.perpusku.model.KatalogItem;
import com.perpusku.model.Majalah;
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
 * Controller katalog koleksi (tampil katalog, detail + rekomendasi Sains Data, dan CRUD Admin).
 */
@WebServlet(name = "CatalogServlet", urlPatterns = {"/catalog"})
public class CatalogServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        DBConnection.init(getServletContext());
        KatalogDAO dao = new KatalogDAO();
        String id = request.getParameter("id");

        try {
            if (id != null && !id.trim().isEmpty()) {
                KatalogItem item = dao.findById(id.trim());
                if (item == null) {
                    response.sendRedirect(request.getContextPath() + "/catalog");
                    return;
                }
                List<KatalogItem> coBorrowed = new AnalyticsDAO().getCoBorrowedRecommendations(item.getIdItem(), 4);
                request.setAttribute("item", item);
                request.setAttribute("coBorrowed", coBorrowed);
                request.getRequestDispatcher("/item-detail.jsp").forward(request, response);
                return;
            }

            String q = request.getParameter("q");
            String jenis = request.getParameter("jenis");
            List<KatalogItem> items = dao.findAll(q, jenis);
            request.setAttribute("items", items);
            request.setAttribute("q", q);
            request.setAttribute("jenis", jenis != null ? jenis : "ALL");
        } catch (Exception e) {
            request.setAttribute("error", "Gagal memuat katalog: " + e.getMessage());
        }
        request.getRequestDispatcher("/catalog.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        DBConnection.init(getServletContext());
        HttpSession session = request.getSession(false);
        if (session == null || !"ADMIN".equals(session.getAttribute("role"))) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Hanya Pustakawan yang dapat mengubah katalog.");
            return;
        }

        String action = request.getParameter("action");
        KatalogDAO dao = new KatalogDAO();
        try {
            if ("delete".equalsIgnoreCase(action)) {
                dao.deleteItem(request.getParameter("idItem"));
                session.setAttribute("flashSuccess", "Koleksi berhasil dihapus.");
            } else {
                String idItem = request.getParameter("idItem");
                if (idItem == null || idItem.trim().isEmpty()) {
                    idItem = dao.generateNextId();
                }
                String judul = request.getParameter("judul");
                String penerbit = request.getParameter("penerbit");
                int tahun = Integer.parseInt(request.getParameter("tahunTerbit"));
                int stok = Integer.parseInt(request.getParameter("stok"));
                String jenis = request.getParameter("jenisItem");
                String kategori = orDefault(request.getParameter("kategori"), "Umum");
                String rak = orDefault(request.getParameter("lokasiRak"), "-");
                String penulis = orDefault(request.getParameter("penulis"), "-");

                // Objek subclass dibuat sesuai jenis koleksi (polimorfisme KatalogItem)
                KatalogItem item;
                if ("BUKU".equalsIgnoreCase(jenis)) {
                    item = new Buku(idItem, judul, penerbit, tahun, stok, kategori, rak,
                            request.getParameter("isbn"),
                            parseIntSafe(request.getParameter("jumlahHalaman"), 100),
                            penulis);
                } else if ("MAJALAH".equalsIgnoreCase(jenis)) {
                    item = new Majalah(idItem, judul, penerbit, tahun, stok, kategori, rak,
                            parseIntSafe(request.getParameter("nomorEdisi"), 1),
                            request.getParameter("bulanTerbit"));
                } else {
                    item = new Jurnal(idItem, judul, penerbit, tahun, stok, kategori, rak,
                            request.getParameter("doi"),
                            parseIntSafe(request.getParameter("volume"), 1),
                            penulis);
                }

                if ("update".equalsIgnoreCase(action)) {
                    dao.updateItem(item);
                    session.setAttribute("flashSuccess", "Koleksi " + idItem + " berhasil diperbarui.");
                } else {
                    dao.createItem(item);
                    session.setAttribute("flashSuccess", "Koleksi baru " + idItem + " berhasil ditambahkan.");
                }
            }
        } catch (Exception e) {
            session.setAttribute("flashError", "Operasi katalog gagal: " + e.getMessage());
        }
        response.sendRedirect(request.getContextPath() + "/admin/dashboard");
    }

    private String orDefault(String val, String fallback) {
        return (val == null || val.trim().isEmpty()) ? fallback : val.trim();
    }

    private int parseIntSafe(String val, int fallback) {
        try {
            return Integer.parseInt(val);
        } catch (Exception e) {
            return fallback;
        }
    }
}
