<%@page import="java.util.List"%>
<%@page import="java.util.Map"%>
<%@page import="com.perpusku.model.*"%>
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%
    request.setAttribute("navStyle", "cream");
    List<KatalogItem> catalogList = (List<KatalogItem>) request.getAttribute("catalogList");
    List<TransaksiPeminjaman> trxList = (List<TransaksiPeminjaman>) request.getAttribute("trxList");
    List<Denda> fineList = (List<Denda>) request.getAttribute("fineList");
    Map<String, Integer> monthlyStats = (Map<String, Integer>) request.getAttribute("monthlyStats");
    Map<String, Integer> memberCompare = (Map<String, Integer>) request.getAttribute("memberCompare");
    Map<String, Integer> topItems = (Map<String, Integer>) request.getAttribute("topItems");

    Long activeCount = (Long) request.getAttribute("activeCount");
    Double totalFinesPaid = (Double) request.getAttribute("totalFinesPaid");
    Double totalFinesUnpaid = (Double) request.getAttribute("totalFinesUnpaid");

    String flashSuccess = (String) session.getAttribute("flashSuccess");
    String flashWarning = (String) session.getAttribute("flashWarning");
    String flashError = (String) session.getAttribute("flashError");
    session.removeAttribute("flashSuccess");
    session.removeAttribute("flashWarning");
    session.removeAttribute("flashError");
%>
<!DOCTYPE html>
<html lang="id">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Portal Pustakawan — PerpusKu</title>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/assets/css/fable-theme.css">
    <script src="https://cdn.jsdelivr.net/npm/chart.js@4.4.1/dist/chart.umd.min.js"></script>
