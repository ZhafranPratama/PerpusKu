package com.perpusku.model;

/**
 * Kelas abstrak induk seluruh anggota perpustakaan (Mahasiswa & Dosen).
 * Kuota, tipe, dan multiplier durasi ditentukan oleh subclass.
 */
public abstract class Anggota {

    protected String idAnggota;
    protected String nama;
    protected String email;
    protected int jumlahDipinjam;
    protected double totalDendaAktif;

    public Anggota() {
    }

    public Anggota(String idAnggota, String nama, String email, int jumlahDipinjam, double totalDendaAktif) {
        this.idAnggota = idAnggota;
        this.nama = nama;
        this.email = email;
        this.jumlahDipinjam = jumlahDipinjam;
        this.totalDendaAktif = totalDendaAktif;
    }

    // ===================== Abstrak =====================

    public abstract int getMaksPinjam();

    public abstract String getTipeAnggota();

    /** Pengali durasi pinjam (Mahasiswa 1.0, Dosen 1.5). Dapat di-override. */
    public double getDurasiMultiplier() {
        return 1.0;
    }

    // ===================== Aturan bisnis =====================

    /** Boleh meminjam bila kuota masih ada dan tidak sedang diblokir karena denda. */
    public boolean canBorrow() {
        return getSisaKuota() > 0 && !isDiblokir();
    }

    public int getSisaKuota() {
        return Math.max(0, getMaksPinjam() - jumlahDipinjam);
    }

    public void tambahPinjaman() {
        if (jumlahDipinjam >= getMaksPinjam()) {
            throw new IllegalStateException("Kuota peminjaman sudah penuh (" + getMaksPinjam() + " item).");
        }
        jumlahDipinjam++;
    }

    public void kurangiPinjaman() {
        if (jumlahDipinjam > 0) {
            jumlahDipinjam--;
        }
    }

    public void tambahDenda(double jumlah) {
        if (jumlah > 0) {
            totalDendaAktif += jumlah;
        }
    }

    public void kurangiDenda(double jumlah) {
        if (jumlah > 0) {
            totalDendaAktif = Math.max(0, totalDendaAktif - jumlah);
        }
    }

    /** Anggota diblokir dari peminjaman selama masih punya denda yang belum dibayar. */
    public boolean isDiblokir() {
        return totalDendaAktif > 0;
    }

    // ===================== Getter / Setter =====================

    public String getIdAnggota() {
        return idAnggota;
    }

    public void setIdAnggota(String idAnggota) {
        this.idAnggota = idAnggota;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public int getJumlahDipinjam() {
        return jumlahDipinjam;
    }

    public void setJumlahDipinjam(int jumlahDipinjam) {
        this.jumlahDipinjam = jumlahDipinjam;
    }

    public double getTotalDendaAktif() {
        return totalDendaAktif;
    }

    public void setTotalDendaAktif(double totalDendaAktif) {
        this.totalDendaAktif = totalDendaAktif;
    }
}
