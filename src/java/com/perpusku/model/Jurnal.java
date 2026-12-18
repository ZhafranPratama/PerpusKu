package com.perpusku.model;

/**
 * Koleksi Jurnal Ilmiah: durasi 1 hari, denda Rp 10.000/hari, tidak dapat diperpanjang.
 */
public class Jurnal extends KatalogItem {

    public static final int DURASI_PINJAM = 1;
    public static final double TARIF_DENDA_PER_HARI = 10000.0;

    private String doi;
    private int volume;
    private String penulis;

    public Jurnal() {
    }

    public Jurnal(String idItem, String judul, String penerbit, int tahunTerbit, int stok,
                  String kategori, String lokasiRak,
                  String doi, int volume, String penulis) {
        super(idItem, judul, penerbit, tahunTerbit, stok, kategori, lokasiRak);
        this.doi = doi;
        this.volume = volume;
        this.penulis = penulis;
    }

    @Override
    public String getJenis() {
        return "JURNAL";
    }

    @Override
    public String getDetailSpesifik() {
        return "DOI: " + doi + " • Vol. " + volume;
    }

    @Override
    public int getDurasiMaksimalPinjam() {
        return DURASI_PINJAM;
    }

    @Override
    public double hitungDenda(int hari) {
        return hari > 0 ? hari * TARIF_DENDA_PER_HARI : 0.0;
    }

    public String getDoi() {
        return doi;
    }

    public void setDoi(String doi) {
        this.doi = doi;
    }

    public int getVolume() {
        return volume;
    }

    public void setVolume(int volume) {
        this.volume = volume;
    }

    public String getPenulis() {
        return penulis;
    }

    public void setPenulis(String penulis) {
        this.penulis = penulis;
    }
}
