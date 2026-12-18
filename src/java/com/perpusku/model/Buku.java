package com.perpusku.model;

/**
 * Koleksi Buku: durasi 14 hari, denda Rp 2.000/hari, dapat diperpanjang 1x (+7 hari).
 */
public class Buku extends KatalogItem {

    public static final int DURASI_PINJAM = 14;
    public static final double TARIF_DENDA_PER_HARI = 2000.0;

    private String isbn;
    private int jumlahHalaman;
    private String penulis;

    public Buku() {
    }

    public Buku(String idItem, String judul, String penerbit, int tahunTerbit, int stok,
                String kategori, String lokasiRak,
                String isbn, int jumlahHalaman, String penulis) {
        super(idItem, judul, penerbit, tahunTerbit, stok, kategori, lokasiRak);
        this.isbn = isbn;
        this.jumlahHalaman = jumlahHalaman;
        this.penulis = penulis;
    }

    @Override
    public String getJenis() {
        return "BUKU";
    }

    @Override
    public String getDetailSpesifik() {
        return "ISBN: " + isbn + " • " + jumlahHalaman + " hlm";
    }

    @Override
    public int getDurasiMaksimalPinjam() {
        return DURASI_PINJAM;
    }

    @Override
    public double hitungDenda(int hari) {
        return hari > 0 ? hari * TARIF_DENDA_PER_HARI : 0.0;
    }

    public String getIsbn() {
        return isbn;
    }

    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }

    public int getJumlahHalaman() {
        return jumlahHalaman;
    }

    public void setJumlahHalaman(int jumlahHalaman) {
        this.jumlahHalaman = jumlahHalaman;
    }

    public String getPenulis() {
        return penulis;
    }

    public void setPenulis(String penulis) {
        this.penulis = penulis;
    }
}