</head>
<body>
    <%@include file="/WEB-INF/jspf/navbar.jspf" %>

    <section class="band band-cream" style="padding-top:44px;">
        <div class="container">
            <% request.setAttribute("breadcrumbs", new String[][]{ {"Dashboard", null} }); %>
            <%@include file="/WEB-INF/jspf/breadcrumb.jspf" %>
            <div style="display:flex;justify-content:space-between;align-items:flex-end;gap:16px;flex-wrap:wrap;margin-bottom:28px;">
                <div>
                    <span class="chip chip-sky" style="margin-bottom:10px;">Portal Pustakawan &bull; Admin</span>
                    <h1 class="display-serif display-lg">Analitik &amp; Manajemen Perpustakaan</h1>
                </div>
                <div style="display:flex;gap:10px;flex-wrap:wrap;">
                    <a href="<%= request.getContextPath() %>/report?format=pdf&type=transaksi" class="btn-pill btn-dark btn-pill-sm">Ekspor PDF Transaksi</a>
                    <a href="<%= request.getContextPath() %>/report?format=csv&type=transaksi" class="btn-pill btn-outline-dark btn-pill-sm">Ekspor CSV Transaksi</a>
                    <a href="<%= request.getContextPath() %>/report?format=pdf&type=denda" class="btn-pill btn-outline-dark btn-pill-sm">PDF Denda</a>
                    <a href="<%= request.getContextPath() %>/report?format=csv&type=stok" class="btn-pill btn-outline-dark btn-pill-sm">CSV Stok</a>
                </div>
            </div>

            <% if (flashSuccess != null) { %><div class="alert-banner alert-success"><%= flashSuccess %></div><% } %>
            <% if (flashWarning != null) { %><div class="alert-banner alert-warning"><%= flashWarning %></div><% } %>
            <% if (flashError != null) { %><div class="alert-banner alert-error"><%= flashError %></div><% } %>

            <!-- KPIs -->
            <div class="grid-4" style="margin-bottom:32px;">
                <div class="white-card">
                    <span class="caption">Total Judul Koleksi</span>
                    <h2 class="display-serif display-md" style="margin-top:6px;"><%= catalogList != null ? catalogList.size() : 0 %> Item</h2>
                </div>
                <div class="white-card">
                    <span class="caption">Sedang Dipinjam</span>
                    <h2 class="display-serif display-md" style="margin-top:6px;"><%= activeCount != null ? activeCount : 0 %> Transaksi</h2>
                </div>
                <div class="white-card">
                    <span class="caption">Denda Lunas</span>
                    <h2 class="display-serif display-md" style="margin-top:6px;color:var(--fable-forest);">
                        Rp <%= String.format("%,.0f", totalFinesPaid != null ? totalFinesPaid : 0.0) %>
                    </h2>
                </div>
                <div class="white-card">
                    <span class="caption">Denda Menunggak</span>
                    <h2 class="display-serif display-md" style="margin-top:6px;color:var(--danger-rose);">
                        Rp <%= String.format("%,.0f", totalFinesUnpaid != null ? totalFinesUnpaid : 0.0) %>
                    </h2>
                </div>
            </div>

            <!-- Chart.js Interactive Analytics -->
            <div class="grid-3" style="margin-bottom:32px;">
                <div class="white-card">
                    <h3 class="ui-heading" style="margin-bottom:14px;">Tren Peminjaman per Bulan</h3>
                    <canvas id="monthlyChart" height="200"></canvas>
                </div>
                <div class="white-card">
                    <h3 class="ui-heading" style="margin-bottom:14px;">Mahasiswa vs Dosen</h3>
                    <canvas id="memberChart" height="200"></canvas>
                </div>
                <div class="white-card">
                    <h3 class="ui-heading" style="margin-bottom:14px;">Koleksi Paling Populer</h3>
                    <canvas id="popularChart" height="200"></canvas>
                </div>
            </div>

            <!-- Tambah Koleksi Katalog (CRUD) -->
            <div class="white-card" style="margin-bottom:32px;">
                <h2 class="display-serif display-md" style="margin-bottom:16px;">Tambah Koleksi Baru</h2>
                <form method="post" action="<%= request.getContextPath() %>/catalog">
                    <input type="hidden" name="action" value="create">
                    <div class="grid-3" style="margin-bottom:14px;">
                        <div>
                            <label class="caption" style="display:block;font-weight:600;margin-bottom:6px;">Jenis Koleksi</label>
                            <select id="jenisSelect" name="jenisItem" class="fable-select" onchange="toggleSubtypeFields()">
                                <option value="BUKU">Buku (14 hari, Rp 2.000/hr)</option>
                                <option value="MAJALAH">Majalah (3 hari, Rp 5.000/hr)</option>
                                <option value="JURNAL">Jurnal (1 hari, Rp 10.000/hr)</option>
                            </select>
                        </div>
                        <div>
                            <label class="caption" style="display:block;font-weight:600;margin-bottom:6px;">Judul Koleksi</label>
                            <input type="text" name="judul" class="fable-input" required placeholder="Judul lengkap">
                        </div>
                        <div>
                            <label class="caption" style="display:block;font-weight:600;margin-bottom:6px;">Penerbit</label>
                            <input type="text" name="penerbit" class="fable-input" required placeholder="Nama penerbit">
                        </div>
                    </div>
                    <div class="grid-3" style="margin-bottom:14px;">
                        <div>
                            <label class="caption" style="display:block;font-weight:600;margin-bottom:6px;">Kategori</label>
                            <input type="text" name="kategori" class="fable-input" required placeholder="Sains Data, Pemrograman, ...">
                        </div>
                        <div>
                            <label class="caption" style="display:block;font-weight:600;margin-bottom:6px;">Lokasi Rak</label>
                            <input type="text" name="lokasiRak" class="fable-input" required placeholder="A-01">
                        </div>
                        <div id="fieldPenulis">
                            <label class="caption" style="display:block;font-weight:600;margin-bottom:6px;">Penulis (Buku / Jurnal)</label>
                            <input type="text" name="penulis" class="fable-input" placeholder="Nama penulis">
                        </div>
                    </div>
                    <div class="grid-4" style="margin-bottom:18px;">
                        <div>
                            <label class="caption" style="display:block;font-weight:600;margin-bottom:6px;">Tahun Terbit</label>
                            <input type="number" name="tahunTerbit" class="fable-input" value="2026" required>
                        </div>
                        <div>
                            <label class="caption" style="display:block;font-weight:600;margin-bottom:6px;">Stok Awal</label>
                            <input type="number" name="stok" class="fable-input" value="5" min="0" required>
                        </div>
                        <div id="fieldBuku1">
                            <label class="caption" style="display:block;font-weight:600;margin-bottom:6px;">ISBN (Buku)</label>
                            <input type="text" name="isbn" class="fable-input" placeholder="978-...">
                        </div>
                        <div id="fieldBuku2">
                            <label class="caption" style="display:block;font-weight:600;margin-bottom:6px;">Jumlah Halaman</label>
                            <input type="number" name="jumlahHalaman" class="fable-input" value="250">
                        </div>
                        <div id="fieldMajalah1" style="display:none;">
                            <label class="caption" style="display:block;font-weight:600;margin-bottom:6px;">Nomor Edisi</label>
                            <input type="number" name="nomorEdisi" class="fable-input" value="1">
                        </div>
                        <div id="fieldMajalah2" style="display:none;">
                            <label class="caption" style="display:block;font-weight:600;margin-bottom:6px;">Bulan Terbit</label>
                            <input type="text" name="bulanTerbit" class="fable-input" placeholder="Desember">
                        </div>
                        <div id="fieldJurnal1" style="display:none;">
                            <label class="caption" style="display:block;font-weight:600;margin-bottom:6px;">DOI (Jurnal)</label>
                            <input type="text" name="doi" class="fable-input" placeholder="10.1109/...">
                        </div>
                        <div id="fieldJurnal2" style="display:none;">
                            <label class="caption" style="display:block;font-weight:600;margin-bottom:6px;">Volume</label>
                            <input type="number" name="volume" class="fable-input" value="1">
                        </div>
                    </div>
                    <button type="submit" class="btn-pill btn-dark btn-pill-sm">Simpan Koleksi</button>
                </form>
            </div>

            <!-- Manajemen Katalog -->
            <div class="white-card" style="margin-bottom:32px;">
                <h2 class="display-serif display-md" style="margin-bottom:16px;">Manajemen Katalog</h2>
                <div style="overflow-x:auto;">
                    <table class="fable-table">
                        <thead>
                            <tr>
                                <th>ID</th>
                                <th>Jenis</th>
                                <th>Judul &amp; Detail</th>
                                <th>Penerbit (Tahun)</th>
                                <th>Stok</th>
                                <th>Aksi</th>
                            </tr>
                        </thead>
                        <tbody>
                            <% if (catalogList != null) {
                                for (KatalogItem k : catalogList) { %>
                            <tr>
                                <td><strong><%= k.getIdItem() %></strong></td>
                                <td><span class="chip chip-forest"><%= k.getJenis() %></span></td>
                                <td>
                                    <strong><%= k.getJudul() %></strong>
                                    <div class="caption"><%= k.getDetailSpesifik() %></div>
                                    <div class="caption"><%= k instanceof Buku ? ((Buku) k).getPenulis() + " &bull; " : (k instanceof Jurnal ? ((Jurnal) k).getPenulis() + " &bull; " : "") %><%= k.getKategori() %> &bull; Rak <%= k.getLokasiRak() %></div>
                                </td>
                                <td><%= k.getPenerbit() %> (<%= k.getTahunTerbit() %>)</td>
                                <td><strong><%= k.getStok() %></strong></td>
                                <td>
                                    <form method="post" action="<%= request.getContextPath() %>/catalog" style="margin:0;"
                                          onsubmit="return confirm('Hapus koleksi <%= k.getIdItem() %>?');">
                                        <input type="hidden" name="action" value="delete">
                                        <input type="hidden" name="idItem" value="<%= k.getIdItem() %>">
                                        <button type="submit" class="btn-pill btn-pill-sm btn-danger">Hapus</button>
                                    </form>
                                </td>
                            </tr>
                            <%  }
                            } %>
                        </tbody>
                    </table>
                </div>
            </div>

            <!-- Verifikasi Pengembalian -->
            <div class="white-card" style="margin-bottom:32px;">
                <h2 class="display-serif display-md" style="margin-bottom:16px;">Verifikasi Pengembalian &amp; Transaksi</h2>
                <div style="overflow-x:auto;">
                    <table class="fable-table">
                        <thead>
                            <tr>
                                <th>ID Trx</th>
                                <th>Anggota</th>
                                <th>Koleksi</th>
                                <th>Pinjam / Tempo</th>
                                <th>Status</th>
                                <th>Verifikasi</th>
                            </tr>
                        </thead>
                        <tbody>
                            <% if (trxList != null) {
                                for (TransaksiPeminjaman t : trxList) { %>
                            <tr>
                                <td><strong><%= t.getIdTransaksi() %></strong></td>
                                <td><%= t.getAnggota().getNama() %> (<%= t.getAnggota().getTipeAnggota() %>)</td>
                                <td><%= t.getItem().getJudul() %></td>
                                <td><%= t.getDetail().getTanggalPinjam() %> &rarr; <%= t.getDetail().getTanggalJatuhTempo() %></td>
                                <td>
                                    <span class="chip <%= "DIPINJAM".equals(t.getStatusPeminjaman()) ? "chip-warn" : ("TERLAMBAT".equals(t.getStatusPeminjaman()) ? "chip-danger" : "chip-forest") %>">
                                        <%= t.getStatusPeminjaman() %>
                                    </span>
                                </td>
                                <td>
                                    <% if ("DIPINJAM".equalsIgnoreCase(t.getStatusPeminjaman())) { %>
                                        <form method="post" action="<%= request.getContextPath() %>/borrow" style="margin:0;">
                                            <input type="hidden" name="action" value="return">
                                            <input type="hidden" name="idTransaksi" value="<%= t.getIdTransaksi() %>">
                                            <select name="kondisi" class="fable-select" style="margin-bottom:6px;" onchange="toggleBiaya(this)">
                                                <option value="BAIK">Kondisi Baik</option>
                                                <option value="RUSAK_RINGAN">Rusak Ringan</option>
                                                <option value="RUSAK_BERAT">Rusak Berat</option>
                                                <option value="HILANG">Hilang</option>
                                            </select>
                                            <input type="number" name="biayaKerusakan" class="fable-input biaya-field" placeholder="Biaya ganti (Rp)" min="0" step="1000" style="display:none;margin-bottom:6px;">
                                            <input type="text" name="keteranganKerusakan" class="fable-input biaya-field" placeholder="Keterangan kerusakan" style="display:none;margin-bottom:6px;">
                                            <button type="submit" class="btn-pill btn-pill-sm btn-dark">Verifikasi Kembali</button>
                                        </form>
                                    <% } else { %>
                                        <span class="caption">Kembali: <%= t.getDetail().getTanggalKembali() %></span>
                                    <% } %>
                                </td>
                            </tr>
                            <%  }
                            } %>
                        </tbody>
                    </table>
                </div>
            </div>

            <!-- Audit Denda -->
            <div class="white-card">
                <h2 class="display-serif display-md" style="margin-bottom:16px;">Audit Denda &amp; Pembayaran</h2>
                <div style="overflow-x:auto;">
                    <table class="fable-table">
                        <thead>
                            <tr>
                                <th>ID Denda</th>
                                <th>Transaksi</th>
                                <th>Anggota</th>
                                <th>Total Denda</th>
                                <th>Status</th>
                                <th>Aksi</th>
                            </tr>
                        </thead>
                        <tbody>
                            <% if (fineList != null && !fineList.isEmpty()) {
                                for (Denda f : fineList) { %>
                            <tr>
                                <td><strong><%= f.getIdDenda() %></strong></td>
                                <td><%= f.getTransaksi().getIdTransaksi() %></td>
                                <td><%= f.getTransaksi().getAnggota().getNama() %></td>
                                <td><strong>Rp <%= String.format("%,.0f", f.kalkulasiTotalDenda()) %></strong>
                                    <div class="caption"><%= f.getPenalti().getJenisPenalti() %> &bull; <%= f.getKeterangan() %></div></td>
                                <td>
                                    <span class="chip <%= f.isSudahLunas() ? "chip-forest" : "chip-danger" %>">
                                        <%= f.isSudahLunas() ? "LUNAS (" + f.getTanggalBayar() + ")" : "MENUNGGAK" %>
                                    </span>
                                </td>
                                <td>
                                    <% if (!f.isSudahLunas()) { %>
                                        <a href="<%= request.getContextPath() %>/payment?idDenda=<%= f.getIdDenda() %>" class="btn-pill btn-pill-sm btn-dark">Terima Tunai</a>
                                    <% } else { %>
                                        <a href="<%= request.getContextPath() %>/payment?idDenda=<%= f.getIdDenda() %>" class="ghost-link">Lihat Struk</a>
                                    <% } %>
                                </td>
                            </tr>
                            <%  }
                            } else { %>
                                <tr><td colspan="6">Belum ada catatan denda.</td></tr>
                            <% } %>
                        </tbody>
                    </table>
                </div>
            </div>
        </div>
    </section>

    <script>
        function toggleSubtypeFields() {
            const val = document.getElementById('jenisSelect').value;
            document.getElementById('fieldBuku1').style.display = val === 'BUKU' ? 'block' : 'none';
            document.getElementById('fieldBuku2').style.display = val === 'BUKU' ? 'block' : 'none';
            document.getElementById('fieldMajalah1').style.display = val === 'MAJALAH' ? 'block' : 'none';
            document.getElementById('fieldMajalah2').style.display = val === 'MAJALAH' ? 'block' : 'none';
            document.getElementById('fieldJurnal1').style.display = val === 'JURNAL' ? 'block' : 'none';
            document.getElementById('fieldJurnal2').style.display = val === 'JURNAL' ? 'block' : 'none';
            document.getElementById('fieldPenulis').style.display = val === 'MAJALAH' ? 'none' : 'block';
        }

        // Tampilkan isian biaya ganti bila kondisi kembali bukan BAIK (tarif standar dapat diubah)
        function toggleBiaya(sel) {
            const standar = { RUSAK_RINGAN: 25000, RUSAK_BERAT: 75000, HILANG: 150000 };
            const show = sel.value !== 'BAIK';
            sel.form.querySelectorAll('.biaya-field').forEach(el => el.style.display = show ? 'block' : 'none');
            sel.form.querySelector('input[name="biayaKerusakan"]').value = show ? (standar[sel.value] || '') : '';
        }

        // Chart.js Data
        const monthlyLabels = [<% if (monthlyStats != null) { int i = 0; for (String k : monthlyStats.keySet()) { out.print((i++ > 0 ? "," : "") + "\"" + k + "\""); } } %>];
        const monthlyValues = [<% if (monthlyStats != null) { int i = 0; for (Integer v : monthlyStats.values()) { out.print((i++ > 0 ? "," : "") + v); } } %>];

        new Chart(document.getElementById('monthlyChart'), {
            type: 'line',
            data: {
                labels: monthlyLabels,
                datasets: [{
                    label: 'Peminjaman',
                    data: monthlyValues,
                    borderColor: '#064c37',
                    backgroundColor: 'rgba(6, 76, 55, 0.14)',
                    tension: 0.35,
                    fill: true
                }]
            },
            options: { plugins: { legend: { display: false } }, scales: { y: { beginAtZero: true, ticks: { stepSize: 1 } } } }
        });

        new Chart(document.getElementById('memberChart'), {
            type: 'doughnut',
            data: {
                labels: ['Mahasiswa', 'Dosen'],
                datasets: [{
                    data: [
                        <%= memberCompare != null ? memberCompare.getOrDefault("MAHASISWA", 0) : 0 %>,
                        <%= memberCompare != null ? memberCompare.getOrDefault("DOSEN", 0) : 0 %>
                    ],
                    backgroundColor: ['#064c37', '#43a1d7']
                }]
            }
        });

        const popLabels = [<% if (topItems != null) { int i = 0; for (String k : topItems.keySet()) { String s = k.length() > 22 ? k.substring(0, 22) + "..." : k; out.print((i++ > 0 ? "," : "") + "\"" + s.replace("\"", "'") + "\""); } } %>];
        const popValues = [<% if (topItems != null) { int i = 0; for (Integer v : topItems.values()) { out.print((i++ > 0 ? "," : "") + v); } } %>];

        new Chart(document.getElementById('popularChart'), {
            type: 'bar',
            data: {
                labels: popLabels,
                datasets: [{
                    label: 'Dipinjam',
                    data: popValues,
                    backgroundColor: '#43a1d7',
                    borderRadius: 8
                }]
            },
            options: { indexAxis: 'y', plugins: { legend: { display: false } }, scales: { x: { beginAtZero: true, ticks: { stepSize: 1 } } } }
        });
    </script>

    <%@include file="/WEB-INF/jspf/footer.jspf" %>
</body>
</html>
