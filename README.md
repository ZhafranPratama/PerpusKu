# PerpusKu — Tugas Besar PBO

Sistem informasi perpustakaan berbasis web (Jakarta Servlet + JSP + JDBC MySQL) yang mengikuti
class diagram di `docs/class-diagram.png`.

## Cara menjalankan (NetBeans)

> Proyek ini memakai **`javax.servlet`** (bukan `jakarta.servlet`), sehingga server yang dipakai harus
> **Apache Tomcat 9.0.x** — bukan Tomcat 10/11 yang sudah pindah ke namespace `jakarta.*`.

1. **Database** — buka `database/db_perpustakaan.sql` di HeidiSQL / phpMyAdmin / MySQL Workbench lalu jalankan
   seluruh isinya (database lama akan di-drop dan dibuat ulang).
2. **Koneksi** — sesuaikan user/password MySQL di `web/WEB-INF/db.properties` (default `root` / `ADMIN`).
3. **NetBeans** — *File → Import Project → From ZIP* (atau *Open Project*) → pilih proyek `PerpusKu`.
   Server: **Apache Tomcat 9.0.x**, JDK 17+ (Tomcat 9.0.65 ke atas sudah mendukung Java 17; bila versi Tomcat 9
   Anda lebih lama, set Source/Binary Format proyek ke Java 11).
   Bila muncul *Resolve Problems*, arahkan ke instalasi Tomcat 9 Anda. Library MySQL & OpenPDF sudah ada di `web/WEB-INF/lib`.
4. *Clean and Build* lalu *Run*. Buka `http://localhost:8080/PerpusKu/beranda`.

Lihat `CARA_IMPORT_NETBEANS.txt` untuk langkah lebih rinci.
5. (Opsional) isi Server Key & Client Key Midtrans Sandbox di `web/WEB-INF/midtrans.properties`.
   Bila dibiarkan, pembayaran Midtrans berjalan dalam **mode simulasi**.

### Akun contoh

| Peran | Login | Password |
|---|---|---|
| Pustakawan | `admin` | `admin123` |
| Mahasiswa | `zhafran@student.ac.id` | `mhs123` |
| Mahasiswa | `nadia.putri@student.ac.id` | `nadia123` |
| Mahasiswa (sedang diblokir, denda Rp 40.000) | `salsabila.hasna@student.ac.id` | `mhs123` |
| Mahasiswa lain (`rizky.ananda@…`, `fajar.nugroho@…`) | email `@student.ac.id` | `mhs123` |
| Dosen | `budi.santoso@lecturer.ac.id` | `dosen123` |
| Dosen lain (`siti.rahmawati@…`, `andi.wijaya@…`) | email `@lecturer.ac.id` | `dosen123` |

Anggota juga bisa login memakai ID (`AGT-001`), NIM, atau NIDN.

## Pemetaan Class Diagram → Kode

| Class / Interface | File | Konsep OOP |
|---|---|---|
| `IBorrowable` | `model/IBorrowable.java` | Interface, diimplementasikan `KatalogItem` |
| `KatalogItem` (abstract) → `Buku`, `Jurnal`, `Majalah` | `model/` | Inheritance, abstract method, polimorfisme (`hitungDenda`, `getDurasiMaksimalPinjam`) |
| `Anggota` (abstract) → `Mahasiswa`, `Dosen` | `model/` | Inheritance, override `getMaksPinjam`, `getDurasiMultiplier` |
| `TransaksiPeminjaman` ◆— `DetailTransaksi` | `model/` | Composition (detail dibuat di dalam transaksi, field `final`) |
| `IPenalti` → `DendaKeterlambatan`, `DendaKerusakan` | `model/` | Strategy pattern |
| `IMetodePembayaran` → `PembayaranTunai`, `PembayaranMidtrans` | `model/` | Polimorfisme pada `Denda.bayar(metode)` |
| `Denda` ..> `StrukPembayaranDenda` | `model/` | Dependency (`cetakStruk()`) |
| `IReporter` ← `LaporanPerpustakaan` (abstract) → `PdfReporter`, `ExcelCsvReporter` | `model/IReporter.java`, `service/` | Aggregation daftar transaksi/denda/stok |

Lapisan lain: `dao/` (JDBC), `controller/` (Servlet), `web/` (JSP), `service/MidtransService.java` (HTTP ke Midtrans).

## Aturan bisnis

- Buku 14 hari (Rp 2.000/hari, bisa diperpanjang 1× +7 hari), Majalah 3 hari (Rp 5.000/hari), Jurnal 1 hari (Rp 10.000/hari).
- Mahasiswa maks 3 item; Dosen maks 5 item dan durasi ×1,5.
- Pengembalian diverifikasi pustakawan beserta kondisi: `BAIK`, `RUSAK_RINGAN`, `RUSAK_BERAT`, `HILANG`.
  Terlambat → `DendaKeterlambatan`; kondisi selain BAIK → `DendaKerusakan` (biaya standar 25rb / 75rb / 150rb, bisa diubah).
  Koleksi `HILANG` tidak menambah stok.
- Anggota dengan `totalDendaAktif > 0` diblokir (`isDiblokir()`) sampai semua denda lunas.
- Anggota membayar lewat Midtrans; pustakawan mencatat pembayaran tunai (dengan kembalian). Keduanya menghasilkan struk `STR-yyyyMMdd-NNN`.

## Perubahan database (v2)

- `anggota.total_denda_aktif`
- `katalog_item.kategori`, `katalog_item.lokasi_rak`; `buku.penulis`; `jurnal.penulis`
- `transaksi_peminjaman.kondisi_kembali`, `transaksi_peminjaman.jumlah_perpanjangan`
- Tabel `pembayaran_denda` lama diganti: **`denda`** (satu transaksi boleh punya denda keterlambatan + kerusakan)
  dan **`pembayaran_denda`** (metode, referensi/order ID, uang diterima, kembalian, nomor struk).
- Data contoh: 8 anggota, 12 koleksi, 14 transaksi, 6 denda, 4 pembayaran.

## Library tampilan

- **GSAP 3.15** (+ ScrollTrigger) dan **Lenis 1.3** disimpan lokal di `web/assets/vendor/` (tidak perlu internet).
- Skrip tambahan: `web/assets/js/perpusku-ui.js` (smooth scroll, animasi masuk, dropdown kustom).
  Animasi masuk GSAP tidak dipasang di homepage agar animasi buku 3D bawaan tetap sama.
- Gaya tambahan: `web/assets/css/perpusku-ui.css` (breadcrumb, dropdown, segmented control, kartu Sign Up).
- Breadcrumb: `web/WEB-INF/jspf/breadcrumb.jspf`.

