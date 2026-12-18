package com.perpusku.model;

/**
 * Kontrak untuk setiap koleksi yang dapat dipinjam (diimplementasikan oleh KatalogItem).
 */
public interface IBorrowable {

    /** Mengurangi stok satu eksemplar. Mengembalikan false bila stok habis. */
    boolean pinjamItem();

    /** Mengembalikan satu eksemplar ke rak (stok bertambah). */
    void kembalikanItem();

    boolean isTersedia();

    /** Durasi pinjam standar dalam hari (sebelum dikali multiplier anggota). */
    int getDurasiMaksimalPinjam();

    /** Tarif denda keterlambatan untuk sejumlah hari. */
    double hitungDenda(int hari);
}
