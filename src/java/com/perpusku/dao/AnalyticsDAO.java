package com.perpusku.dao;

import com.perpusku.model.Anggota;
import com.perpusku.model.Dosen;
import com.perpusku.model.KatalogItem;
import com.perpusku.model.Mahasiswa;
import com.perpusku.util.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * DAO Sains Data untuk Rekomendasi Berbasis Riwayat (Association Rule & Collaborative Filtering)
 * serta data analitik Chart.js di Dashboard Pustakawan.
 */
public class AnalyticsDAO {

    /**
     * Association Rule sederhana: mencari item yang paling sering dipinjam bersamaan/setelahnya
     * oleh anggota yang juga meminjam item X.
     */
    public List<KatalogItem> getCoBorrowedRecommendations(String idItem, int limit) throws SQLException {
        List<KatalogItem> result = new ArrayList<>();
        String sql =
                "SELECT " + KatalogDAO.ITEM_COLUMNS + ", COUNT(*) AS freq " +
                "FROM transaksi_peminjaman t1 " +
                "JOIN transaksi_peminjaman t2 ON t1.id_anggota = t2.id_anggota AND t1.id_item <> t2.id_item " +
                "JOIN katalog_item k ON t2.id_item = k.id_item " +
                KatalogDAO.ITEM_JOINS +
                "WHERE t1.id_item = ? " +
                "GROUP BY " + KatalogDAO.ITEM_GROUP_BY + " " +
                "ORDER BY freq DESC, k.stok DESC LIMIT ?";
        addAll(result, sql, idItem, limit);

        // Fallback jika belum ada co-occurrence: tampilkan item lain yang populer
        if (result.isEmpty()) {
            String fallbackSql =
                    "SELECT " + KatalogDAO.ITEM_COLUMNS + " FROM katalog_item k " + KatalogDAO.ITEM_JOINS +
                    "WHERE k.id_item <> ? " +
                    "ORDER BY k.tahun_terbit DESC LIMIT ?";
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(fallbackSql)) {
                ps.setString(1, idItem);
                ps.setInt(2, limit);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        result.add(KatalogDAO.mapRow(rs));
                    }
                }
            }
        }
        return result;
    }

    /**
     * Rekomendasi berbasis Program Studi (Mahasiswa) atau Fakultas (Dosen) yang sama:
     * koleksi yang sering dipinjam rekan satu prodi/fakultas mendapat skor 2, lainnya 1.
     */
    public List<KatalogItem> getRecommendationsForMember(Anggota anggota, int limit) throws SQLException {
        List<KatalogItem> result = new ArrayList<>();
        if (anggota == null) {
            return result;
        }
        String joinGrup;
        String kolomGrup;
        String nilaiGrup;
        if (anggota instanceof Mahasiswa m) {
            joinGrup = "LEFT JOIN mahasiswa g ON tp.id_anggota = g.id_anggota ";
            kolomGrup = "g.program_studi";
            nilaiGrup = m.getProgramStudi();
        } else if (anggota instanceof Dosen d) {
            joinGrup = "LEFT JOIN dosen g ON tp.id_anggota = g.id_anggota ";
            kolomGrup = "g.fakultas";
            nilaiGrup = d.getFakultas();
        } else {
            return result;
        }

        String sql = "SELECT " + KatalogDAO.ITEM_COLUMNS + " " +
                "FROM katalog_item k " + KatalogDAO.ITEM_JOINS +
                "LEFT JOIN transaksi_peminjaman tp ON k.id_item = tp.id_item " + joinGrup +
                "WHERE k.id_item NOT IN (SELECT id_item FROM transaksi_peminjaman WHERE id_anggota = ? AND status_peminjaman = 'DIPINJAM') " +
                "GROUP BY " + KatalogDAO.ITEM_GROUP_BY + " " +
                "ORDER BY SUM(CASE WHEN " + kolomGrup + " = ? THEN 2 WHEN tp.id_transaksi IS NOT NULL THEN 1 ELSE 0 END) DESC, " +
                "k.stok DESC LIMIT ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, anggota.getIdAnggota());
            ps.setString(2, nilaiGrup != null ? nilaiGrup : "");
            ps.setInt(3, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(KatalogDAO.mapRow(rs));
                }
            }
        }
        return result;
    }

    private void addAll(List<KatalogItem> target, String sql, String idItem, int limit) throws SQLException {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, idItem);
            ps.setInt(2, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    target.add(KatalogDAO.mapRow(rs));
                }
            }
        }
    }

    /**
     * Tren peminjaman per bulan untuk Chart.js.
     */
    public Map<String, Integer> getMonthlyBorrowingStats() throws SQLException {
        Map<String, Integer> stats = new LinkedHashMap<>();
        String sql = "SELECT DATE_FORMAT(tanggal_pinjam, '%Y-%m') AS bulan, COUNT(*) AS total " +
                     "FROM transaksi_peminjaman GROUP BY bulan ORDER BY bulan ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                stats.put(rs.getString("bulan"), rs.getInt("total"));
            }
        }
        return stats;
    }

    /**
     * Perbandingan peminjam Mahasiswa vs Dosen untuk Chart.js.
     */
    public Map<String, Integer> getMemberTypeComparison() throws SQLException {
        Map<String, Integer> stats = new LinkedHashMap<>();
        stats.put("MAHASISWA", 0);
        stats.put("DOSEN", 0);
        String sql = "SELECT a.tipe_anggota, COUNT(*) AS total " +
                     "FROM transaksi_peminjaman tp JOIN anggota a ON tp.id_anggota = a.id_anggota " +
                     "GROUP BY a.tipe_anggota";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                stats.put(rs.getString("tipe_anggota"), rs.getInt("total"));
            }
        }
        return stats;
    }

    /**
     * Item paling populer untuk Chart.js.
     */
    public Map<String, Integer> getTopPopularItems(int limit) throws SQLException {
        Map<String, Integer> stats = new LinkedHashMap<>();
        String sql = "SELECT k.judul, COUNT(tp.id_transaksi) AS total " +
                     "FROM katalog_item k LEFT JOIN transaksi_peminjaman tp ON k.id_item = tp.id_item " +
                     "GROUP BY k.id_item, k.judul ORDER BY total DESC, k.judul ASC LIMIT ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    stats.put(rs.getString("judul"), rs.getInt("total"));
                }
            }
        }
        return stats;
    }
}
