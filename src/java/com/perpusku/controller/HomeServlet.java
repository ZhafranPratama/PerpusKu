package com.perpusku.controller;

import com.perpusku.dao.KatalogDAO;
import com.perpusku.model.KatalogItem;
import com.perpusku.util.DBConnection;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Collections;
import java.util.List;

/**
 * Controller halaman beranda editorial PerpusKu.
 */
@WebServlet(name = "HomeServlet", urlPatterns = {"/beranda"})
public class HomeServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        DBConnection.init(getServletContext());
        try {
            List<KatalogItem> items = new KatalogDAO().findAll(null, null);
            Collections.shuffle(items);
            request.setAttribute("featuredItems", items);
        } catch (Exception e) {
            request.setAttribute("featuredItems", Collections.emptyList());
            request.setAttribute("dbWarning", "Database belum terhubung (" + e.getMessage() + "). Periksa WEB-INF/db.properties & MySQL.");
        }
        request.getRequestDispatcher("/WEB-INF/views/home.jsp").forward(request, response);
    }
}
