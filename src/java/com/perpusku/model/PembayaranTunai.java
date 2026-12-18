package com.perpusku.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Pembayaran tunai di meja pustakawan.
 */
public class PembayaranTunai implements IMetodePembayaran {

    private double uangDiterima;
    private String referensi;

    public PembayaranTunai(double uangDiterima) {
        this.uangDiterima = uangDiterima;
    }

    /** Berhasil bila uang yang diterima cukup untuk menutup tagihan. */
    @Override
    public boolean bayar(double jumlah) {
        if (jumlah <= 0 || uangDiterima < jumlah) {
            return false;
        }
        this.referensi = "TUNAI-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        return true;
    }

    @Override
    public String getNamaMetode() {
        return "TUNAI";
    }

    @Override
    public String getReferensi() {
        return referensi;
    }

    public double hitungKembalian(double total) {
        return Math.max(0, uangDiterima - total);
    }

    public double getUangDiterima() {
        return uangDiterima;
    }

    /** Dipakai DAO saat memuat ulang data pembayaran lama. */
    public void setReferensi(String referensi) {
        this.referensi = referensi;
    }
}
