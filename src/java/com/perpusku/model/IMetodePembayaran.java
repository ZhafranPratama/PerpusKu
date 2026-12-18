package com.perpusku.model;

/**
 * Kontrak metode pembayaran denda.
 * Implementasi: PembayaranTunai dan PembayaranMidtrans.
 */
public interface IMetodePembayaran {

    boolean bayar(double jumlah);

    String getNamaMetode();

    String getReferensi();
}
