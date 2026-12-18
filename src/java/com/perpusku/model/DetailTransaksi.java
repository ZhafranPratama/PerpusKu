package com.perpusku.model;

import java.sql.Date;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Bagian dari TransaksiPeminjaman (composition): mencatat tanggal pinjam, jatuh tempo,
 * tanggal kembali, dan kondisi koleksi saat dikembalikan.
 */
public class DetailTransaksi {

    public static final String KONDISI_BAIK = "BAIK";
    public static final String KONDISI_RUSAK_RINGAN = "RUSAK_RINGAN";
    public static final String KONDISI_RUSAK_BERAT = "RUSAK_BERAT";
    public static final String KONDISI_HILANG = "HILANG";

    private Date tanggalPinjam;
    private Date tanggalJatuhTempo;
    private Date tanggalKembali;
    private String kondisiKembali;

    public DetailTransaksi() {
    }

    public DetailTransaksi(Date tanggalPinjam, Date tanggalJatuhTempo, Date tanggalKembali, String kondisiKembali) {
        this.tanggalPinjam = tanggalPinjam;
        this.tanggalJatuhTempo = tanggalJatuhTempo;
        this.tanggalKembali = tanggalKembali;
        this.kondisiKembali = kondisiKembali;
    }

    /**
     * Jumlah hari keterlambatan. Bila belum dikembalikan, dihitung terhadap hari ini.
     */
    public int hitungHariTerlambat() {
        if (tanggalJatuhTempo == null) {
            return 0;
        }
        LocalDate acuan = tanggalKembali != null ? tanggalKembali.toLocalDate() : LocalDate.now();
        long selisih = ChronoUnit.DAYS.between(tanggalJatuhTempo.toLocalDate(), acuan);
        return selisih > 0 ? (int) selisih : 0;
    }

    /**
     * Sisa hari menuju jatuh tempo dari hari ini (negatif bila sudah lewat).
     */
    public long getSisaHari() {
        if (tanggalJatuhTempo == null) {
            return 0;
        }
        return ChronoUnit.DAYS.between(LocalDate.now(), tanggalJatuhTempo.toLocalDate());
    }

    /**
     * Memundurkan tanggal jatuh tempo sebanyak {@code hari}.
     */
    public void perpanjangJatuhTempo(int hari) {
        if (hari <= 0) {
            throw new IllegalArgumentException("Jumlah hari perpanjangan harus lebih dari 0.");
        }
        if (tanggalJatuhTempo == null) {
            throw new IllegalStateException("Tanggal jatuh tempo belum ditentukan.");
        }
        this.tanggalJatuhTempo = Date.valueOf(tanggalJatuhTempo.toLocalDate().plusDays(hari));
    }

    /** Alias untuk halaman JSP (sama dengan getSisaHari()). */
    public long getSisaHariJatuhTempo() {
        return getSisaHari();
    }

    public Date getTanggalPinjam() {
        return tanggalPinjam;
    }

    public void setTanggalPinjam(Date tanggalPinjam) {
        this.tanggalPinjam = tanggalPinjam;
    }

    public Date getTanggalJatuhTempo() {
        return tanggalJatuhTempo;
    }

    public void setTanggalJatuhTempo(Date tanggalJatuhTempo) {
        this.tanggalJatuhTempo = tanggalJatuhTempo;
    }

    public Date getTanggalKembali() {
        return tanggalKembali;
    }

    public void setTanggalKembali(Date tanggalKembali) {
        this.tanggalKembali = tanggalKembali;
    }

    public String getKondisiKembali() {
        return kondisiKembali;
    }

    public void setKondisiKembali(String kondisiKembali) {
        this.kondisiKembali = kondisiKembali;
    }
}
