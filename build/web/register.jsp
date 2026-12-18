<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%
    request.setAttribute("navStyle", "cream");
    String selectedTipe = request.getParameter("tipeAnggota");
    if (selectedTipe == null || selectedTipe.isEmpty()) {
        selectedTipe = "MAHASISWA";
    }
    boolean isDosenSelected = "DOSEN".equalsIgnoreCase(selectedTipe);
    String selectedProdi = request.getParameter("programStudi");
    String selectedFakultas = request.getParameter("fakultas");
    // Daftar program studi per fakultas (elemen pertama tiap baris = nama fakultas)
    String[][] daftarProdi = {
        {"Fakultas Teknik Elektro (FTE)", "S1 Teknik Telekomunikasi", "S1 Teknik Telekomunikasi (International)", "S1 Teknik Elektro", "S1 Teknik Elektro (International)", "S1 Teknik Fisika", "S1 Teknik Komputer", "S1 Teknik Biomedis", "S1 Electrical Energy Engineering", "S2 Teknik Elektro", "S3 Teknik Elektro"},
        {"Fakultas Informatika (FIF)", "S1 Informatika", "S1 Informatika (International)", "S1 Teknologi Informasi", "S1 Rekayasa Perangkat Lunak", "S1 Sains Data", "S2 Informatika", "S2 Cybersecurity and Digital Forensics", "S2 Teknologi Informasi", "S3 Informatika"},
        {"Fakultas Rekayasa Industri (FRI)", "S1 Teknik Industri", "S1 Teknik Industri (International)", "S1 Sistem Informasi", "S1 Sistem Informasi (International)", "S1 Teknik Logistik", "S1 Manajemen Rekayasa Industri", "S1 Terapan Sistem Informasi Kota Cerdas", "S2 Teknik Industri", "S2 Sistem Informasi"},
        {"Fakultas Ekonomi dan Bisnis (FEB)", "S1 International ICT Business", "S1 MBTI", "S1 Akuntansi", "S1 Leisure Management", "S1 Administrasi Bisnis", "S1 Administrasi Bisnis (International Class)", "S1 Digital Business", "S2 Akuntansi", "S2 Manajemen", "S2 Manajemen PJJ", "S2 Administrasi Bisnis"},
        {"Fakultas Komunikasi dan Sosial (FKS)", "S1 Ilmu Komunikasi", "S1 Ilmu Komunikasi (International)", "S1 Digital Public Relation", "S1 Administrasi Bisnis", "S1 Administrasi Bisnis (International)", "S1 Digital Content Broadcasting", "S1 Psikologi (Digital Psychology)", "S2 Ilmu Komunikasi"},
        {"Fakultas Industri Kreatif (FIK)", "S1 Desain Komunikasi Visual", "S1 Desain Komunikasi Visual (International)", "S1 Industrial Design", "S1 Desain Interior", "S1 Kriya (Fashion & Textile Design)", "S1 Visual Arts", "S1 Film dan Animasi", "S2 Visual Arts", "S2 Desain Komunikasi Visual", "S2 Desain Produk dan inovasi", "S2 Desain Interior", "S2 Kriya (Fashion & Textile Design)"},
        {"Fakultas Ilmu Terapan (FIT)", "D3 Teknologi Telekomunikasi", "D3 Rekayasa Perangkat Lunak Aplikasi", "D3 Sistem Informasi", "D3 Sistem Informasi Akuntansi", "D3 Teknologi Komputer", "D3 Manajemen Pemasaran", "D3 Perhotelan", "S1 Terapan Teknologi Rekayasa Multimedia", "S2 Terapan Rekayasa Teknologi Informasi"}
    };
