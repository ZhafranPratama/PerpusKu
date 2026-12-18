package com.perpusku.controller;

import com.perpusku.dao.AnggotaDAO;
import com.perpusku.model.Anggota;
import com.perpusku.model.Dosen;
import com.perpusku.model.Mahasiswa;
import com.perpusku.util.DBConnection;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

/**
 * Controller pendaftaran anggota baru (Mahasiswa atau Dosen) dengan password SHA-256 + salt.
 */
@WebServlet(name = "RegisterServlet", urlPatterns = {"/register"})
public class RegisterServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.getRequestDispatcher("/register.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        DBConnection.init(getServletContext());

        String tipe = request.getParameter("tipeAnggota");
        String nama = request.getParameter("nama");
        String email = request.getParameter("email");
        String password = request.getParameter("password");
        String confirmPassword = request.getParameter("confirmPassword");

        try {
            if (nama == null || nama.trim().isEmpty() || email == null || email.trim().isEmpty()) {
                throw new IllegalArgumentException("Nama lengkap dan email wajib diisi.");
            }
            if (password == null || password.length() < 4) {
                throw new IllegalArgumentException("Password minimal 4 karakter.");
            }
            if (!password.equals(confirmPassword)) {
                throw new IllegalArgumentException("Konfirmasi password tidak cocok.");
            }

            Anggota baru;
            if ("DOSEN".equalsIgnoreCase(tipe)) {
                String nidn = request.getParameter("nidn");
                String fakultas = request.getParameter("fakultas");
                if (nidn == null || nidn.trim().isEmpty() || fakultas == null || fakultas.trim().isEmpty()) {
                    throw new IllegalArgumentException("NIDN dan Fakultas wajib diisi untuk Dosen.");
                }
                baru = new Dosen(null, nama.trim(), email.trim(), 0, 0.0, nidn.trim(), fakultas.trim());
            } else {
                String nim = request.getParameter("nim");
                String prodi = request.getParameter("programStudi");
                if (nim == null || nim.trim().isEmpty() || prodi == null || prodi.trim().isEmpty()) {
                    throw new IllegalArgumentException("NIM dan Program Studi wajib diisi untuk Mahasiswa.");
                }
                baru = new Mahasiswa(null, nama.trim(), email.trim(), 0, 0.0, nim.trim(), prodi.trim());
            }

            Anggota registered = new AnggotaDAO().registerAnggota(baru, password);
            HttpSession session = request.getSession(true);
            session.setAttribute("role", "ANGGOTA");
            session.setAttribute("anggota", registered);
            session.setAttribute("flashSuccess",
                    "Registrasi berhasil! Selamat datang di PerpusKu, " + registered.getNama()
                    + " (ID: " + registered.getIdAnggota() + ").");
            response.sendRedirect(request.getContextPath() + "/member/dashboard");
        } catch (Exception e) {
            request.setAttribute("error", e.getMessage());
            request.getRequestDispatcher("/register.jsp").forward(request, response);
        }
    }
}
