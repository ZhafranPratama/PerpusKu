package com.perpusku.dao;

import com.perpusku.model.Anggota;
import com.perpusku.model.Denda;
import com.perpusku.model.DendaKerusakan;
import com.perpusku.model.DendaKeterlambatan;
import com.perpusku.model.DetailTransaksi;
import com.perpusku.model.KatalogItem;
import com.perpusku.model.TransaksiPeminjaman;
import com.perpusku.util.DBConnection;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO transaksi peminjaman. Aturan bisnis dijalankan oleh objek model
 * (TransaksiPeminjaman, Anggota, KatalogItem, Denda); DAO hanya menyimpan hasilnya.
 */
public class TransaksiDAO {

    private static final String BASE_SELECT =
            "SELECT tp.id_transaksi, tp.tanggal_pinjam, tp.tanggal_jatuh_tempo, tp.tanggal_kembali, " +
            "tp.kondisi_kembali, tp.jumlah_perpanjangan, tp.status_peminjaman, " +
            "a.id_anggota, a.nama, a.email, a.jumlah_dipinjam, a.total_denda_aktif, a.tipe_anggota, " +
            "m.nim, m.program_studi, d.nidn, d.fakultas, " +
            KatalogDAO.ITEM_COLUMNS + " " +
            "FROM transaksi_peminjaman tp " +
            "JOIN anggota a ON tp.id_anggota = a.id_anggota " +
            "LEFT JOIN mahasiswa m ON a.id_anggota = m.id_anggota " +
            "LEFT JOIN dosen d ON a.id_anggota = d.id_anggota " +
            "JOIN katalog_item k ON tp.id_item = k.id_item " +
            KatalogDAO.ITEM_JOINS;

    public List<TransaksiPeminjaman> findAll() throws SQLException {
        return query(BASE_SELECT + "ORDER BY tp.tanggal_pinjam DESC, tp.id_transaksi DESC");
    }

    public List<TransaksiPeminjaman> findByAnggota(String idAnggota) throws SQLException {
        return query(BASE_SELECT + "WHERE tp.id_anggota = ? ORDER BY tp.tanggal_pinjam DESC, tp.id_transaksi DESC", idAnggota);
    }

    public List<TransaksiPeminjaman> findActiveByAnggota(String idAnggota) throws SQLException {
        return query(BASE_SELECT + "WHERE tp.id_anggota = ? AND tp.status_peminjaman = 'DIPINJAM' "
                + "ORDER BY tp.tanggal_jatuh_tempo ASC", idAnggota);
    }

    public TransaksiPeminjaman findById(String idTransaksi) throws SQLException {
        List<TransaksiPeminjaman> list = query(BASE_SELECT + "WHERE tp.id_transaksi = ?", idTransaksi);
        return list.isEmpty() ? null : list.get(0);
    }

    // =====================================================================
    // PEMINJAMAN
    // =====================================================================

