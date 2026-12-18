package com.perpusku.dao;

import com.perpusku.model.Buku;
import com.perpusku.model.Jurnal;
import com.perpusku.model.KatalogItem;
import com.perpusku.model.Majalah;
import com.perpusku.util.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO hierarki KatalogItem (Buku, Majalah, Jurnal) dengan pola tabel per subclass.
 */
public class KatalogDAO {

    /** Kolom item (alias k, b, mj, j) yang dibutuhkan mapRow(). Dipakai juga oleh DAO lain. */
    public static final String ITEM_COLUMNS =
            "k.id_item, k.judul, k.penerbit, k.tahun_terbit, k.stok, k.kategori, k.lokasi_rak, k.jenis_item, " +
            "b.isbn, b.jumlah_halaman, b.penulis AS penulis_buku, " +
            "mj.nomor_edisi, mj.bulan_terbit, " +
            "j.doi, j.volume, j.penulis AS penulis_jurnal";

    /** Kolom untuk GROUP BY (tanpa alias AS). */
    public static final String ITEM_GROUP_BY =
            "k.id_item, k.judul, k.penerbit, k.tahun_terbit, k.stok, k.kategori, k.lokasi_rak, k.jenis_item, " +
            "b.isbn, b.jumlah_halaman, b.penulis, mj.nomor_edisi, mj.bulan_terbit, j.doi, j.volume, j.penulis";

    public static final String ITEM_JOINS =
            "LEFT JOIN buku b ON k.id_item = b.id_item " +
            "LEFT JOIN majalah mj ON k.id_item = mj.id_item " +
            "LEFT JOIN jurnal j ON k.id_item = j.id_item ";

    private static final String BASE_SELECT = "SELECT " + ITEM_COLUMNS + " FROM katalog_item k " + ITEM_JOINS;

    public List<KatalogItem> findAll(String keyword, String jenis) throws SQLException {
        List<KatalogItem> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(BASE_SELECT).append("WHERE 1=1 ");
        List<Object> params = new ArrayList<>();

        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append("AND (LOWER(k.judul) LIKE ? OR LOWER(k.penerbit) LIKE ? OR LOWER(k.id_item) LIKE ? "
                    + "OR LOWER(k.kategori) LIKE ? OR LOWER(b.penulis) LIKE ? OR LOWER(j.penulis) LIKE ?) ");
            String pattern = "%" + keyword.trim().toLowerCase() + "%";
            for (int i = 0; i < 6; i++) {
                params.add(pattern);
            }
        }
        if (jenis != null && !jenis.trim().isEmpty() && !"ALL".equalsIgnoreCase(jenis)) {
            sql.append("AND k.jenis_item = ? ");
            params.add(jenis.trim().toUpperCase());
        }
        sql.append("ORDER BY k.id_item ASC");

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public KatalogItem findById(String idItem) throws SQLException {
        String sql = BASE_SELECT + "WHERE k.id_item = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, idItem);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public String generateNextId() throws SQLException {
        try (Connection conn = DBConnection.getConnection()) {
            return DBConnection.nextId(conn, "katalog_item", "id_item", "ITM-");
        }
    }

