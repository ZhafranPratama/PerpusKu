package com.perpusku.dao;

import com.perpusku.model.Anggota;
import com.perpusku.model.Dosen;
import com.perpusku.model.Mahasiswa;
import com.perpusku.util.DBConnection;
import com.perpusku.util.PasswordUtil;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO untuk mengelola hierarki Anggota (Mahasiswa & Dosen), autentikasi password SHA-256,
 * serta registrasi anggota baru via JDBC.
 */
public class AnggotaDAO {

    private static final String BASE_SELECT =
            "SELECT a.id_anggota, a.nama, a.email, a.password, a.jumlah_dipinjam, a.total_denda_aktif, a.tipe_anggota, " +
            "m.nim, m.program_studi, d.nidn, d.fakultas " +
            "FROM anggota a " +
            "LEFT JOIN mahasiswa m ON a.id_anggota = m.id_anggota " +
            "LEFT JOIN dosen d ON a.id_anggota = d.id_anggota ";

    public List<Anggota> findAll() throws SQLException {
        List<Anggota> list = new ArrayList<>();
        String sql = BASE_SELECT + "ORDER BY a.id_anggota ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public Anggota findById(String idAnggota) throws SQLException {
        String sql = BASE_SELECT + "WHERE a.id_anggota = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, idAnggota);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    /**
     * Autentikasi anggota menggunakan Email / ID Anggota / NIM / NIDN dan password SHA-256 + salt.
     */
    public Anggota authenticate(String identifier, String plainPassword) throws SQLException {
        if (identifier == null || identifier.trim().isEmpty()
                || plainPassword == null || plainPassword.isEmpty()) {
            return null;
        }
        String key = identifier.trim();
        String sql = BASE_SELECT + "WHERE a.email = ? OR a.id_anggota = ? OR m.nim = ? OR d.nidn = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, key);
            ps.setString(2, key);
            ps.setString(3, key);
            ps.setString(4, key);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String storedHash = rs.getString("password");
                    if (PasswordUtil.verifyPassword(plainPassword, storedHash)) {
                        return mapRow(rs);
                    }
                }
            }
        }
        return null;
    }

    /**
     * Mendaftarkan anggota baru (Mahasiswa atau Dosen) dengan password ter-hash SHA-256 + salt.
     */
    public Anggota registerAnggota(Anggota anggota, String plainPassword) throws SQLException {
        if (anggota == null || plainPassword == null || plainPassword.trim().length() < 4) {
            throw new IllegalArgumentException("Data anggota tidak valid atau password minimal 4 karakter.");
        }

        try (Connection conn = DBConnection.getConnection()) {
            if (existsByEmail(conn, anggota.getEmail())) {
                throw new IllegalStateException("Email '" + anggota.getEmail() + "' sudah terdaftar.");
            }
            if (anggota instanceof Mahasiswa) {
                Mahasiswa m = (Mahasiswa) anggota;
                if (existsByNim(conn, m.getNim())) {
                    throw new IllegalStateException("NIM '" + m.getNim() + "' sudah terdaftar.");
                }
            } else if (anggota instanceof Dosen) {
                Dosen d = (Dosen) anggota;
                if (existsByNidn(conn, d.getNidn())) {
                    throw new IllegalStateException("NIDN '" + d.getNidn() + "' sudah terdaftar.");
                }
            }

            conn.setAutoCommit(false);
            try {
                String newId = generateNextId(conn);
                anggota.setIdAnggota(newId);
                anggota.setJumlahDipinjam(0);
                String hashed = PasswordUtil.hashPassword(plainPassword);

                try (PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO anggota (id_anggota, nama, email, password, jumlah_dipinjam, total_denda_aktif, tipe_anggota) VALUES (?, ?, ?, ?, 0, 0, ?)")) {
                    ps.setString(1, newId);
                    ps.setString(2, anggota.getNama().trim());
                    ps.setString(3, anggota.getEmail().trim());
                    ps.setString(4, hashed);
                    ps.setString(5, anggota.getTipeAnggota());
                    ps.executeUpdate();
                }

                if (anggota instanceof Mahasiswa) {
                    Mahasiswa m = (Mahasiswa) anggota;
                    try (PreparedStatement ps = conn.prepareStatement(
                            "INSERT INTO mahasiswa (id_anggota, nim, program_studi) VALUES (?, ?, ?)")) {
                        ps.setString(1, newId);
                        ps.setString(2, m.getNim().trim());
                        ps.setString(3, m.getProgramStudi().trim());
                        ps.executeUpdate();
                    }
                } else if (anggota instanceof Dosen) {
                    Dosen d = (Dosen) anggota;
                    try (PreparedStatement ps = conn.prepareStatement(
                            "INSERT INTO dosen (id_anggota, nidn, fakultas) VALUES (?, ?, ?)")) {
                        ps.setString(1, newId);
                        ps.setString(2, d.getNidn().trim());
                        ps.setString(3, d.getFakultas().trim());
                        ps.executeUpdate();
                    }
                }

                conn.commit();
                return anggota;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    private boolean existsByEmail(Connection conn, String email) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("SELECT 1 FROM anggota WHERE email = ?")) {
            ps.setString(1, email.trim());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private boolean existsByNim(Connection conn, String nim) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("SELECT 1 FROM mahasiswa WHERE nim = ?")) {
            ps.setString(1, nim.trim());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private boolean existsByNidn(Connection conn, String nidn) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("SELECT 1 FROM dosen WHERE nidn = ?")) {
            ps.setString(1, nidn.trim());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private String generateNextId(Connection conn) throws SQLException {
        return DBConnection.nextId(conn, "anggota", "id_anggota", "AGT-");
    }

    public static Anggota mapRow(ResultSet rs) throws SQLException {
        String id = rs.getString("id_anggota");
        String nama = rs.getString("nama");
        String email = rs.getString("email");
        int jumlahDipinjam = rs.getInt("jumlah_dipinjam");
        double totalDenda = rs.getDouble("total_denda_aktif");
        String tipe = rs.getString("tipe_anggota");

        if ("DOSEN".equalsIgnoreCase(tipe)) {
            return new Dosen(id, nama, email, jumlahDipinjam, totalDenda,
                    rs.getString("nidn"), rs.getString("fakultas"));
        } else {
            return new Mahasiswa(id, nama, email, jumlahDipinjam, totalDenda,
                    rs.getString("nim"), rs.getString("program_studi"));
        }
    }
}
