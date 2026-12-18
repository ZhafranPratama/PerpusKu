package com.perpusku.controller;

import com.perpusku.dao.AnggotaDAO;
import com.perpusku.model.Anggota;
import com.perpusku.util.DBConnection;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

/**
 * Controller autentikasi multi-role (Anggota: Mahasiswa/Dosen dengan password SHA-256 & Pustakawan: Admin).
 */
@WebServlet(name = "AuthServlet", urlPatterns = {"/auth"})
public class AuthServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");
        if ("logout".equalsIgnoreCase(action)) {
            HttpSession session = request.getSession(false);
            if (session != null) {
                session.invalidate();
            }
            response.sendRedirect(request.getContextPath() + "/beranda");
            return;
        }
        request.getRequestDispatcher("/login.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        DBConnection.init(getServletContext());
        String roleType = request.getParameter("roleType");
        HttpSession session = request.getSession(true);

        if ("ADMIN".equalsIgnoreCase(roleType)) {
            String username = request.getParameter("username");
            String password = request.getParameter("password");
            if (("admin".equalsIgnoreCase(username) || "pustakawan".equalsIgnoreCase(username))
                    && ("admin123".equals(password) || "perpusku".equals(password))) {
                session.setAttribute("role", "ADMIN");
                session.setAttribute("adminName", "Pustakawan Utama");
                session.removeAttribute("anggota");
                response.sendRedirect(request.getContextPath() + "/admin/dashboard");
                return;
            }
            request.setAttribute("error", "Username atau password salah.");
            request.getRequestDispatcher("/login.jsp?role=ADMIN").forward(request, response);
            return;
        }

        // Login Anggota (Mahasiswa / Dosen) menggunakan Email/NIM/NIDN + Password (SHA-256 + Salt)
        String identifier = request.getParameter("identifier");
        String password = request.getParameter("password");
        // Jenis akun yang dipilih di halaman login: MAHASISWA atau DOSEN
        String tipeLogin = request.getParameter("tipeLogin");
        if (!"DOSEN".equalsIgnoreCase(tipeLogin)) {
            tipeLogin = "MAHASISWA";
        }
        try {
            Anggota anggota = new AnggotaDAO().authenticate(identifier, password);
            if (anggota != null && !tipeLogin.equalsIgnoreCase(anggota.getTipeAnggota())) {
                request.setAttribute("error", "Akun ini terdaftar sebagai "
                        + ("DOSEN".equals(anggota.getTipeAnggota()) ? "Dosen" : "Mahasiswa")
                        + ". Silakan kembali dan pilih jenis akun yang sesuai.");
                request.getRequestDispatcher("/login.jsp?role=" + tipeLogin.toUpperCase()).forward(request, response);
                return;
            }
            if (anggota != null) {
                session.setAttribute("role", "ANGGOTA");
                session.setAttribute("anggota", anggota);
                session.removeAttribute("adminName");
                response.sendRedirect(request.getContextPath() + "/member/dashboard");
                return;
            }
            request.setAttribute("error", "MAHASISWA".equalsIgnoreCase(tipeLogin)
                    ? "Email / NIM atau password salah." : "Email atau password salah.");
        } catch (Exception e) {
            request.setAttribute("error", "Gagal terhubung ke database: " + e.getMessage());
        }
        request.getRequestDispatcher("/login.jsp?role=" + tipeLogin.toUpperCase()).forward(request, response);
    }
}
