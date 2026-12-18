<%@page import="com.perpusku.model.Denda"%>
<%@page import="com.perpusku.service.MidtransService.SnapResult"%>
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%
    request.setAttribute("navStyle", "cream");
    Denda denda = (Denda) request.getAttribute("denda");
    boolean isAdmin = "ADMIN".equals(session.getAttribute("role"));
    SnapResult snap = (SnapResult) request.getAttribute("snap");
    String clientKey = (String) request.getAttribute("midtransClientKey");
    String snapJsUrl = (String) request.getAttribute("snapJsUrl");
%>
<!DOCTYPE html>
<html lang="id">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Pembayaran Denda Midtrans — PerpusKu</title>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/assets/css/fable-theme.css">
    <% if (snap != null && !snap.isSimulated() && clientKey != null && !clientKey.isEmpty()) { %>
        <script src="<%= snapJsUrl %>" data-client-key="<%= clientKey %>"></script>
    <% } %>
</head>
<body>
    <%@include file="/WEB-INF/jspf/navbar.jspf" %>

    <section class="band band-cream" style="min-height:76vh;padding-top:48px;">
        <div class="container" style="max-width:680px;">
            <% request.setAttribute("breadcrumbs", new String[][]{ {"Dashboard", isAdmin ? "/admin/dashboard" : "/member/dashboard"}, {"Pembayaran Denda", null} }); %>
            <%@include file="/WEB-INF/jspf/breadcrumb.jspf" %>

            <div class="white-card" style="padding:36px;">
                <span class="chip chip-sky" style="margin-bottom:12px;"><%= isAdmin ? "Pembayaran Tunai" : "Midtrans Payment Gateway" %></span>
                <h1 class="display-serif display-lg" style="margin-bottom:10px;">Pelunasan Denda</h1>
                <% if (snap != null) { %>
                <p class="body-sm" style="margin:0 0 24px;">Order ID: <strong><%= snap.getOrderId() %></strong></p>
                <% } %>

                <div class="cream-card" style="box-shadow:none;margin-bottom:24px;">
                    <div style="display:flex;justify-content:space-between;margin-bottom:10px;">
                        <span>ID Denda</span>
                        <strong><%= denda.getIdDenda() %></strong>
                    </div>
                    <div style="display:flex;justify-content:space-between;margin-bottom:10px;">
                        <span>Anggota</span>
                        <strong><%= denda.getTransaksi().getAnggota().getNama() %></strong>
                    </div>
                    <div style="display:flex;justify-content:space-between;margin-bottom:10px;">
                        <span>Koleksi</span>
                        <strong><%= denda.getTransaksi().getItem().getJudul() %></strong>
                    </div>
                    <div style="display:flex;justify-content:space-between;margin-bottom:10px;">
                        <span>Jenis Penalti</span>
                        <strong><%= denda.getPenalti().getJenisPenalti() %> &bull; <%= denda.getKeterangan() %></strong>
                    </div>
                    <div style="display:flex;justify-content:space-between;padding-top:12px;border-top:1px solid #dfd8ca;font-size:18px;">
                        <strong>Total Tagihan</strong>
                        <strong style="color:var(--fable-forest);">Rp <%= String.format("%,.0f", denda.kalkulasiTotalDenda()) %></strong>
                    </div>
                </div>

                <% if (isAdmin) { %>
                <form method="post" action="<%= request.getContextPath() %>/payment">
                    <input type="hidden" name="idDenda" value="<%= denda.getIdDenda() %>">
                    <label class="body-sm" style="display:block;font-weight:600;margin-bottom:8px;">Uang Diterima (Rp)</label>
                    <input type="number" name="uangDiterima" class="fable-input" min="<%= (long) denda.kalkulasiTotalDenda() %>" step="500"
                           value="<%= (long) denda.kalkulasiTotalDenda() %>" required style="margin-bottom:20px;">
                    <button type="submit" class="btn-pill btn-dark" style="width:100%;">Konfirmasi Pembayaran Tunai</button>
                </form>
                <% } else { %>
                <% if (snap.isSimulated()) { %>
                    <div class="alert-banner alert-warning" style="margin-bottom:20px;">
                        <strong>Info Midtrans:</strong> <%= snap.getMessage() %>
                    </div>
                <% } %>

                <form id="confirmForm" method="post" action="<%= request.getContextPath() %>/payment">
                    <input type="hidden" name="idDenda" value="<%= denda.getIdDenda() %>">
                    <input type="hidden" name="orderId" value="<%= snap.getOrderId() %>">
                    <label class="body-sm" style="display:block;font-weight:600;margin-bottom:8px;">Pilih Metode Pembayaran</label>
                    <select name="metode" class="fable-select" style="margin-bottom:20px;">
                        <option value="Midtrans Snap - QRIS">Midtrans Snap — QRIS</option>
                        <option value="Midtrans Snap - BCA Virtual Account">Midtrans Snap — BCA Virtual Account</option>
                        <option value="Midtrans Snap - GoPay">Midtrans Snap — GoPay</option>
                    </select>

                    <% if (!snap.isSimulated()) { %>
                        <button type="button" id="payBtn" class="btn-pill btn-dark" style="width:100%;">Bayar Sekarang via Midtrans Snap</button>
                        <script>
                            document.getElementById('payBtn').addEventListener('click', function () {
                                window.snap.pay('<%= snap.getSnapToken() %>', {
                                    onSuccess: function () { document.getElementById('confirmForm').submit(); },
                                    onPending: function () { document.getElementById('confirmForm').submit(); },
                                    onError: function () { alert('Pembayaran Midtrans gagal atau dibatalkan.'); }
                                });
                            });
                        </script>
                    <% } else { %>
                        <button type="submit" class="btn-pill btn-dark" style="width:100%;">Simulasikan Pembayaran Berhasil (Midtrans)</button>
                    <% } %>
                </form>
                <% } %>
            </div>
        </div>
    </section>

    <%@include file="/WEB-INF/jspf/footer.jspf" %>
</body>
</html>