%>
<!DOCTYPE html>
<html lang="id">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Sign Up — PerpusKu</title>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/assets/css/fable-theme.css">
</head>
<body>
    <%@include file="/WEB-INF/jspf/navbar.jspf" %>

    <section class="band band-cream" style="min-height:76vh;padding-top:40px;">
        <div class="container" style="max-width:720px;">
            <% request.setAttribute("breadcrumbs", new String[][]{ {"Sign Up", null} }); %>
            <%@include file="/WEB-INF/jspf/breadcrumb.jspf" %>

            <div class="signup-card">
   
                 
                </span>
                <h1 class="display-serif">Daftar Anggota PerpusKu</h1>
                <p class="body-sm" style="margin:0;">Buat akun untuk mulai meminjam koleksi.</p>

                <% String err = (String) request.getAttribute("error"); %>
                <% if (err != null) { %>
                    <div class="alert-banner alert-error" style="margin-top:20px;"><%= err %></div>
                <% } %>

                <form method="post" action="<%= request.getContextPath() %>/register">
                    <div class="signup-section">
                        <p class="signup-section-title">Saya seorang</p>
                        <div class="segmented" role="radiogroup" aria-label="Tipe Anggota">
                            <input type="radio" id="tipeMhs" name="tipeAnggota" value="MAHASISWA" <%= isDosenSelected ? "" : "checked" %>>
                            <label for="tipeMhs">
                                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M22 10 12 5 2 10l10 5 10-5Z"/><path d="M6 12v5c3 2 9 2 12 0v-5"/></svg>
                                Mahasiswa
                            </label>
                            <input type="radio" id="tipeDosen" name="tipeAnggota" value="DOSEN" <%= isDosenSelected ? "checked" : "" %>>
                            <label for="tipeDosen">
                                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><rect x="3" y="4" width="18" height="12" rx="2"/><path d="M8 20h8M12 16v4"/></svg>
                                Dosen
                            </label>
                        </div>
                    </div>

                    <div class="signup-section">
                        <p class="signup-section-title">Data Diri</p>
                        <div class="grid-2">
                            <div>
                                <label class="field-label" for="inputNama">Nama Lengkap</label>
                                <input id="inputNama" type="text" name="nama" class="fable-input" required
                                       value="<%= request.getParameter("nama") != null ? request.getParameter("nama") : "" %>" placeholder="cth: Najwa Anisa Putri">
                            </div>
                            <div>
                                <label class="field-label" for="inputEmail">Email Kampus</label>
                                <input id="inputEmail" type="email" name="email" class="fable-input" required
                                       value="<%= request.getParameter("email") != null ? request.getParameter("email") : "" %>" placeholder="nama@student.ac.id">
                            </div>
                        </div>
                    </div>

                    <div class="signup-section">
                        <p class="signup-section-title">Data Akademik</p>

                        <!-- Mahasiswa -->
                        <div id="mahasiswaFields" class="grid-2">
                            <div>
                                <label class="field-label" for="inputNim">NIM</label>
                                <input id="inputNim" type="text" name="nim" class="fable-input"
                                       value="<%= request.getParameter("nim") != null ? request.getParameter("nim") : "" %>" placeholder="cth: 103052400054">
                            </div>
                            <div>
                                <label class="field-label" for="inputProdi">Program Studi</label>
                                <select id="inputProdi" name="programStudi" class="fable-select">
                                    <option value="" disabled <%= selectedProdi == null || selectedProdi.isEmpty() ? "selected" : "" %>>Pilih program studi</option>
                                    <% for (String[] fakultas : daftarProdi) { %>
                                        <optgroup label="<%= fakultas[0] %>">
                                        <% for (int i = 1; i < fakultas.length; i++) { %>
                                            <option value="<%= fakultas[i] %>" <%= fakultas[i].equals(selectedProdi) ? "selected" : "" %>><%= fakultas[i] %></option>
                                        <% } %>
                                        </optgroup>
                                    <% } %>
                                </select>
                            </div>
                        </div>

                        <!-- Dosen -->
                        <div id="dosenFields" class="grid-2" style="display:none;">
                            <div>
                                <label class="field-label" for="inputNidn">NIDN</label>
                                <input id="inputNidn" type="text" name="nidn" class="fable-input"
                                       value="<%= request.getParameter("nidn") != null ? request.getParameter("nidn") : "" %>" placeholder="cth: 0415088503">
                            </div>
                            <div>
                                <label class="field-label" for="inputFakultas">Fakultas</label>
                                <select id="inputFakultas" name="fakultas" class="fable-select">
                                    <option value="" disabled <%= selectedFakultas == null || selectedFakultas.isEmpty() ? "selected" : "" %>>Pilih fakultas</option>
                                    <% for (String[] fakultas : daftarProdi) { %>
                                        <option value="<%= fakultas[0] %>" <%= fakultas[0].equals(selectedFakultas) ? "selected" : "" %>><%= fakultas[0] %></option>
                                    <% } %>
                                </select>
                            </div>
                        </div>
                    </div>

                    <div class="signup-section">
                        <p class="signup-section-title">Keamanan</p>
                        <div class="grid-2">
                            <div>
                                <label class="field-label" for="inputPassword">Password</label>
                                <input id="inputPassword" type="password" name="password" class="fable-input" minlength="4" required placeholder="Minimal 4 karakter" autocomplete="new-password">
                            </div>
                            <div>
                                <label class="field-label" for="inputConfirm">Konfirmasi Password</label>
                                <input id="inputConfirm" type="password" name="confirmPassword" class="fable-input" minlength="4" required placeholder="Ulangi password" autocomplete="new-password">
                            </div>
                        </div>
                    </div>

       
                    <button type="submit" class="btn-pill btn-dark btn-arrow" style="width:100%;margin-top:22px;">
                        Sign Up
                        <span class="arrow-dot"><svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.4" stroke-linecap="round" stroke-linejoin="round"><path d="M5 12h14M13 6l6 6-6 6"/></svg></span>
                    </button>
                    <p class="signup-foot">Sudah punya akun? <a href="<%= request.getContextPath() %>/login.jsp" class="ghost-link">Login</a></p>
                </form>
            </div>
        </div>
    </section>

    <script>
        (function () {
            var radios = document.querySelectorAll('input[name="tipeAnggota"]');
            function toggleMemberType() {
                var isMhs = document.getElementById('tipeMhs').checked;
                document.getElementById('mahasiswaFields').style.display = isMhs ? 'grid' : 'none';
                document.getElementById('dosenFields').style.display = isMhs ? 'none' : 'grid';
                document.getElementById('inputNim').required = isMhs;
                document.getElementById('inputProdi').required = isMhs;
                document.getElementById('inputNidn').required = !isMhs;
                document.getElementById('inputFakultas').required = !isMhs;
                document.getElementById('inputEmail').placeholder = isMhs ? 'nama@student.ac.id' : 'nama@lecturer.ac.id';
            }
            radios.forEach(function (r) { r.addEventListener('change', toggleMemberType); });
            toggleMemberType();
        })();
    </script>

    <%@include file="/WEB-INF/jspf/footer.jspf" %>
</body>
</html>
