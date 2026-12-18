package com.perpusku.controller;

import com.perpusku.dao.DendaDAO;
import com.perpusku.dao.KatalogDAO;
import com.perpusku.dao.TransaksiDAO;
import com.perpusku.model.IReporter;
import com.perpusku.service.LaporanPerpustakaan;
import com.perpusku.model.KatalogItem;
import com.perpusku.model.Denda;
import com.perpusku.model.TransaksiPeminjaman;
import com.perpusku.service.ExcelCsvReporter;
import com.perpusku.service.PdfReporter;
import com.perpusku.util.DBConnection;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.io.OutputStream;
import java.util.List;

/**
 * Controller ekspor laporan menggunakan Polimorfisme IReporter (PdfReporter vs ExcelCsvReporter).
 */
@WebServlet(name = "ReportServlet", urlPatterns = {"/report"})
public class ReportServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        DBConnection.init(getServletContext());
        HttpSession session = request.getSession(false);
        if (session == null || !"ADMIN".equals(session.getAttribute("role"))) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Akses ekspor laporan khusus Pustakawan.");
            return;
        }

        String format = request.getParameter("format"); // pdf | csv
        String type = request.getParameter("type");     // transaksi | denda | stok

        try {
            List<TransaksiPeminjaman> trxList = new TransaksiDAO().findAll();
            List<Denda> fineList = new DendaDAO().findAll();
            List<KatalogItem> stokList = new KatalogDAO().findAll(null, null);

            boolean isPdf = "pdf".equalsIgnoreCase(format);
            LaporanPerpustakaan reporter = isPdf
                    ? new PdfReporter(trxList, fineList, stokList)
                    : new ExcelCsvReporter(trxList, fineList, stokList);

            // Polimorfisme: pemanggilan yang sama, hasil berbeda tergantung objek (PDF / CSV)
            IReporter laporan = reporter;
            String jenis;
            if ("denda".equalsIgnoreCase(type)) {
                laporan.generasiLaporanDenda();
                jenis = "denda";
            } else if ("stok".equalsIgnoreCase(type)) {
                laporan.generasiLaporanStok();
                jenis = "stok";
            } else {
                laporan.generasiLaporanTransaksi();
                jenis = "transaksi";
            }
            String namaFile = reporter.getNamaFile(jenis);

            byte[] outputBytes;
            if (reporter instanceof PdfReporter pdf) {
                response.setContentType("application/pdf");
                response.setHeader("Content-Disposition", "attachment; filename=\"" + namaFile + "\"");
                outputBytes = pdf.getLastPdfBytes();
            } else {
                ExcelCsvReporter csv = (ExcelCsvReporter) reporter;
                response.setContentType("text/csv; charset=UTF-8");
                response.setHeader("Content-Disposition", "attachment; filename=\"" + namaFile + "\"");
                outputBytes = csv.getLastCsvBytes();
            }

            response.setContentLength(outputBytes.length);
            try (OutputStream out = response.getOutputStream()) {
                out.write(outputBytes);
                out.flush();
            }
        } catch (Exception e) {
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Gagal mengekspor laporan: " + e.getMessage());
        }
    }
}
