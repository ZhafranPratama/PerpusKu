<%@page import="java.util.List"%>
<%@page import="com.perpusku.model.Buku"%>
<%@page import="com.perpusku.model.KatalogItem"%>
<%@page import="com.perpusku.model.Anggota"%>
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%
    request.setAttribute("navStyle", "cream");
    KatalogItem item = (KatalogItem) request.getAttribute("item");
    List<KatalogItem> coBorrowed = (List<KatalogItem>) request.getAttribute("coBorrowed");
    String userRole = (String) session.getAttribute("role");
    Anggota member = (Anggota) session.getAttribute("anggota");
%>
<!DOCTYPE html>
<html lang="id">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title><%= item.getJudul() %> — PerpusKu</title>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/assets/css/fable-theme.css">
</head>
<body>
    <%@include file="/WEB-INF/jspf/navbar.jspf" %>

    <section class="band band-cream" style="padding-top:48px;">
        <div class="container">
            <% request.setAttribute("breadcrumbs", new String[][]{ {"Koleksi", "/catalog"}, {"Detail Koleksi", null} }); %>
            <%@include file="/WEB-INF/jspf/breadcrumb.jspf" %>

            <div class="white-card" style="padding:36px;">
                <div class="split-grid" style="grid-template-columns: 280px 1fr; align-items:start;">
                    <div class="book-cover-art cover-<%= item.getJenis() %>" style="max-width:260px;">
                        <% if (item instanceof Buku) {
                            String rawIsbn = ((Buku) item).getIsbn();
                            String cleanIsbn = rawIsbn != null ? rawIsbn.replaceAll("[^0-9Xx]", "") : "";
                            if (!cleanIsbn.isEmpty()) { %>
                            <img src="https://covers.openlibrary.org/b/isbn/<%= cleanIsbn %>-L.jpg?default=false"
                                 alt="<%= item.getJudul() %>"
                                 class="book-cover-img"
                                 onerror="this.style.display='none';">
                        <%  }
                        } %>
                        <span class="book-cover-meta"><%= item.getJenis() %> &bull; <%= item.getIdItem() %></span>
                        <div class="book-cover-title" style="font-size:24px;"><%= item.getJudul() %></div>
                        <span class="book-cover-meta"><%= item.getPenerbit() %> (<%= item.getTahunTerbit() %>)</span>
                    </div>

                    <div>
                        <span class="chip chip-forest" style="margin-bottom:12px;"><%= item.getJenis() %></span>
                        <h1 class="display-serif display-lg" style="margin-bottom:16px;"><%= item.getJudul() %></h1>
                        <% String penulisItem = item instanceof Buku ? ((Buku) item).getPenulis() : (item instanceof com.perpusku.model.Jurnal ? ((com.perpusku.model.Jurnal) item).getPenulis() : null);
                           if (penulisItem != null && !penulisItem.isBlank() && !"-".equals(penulisItem)) { %>
                        <p class="body-sm" style="margin:0 0 8px;"><strong>Penulis:</strong> <%= penulisItem %></p>
                        <% } %>
                        <p class="body-sm" style="margin:0 0 20px;"><strong>Penerbit:</strong> <%= item.getPenerbit() %> &bull; <strong>Tahun:</strong> <%= item.getTahunTerbit() %></p>

                        <div class="cream-card" style="box-shadow:none;margin-bottom:24px;">
                            <div class="grid-3">
                                <div>
                                    <span class="caption">Detail Spesifik</span>
                                    <div style="font-weight:600;color:var(--ink);margin-top:4px;"><%= item.getDetailSpesifik() %></div>
                                </div>
                                <div>
                                    <span class="caption">Kategori &bull; Lokasi Rak</span>
                                    <div style="font-weight:600;color:var(--ink);margin-top:4px;"><%= item.getKategori() %> &bull; Rak <%= item.getLokasiRak() %></div>
                                </div>
                                <div>
                                    <span class="caption">Durasi Pinjam Standar</span>
                                    <div style="font-weight:600;color:var(--ink);margin-top:4px;"><%= item.getDurasiMaksimalPinjam() %> Hari</div>
                                </div>
                                <div>
                                    <span class="caption">Tarif Denda / Hari</span>
                                    <div style="font-weight:600;color:var(--ink);margin-top:4px;">Rp <%= String.format("%,.0f", item.hitungDenda(1)) %></div>
                                </div>
                            </div>
                        </div>

                        <div style="display:flex;align-items:center;gap:16px;flex-wrap:wrap;">
                            <span class="chip <%= item.isStokTersedia() ? "chip-forest" : "chip-danger" %>">
                                Stok Tersedia: <%= item.getStok() %>
                            </span>

                            <% if ("ANGGOTA".equals(userRole) && member != null) { %>
                                <% if (item.isStokTersedia() && member.canBorrow()) { %>
                                    <form method="post" action="<%= request.getContextPath() %>/borrow" style="margin:0;">
                                        <input type="hidden" name="action" value="borrow">
                                        <input type="hidden" name="idItem" value="<%= item.getIdItem() %>">
                                        <button type="submit" class="btn-pill btn-dark">Pinjam Koleksi Ini</button>
                                    </form>
                                <% } else if (member.isDiblokir()) { %>
                                    <span class="chip chip-danger">Diblokir: lunasi denda Rp <%= String.format("%,.0f", member.getTotalDendaAktif()) %> terlebih dahulu</span>
                                <% } else if (!member.canBorrow()) { %>
                                    <span class="chip chip-warn">Kuota pinjaman Anda penuh (<%= member.getJumlahDipinjam() %>/<%= member.getMaksPinjam() %>)</span>
                                <% } else { %>
                                    <span class="chip chip-danger">Stok sedang kosong</span>
                                <% } %>
                            <% } else if (userRole == null) { %>
                                <a href="<%= request.getContextPath() %>/login.jsp" class="btn-pill btn-dark">Masuk untuk Meminjam</a>
                            <% } %>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    </section>

    <!-- Data Science Recommendation Band: Association Rule -->
    <section class="band band-white" style="padding:64px 0;">
        <div class="container">
            <span class="chip chip-sky" style="margin-bottom:10px;">Rekomendasi Sains Data &bull; Association Rule</span>
            <h2 class="display-serif display-md" style="margin-bottom:24px;">Sering Dipinjam Bersamaan</h2>

            <div class="book-row">
                <% if (coBorrowed != null && !coBorrowed.isEmpty()) {
                    for (KatalogItem rec : coBorrowed) { %>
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
                } else { %>
                    <p class="body-sm">Belum ada riwayat asosiasi peminjaman untuk koleksi ini.</p>
                <% } %>
            </div>
        </div>
    </section>

    <%@include file="/WEB-INF/jspf/footer.jspf" %>
</body>
</html>
