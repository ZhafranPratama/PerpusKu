<%@page import="java.util.List"%>
<%@page import="com.perpusku.model.*"%>
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%
    request.setAttribute("navStyle", "cream");
    Anggota member = (Anggota) session.getAttribute("anggota");
    List<TransaksiPeminjaman> activeLoans = (List<TransaksiPeminjaman>) request.getAttribute("activeLoans");
    List<TransaksiPeminjaman> historyLoans = (List<TransaksiPeminjaman>) request.getAttribute("historyLoans");
    List<Denda> fines = (List<Denda>) request.getAttribute("fines");
    List<KatalogItem> recommendations = (List<KatalogItem>) request.getAttribute("recommendations");

    String flashSuccess = (String) session.getAttribute("flashSuccess");
    String flashWarning = (String) session.getAttribute("flashWarning");
    String flashError = (String) session.getAttribute("flashError");
    session.removeAttribute("flashSuccess");
    session.removeAttribute("flashWarning");
    session.removeAttribute("flashError");

    int quotaPct = member != null && member.getMaksPinjam() > 0
            ? (int) Math.round((member.getJumlahDipinjam() * 100.0) / member.getMaksPinjam())
            : 0;
%>
<!DOCTYPE html>
<html lang="id">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Portal Anggota — PerpusKu</title>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/assets/css/fable-theme.css">
</head>
<body>
    <%@include file="/WEB-INF/jspf/navbar.jspf" %>

    <section class="band band-cream" style="padding-top:44px;">
        <div class="container">
            <% request.setAttribute("breadcrumbs", new String[][]{ {"Dashboard", null} }); %>
            <%@include file="/WEB-INF/jspf/breadcrumb.jspf" %>
            <div style="display:flex;justify-content:space-between;align-items:flex-end;gap:16px;flex-wrap:wrap;margin-bottom:28px;">
                <div>
                    <span class="chip chip-forest" style="margin-bottom:10px;"><%= member.getTipeAnggota() %> &bull; <%= member.getIdAnggota() %></span>
                    <h1 class="display-serif display-lg">Halo, <%= member.getNama() %></h1>
                    <p class="body-sm" style="margin:8px 0 0;">
                        <% if (member instanceof Mahasiswa) { Mahasiswa m = (Mahasiswa) member; %>
                            NIM: <%= m.getNim() %> &bull; Program Studi: <%= m.getProgramStudi() %>
                        <% } else if (member instanceof Dosen) { Dosen d = (Dosen) member; %>
                            NIDN: <%= d.getNidn() %> &bull; <%= d.getFakultas() %> &bull; Durasi Pinjam 1.5x
                        <% } %>
                    </p>
                </div>
                <a href="<%= request.getContextPath() %>/catalog" class="btn-pill btn-dark">Pinjam Koleksi Baru</a>
            </div>

            <% if (flashSuccess != null) { %><div class="alert-banner alert-success"><%= flashSuccess %></div><% } %>
            <% if (flashWarning != null) { %><div class="alert-banner alert-warning"><%= flashWarning %></div><% } %>
            <% if (flashError != null) { %><div class="alert-banner alert-error"><%= flashError %></div><% } %>

            <!-- Quota & Status Cards -->
            <div class="grid-3" style="margin-bottom:32px;">
                <div class="white-card">
                    <span class="caption">Kuota Peminjaman</span>
                    <h2 class="display-serif display-md" style="margin:6px 0;">
                        Sisa kuota: <%= member.getSisaKuota() %> dari <%= member.getMaksPinjam() %> item
                    </h2>
                    <div class="quota-bar-track">
                        <div class="quota-bar-fill" style="width:<%= Math.min(100, quotaPct) %>%;"></div>
                    </div>
                    <p class="caption" style="margin:8px 0 0;">Sedang dipinjam: <%= member.getJumlahDipinjam() %> item</p>
                </div>

                <div class="white-card">
                    <span class="caption">Pinjaman Aktif</span>
                    <h2 class="display-serif display-md" style="margin:6px 0;"><%= activeLoans != null ? activeLoans.size() : 0 %> Koleksi</h2>
                    <p class="body-sm" style="margin:0;">Periksa countdown jatuh tempo agar terhindar dari denda.</p>
                </div>

                <div class="white-card">
                    <span class="caption">Status Sanksi &amp; Denda</span>
                    <%
                        long unpaidCount = fines != null ? fines.stream().filter(f -> !f.isSudahLunas()).count() : 0;
                    %>
                    <h2 class="display-serif display-md" style="margin:6px 0;">
                        <%= unpaidCount > 0 ? unpaidCount + " Tagihan Aktif" : "Bebas Denda" %>
                    </h2>
                    <p class="body-sm" style="margin:0;">
                        <%= unpaidCount > 0 ? "Lunasi via Midtrans untuk membuka blokir pinjaman." : "Anda dapat meminjam koleksi kapan saja." %>
                    </p>
                </div>
            </div>

            <!-- Active Loans with H-1 Yellow Countdown -->
            <div class="white-card" style="margin-bottom:32px;">
                <h2 class="display-serif display-md" style="margin-bottom:18px;">Pinjaman Aktif &amp; Countdown Jatuh Tempo</h2>
                <% if (activeLoans != null && !activeLoans.isEmpty()) { %>
                <div style="overflow-x:auto;">
                    <table class="fable-table">
                        <thead>
                            <tr>
                                <th>Kode</th>
                                <th>Koleksi</th>
                                <th>Tgl Pinjam</th>
                                <th>Jatuh Tempo</th>
                                <th>Countdown</th>
                                <th>Aksi Mandiri</th>
                            </tr>
                        </thead>
                        <tbody>
                            <% for (TransaksiPeminjaman t : activeLoans) {
                                long sisaHari = t.getDetail().getSisaHariJatuhTempo();
                                String badgeClass = sisaHari < 0 ? "chip-danger" : (sisaHari <= 1 ? "chip-warn" : "chip-forest");
                                String countdownText = sisaHari < 0
                                        ? "Terlambat " + Math.abs(sisaHari) + " hari"
                                        : (sisaHari == 0 ? "Jatuh Tempo Hari Ini!" : (sisaHari == 1 ? "H-1 Jatuh Tempo!" : sisaHari + " hari lagi"));
                            %>
                            <tr>
                                <td><strong><%= t.getIdTransaksi() %></strong></td>
                                <td>
                                    <a href="<%= request.getContextPath() %>/catalog?id=<%= t.getItem().getIdItem() %>" style="color:var(--ink);font-weight:600;text-decoration:none;">
                                        <%= t.getItem().getJudul() %>
                                    </a>
                                    <div class="caption"><%= t.getItem().getJenis() %></div>
                                </td>
                                <td><%= t.getDetail().getTanggalPinjam() %></td>
                                <td><%= t.getDetail().getTanggalJatuhTempo() %></td>
                                <td><span class="chip <%= badgeClass %>"><%= countdownText %></span></td>
                                <td>
                                    <div style="display:flex;gap:8px;flex-wrap:wrap;">
                                        <% if (t.isEligibleForExtension()) { %>
                                            <form method="post" action="<%= request.getContextPath() %>/borrow" style="margin:0;">
                                                <input type="hidden" name="action" value="extend">
                                                <input type="hidden" name="idTransaksi" value="<%= t.getIdTransaksi() %>">
                                                <button type="submit" class="btn-pill btn-pill-sm btn-outline-dark">Perpanjang +7 Hari</button>
                                            </form>
                                        <% } %>
                                        <form method="post" action="<%= request.getContextPath() %>/borrow" style="margin:0;">
                                            <input type="hidden" name="action" value="return">
                                            <input type="hidden" name="idTransaksi" value="<%= t.getIdTransaksi() %>">
                                            <button type="submit" class="btn-pill btn-pill-sm btn-dark">Kembalikan</button>
                                        </form>
                                    </div>
                                </td>
                            </tr>
                            <% } %>
                        </tbody>
                    </table>
                </div>
                <% } else { %>
                    <p class="body-sm" style="margin:0;">Tidak ada pinjaman aktif saat ini. Yuk jelajahi katalog!</p>
                <% } %>
            </div>

            <!-- Tagihan Denda & Midtrans -->
            <% if (fines != null && !fines.isEmpty()) { %>
            <div class="white-card" style="margin-bottom:32px;">
                <h2 class="display-serif display-md" style="margin-bottom:18px;">Tagihan &amp; Riwayat Denda</h2>
                <div style="overflow-x:auto;">
                    <table class="fable-table">
                        <thead>
                            <tr>
                                <th>ID Denda</th>
                                <th>Koleksi</th>
                                <th>Total Denda</th>
                                <th>Status</th>
                                <th>Pembayaran</th>
                            </tr>
                        </thead>
                        <tbody>
                            <% for (Denda f : fines) { %>
                            <tr>
                                <td><strong><%= f.getIdDenda() %></strong></td>
                                <td><%= f.getTransaksi().getItem().getJudul() %> (<%= f.getTransaksi().getIdTransaksi() %>)
                                    <div class="caption"><%= f.getPenalti().getJenisPenalti() %> &bull; <%= f.getKeterangan() %></div></td>
                                <td><strong>Rp <%= String.format("%,.0f", f.kalkulasiTotalDenda()) %></strong></td>
                                <td>
                                    <span class="chip <%= f.isSudahLunas() ? "chip-forest" : "chip-danger" %>">
                                        <%= f.isSudahLunas() ? "LUNAS (" + f.getTanggalBayar() + ")" : "BELUM BAYAR" %>
                                    </span>
                                </td>
                                <td>
                                    <% if (!f.isSudahLunas()) { %>
                                        <a href="<%= request.getContextPath() %>/payment?idDenda=<%= f.getIdDenda() %>" class="btn-pill btn-pill-sm btn-dark">Bayar via Midtrans</a>
                                    <% } else { %>
                                        <a href="<%= request.getContextPath() %>/payment?idDenda=<%= f.getIdDenda() %>" class="ghost-link">Lihat Struk</a>
                                    <% } %>
                                </td>
                            </tr>
                            <% } %>
                        </tbody>
                    </table>
                </div>
            </div>
            <% } %>

            <!-- Rekomendasi Sains Data Untukmu -->
            <div class="cream-card" style="background:#ffffff;">
                <span class="chip chip-sky" style="margin-bottom:10px;">Rekomendasi Sains Data &bull; Berbasis Riwayat &amp; Prodi</span>
                <h2 class="display-serif display-md" style="margin-bottom:20px;">Rekomendasi Untukmu</h2>
                <div class="book-row">
                    <% if (recommendations != null && !recommendations.isEmpty()) {
                        for (KatalogItem rec : recommendations) { %>
                        <a href="<%= request.getContextPath() %>/catalog?id=<%= rec.getIdItem() %>" class="book-tile">
                            <div class="book-cover-art cover-<%= rec.getJenis() %>">
                                <% if (rec instanceof Buku) {
                                    String rawIsbn = ((Buku) rec).getIsbn();
                                    String cleanIsbn = rawIsbn != null ? rawIsbn.replaceAll("[^0-9Xx]", "") : "";
                                    if (!cleanIsbn.isEmpty()) { %>
                                    <img src="https://covers.openlibrary.org/b/isbn/<%= cleanIsbn %>-M.jpg?default=false"
                                         alt="<%= rec.getJudul() %>"
                                         class="book-cover-img"
                                         onerror="this.style.display='none';">
                                <%  }
                                } %>
                                <span class="book-cover-meta"><%= rec.getJenis() %> &bull; <%= rec.getTahunTerbit() %></span>
                                <div class="book-cover-title"><%= rec.getJudul() %></div>
                                <span class="book-cover-meta"><%= rec.getPenerbit() %></span>
                            </div>
                            <div class="book-tile-caption">
                                <strong><%= rec.getJudul() %></strong>
                                <span>Stok: <%= rec.getStok() %></span>
                            </div>
                        </a>
                    <%  }
                    } %>
                </div>
            </div>
        </div>
    </section>

    <%@include file="/WEB-INF/jspf/footer.jspf" %>
</body>
</html>
