package com.perpusku.model;

/**
 * Koleksi Majalah: durasi 3 hari, denda Rp 5.000/hari, tidak dapat diperpanjang.
 */
public class Majalah extends KatalogItem {

    public static final int DURASI_PINJAM = 3;
    public static final double TARIF_DENDA_PER_HARI = 5000.0;

    private int nomorEdisi;
    private String bulanTerbit;

    public Majalah() {
    }

    public Majalah(String idItem, String judul, String penerbit, int tahunTerbit, int stok,
                   String kategori, String lokasiRak,
                   int nomorEdisi, String bulanTerbit) {
        super(idItem, judul, penerbit, tahunTerbit, stok, kategori, lokasiRak);
        this.nomorEdisi = nomorEdisi;
        this.bulanTerbit = bulanTerbit;
    }

    @Override
    public String getJenis() {
        return "MAJALAH";
    }

    @Override
    public String getDetailSpesifik() {
        return "Edisi #" + nomorEdisi + " • " + bulanTerbit;
    }

    @Override
    public int getDurasiMaksimalPinjam() {
        return DURASI_PINJAM;
    }

    @Override
    public double hitungDenda(int hari) {
        return hari > 0 ? hari * TARIF_DENDA_PER_HARI : 0.0;
    }

    public int getNomorEdisi() {
        return nomorEdisi;
    }

    public void setNomorEdisi(int nomorEdisi) {
        this.nomorEdisi = nomorEdisi;
    }

    public String getBulanTerbit() {
        return bulanTerbit;
    }

    public void setBulanTerbit(String bulanTerbit) {
        this.bulanTerbit = bulanTerbit;
    }
}
