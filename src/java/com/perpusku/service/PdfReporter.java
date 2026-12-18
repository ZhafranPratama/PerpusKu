package com.perpusku.service;

import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.perpusku.model.KatalogItem;
import com.perpusku.model.Denda;
import com.perpusku.model.TransaksiPeminjaman;
import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.time.LocalDate;
import java.util.List;

/**
 * Implementasi polimorfik IReporter menggunakan OpenPDF untuk menghasilkan file PDF siap cetak.
 */
public class PdfReporter extends LaporanPerpustakaan {

    private byte[] lastPdfBytes = new byte[0];

    private static final Color FABLE_FOREST = new Color(6, 76, 55);
    private static final Color PAPER_CREAM = new Color(247, 244, 238);
    private static final Font TITLE_FONT = new Font(Font.HELVETICA, 18, Font.BOLD, FABLE_FOREST);
    private static final Font SUB_FONT = new Font(Font.HELVETICA, 10, Font.NORMAL, Color.DARK_GRAY);
    private static final Font HEADER_FONT = new Font(Font.HELVETICA, 9, Font.BOLD, Color.WHITE);
    private static final Font CELL_FONT = new Font(Font.HELVETICA, 9, Font.NORMAL, Color.BLACK);

    public PdfReporter(List<TransaksiPeminjaman> daftarTransaksi,
                       List<Denda> daftarDenda,
                       List<KatalogItem> daftarStok) {
        super(daftarTransaksi, daftarDenda, daftarStok);
    }

    @Override
    protected String getEkstensi() {
        return "pdf";
    }

    @Override
    public String generasiLaporanTransaksi() {
        String[] headers = {"ID Trx", "Anggota", "Tipe", "Judul Koleksi", "Pinjam", "Jatuh Tempo", "Kembali", "Kondisi", "Status"};
        PdfPTable table = createStyledTable(new float[]{1.1f, 2.0f, 1.2f, 2.8f, 1.3f, 1.3f, 1.3f, 1.3f, 1.4f}, headers);
        for (TransaksiPeminjaman t : daftarTransaksi) {
            addRow(table,
                    t.getIdTransaksi(),
                    t.getAnggota().getNama(),
                    t.getAnggota().getTipeAnggota(),
                    t.getItem().getJudul(),
                    String.valueOf(t.getDetail().getTanggalPinjam()),
                    String.valueOf(t.getDetail().getTanggalJatuhTempo()),
                    t.getDetail().getTanggalKembali() != null ? String.valueOf(t.getDetail().getTanggalKembali()) : "-",
                    t.getDetail().getKondisiKembali() != null ? t.getDetail().getKondisiKembali() : "-",
                    t.getStatus());
        }
        this.lastPdfBytes = buildPdf("Laporan Transaksi Peminjaman PerpusKu", table);
        return "PDF Laporan Transaksi berhasil dibuat (" + lastPdfBytes.length + " bytes).";
    }

    @Override
    public String generasiLaporanDenda() {
        String[] headers = {"ID Denda", "ID Trx", "Anggota", "Koleksi", "Penalti", "Keterangan", "Total Denda", "Status", "Metode", "Tgl Bayar"};
        PdfPTable table = createStyledTable(new float[]{1.0f, 1.0f, 1.8f, 2.4f, 1.4f, 2.0f, 1.3f, 1.2f, 1.1f, 1.2f}, headers);
        double totalLunas = 0;
        double totalTunggakan = 0;
        for (Denda d : daftarDenda) {
            if (d.isLunas()) {
                totalLunas += d.getTotal();
            } else {
                totalTunggakan += d.getTotal();
            }
            addRow(table,
                    d.getIdDenda(),
                    d.getTransaksi().getIdTransaksi(),
                    d.getTransaksi().getAnggota().getNama(),
                    d.getTransaksi().getItem().getJudul(),
                    d.getPenalti().getJenisPenalti(),
                    d.getKeterangan(),
                    String.format("Rp %,.0f", d.getTotal()),
                    d.isLunas() ? "LUNAS" : "MENUNGGAK",
                    d.getMetode() != null ? d.getMetode().getNamaMetode() : "-",
                    d.getTanggalBayar() != null ? String.valueOf(d.getTanggalBayar()) : "-");
        }
        addRow(table, "", "", "", "", "", "TOTAL LUNAS", String.format("Rp %,.0f", totalLunas), "", "", "");
        addRow(table, "", "", "", "", "", "TOTAL MENUNGGAK", String.format("Rp %,.0f", totalTunggakan), "", "", "");
        this.lastPdfBytes = buildPdf("Laporan Audit & Rekapitulasi Denda PerpusKu", table);
        return "PDF Laporan Denda berhasil dibuat (" + lastPdfBytes.length + " bytes).";
    }

    @Override
    public String generasiLaporanStok() {
        String[] headers = {"ID Item", "Jenis", "Judul Koleksi", "Penerbit", "Tahun", "Kategori", "Rak", "Detail Spesifik", "Stok"};
        PdfPTable table = createStyledTable(new float[]{1.0f, 1.0f, 2.8f, 1.6f, 0.8f, 1.6f, 0.7f, 2.6f, 0.7f}, headers);
        for (KatalogItem k : daftarStok) {
            addRow(table,
                    k.getIdItem(),
                    k.getJenis(),
                    k.getJudul(),
                    k.getPenerbit(),
                    String.valueOf(k.getTahunTerbit()),
                    k.getKategori(),
                    k.getLokasiRak(),
                    k.getDetailSpesifik(),
                    String.valueOf(k.getStok()));
        }
        this.lastPdfBytes = buildPdf("Laporan Inventaris Stok Koleksi PerpusKu", table);
        return "PDF Laporan Stok berhasil dibuat (" + lastPdfBytes.length + " bytes).";
    }

    public byte[] getLastPdfBytes() {
        return lastPdfBytes;
    }

    private PdfPTable createStyledTable(float[] widths, String[] headers) {
        PdfPTable table = new PdfPTable(widths);
        table.setWidthPercentage(100);
        table.setSpacingBefore(12f);
        for (String h : headers) {
            PdfPCell cell = new PdfPCell(new Phrase(h, HEADER_FONT));
            cell.setBackgroundColor(FABLE_FOREST);
            cell.setPadding(7f);
            cell.setHorizontalAlignment(Element.ALIGN_LEFT);
            table.addCell(cell);
        }
        return table;
    }

    private void addRow(PdfPTable table, String... values) {
        for (String val : values) {
            PdfPCell cell = new PdfPCell(new Phrase(val != null ? val : "-", CELL_FONT));
            cell.setBackgroundColor(PAPER_CREAM);
            cell.setPadding(6f);
            table.addCell(cell);
        }
    }

    private byte[] buildPdf(String title, PdfPTable table) {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        Document document = new Document(PageSize.A4.rotate(), 32, 32, 36, 36);
        try {
            PdfWriter.getInstance(document, baos);
            document.open();
            Paragraph pTitle = new Paragraph(title, TITLE_FONT);
            document.add(pTitle);
            Paragraph pSub = new Paragraph("PerpusKu • Telkom University • Dicetak pada " + LocalDate.now(), SUB_FONT);
            pSub.setSpacingAfter(10f);
            document.add(pSub);
            document.add(table);
        } catch (DocumentException e) {
            throw new RuntimeException("Gagal membuat dokumen PDF: " + e.getMessage(), e);
        } finally {
            document.close();
        }
        return baos.toByteArray();
    }
}
