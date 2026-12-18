package com.perpusku.model;

import java.sql.Date;
import java.time.LocalDate;

/**
 * Menghubungkan Anggota dengan KatalogItem. Memiliki (composition) satu DetailTransaksi.
 * Seluruh aturan pinjam, kembali, dan perpanjang berada di kelas ini.
 */
public class TransaksiPeminjaman {

    public static final String STATUS_DIPINJAM = "DIPINJAM";
    public static final String STATUS_DIKEMBALIKAN = "DIKEMBALIKAN";
    public static final String STATUS_TERLAMBAT = "TERLAMBAT";

    public static final int MAKS_PERPANJANGAN = 1;
    public static final int HARI_PERPANJANGAN = 7;

    private String idTransaksi;
    private Anggota anggota;
    private KatalogItem item;
    private final DetailTransaksi detail;   // composition: dibuat & dimiliki oleh transaksi
    private String status;
    private int jumlahPerpanjangan;

    /** Transaksi baru (belum diproses). */
    public TransaksiPeminjaman(String idTransaksi, Anggota anggota, KatalogItem item) {
        this.idTransaksi = idTransaksi;
        this.anggota = anggota;
        this.item = item;
        this.detail = new DetailTransaksi();
        this.jumlahPerpanjangan = 0;
    }

    /** Transaksi yang dimuat ulang dari database. */
    public TransaksiPeminjaman(String idTransaksi, Anggota anggota, KatalogItem item,
                               Date tanggalPinjam, Date tanggalJatuhTempo, Date tanggalKembali,
                               String kondisiKembali, String status, int jumlahPerpanjangan) {
        this.idTransaksi = idTransaksi;
        this.anggota = anggota;
        this.item = item;
        this.detail = new DetailTransaksi(tanggalPinjam, tanggalJatuhTempo, tanggalKembali, kondisiKembali);
        this.status = status;
        this.jumlahPerpanjangan = jumlahPerpanjangan;
    }

    /**
     * Memproses peminjaman: cek hak anggota & stok, kurangi stok, tambah kuota terpakai,
     * lalu tetapkan jatuh tempo = durasi item x multiplier anggota.
     */
    public boolean prosesPinjam() {
        if (anggota == null || item == null || status != null) {
            return false;
        }
        if (!anggota.canBorrow() || !item.isTersedia()) {
            return false;
        }
        if (!item.pinjamItem()) {
            return false;
        }
        anggota.tambahPinjaman();

        LocalDate hariIni = LocalDate.now();
        int durasi = (int) Math.round(item.getDurasiMaksimalPinjam() * anggota.getDurasiMultiplier());
        detail.setTanggalPinjam(Date.valueOf(hariIni));
        detail.setTanggalJatuhTempo(Date.valueOf(hariIni.plusDays(durasi)));
        detail.setTanggalKembali(null);
        detail.setKondisiKembali(null);
        this.status = STATUS_DIPINJAM;
        return true;
    }

    /**
     * Memproses pengembalian dengan kondisi tertentu (BAIK, RUSAK_RINGAN, RUSAK_BERAT, HILANG).
     * Koleksi yang HILANG tidak menambah stok.
     */
    public void prosesKembali(String kondisi) {
        if (!STATUS_DIPINJAM.equalsIgnoreCase(status)) {
            throw new IllegalStateException("Transaksi " + idTransaksi + " sudah dikembalikan.");
        }
        String k = (kondisi == null || kondisi.isBlank()) ? DetailTransaksi.KONDISI_BAIK : kondisi.trim().toUpperCase();
        detail.setTanggalKembali(Date.valueOf(LocalDate.now()));
        detail.setKondisiKembali(k);
        if (!DetailTransaksi.KONDISI_HILANG.equals(k)) {
            item.kembalikanItem();
        }
        anggota.kurangiPinjaman();
        this.status = isTerlambat() ? STATUS_TERLAMBAT : STATUS_DIKEMBALIKAN;
    }

    /** Perpanjang +7 hari bila memenuhi syarat. */
    public boolean perpanjang() {
        if (!canExtend()) {
            return false;
        }
        detail.perpanjangJatuhTempo(HARI_PERPANJANGAN);
        jumlahPerpanjangan++;
        return true;
    }

    /** Hanya Buku yang sedang dipinjam, belum terlambat, dan belum pernah diperpanjang. */
    public boolean canExtend() {
        return item instanceof Buku
                && STATUS_DIPINJAM.equalsIgnoreCase(status)
                && !isTerlambat()
                && jumlahPerpanjangan < MAKS_PERPANJANGAN;
    }

    public boolean isTerlambat() {
        return detail.hitungHariTerlambat() > 0;
    }

    /** Kondisi kembali selain BAIK berarti ada penalti kerusakan/kehilangan. */
    public boolean isAdaKerusakan() {
        String k = detail.getKondisiKembali();
        return k != null && !DetailTransaksi.KONDISI_BAIK.equalsIgnoreCase(k);
    }

    /** Alias untuk halaman JSP (sama dengan getStatus()). */
    public String getStatusPeminjaman() {
        return status;
    }

    /** Alias untuk halaman JSP (sama dengan canExtend()). */
    public boolean isEligibleForExtension() {
        return canExtend();
    }

    public String getIdTransaksi() {
        return idTransaksi;
    }

    public void setIdTransaksi(String idTransaksi) {
        this.idTransaksi = idTransaksi;
    }

    public Anggota getAnggota() {
        return anggota;
    }

    public void setAnggota(Anggota anggota) {
        this.anggota = anggota;
    }

    public KatalogItem getItem() {
        return item;
    }

    public void setItem(KatalogItem item) {
        this.item = item;
    }

    public DetailTransaksi getDetail() {
        return detail;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public int getJumlahPerpanjangan() {
        return jumlahPerpanjangan;
    }

    public void setJumlahPerpanjangan(int jumlahPerpanjangan) {
        this.jumlahPerpanjangan = jumlahPerpanjangan;
    }
}
