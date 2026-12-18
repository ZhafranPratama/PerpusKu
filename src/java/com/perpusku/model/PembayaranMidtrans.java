package com.perpusku.model;

import com.perpusku.service.MidtransService;

/**
 * Pembayaran online melalui Midtrans Snap (Sandbox).
 * Status pembayaran diverifikasi ke API Midtrans bila kunci sandbox sudah diisi;
 * bila belum, aplikasi berjalan dalam mode simulasi.
 */
public class PembayaranMidtrans implements IMetodePembayaran {

    private String orderId;
    private String snapToken;
    private String statusTransaksi;
    private final MidtransService gateway;

    public PembayaranMidtrans(String orderId, String snapToken, MidtransService gateway) {
        this.orderId = orderId;
        this.snapToken = snapToken;
        this.gateway = gateway;
        this.statusTransaksi = "pending";
    }

    /**
     * Pembayaran dianggap berhasil bila status di Midtrans "settlement" atau "capture".
     * Pada mode simulasi, status langsung dianggap "settlement".
     */
    @Override
    public boolean bayar(double jumlah) {
        if (jumlah <= 0) {
            return false;
        }
        String s = cekStatusPembayaran();
        return "settlement".equalsIgnoreCase(s) || "capture".equalsIgnoreCase(s);
    }

    @Override
    public String getNamaMetode() {
        return "MIDTRANS";
    }

    @Override
    public String getReferensi() {
        return orderId;
    }

    public String cekStatusPembayaran() {
        if (gateway == null || !gateway.isLiveConfigured()) {
            statusTransaksi = "settlement";   // mode simulasi
        } else {
            statusTransaksi = gateway.getTransactionStatus(orderId);
        }
        return statusTransaksi;
    }

    public String getOrderId() {
        return orderId;
    }

    public String getSnapToken() {
        return snapToken;
    }

    public String getStatusTransaksi() {
        return statusTransaksi;
    }

    /** Dipakai DAO saat memuat ulang data pembayaran lama. */
    public void setStatusTransaksi(String statusTransaksi) {
        this.statusTransaksi = statusTransaksi;
    }
}
