package com.perpusku.model;

import java.sql.Date;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Tagihan sanksi untuk satu TransaksiPeminjaman.
 * Besaran ditentukan oleh strategi IPenalti, pelunasan oleh IMetodePembayaran.
 */
public class Denda {

    private String idDenda;
    private TransaksiPeminjaman transaksi;
    private IPenalti penalti;
    private IMetodePembayaran metode;
    private double total;
    private boolean sudahLunas;
    private Date tanggalBayar;

    public Denda(String idDenda, TransaksiPeminjaman transaksi, IPenalti penalti) {
        if (transaksi == null || penalti == null) {
            throw new IllegalArgumentException("Transaksi dan jenis penalti wajib diisi.");
        }
        this.idDenda = idDenda;
        this.transaksi = transaksi;
        this.penalti = penalti;
        this.total = hitungTotal();
    }

    /** Menghitung ulang nominal denda menggunakan strategi penalti (polimorfisme IPenalti). */
    public double hitungTotal() {
        this.total = penalti.hitung(transaksi);
        return total;
    }

    /**
     * Melunasi denda dengan metode tertentu (polimorfisme IMetodePembayaran).
     * Bila berhasil, total denda aktif anggota ikut berkurang.
     */
    public boolean bayar(IMetodePembayaran metode) {
        if (sudahLunas) {
            throw new IllegalStateException("Denda " + idDenda + " sudah lunas.");
        }
        if (metode == null || !metode.bayar(total)) {
            return false;
        }
        this.metode = metode;
        this.sudahLunas = true;
        this.tanggalBayar = Date.valueOf(LocalDate.now());
        transaksi.getAnggota().kurangiDenda(total);
        return true;
    }

    /** Menerbitkan struk pembayaran. Hanya untuk denda yang sudah lunas. */
    public StrukPembayaranDenda cetakStruk() {
        if (!sudahLunas) {
            throw new IllegalStateException("Struk hanya tersedia untuk denda yang sudah lunas.");
        }
        DetailTransaksi d = transaksi.getDetail();
        StrukPembayaranDenda s = new StrukPembayaranDenda(buatNomorStruk());
        s.setIdDenda(idDenda);
        s.setIdTransaksi(transaksi.getIdTransaksi());
        s.setIdAnggota(transaksi.getAnggota().getIdAnggota());
        s.setNamaAnggota(transaksi.getAnggota().getNama());
        s.setJudulItem(transaksi.getItem().getJudul());
        s.setJenisPenalti(penalti.getJenisPenalti());
        s.setJumlahHariTerlambat(penalti instanceof DendaKeterlambatan ? d.hitungHariTerlambat() : 0);
        s.setTanggalJatuhTempo(d.getTanggalJatuhTempo());
        s.setTanggalKembali(d.getTanggalKembali());
        s.setTotalDenda(total);
        s.setTanggalBayar(tanggalBayar);
        if (metode != null) {
            s.setMetodePembayaran(metode.getNamaMetode());
            if (metode instanceof PembayaranMidtrans) {
                s.setOrderIdMidtrans(((PembayaranMidtrans) metode).getOrderId());
            }
        }
        return s;
    }

    /** Format: STR-yyyyMMdd-<nomor denda>, contoh STR-20261127-001. */
    public String buatNomorStruk() {
        LocalDate tgl = tanggalBayar != null ? tanggalBayar.toLocalDate() : LocalDate.now();
        String nomor = idDenda != null ? idDenda.replaceAll("\\D+", "") : "000";
        return "STR-" + tgl.format(DateTimeFormatter.BASIC_ISO_DATE) + "-" + nomor;
    }

    public boolean isLunas() {
        return sudahLunas;
    }

    /** Keterangan singkat untuk UI, mis. "Terlambat 3 hari" atau "Kerusakan: Sampul sobek". */
    public String getKeterangan() {
        if (penalti instanceof DendaKerusakan) {
            String k = ((DendaKerusakan) penalti).getKeterangan();
            return "Kerusakan" + (k != null && !k.isBlank() ? ": " + k : "");
        }
        return "Terlambat " + transaksi.getDetail().hitungHariTerlambat() + " hari";
    }

    /** Alias untuk halaman JSP (sama dengan getTotal()). */
    public double kalkulasiTotalDenda() {
        return total;
    }

    /** Alias untuk halaman JSP (sama dengan isLunas()). */
    public boolean isSudahLunas() {
        return sudahLunas;
    }

    public String getIdDenda() {
        return idDenda;
    }

    public void setIdDenda(String idDenda) {
        this.idDenda = idDenda;
    }

    public TransaksiPeminjaman getTransaksi() {
        return transaksi;
    }

    public IPenalti getPenalti() {
        return penalti;
    }

    public IMetodePembayaran getMetode() {
        return metode;
    }

    /** Dipakai DAO saat memuat ulang denda yang sudah dibayar. */
    public void setMetode(IMetodePembayaran metode) {
        this.metode = metode;
    }

    public double getTotal() {
        return total;
    }

    /** Dipakai DAO: nominal yang tercatat di database. */
    public void setTotal(double total) {
        this.total = total;
    }

    public void setSudahLunas(boolean sudahLunas) {
        this.sudahLunas = sudahLunas;
    }

    public Date getTanggalBayar() {
        return tanggalBayar;
    }

    public void setTanggalBayar(Date tanggalBayar) {
        this.tanggalBayar = tanggalBayar;
    }
}
