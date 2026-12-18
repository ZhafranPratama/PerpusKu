package com.perpusku.dao;

import com.perpusku.model.Denda;
import com.perpusku.model.DendaKerusakan;
import com.perpusku.model.DendaKeterlambatan;
import com.perpusku.model.IMetodePembayaran;
import com.perpusku.model.IPenalti;
import com.perpusku.model.PembayaranMidtrans;
import com.perpusku.model.PembayaranTunai;
import com.perpusku.model.TransaksiPeminjaman;
import com.perpusku.util.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * DAO tabel denda dan pembayaran_denda.
 * Saat memuat data, jenis_penalti diubah menjadi objek IPenalti yang sesuai,
 * dan metode_pembayaran menjadi objek IMetodePembayaran yang sesuai.
 */
public class DendaDAO {

    private static final String BASE_SELECT =
            "SELECT d.id_denda, d.id_transaksi, d.jenis_penalti, d.jumlah_hari_terlambat, d.keterangan, " +
            "d.total_denda, d.status_bayar, d.tanggal_bayar, " +
            "p.nomor_struk, p.metode_pembayaran, p.referensi, p.uang_diterima, p.status_transaksi " +
            "FROM denda d " +
            "JOIN transaksi_peminjaman tp ON d.id_transaksi = tp.id_transaksi " +
            "LEFT JOIN pembayaran_denda p ON d.id_denda = p.id_denda ";

    public List<Denda> findAll() throws SQLException {
        return query(BASE_SELECT + "ORDER BY d.status_bayar ASC, d.id_denda DESC");
    }

    public List<Denda> findByAnggota(String idAnggota) throws SQLException {
        return query(BASE_SELECT + "WHERE tp.id_anggota = ? ORDER BY d.status_bayar ASC, d.id_denda DESC", idAnggota);
    }

    public Denda findById(String idDenda) throws SQLException {
        List<Denda> list = query(BASE_SELECT + "WHERE d.id_denda = ?", idDenda);
        return list.isEmpty() ? null : list.get(0);
    }

    /**
     * Menyimpan hasil Denda.bayar(metode): status lunas, pengurangan denda aktif anggota,
     * dan catatan pembayaran (nomor struk).
     */
    public void simpanPembayaran(Denda denda) throws SQLException {
        if (!denda.isLunas() || denda.getMetode() == null) {
            throw new IllegalStateException("Denda belum dibayar melalui metode pembayaran apa pun.");
        }
        IMetodePembayaran metode = denda.getMetode();
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = conn.prepareStatement(
                        "UPDATE denda SET status_bayar = 1, tanggal_bayar = ? WHERE id_denda = ? AND status_bayar = 0")) {
                    ps.setDate(1, denda.getTanggalBayar());
                    ps.setString(2, denda.getIdDenda());
                    if (ps.executeUpdate() == 0) {
                        throw new IllegalStateException("Denda " + denda.getIdDenda() + " sudah lunas sebelumnya.");
                    }
                }
                try (PreparedStatement ps = conn.prepareStatement(
                        "UPDATE anggota SET total_denda_aktif = GREATEST(0, total_denda_aktif - ?) WHERE id_anggota = ?")) {
                    ps.setDouble(1, denda.getTotal());
                    ps.setString(2, denda.getTransaksi().getAnggota().getIdAnggota());
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO pembayaran_denda (nomor_struk, id_denda, metode_pembayaran, referensi, jumlah_bayar, "
                        + "uang_diterima, kembalian, status_transaksi, waktu_bayar) VALUES (?, ?, ?, ?, ?, ?, ?, ?, NOW())")) {
                    ps.setString(1, denda.buatNomorStruk());
                    ps.setString(2, denda.getIdDenda());
                    ps.setString(3, metode.getNamaMetode());
                    ps.setString(4, metode.getReferensi());
                    ps.setDouble(5, denda.getTotal());
                    if (metode instanceof PembayaranTunai tunai) {
                        ps.setDouble(6, tunai.getUangDiterima());
                        ps.setDouble(7, tunai.hitungKembalian(denda.getTotal()));
                        ps.setString(8, "settlement");
                    } else {
                        ps.setNull(6, java.sql.Types.DOUBLE);
                        ps.setNull(7, java.sql.Types.DOUBLE);
                        ps.setString(8, metode instanceof PembayaranMidtrans mid ? mid.getStatusTransaksi() : "settlement");
                    }
                    ps.executeUpdate();
                }
                conn.commit();
            } catch (SQLException | RuntimeException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    private List<Denda> query(String sql, String... params) throws SQLException {
        List<Denda> list = new ArrayList<>();
        TransaksiDAO trxDAO = new TransaksiDAO();
        Map<String, TransaksiPeminjaman> cache = new HashMap<>();

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                ps.setString(i + 1, params[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String idTrx = rs.getString("id_transaksi");
                    TransaksiPeminjaman trx = cache.get(idTrx);
                    if (trx == null) {
                        trx = trxDAO.findById(idTrx);
                        cache.put(idTrx, trx);
                    }
                    list.add(mapRow(rs, trx));
                }
            }
        }
        return list;
    }

    private Denda mapRow(ResultSet rs, TransaksiPeminjaman trx) throws SQLException {
        double total = rs.getDouble("total_denda");
        IPenalti penalti = "KERUSAKAN".equalsIgnoreCase(rs.getString("jenis_penalti"))
                ? new DendaKerusakan(total, rs.getString("keterangan"))
                : new DendaKeterlambatan();

        Denda denda = new Denda(rs.getString("id_denda"), trx, penalti);
        denda.setTotal(total);                       // nominal resmi yang tercatat
        denda.setSudahLunas(rs.getBoolean("status_bayar"));
        denda.setTanggalBayar(rs.getDate("tanggal_bayar"));

        String metode = rs.getString("metode_pembayaran");
        if ("TUNAI".equalsIgnoreCase(metode)) {
            PembayaranTunai tunai = new PembayaranTunai(rs.getDouble("uang_diterima"));
            tunai.setReferensi(rs.getString("referensi"));
            denda.setMetode(tunai);
        } else if ("MIDTRANS".equalsIgnoreCase(metode)) {
            PembayaranMidtrans mid = new PembayaranMidtrans(rs.getString("referensi"), null, null);
            mid.setStatusTransaksi(rs.getString("status_transaksi"));
            denda.setMetode(mid);
        }
        return denda;
    }
}