    public void createItem(KatalogItem item) throws SQLException {
        String insertBase = "INSERT INTO katalog_item (id_item, judul, penerbit, tahun_terbit, stok, kategori, lokasi_rak, jenis_item) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = conn.prepareStatement(insertBase)) {
                    ps.setString(1, item.getIdItem());
                    ps.setString(2, item.getJudul());
                    ps.setString(3, item.getPenerbit());
                    ps.setInt(4, item.getTahunTerbit());
                    ps.setInt(5, item.getStok());
                    ps.setString(6, item.getKategori());
                    ps.setString(7, item.getLokasiRak());
                    ps.setString(8, item.getJenis());
                    ps.executeUpdate();
                }
                insertSubtype(conn, item);
                conn.commit();
            } catch (SQLException | RuntimeException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public void updateItem(KatalogItem item) throws SQLException {
        String updateBase = "UPDATE katalog_item SET judul = ?, penerbit = ?, tahun_terbit = ?, stok = ?, kategori = ?, lokasi_rak = ? "
                + "WHERE id_item = ?";
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = conn.prepareStatement(updateBase)) {
                    ps.setString(1, item.getJudul());
                    ps.setString(2, item.getPenerbit());
                    ps.setInt(3, item.getTahunTerbit());
                    ps.setInt(4, item.getStok());
                    ps.setString(5, item.getKategori());
                    ps.setString(6, item.getLokasiRak());
                    ps.setString(7, item.getIdItem());
                    ps.executeUpdate();
                }
                updateSubtype(conn, item);
                conn.commit();
            } catch (SQLException | RuntimeException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public void deleteItem(String idItem) throws SQLException {
        try (Connection conn = DBConnection.getConnection()) {
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT COUNT(*) FROM transaksi_peminjaman WHERE id_item = ?")) {
                ps.setString(1, idItem);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next() && rs.getInt(1) > 0) {
                        throw new IllegalStateException("Koleksi " + idItem
                                + " tidak bisa dihapus karena sudah memiliki riwayat transaksi.");
                    }
                }
            }
            try (PreparedStatement ps = conn.prepareStatement("DELETE FROM katalog_item WHERE id_item = ?")) {
                ps.setString(1, idItem);
                ps.executeUpdate();
            }
        }
    }

    private void insertSubtype(Connection conn, KatalogItem item) throws SQLException {
        if (item instanceof Buku b) {
            try (PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO buku (id_item, isbn, jumlah_halaman, penulis) VALUES (?, ?, ?, ?)")) {
                ps.setString(1, b.getIdItem());
                ps.setString(2, b.getIsbn());
                ps.setInt(3, b.getJumlahHalaman());
                ps.setString(4, b.getPenulis());
                ps.executeUpdate();
            }
        } else if (item instanceof Majalah m) {
            try (PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO majalah (id_item, nomor_edisi, bulan_terbit) VALUES (?, ?, ?)")) {
                ps.setString(1, m.getIdItem());
                ps.setInt(2, m.getNomorEdisi());
                ps.setString(3, m.getBulanTerbit());
                ps.executeUpdate();
            }
        } else if (item instanceof Jurnal j) {
            try (PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO jurnal (id_item, doi, volume, penulis) VALUES (?, ?, ?, ?)")) {
                ps.setString(1, j.getIdItem());
                ps.setString(2, j.getDoi());
                ps.setInt(3, j.getVolume());
                ps.setString(4, j.getPenulis());
                ps.executeUpdate();
            }
        }
    }

    private void updateSubtype(Connection conn, KatalogItem item) throws SQLException {
        if (item instanceof Buku b) {
            try (PreparedStatement ps = conn.prepareStatement(
                    "UPDATE buku SET isbn = ?, jumlah_halaman = ?, penulis = ? WHERE id_item = ?")) {
                ps.setString(1, b.getIsbn());
                ps.setInt(2, b.getJumlahHalaman());
                ps.setString(3, b.getPenulis());
                ps.setString(4, b.getIdItem());
                ps.executeUpdate();
            }
        } else if (item instanceof Majalah m) {
            try (PreparedStatement ps = conn.prepareStatement(
                    "UPDATE majalah SET nomor_edisi = ?, bulan_terbit = ? WHERE id_item = ?")) {
                ps.setInt(1, m.getNomorEdisi());
                ps.setString(2, m.getBulanTerbit());
                ps.setString(3, m.getIdItem());
                ps.executeUpdate();
            }
        } else if (item instanceof Jurnal j) {
            try (PreparedStatement ps = conn.prepareStatement(
                    "UPDATE jurnal SET doi = ?, volume = ?, penulis = ? WHERE id_item = ?")) {
                ps.setString(1, j.getDoi());
                ps.setInt(2, j.getVolume());
                ps.setString(3, j.getPenulis());
                ps.setString(4, j.getIdItem());
                ps.executeUpdate();
            }
        }
    }

    /** Membuat objek subclass yang tepat berdasarkan kolom jenis_item (polimorfisme). */
    public static KatalogItem mapRow(ResultSet rs) throws SQLException {
        String id = rs.getString("id_item");
        String judul = rs.getString("judul");
        String penerbit = rs.getString("penerbit");
        int tahun = rs.getInt("tahun_terbit");
        int stok = rs.getInt("stok");
        String kategori = rs.getString("kategori");
        String rak = rs.getString("lokasi_rak");
        String jenis = rs.getString("jenis_item");

        if ("BUKU".equalsIgnoreCase(jenis)) {
            return new Buku(id, judul, penerbit, tahun, stok, kategori, rak,
                    rs.getString("isbn"), rs.getInt("jumlah_halaman"), rs.getString("penulis_buku"));
        } else if ("MAJALAH".equalsIgnoreCase(jenis)) {
            return new Majalah(id, judul, penerbit, tahun, stok, kategori, rak,
                    rs.getInt("nomor_edisi"), rs.getString("bulan_terbit"));
        } else {
            return new Jurnal(id, judul, penerbit, tahun, stok, kategori, rak,
                    rs.getString("doi"), rs.getInt("volume"), rs.getString("penulis_jurnal"));
        }
    }
}