    /**
     * Membuat transaksi baru. Validasi dan perubahan state dilakukan oleh
     * TransaksiPeminjaman.prosesPinjam(); DAO menyimpan hasilnya secara atomik.
     */
    public String borrowItem(String idAnggota, String idItem) throws SQLException {
        Anggota anggota = new AnggotaDAO().findById(idAnggota);
        KatalogItem item = new KatalogDAO().findById(idItem);
        if (anggota == null || item == null) {
            throw new IllegalArgumentException("Data anggota atau koleksi tidak ditemukan.");
        }
        if (anggota.isDiblokir()) {
            throw new IllegalStateException(String.format(
                    "Peminjaman diblokir: masih ada denda aktif Rp %,.0f yang belum dilunasi.", anggota.getTotalDendaAktif()));
        }
        if (anggota.getSisaKuota() <= 0) {
            throw new IllegalStateException("Kuota peminjaman Anda sudah penuh (" + anggota.getMaksPinjam() + " item).");
        }
        if (!item.isTersedia()) {
            throw new IllegalStateException("Stok koleksi '" + item.getJudul() + "' sedang kosong.");
        }

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                String idTrx = DBConnection.nextId(conn, "transaksi_peminjaman", "id_transaksi", "TRX-");
                TransaksiPeminjaman trx = new TransaksiPeminjaman(idTrx, anggota, item);
                if (!trx.prosesPinjam()) {
                    throw new IllegalStateException("Koleksi tidak dapat dipinjam saat ini.");
                }

                // Guard di level database agar aman dari klik ganda / request bersamaan
                try (PreparedStatement ps = conn.prepareStatement(
                        "UPDATE katalog_item SET stok = stok - 1 WHERE id_item = ? AND stok > 0")) {
                    ps.setString(1, item.getIdItem());
                    if (ps.executeUpdate() == 0) {
                        throw new IllegalStateException("Stok koleksi sudah habis.");
                    }
                }
                try (PreparedStatement ps = conn.prepareStatement(
                        "UPDATE anggota SET jumlah_dipinjam = jumlah_dipinjam + 1 "
                        + "WHERE id_anggota = ? AND jumlah_dipinjam < ? AND total_denda_aktif <= 0")) {
                    ps.setString(1, anggota.getIdAnggota());
                    ps.setInt(2, anggota.getMaksPinjam());
                    if (ps.executeUpdate() == 0) {
                        throw new IllegalStateException("Kuota penuh atau akun sedang diblokir.");
                    }
                }
                try (PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO transaksi_peminjaman (id_transaksi, id_anggota, id_item, tanggal_pinjam, "
                        + "tanggal_jatuh_tempo, tanggal_kembali, kondisi_kembali, jumlah_perpanjangan, status_peminjaman) "
                        + "VALUES (?, ?, ?, ?, ?, NULL, NULL, 0, ?)")) {
                    ps.setString(1, idTrx);
                    ps.setString(2, anggota.getIdAnggota());
                    ps.setString(3, item.getIdItem());
                    ps.setDate(4, trx.getDetail().getTanggalPinjam());
                    ps.setDate(5, trx.getDetail().getTanggalJatuhTempo());
                    ps.setString(6, trx.getStatus());
                    ps.executeUpdate();
                }
                conn.commit();
                return idTrx;
            } catch (SQLException | RuntimeException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    // =====================================================================
    // PENGEMBALIAN
    // =====================================================================

    /**
     * Memproses pengembalian dan membuat denda otomatis:
     * - DendaKeterlambatan bila melewati jatuh tempo,
     * - DendaKerusakan bila kondisi bukan BAIK (biaya dari pustakawan, atau tarif standar).
     *
     * @return daftar denda yang terbentuk (kosong bila tepat waktu & kondisi baik)
     */
    public List<Denda> returnItem(String idTransaksi, String kondisi, Double biayaKerusakan, String keteranganKerusakan)
            throws SQLException {
        TransaksiPeminjaman trx = findById(idTransaksi);
        if (trx == null) {
            throw new IllegalArgumentException("Transaksi tidak ditemukan.");
        }
        trx.prosesKembali(kondisi);

        List<Denda> dendaBaru = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                if (trx.isTerlambat()) {
                    Denda d = new Denda(nextDendaId(conn), trx, new DendaKeterlambatan());
                    if (d.getTotal() > 0) {
                        insertDenda(conn, d, trx.getDetail().hitungHariTerlambat(),
                                String.format("Terlambat %d hari x Rp %,.0f (%s)",
                                        trx.getDetail().hitungHariTerlambat(),
                                        trx.getItem().hitungDenda(1), trx.getItem().getJenis()));
                        dendaBaru.add(d);
                    }
                }
                if (trx.isAdaKerusakan()) {
                    String k = trx.getDetail().getKondisiKembali();
                    double biaya = (biayaKerusakan != null && biayaKerusakan > 0)
                            ? biayaKerusakan : DendaKerusakan.biayaStandar(k);
                    String ket = (keteranganKerusakan != null && !keteranganKerusakan.isBlank())
                            ? keteranganKerusakan.trim() : labelKondisi(k);
                    Denda d = new Denda(nextDendaId(conn), trx, new DendaKerusakan(biaya, ket));
                    if (d.getTotal() > 0) {
                        insertDenda(conn, d, 0, ket);
                        dendaBaru.add(d);
                    }
                }
                double totalDendaBaru = 0;
                for (Denda d : dendaBaru) {
                    trx.getAnggota().tambahDenda(d.getTotal());
                    totalDendaBaru += d.getTotal();
                }

                try (PreparedStatement ps = conn.prepareStatement(
                        "UPDATE transaksi_peminjaman SET tanggal_kembali = ?, kondisi_kembali = ?, status_peminjaman = ? "
                        + "WHERE id_transaksi = ? AND status_peminjaman = 'DIPINJAM'")) {
                    ps.setDate(1, trx.getDetail().getTanggalKembali());
                    ps.setString(2, trx.getDetail().getKondisiKembali());
                    ps.setString(3, trx.getStatus());
                    ps.setString(4, trx.getIdTransaksi());
                    if (ps.executeUpdate() == 0) {
                        throw new IllegalStateException("Transaksi ini sudah dikembalikan sebelumnya.");
                    }
                }
                if (!DetailTransaksi.KONDISI_HILANG.equals(trx.getDetail().getKondisiKembali())) {
                    try (PreparedStatement ps = conn.prepareStatement(
                            "UPDATE katalog_item SET stok = stok + 1 WHERE id_item = ?")) {
                        ps.setString(1, trx.getItem().getIdItem());
                        ps.executeUpdate();
                    }
                }
                try (PreparedStatement ps = conn.prepareStatement(
                        "UPDATE anggota SET jumlah_dipinjam = GREATEST(0, jumlah_dipinjam - 1), "
                        + "total_denda_aktif = total_denda_aktif + ? WHERE id_anggota = ?")) {
                    ps.setDouble(1, totalDendaBaru);
                    ps.setString(2, trx.getAnggota().getIdAnggota());
                    ps.executeUpdate();
                }
                conn.commit();
                return dendaBaru;
            } catch (SQLException | RuntimeException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    // =====================================================================
    // PERPANJANGAN
    // =====================================================================

    /**
     * Perpanjangan +7 hari (hanya Buku, maksimal 1x, belum terlambat).
     *
     * @param idAnggotaPeminta isi dengan ID anggota bila diminta oleh anggota (cek kepemilikan);
     *                         null bila diproses pustakawan.
     */
    public Date extendLoan(String idTransaksi, String idAnggotaPeminta) throws SQLException {
        TransaksiPeminjaman trx = findById(idTransaksi);
        if (trx == null) {
            throw new IllegalArgumentException("Transaksi tidak ditemukan.");
        }
        if (idAnggotaPeminta != null && !idAnggotaPeminta.equals(trx.getAnggota().getIdAnggota())) {
            throw new IllegalStateException("Anda hanya dapat memperpanjang pinjaman milik sendiri.");
        }
        if (!trx.perpanjang()) {
            throw new IllegalStateException("Tidak memenuhi syarat perpanjangan (hanya Buku, maksimal "
                    + TransaksiPeminjaman.MAKS_PERPANJANGAN + "x, dan belum melewati jatuh tempo).");
        }
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "UPDATE transaksi_peminjaman SET tanggal_jatuh_tempo = ?, jumlah_perpanjangan = ? "
                     + "WHERE id_transaksi = ? AND jumlah_perpanjangan < ?")) {
            ps.setDate(1, trx.getDetail().getTanggalJatuhTempo());
            ps.setInt(2, trx.getJumlahPerpanjangan());
            ps.setString(3, idTransaksi);
            ps.setInt(4, TransaksiPeminjaman.MAKS_PERPANJANGAN);
            if (ps.executeUpdate() == 0) {
                throw new IllegalStateException("Transaksi sudah pernah diperpanjang.");
            }
        }
        return trx.getDetail().getTanggalJatuhTempo();
    }

