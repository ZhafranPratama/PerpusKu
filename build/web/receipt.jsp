<%@page import="com.perpusku.model.StrukPembayaranDenda"%>
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%
    request.setAttribute("navStyle", "cream");
    StrukPembayaranDenda struk = (StrukPembayaranDenda) request.getAttribute("struk");
    Double kembalian = (Double) request.getAttribute("kembalian");
    boolean isAdmin = "ADMIN".equals(session.getAttribute("role"));
%>
<!DOCTYPE html>
<html lang="id">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Struk Pembayaran Denda — PerpusKu</title>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/assets/css/fable-theme.css">
</head>
<body>
    <%@include file="/WEB-INF/jspf/navbar.jspf" %>

    <section class="band band-cream" style="min-height:76vh;padding-top:48px;">
        <div class="container" style="max-width:620px;">
            <% request.setAttribute("breadcrumbs", new String[][]{ {"Dashboard", isAdmin ? "/admin/dashboard" : "/member/dashboard"}, {"Struk Pembayaran", null} }); %>
            <%@include file="/WEB-INF/jspf/breadcrumb.jspf" %>
            <div class="white-card" style="padding:36px;">
                <span class="chip chip-forest" style="margin-bottom:12px;">LUNAS &bull; StrukPembayaranDenda</span>
                <h1 class="display-serif display-md" style="margin-bottom:6px;">Bukti Pelunasan Denda</h1>
                <p class="caption" style="margin:0 0 24px;">PerpusKu &bull; Telkom University</p>

                <div class="cream-card" style="box-shadow:none;margin-bottom:24px;">
                    <div style="display:flex;justify-content:space-between;margin-bottom:8px;"><span>No. Struk</span><strong><%= struk.getNomorStruk() %></strong></div>
                    <div style="display:flex;justify-content:space-between;margin-bottom:8px;"><span>ID Denda</span><strong><%= struk.getIdDenda() %></strong></div>
                    <div style="display:flex;justify-content:space-between;margin-bottom:8px;"><span>ID Transaksi</span><strong><%= struk.getIdTransaksi() %></strong></div>
                    <div style="display:flex;justify-content:space-between;margin-bottom:8px;"><span>Order Midtrans</span><strong><%= struk.getOrderIdMidtrans() != null ? struk.getOrderIdMidtrans() : "-" %></strong></div>
                    <div style="display:flex;justify-content:space-between;margin-bottom:8px;"><span>Nama Anggota</span><strong><%= struk.getNamaAnggota() %></strong></div>
                    <div style="display:flex;justify-content:space-between;margin-bottom:8px;"><span>Koleksi</span><strong><%= struk.getJudulItem() %></strong></div>
                    <div style="display:flex;justify-content:space-between;margin-bottom:8px;"><span>Jenis Penalti</span><strong><%= struk.getJenisPenalti() %><%= struk.getJumlahHariTerlambat() > 0 ? " (" + struk.getJumlahHariTerlambat() + " hari)" : "" %></strong></div>
                    <div style="display:flex;justify-content:space-between;margin-bottom:8px;"><span>Metode</span><strong><%= struk.getMetodePembayaran() %></strong></div>
                    <div style="display:flex;justify-content:space-between;margin-bottom:8px;"><span>Tanggal Bayar</span><strong><%= struk.getTanggalBayar() %></strong></div>
                    <div style="display:flex;justify-content:space-between;padding-top:12px;border-top:1px solid #dfd8ca;font-size:18px;">
                        <strong>Total Dibayar</strong>
                        <strong style="color:var(--fable-forest);">Rp <%= String.format("%,.0f", struk.getTotalDenda()) %></strong>
                    </div>
                    <% if (kembalian != null) { %>
                    <div style="display:flex;justify-content:space-between;margin-top:8px;"><span>Kembalian</span><strong>Rp <%= String.format("%,.0f", kembalian) %></strong></div>
                    <% } %>
                </div>

                <div style="display:flex;gap:12px;flex-wrap:wrap;">
                    <button type="button" onclick="window.print()" class="btn-pill btn-dark btn-pill-sm">Cetak Struk</button>
                    <a href="<%= request.getContextPath() %>/payment?idDenda=<%= struk.getIdDenda() %>&format=txt" class="btn-pill btn-outline-dark btn-pill-sm">Unduh .txt</a>
                    <a href="<%= request.getContextPath() %><%= isAdmin ? "/admin/dashboard" : "/member/dashboard" %>" class="btn-pill btn-outline-dark btn-pill-sm">Kembali ke Dashboard</a>
                </div>
            </div>
        </div>
    </section>

    <%@include file="/WEB-INF/jspf/footer.jspf" %>
</body>
</html>
