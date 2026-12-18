<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%
    request.setAttribute("navStyle", "cream");
    // Jenis login: MAHASISWA (default), DOSEN, atau ADMIN — dipilih dari dropdown Login di navbar
    String loginRole = request.getParameter("role");
    loginRole = (loginRole == null) ? "MAHASISWA" : loginRole.trim().toUpperCase();
    if (!"MAHASISWA".equals(loginRole) && !"DOSEN".equals(loginRole) && !"ADMIN".equals(loginRole)) {
        loginRole = "MAHASISWA";
    }
    boolean isAdminLogin = "ADMIN".equals(loginRole);
    String judulRole = isAdminLogin ? "Admin" : ("DOSEN".equals(loginRole) ? "Dosen" : "Mahasiswa");
    String err = (String) request.getAttribute("error");
%>
<!DOCTYPE html>
<html lang="id">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Login <%= judulRole %> — PerpusKu</title>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/assets/css/fable-theme.css">
</head>
<body>
    <%@include file="/WEB-INF/jspf/navbar.jspf" %>

    <section class="band band-cream" style="min-height:76vh;">
        <div class="container" style="max-width:480px;">
            <% request.setAttribute("breadcrumbs", new String[][]{ {"Login " + judulRole, null} }); %>
            <%@include file="/WEB-INF/jspf/breadcrumb.jspf" %>

            <div class="white-card" style="padding:36px;">
                <span class="chip <%= isAdminLogin ? "chip-sky" : "chip-forest" %>" style="margin-bottom:12px;"><%= judulRole %></span>
                <h1 class="display-serif display-lg" style="margin-bottom:24px;">Login <%= judulRole %></h1>

                <% if (err != null) { %>
                    <div class="alert-banner alert-error"><%= err %></div>
                <% } %>

                <form method="post" action="<%= request.getContextPath() %>/auth">
                    <% if (isAdminLogin) { %>
                        <input type="hidden" name="roleType" value="ADMIN">
                        <label class="body-sm" style="display:block;font-weight:600;margin-bottom:8px;">Username</label>
                        <input type="text" name="username" class="fable-input" placeholder="Username" required autocomplete="username" style="margin-bottom:14px;">
                    <% } else { %>
                        <input type="hidden" name="roleType" value="ANGGOTA">
                        <input type="hidden" name="tipeLogin" value="<%= loginRole %>">
                        <label class="body-sm" style="display:block;font-weight:600;margin-bottom:8px;">
                            <%= "MAHASISWA".equals(loginRole) ? "Email / NIM" : "Email" %>
                        </label>
                        <input type="text" name="identifier" class="fable-input" required autocomplete="username"
                               placeholder="<%= "MAHASISWA".equals(loginRole) ? "cth: nama@student.ac.id" : "cth: nama@lecturer.ac.id" %>"
                               value="<%= request.getParameter("identifier") != null ? request.getParameter("identifier") : "" %>"
                               style="margin-bottom:14px;">
                    <% } %>

                    <label class="body-sm" style="display:block;font-weight:600;margin-bottom:8px;">Password</label>
                    <input type="password" name="password" class="fable-input" placeholder="Password" required autocomplete="current-password" style="margin-bottom:20px;">

                    <button type="submit" class="btn-pill btn-dark" style="width:100%;">Login</button>
                </form>

                <% if (!isAdminLogin) { %>
                    <p class="body-sm" style="margin:20px 0 0;text-align:center;">Belum punya akun?
                        <a href="<%= request.getContextPath() %>/register?tipeAnggota=<%= loginRole %>" class="ghost-link">Sign Up</a></p>
                <% } %>

                <!-- Pindah jenis login -->
                <p class="caption" style="margin:16px 0 0;text-align:center;">
                    Login sebagai
                    <% if (!"MAHASISWA".equals(loginRole)) { %><a href="<%= request.getContextPath() %>/login.jsp?role=MAHASISWA" class="ghost-link" style="font-size:13px;">Mahasiswa</a><% } %>
                    <% if (!"DOSEN".equals(loginRole)) { %><a href="<%= request.getContextPath() %>/login.jsp?role=DOSEN" class="ghost-link" style="font-size:13px;margin-left:6px;">Dosen</a><% } %>
                    <% if (!isAdminLogin) { %><a href="<%= request.getContextPath() %>/login.jsp?role=ADMIN" class="ghost-link" style="font-size:13px;margin-left:6px;">Admin</a><% } %>
                </p>
            </div>
        </div>
    </section>

    <%@include file="/WEB-INF/jspf/footer.jspf" %>
</body>
</html>