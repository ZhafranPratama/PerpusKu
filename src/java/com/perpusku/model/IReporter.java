package com.perpusku.model;

/**
 * Kontrak pelaporan perpustakaan. Diimplementasikan secara polimorfik oleh
 * turunan LaporanPerpustakaan: PdfReporter dan ExcelCsvReporter.
 */
public interface IReporter {

    String generasiLaporanTransaksi();

    String generasiLaporanDenda();

    String generasiLaporanStok();
}
