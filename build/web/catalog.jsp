<%@page import="java.util.List"%>
<%@page import="com.perpusku.model.Buku"%>
<%@page import="com.perpusku.model.KatalogItem"%>
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%
    request.setAttribute("navStyle", "cream");
    String q = (String) request.getAttribute("q");
    String jenis = (String) request.getAttribute("jenis");
    if (jenis == null) jenis = "ALL";
%>
<!DOCTYPE html>
<html lang="id">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Katalog Koleksi — PerpusKu</title>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/assets/css/fable-theme.css">
</head>
<body>
    <%@include file="/WEB-INF/jspf/navbar.jspf" %>

    <section class="band band-cream" style="min-height:76vh;padding-top:48px;">
        <div class="container">
            <% request.setAttribute("breadcrumbs", new String[][]{ {"Koleksi", null} }); %>
            <%@include file="/WEB-INF/jspf/breadcrumb.jspf" %>
            <div style="margin-bottom:32px;">
                <h1 class="display-serif display-lg">Katalog Koleksi</h1>
                <p class="body-sm" style="margin:10px 0 0;">Telusuri buku, majalah, dan jurnal ilmiah yang tersedia di PerpusKu.</p>
            </div>

            <form method="get" action="<%= request.getContextPath() %>/catalog" class="white-card" style="margin-bottom:32px;">
                <div style="display:flex;gap:14px;flex-wrap:wrap;align-items:center;">
                    <input type="text" name="q" value="<%= q != null ? q : "" %>" class="fable-input"
                           placeholder="Cari judul, penerbit, atau ID item..." style="flex:2;min-width:220px;">
                    <select name="jenis" class="fable-select" style="flex:1;min-width:160px;">
                        <option value="ALL" <%= "ALL".equals(jenis) ? "selected" : "" %>>Semua Jenis</option>
                        <option value="BUKU" <%= "BUKU".equals(jenis) ? "selected" : "" %>>Buku</option>
                        <option value="MAJALAH" <%= "MAJALAH".equals(jenis) ? "selected" : "" %>>Majalah</option>
                        <option value="JURNAL" <%= "JURNAL".equals(jenis) ? "selected" : "" %>>Jurnal</option>
                    </select>
                    <button type="submit" class="btn-pill btn-dark btn-pill-sm">Cari Koleksi</button>
                </div>
            </form>

            <% String err = (String) request.getAttribute("error"); %>
            <% if (err != null) { %>
                <div class="alert-banner alert-error"><%= err %></div>
            <% } %>

            <div class="book-row">
                <%
                    List<KatalogItem> items = (List<KatalogItem>) request.getAttribute("items");
                    if (items != null && !items.isEmpty()) {
                        for (KatalogItem item : items) {
                %>
                <a href="<%= request.getContextPath() %>/catalog?id=<%= item.getIdItem() %>" class="book-tile">
                    <div class="book-cover-art cover-<%= item.getJenis() %>">
                        <% if (item instanceof Buku) {
                            String rawIsbn = ((Buku) item).getIsbn();
                            String cleanIsbn = rawIsbn != null ? rawIsbn.replaceAll("[^0-9Xx]", "") : "";
                            if (!cleanIsbn.isEmpty()) { %>
                            <img src="https://covers.openlibrary.org/b/isbn/<%= cleanIsbn %>-M.jpg?default=false"
                                 alt="<%= item.getJudul() %>"
                                 class="book-cover-img"
                                 onerror="this.style.display='none';">
                        <%  }
                        } %>
                        <span class="book-cover-meta"><%= item.getJenis() %> &bull; <%= item.getTahunTerbit() %></span>
                        <div class="book-cover-title"><%= item.getJudul() %></div>
                        <span class="book-cover-meta"><%= item.getDetailSpesifik() %></span>
                    </div>
                    <div class="book-tile-caption">
                        <strong><%= item.getJudul() %></strong>
                        <span><%= item.getPenerbit() %> &bull; Stok: <%= item.getStok() %></span>
                    </div>
                </a>
                <%      }
                    } else { %>
                    <div class="white-card" style="grid-column:1/-1;">
                        <p style="margin:0;">Tidak ada koleksi yang sesuai dengan pencarian Anda.</p>
                    </div>
                <%  } %>
            </div>
        </div>
    </section>

    <%@include file="/WEB-INF/jspf/footer.jspf" %>
</body>
</html>
