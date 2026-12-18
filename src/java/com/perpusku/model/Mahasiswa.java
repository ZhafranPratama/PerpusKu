package com.perpusku.model;

/**
 * Anggota Mahasiswa: kuota maks 3 item, durasi standar (1x).
 */
public class Mahasiswa extends Anggota {

    public static final int MAKS_PINJAM = 3;

    private String nim;
    private String programStudi;

    public Mahasiswa() {
    }

    public Mahasiswa(String idAnggota, String nama, String email, int jumlahDipinjam, double totalDendaAktif,
                     String nim, String programStudi) {
        super(idAnggota, nama, email, jumlahDipinjam, totalDendaAktif);
        this.nim = nim;
        this.programStudi = programStudi;
    }

    @Override
    public int getMaksPinjam() {
        return MAKS_PINJAM;
    }

    @Override
    public String getTipeAnggota() {
        return "MAHASISWA";
    }

    @Override
    public double getDurasiMultiplier() {
        return 1.0;
    }

    public String getNim() {
        return nim;
    }

    public void setNim(String nim) {
        this.nim = nim;
    }

    public String getProgramStudi() {
        return programStudi;
    }

    public void setProgramStudi(String programStudi) {
        this.programStudi = programStudi;
    }
}
