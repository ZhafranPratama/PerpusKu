package com.perpusku.service;

import com.perpusku.model.Denda;
import com.perpusku.model.KatalogItem;
import com.perpusku.model.TransaksiPeminjaman;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * Laporan dalam format CSV (dapat dibuka di Microsoft Excel).
 */
public class ExcelCsvReporter extends LaporanPerpustakaan {

    private byte[] lastCsvBytes = new byte[0];

    public ExcelCsvReporter(List<TransaksiPeminjaman> daftarTransaksi,
                            List<Denda> daftarDenda,
                            List<KatalogItem> daftarStok) {
        super(daftarTransaksi, daftarDenda, daftarStok);
    }

    @Override
    protected String getEkstensi() {
        return "csv";
    }

    @Override
    public String generasiLaporanTransaksi() {
        StringBuilder sb = new StringBuilder();
        sb.append("ID Transaksi,ID Anggota,Nama Anggota,Tipe,Judul Item,Jenis Item,Tanggal Pinjam,Jatuh Tempo,Tanggal Kembali,Kondisi Kembali,Perpanjangan,Status\n");
        for (TransaksiPeminjaman t : daftarTransaksi) {
            sb.append(csv(t.getIdTransaksi())).append(',')
              .append(csv(t.getAnggota().getIdAnggota())).append(',')
              .append(csv(t.getAnggota().getNama())).append(',')
              .append(csv(t.getAnggota().getTipeAnggota())).append(',')
              .append(csv(t.getItem().getJudul())).append(',')
              .append(csv(t.getItem().getJenis())).append(',')
              .append(csv(String.valueOf(t.getDetail().getTanggalPinjam()))).append(',')
              .append(csv(String.valueOf(t.getDetail().getTanggalJatuhTempo()))).append(',')
              .append(csv(t.getDetail().getTanggalKembali() != null ? String.valueOf(t.getDetail().getTanggalKembali()) : "-")).append(',')
              .append(csv(t.getDetail().getKondisiKembali() != null ? t.getDetail().getKondisiKembali() : "-")).append(',')
              .append(t.getJumlahPerpanjangan()).append(',')
              .append(csv(t.getStatus())).append('\n');
        }
        return simpan(sb.toString());
    }

    @Override
    public String generasiLaporanDenda() {
        StringBuilder sb = new StringBuilder();
        sb.append("ID Denda,ID Transaksi,Nama Anggota,Judul Item,Jenis Penalti,Keterangan,Total Denda (IDR),Status Bayar,Metode,Tanggal Bayar\n");
        for (Denda d : daftarDenda) {
            sb.append(csv(d.getIdDenda())).append(',')
              .append(csv(d.getTransaksi().getIdTransaksi())).append(',')
              .append(csv(d.getTransaksi().getAnggota().getNama())).append(',')
              .append(csv(d.getTransaksi().getItem().getJudul())).append(',')
              .append(csv(d.getPenalti().getJenisPenalti())).append(',')
              .append(csv(d.getKeterangan())).append(',')
              .append(String.format("%.0f", d.getTotal())).append(',')
              .append(csv(d.isLunas() ? "LUNAS" : "BELUM BAYAR")).append(',')
              .append(csv(d.getMetode() != null ? d.getMetode().getNamaMetode() : "-")).append(',')
              .append(csv(d.getTanggalBayar() != null ? String.valueOf(d.getTanggalBayar()) : "-")).append('\n');
        }
        return simpan(sb.toString());
    }

    @Override
    public String generasiLaporanStok() {
        StringBuilder sb = new StringBuilder();
        sb.append("ID Item,Jenis,Judul,Penerbit,Tahun Terbit,Kategori,Lokasi Rak,Detail Spesifik,Stok\n");
        for (KatalogItem k : daftarStok) {
            sb.append(csv(k.getIdItem())).append(',')
              .append(csv(k.getJenis())).append(',')
              .append(csv(k.getJudul())).append(',')
              .append(csv(k.getPenerbit())).append(',')
              .append(k.getTahunTerbit()).append(',')
              .append(csv(k.getKategori())).append(',')
              .append(csv(k.getLokasiRak())).append(',')
              .append(csv(k.getDetailSpesifik())).append(',')
              .append(k.getStok()).append('\n');
        }
        return simpan(sb.toString());
    }

    public byte[] getLastCsvBytes() {
        return lastCsvBytes;
    }

    private String simpan(String content) {
        byte[] bom = {(byte) 0xEF, (byte) 0xBB, (byte) 0xBF};   // BOM agar Excel membaca UTF-8
        byte[] body = content.getBytes(StandardCharsets.UTF_8);
        byte[] result = new byte[bom.length + body.length];
        System.arraycopy(bom, 0, result, 0, bom.length);
        System.arraycopy(body, 0, result, bom.length, body.length);
        this.lastCsvBytes = result;
        return content;
    }

    private String csv(String value) {
        if (value == null) {
            return "\"\"";
        }
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }
}
