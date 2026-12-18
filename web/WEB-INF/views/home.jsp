<%@page import="java.util.List"%>
<%@page import="com.perpusku.model.Buku"%>
<%@page import="com.perpusku.model.KatalogItem"%>
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="id">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>PerpusKu — Reading Library</title>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/assets/css/fable-theme.css">
</head>
<body style="background:#f5f5f4;">
    <%@include file="/WEB-INF/jspf/navbar.jspf" %>

    <%
        String dbWarning = (String) request.getAttribute("dbWarning");
        List<KatalogItem> featured = (List<KatalogItem>) request.getAttribute("featuredItems");
    %>
    <% if (dbWarning != null) { %>
        <div class="container" style="margin-top:12px;">
            <div class="alert-banner alert-warning" style="margin:0;"><%= dbWarning %></div>
        </div>
    <% } %>

    <main class="library-canvas" id="libraryCanvas">
        <!-- Center Editorial Title -->
        <div class="library-center">
            <h1>PerpusKu Library</h1>
            <p>Perpustakaan digital Telkom University. Arahkan kursor ke buku untuk melihat detail koleksi, kuota pinjam, dan ketersediaan stok.</p>
            <div class="library-center-actions">
                <a href="<%= request.getContextPath() %>/catalog" class="btn-pill btn-dark btn-pill-sm" style="box-shadow:none;">Jelajahi Katalog</a>
                <a href="<%= request.getContextPath() %>/login.jsp" class="btn-pill btn-outline-dark btn-pill-sm" style="border-color:#d4d4d1;">Login</a>
            </div>
        </div>

        <!-- Surrounding 3D Books with Hover Spine-Reveal Animation -->
        <% if (featured != null && !featured.isEmpty()) {
            int limit = Math.min(featured.size(), 9);
            for (int i = 0; i < limit; i++) {
                KatalogItem item = featured.get(i);
                String judul = item.getJudul();
                String shortTitle = judul.length() > 38 ? judul.substring(0, 38) + "..." : judul;
        %>
        <div class="orbital-book orbital-pos-<%= i %>" data-book-card>
            <div class="book-stage-item">
                <div class="book-3d-cover cover-<%= item.getJenis() %>">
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
                    <div class="book-cover-inner">
                        <span style="font-size:10px;font-weight:600;letter-spacing:0.04em;opacity:0.85;"><%= item.getJenis() %></span>
                        <div style="font-family:'Inter',sans-serif;font-size:15px;line-height:1.22;font-weight:600;letter-spacing:-0.02em;">
                            <%= shortTitle %>
                        </div>
                        <span style="font-size:10px;opacity:0.8;"><%= item.getTahunTerbit() %> &bull; <%= item.getPenerbit() %></span>
                    </div>
                    <div class="book-spine-label"><%= judul %></div>
                </div>

                <div class="book-reveal-panel">
                    <div class="book-reveal-inner">
                        <h2 class="book-reveal-title"><%= judul %></h2>
                        <p class="book-reveal-author">by <%= item.getPenerbit() %> (<%= item.getTahunTerbit() %>)</p>
                        <p class="book-reveal-desc">
                            <%= item.getDetailSpesifik() %>. Durasi pinjam maksimal <%= item.getDurasiMaksimalPinjam() %> hari, tarif denda Rp <%= String.format("%,.0f", item.hitungDenda(1)) %>/hari.
                        </p>
                        <div class="book-reveal-tags">
                            <span class="book-reveal-tag"><%= item.getJenis() %></span>
                            <span class="book-reveal-tag">Stok: <%= item.getStok() %></span>
                            <span class="book-reveal-tag"><%= item.getDurasiMaksimalPinjam() %> Hari</span>
                        </div>
                        <a href="<%= request.getContextPath() %>/catalog?id=<%= item.getIdItem() %>" class="book-reveal-link">
                            Lihat Detail &rarr;
                        </a>
                    </div>
                </div>
            </div>
        </div>
        <%  }
        } %>
    </main>

    <script>
        (function () {
            const books = document.querySelectorAll('[data-book-card]');
            // Tap/click support for touch devices + smooth mouse parallax
            books.forEach(function (book) {
                book.addEventListener('click', function (e) {
                    if (e.target.closest('.book-reveal-link')) return;
                    const isOpen = book.classList.contains('is-open');
                    books.forEach(b => b.classList.remove('is-open'));
                    if (!isOpen) {
                        book.classList.add('is-open');
                    }
                });
            });

            document.addEventListener('click', function (e) {
                if (!e.target.closest('[data-book-card]')) {
                    books.forEach(b => b.classList.remove('is-open'));
                }
            });

            // Subtle spatial parallax on desktop
            const canvas = document.getElementById('libraryCanvas');
            if (canvas && window.innerWidth > 960) {
                canvas.addEventListener('mousemove', function (e) {
                    const rect = canvas.getBoundingClientRect();
                    const nx = (e.clientX - rect.left) / rect.width - 0.5;
                    const ny = (e.clientY - rect.top) / rect.height - 0.5;
                    books.forEach(function (b, idx) {
                        if (b.matches(':hover') || b.classList.contains('is-open')) {
                            b.style.transform = 'translate3d(0,0,0)';
                            return;
                        }
                        const depth = ((idx % 3) + 1) * 6;
                        b.style.transform = 'translate3d(' + (-nx * depth) + 'px,' + (-ny * depth) + 'px,0)';
                    });
                });
            }
        })();
    </script>
</body>
</html>
