package com.perpusku.model;

/**
 * Penalti kerusakan / kehilangan koleksi: biaya ganti yang ditetapkan pustakawan.
 */
public class DendaKerusakan implements IPenalti {

    private double biayaGanti;
    private String keterangan;

    public DendaKerusakan(double biayaGanti, String keterangan) {
        if (biayaGanti < 0) {
            throw new IllegalArgumentException("Biaya ganti tidak boleh negatif.");
        }
        this.biayaGanti = biayaGanti;
        this.keterangan = keterangan;
    }

    /** Usulan biaya ganti standar per kondisi (dipakai bila pustakawan tidak mengisi nominal). */
    public static double biayaStandar(String kondisi) {
        if (kondisi == null) {
            return 0;
        }
        switch (kondisi.toUpperCase()) {
            case DetailTransaksi.KONDISI_RUSAK_RINGAN:
                return 25000;
            case DetailTransaksi.KONDISI_RUSAK_BERAT:
                return 75000;
            case DetailTransaksi.KONDISI_HILANG:
                return 150000;
            default:
                return 0;
        }
    }

    @Override
    public double hitung(TransaksiPeminjaman t) {
        return biayaGanti;
    }

    @Override
    public String getJenisPenalti() {
        return "KERUSAKAN";
    }

    public double getBiayaGanti() {
        return biayaGanti;
    }

    public String getKeterangan() {
        return keterangan;
    }
}
