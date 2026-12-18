package com.perpusku.service;

import com.perpusku.model.Denda;
import com.perpusku.model.IReporter;
import com.perpusku.model.KatalogItem;
import com.perpusku.model.TransaksiPeminjaman;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Kelas abstrak dasar laporan perpustakaan. Menampung (aggregation) daftar transaksi,
 * denda, dan stok. Isi laporan dibuat oleh subclass: PdfReporter dan ExcelCsvReporter.
 */
public abstract class LaporanPerpustakaan implements IReporter {

    protected List<TransaksiPeminjaman> daftarTransaksi;
    protected List<Denda> daftarDenda;
    protected List<KatalogItem> daftarStok;
    protected Date tanggalGenerate;

    protected LaporanPerpustakaan(List<TransaksiPeminjaman> daftarTransaksi,
                                  List<Denda> daftarDenda,
                                  List<KatalogItem> daftarStok) {
        this.daftarTransaksi = daftarTransaksi != null ? daftarTransaksi : new ArrayList<>();
        this.daftarDenda = daftarDenda != null ? daftarDenda : new ArrayList<>();
        this.daftarStok = daftarStok != null ? daftarStok : new ArrayList<>();
        this.tanggalGenerate = new Date();
    }

    /** Ekstensi file hasil laporan, mis. "pdf" atau "csv". */
    protected abstract String getEkstensi();

    /** Nama file unduhan, contoh: laporan-denda-perpusku.pdf */
    public String getNamaFile(String jenis) {
        String j = (jenis == null || jenis.isBlank()) ? "transaksi" : jenis.trim().toLowerCase();
        return "laporan-" + j + "-perpusku." + getEkstensi();
    }

    public Date getTanggalGenerate() {
        return tanggalGenerate;
    }
}