    // =====================================================================
    // Helper
    // =====================================================================

    private String nextDendaId(Connection conn) throws SQLException {
        return DBConnection.nextId(conn, "denda", "id_denda", "DND-");
    }

    private void insertDenda(Connection conn, Denda d, int hariTerlambat, String keterangan) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO denda (id_denda, id_transaksi, jenis_penalti, jumlah_hari_terlambat, keterangan, "
                + "total_denda, status_bayar, tanggal_bayar) VALUES (?, ?, ?, ?, ?, ?, 0, NULL)")) {
            ps.setString(1, d.getIdDenda());
            ps.setString(2, d.getTransaksi().getIdTransaksi());
            ps.setString(3, d.getPenalti().getJenisPenalti());
            ps.setInt(4, hariTerlambat);
            ps.setString(5, keterangan);
            ps.setDouble(6, d.getTotal());
            ps.executeUpdate();
        }
    }

    private static String labelKondisi(String kondisi) {
        if (kondisi == null) {
            return "-";
        }
        switch (kondisi) {
            case DetailTransaksi.KONDISI_RUSAK_RINGAN:
                return "Rusak ringan";
            case DetailTransaksi.KONDISI_RUSAK_BERAT:
                return "Rusak berat";
            case DetailTransaksi.KONDISI_HILANG:
                return "Hilang";
            default:
                return kondisi;
        }
    }

    private List<TransaksiPeminjaman> query(String sql, String... params) throws SQLException {
        List<TransaksiPeminjaman> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                ps.setString(i + 1, params[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    static TransaksiPeminjaman mapRow(ResultSet rs) throws SQLException {
        Anggota anggota = AnggotaDAO.mapRow(rs);
        KatalogItem item = KatalogDAO.mapRow(rs);
        return new TransaksiPeminjaman(
                rs.getString("id_transaksi"),
                anggota,
                item,
                rs.getDate("tanggal_pinjam"),
                rs.getDate("tanggal_jatuh_tempo"),
                rs.getDate("tanggal_kembali"),
                rs.getString("kondisi_kembali"),
                rs.getString("status_peminjaman"),
                rs.getInt("jumlah_perpanjangan"));
    }
}
