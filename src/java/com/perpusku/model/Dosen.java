package com.perpusku.model;

/**
 * Anggota Dosen: kuota maks 5 item, durasi pinjam 1.5x (+50%).
 */
public class Dosen extends Anggota {

    public static final int MAKS_PINJAM = 5;

    private String nidn;
    private String fakultas;

    public Dosen() {
    }

    public Dosen(String idAnggota, String nama, String email, int jumlahDipinjam, double totalDendaAktif,
                 String nidn, String fakultas) {
        super(idAnggota, nama, email, jumlahDipinjam, totalDendaAktif);
        this.nidn = nidn;
        this.fakultas = fakultas;
    }

    @Override
    public int getMaksPinjam() {
        return MAKS_PINJAM;
    }

    @Override
    public String getTipeAnggota() {
        return "DOSEN";
    }

    @Override
    public double getDurasiMultiplier() {
        return 1.5;
    }

    public String getNidn() {
        return nidn;
    }

    public void setNidn(String nidn) {
        this.nidn = nidn;
    }

    public String getFakultas() {
        return fakultas;
    }

    public void setFakultas(String fakultas) {
        this.fakultas = fakultas;
    }
}
