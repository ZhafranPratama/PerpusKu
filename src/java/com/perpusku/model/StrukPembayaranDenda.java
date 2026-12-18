package com.perpusku.model;

import java.sql.Date;

/**
 * Bukti pelunasan denda. Diterbitkan oleh Denda.cetakStruk().
 */
public class StrukPembayaranDenda {

    private final String nomorStruk;
    private String idDenda;
    private String idTransaksi;
    private String idAnggota;
    private String namaAnggota;
    private String judulItem;
    private String jenisPenalti;
    private int jumlahHariTerlambat;
    private Date tanggalJatuhTempo;
    private Date tanggalKembali;
    private double totalDenda;
    private Date tanggalBayar;
    private String metodePembayaran;
    private String orderIdMidtrans;

    public StrukPembayaranDenda(String nomorStruk) {
        this.nomorStruk = nomorStruk;
    }

    public String getNomorStruk() {
        return nomorStruk;
    }

    public double getTotalDenda() {
        return totalDenda;
    }

    /** Representasi teks struk (untuk dicetak / disimpan sebagai .txt). */
    public String formatTeks() {
        String garis = "========================================\n";
        StringBuilder sb = new StringBuilder();
        sb.append(garis)
          .append("        PERPUSKU - STRUK PEMBAYARAN DENDA\n")
          .append(garis)
          .append(String.format("No. Struk      : %s%n", nomorStruk))
          .append(String.format("ID Denda       : %s%n", idDenda))
          .append(String.format("ID Transaksi   : %s%n", idTransaksi))
          .append(String.format("Anggota        : %s (%s)%n", namaAnggota, idAnggota))
          .append(String.format("Koleksi        : %s%n", judulItem))
          .append(String.format("Jenis Penalti  : %s%n", jenisPenalti))
          .append(String.format("Hari Terlambat : %d hari%n", jumlahHariTerlambat))
          .append(String.format("Jatuh Tempo    : %s%n", tanggalJatuhTempo))
          .append(String.format("Tgl Kembali    : %s%n", tanggalKembali != null ? tanggalKembali : "-"))
          .append(String.format("Metode         : %s%n", metodePembayaran))
          .append(String.format("Order Midtrans : %s%n", orderIdMidtrans != null ? orderIdMidtrans : "-"))
          .append(String.format("Tanggal Bayar  : %s%n", tanggalBayar))
          .append(garis)
          .append(String.format("TOTAL DIBAYAR  : Rp %,.0f%n", totalDenda))
          .append(garis)
          .append("   Terima kasih telah melunasi denda.\n");
        return sb.toString();
    }

    public String getIdDenda() {
        return idDenda;
    }

    public void setIdDenda(String idDenda) {
        this.idDenda = idDenda;
    }

    public String getIdTransaksi() {
        return idTransaksi;
    }

    public void setIdTransaksi(String idTransaksi) {
        this.idTransaksi = idTransaksi;
    }

    public String getIdAnggota() {
        return idAnggota;
    }

    public void setIdAnggota(String idAnggota) {
        this.idAnggota = idAnggota;
    }

    public String getNamaAnggota() {
        return namaAnggota;
    }

    public void setNamaAnggota(String namaAnggota) {
        this.namaAnggota = namaAnggota;
    }

    public String getJudulItem() {
        return judulItem;
    }

    public void setJudulItem(String judulItem) {
        this.judulItem = judulItem;
    }

    public String getJenisPenalti() {
        return jenisPenalti;
    }

    public void setJenisPenalti(String jenisPenalti) {
        this.jenisPenalti = jenisPenalti;
    }

    public int getJumlahHariTerlambat() {
        return jumlahHariTerlambat;
    }

    public void setJumlahHariTerlambat(int jumlahHariTerlambat) {
        this.jumlahHariTerlambat = jumlahHariTerlambat;
    }

    public Date getTanggalJatuhTempo() {
        return tanggalJatuhTempo;
    }

    public void setTanggalJatuhTempo(Date tanggalJatuhTempo) {
        this.tanggalJatuhTempo = tanggalJatuhTempo;
    }

    public Date getTanggalKembali() {
        return tanggalKembali;
    }

    public void setTanggalKembali(Date tanggalKembali) {
        this.tanggalKembali = tanggalKembali;
    }

    public void setTotalDenda(double totalDenda) {
        this.totalDenda = totalDenda;
    }

    public Date getTanggalBayar() {
        return tanggalBayar;
    }

    public void setTanggalBayar(Date tanggalBayar) {
        this.tanggalBayar = tanggalBayar;
    }

    public String getMetodePembayaran() {
        return metodePembayaran;
    }

    public void setMetodePembayaran(String metodePembayaran) {
        this.metodePembayaran = metodePembayaran;
    }

    public String getOrderIdMidtrans() {
        return orderIdMidtrans;
    }

    public void setOrderIdMidtrans(String orderIdMidtrans) {
        this.orderIdMidtrans = orderIdMidtrans;
    }
}
