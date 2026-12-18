-- ============================================================================
-- Database  : db_perpustakaan  (PerpusKu - Tugas Besar PBO)
-- Versi     : 2.0 - disesuaikan dengan Class Diagram terbaru
-- Target    : MySQL 8.0+ / MySQL 9.x  (HeidiSQL / phpMyAdmin / MySQL Workbench)
--
-- Pemetaan tabel <-> class:
--   anggota (+ mahasiswa, dosen)          -> Anggota (abstract), Mahasiswa, Dosen
--   katalog_item (+ buku, majalah, jurnal)-> KatalogItem (abstract), Buku, Majalah, Jurnal
--   transaksi_peminjaman                  -> TransaksiPeminjaman + DetailTransaksi (composition)
--   denda                                 -> Denda (+ IPenalti: DendaKeterlambatan / DendaKerusakan)
--   pembayaran_denda                      -> IMetodePembayaran (PembayaranTunai / PembayaranMidtrans)
--                                            + StrukPembayaranDenda (nomor_struk)
--
-- Akun contoh (password):
--   Mahasiswa : zhafran@student.ac.id / mhs123,  nadia.putri@student.ac.id / nadia123,
--               mahasiswa lain / mhs123
--   Dosen     : budi.santoso@lecturer.ac.id / dosen123, dosen lain / dosen123
--   Pustakawan: admin / admin123   (di-hardcode di AuthServlet)
-- ============================================================================

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

DROP DATABASE IF EXISTS `db_perpustakaan`;
CREATE DATABASE IF NOT EXISTS `db_perpustakaan` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
USE `db_perpustakaan`;

-- ----------------------------------------------------------------------------
-- ANGGOTA (abstract Anggota)
--   total_denda_aktif -> atribut #totalDendaAktif (dipakai isDiblokir())
-- ----------------------------------------------------------------------------
CREATE TABLE `anggota` (
  `id_anggota`        varchar(20)  NOT NULL,
  `nama`              varchar(150) NOT NULL,
  `email`             varchar(100) NOT NULL,
  `password`          varchar(255) NOT NULL,
  `jumlah_dipinjam`   int          NOT NULL DEFAULT 0,
  `total_denda_aktif` double       NOT NULL DEFAULT 0,
  `tipe_anggota`      enum('MAHASISWA','DOSEN') NOT NULL,
  PRIMARY KEY (`id_anggota`),
  UNIQUE KEY `email` (`email`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `mahasiswa` (
  `id_anggota`    varchar(20)  NOT NULL,
  `nim`           varchar(20)  NOT NULL,
  `program_studi` varchar(100) NOT NULL,
  PRIMARY KEY (`id_anggota`),
  UNIQUE KEY `nim` (`nim`),
  CONSTRAINT `mahasiswa_ibfk_1` FOREIGN KEY (`id_anggota`) REFERENCES `anggota` (`id_anggota`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `dosen` (
  `id_anggota` varchar(20)  NOT NULL,
  `nidn`       varchar(20)  NOT NULL,
  `fakultas`   varchar(100) NOT NULL,
  PRIMARY KEY (`id_anggota`),
  UNIQUE KEY `nidn` (`nidn`),
  CONSTRAINT `dosen_ibfk_1` FOREIGN KEY (`id_anggota`) REFERENCES `anggota` (`id_anggota`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- ----------------------------------------------------------------------------
-- KATALOG ITEM (abstract KatalogItem implements IBorrowable)
--   kategori, lokasi_rak -> atribut baru #kategori, #lokasiRak
-- ----------------------------------------------------------------------------
CREATE TABLE `katalog_item` (
  `id_item`      varchar(20)  NOT NULL,
  `judul`        varchar(255) NOT NULL,
  `penerbit`     varchar(150) NOT NULL,
  `tahun_terbit` int          NOT NULL,
  `stok`         int          NOT NULL DEFAULT 0,
  `kategori`     varchar(100) NOT NULL DEFAULT 'Umum',
  `lokasi_rak`   varchar(30)  NOT NULL DEFAULT '-',
  `jenis_item`   enum('BUKU','MAJALAH','JURNAL') NOT NULL,
  PRIMARY KEY (`id_item`),
  CONSTRAINT `chk_stok_non_negatif` CHECK (`stok` >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `buku` (
  `id_item`        varchar(20)  NOT NULL,
  `isbn`           varchar(20)  NOT NULL,
  `jumlah_halaman` int          NOT NULL,
  `penulis`        varchar(255) NOT NULL DEFAULT '-',
  PRIMARY KEY (`id_item`),
  UNIQUE KEY `isbn` (`isbn`),
  CONSTRAINT `buku_ibfk_1` FOREIGN KEY (`id_item`) REFERENCES `katalog_item` (`id_item`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `majalah` (
  `id_item`      varchar(20) NOT NULL,
  `nomor_edisi`  int         NOT NULL,
  `bulan_terbit` varchar(20) NOT NULL,
  PRIMARY KEY (`id_item`),
  CONSTRAINT `majalah_ibfk_1` FOREIGN KEY (`id_item`) REFERENCES `katalog_item` (`id_item`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `jurnal` (
  `id_item` varchar(20)  NOT NULL,
  `doi`     varchar(100) NOT NULL,
  `volume`  int          NOT NULL,
  `penulis` varchar(255) NOT NULL DEFAULT '-',
  PRIMARY KEY (`id_item`),
  UNIQUE KEY `doi` (`doi`),
  CONSTRAINT `jurnal_ibfk_1` FOREIGN KEY (`id_item`) REFERENCES `katalog_item` (`id_item`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- ----------------------------------------------------------------------------
-- TRANSAKSI PEMINJAMAN  (+ DetailTransaksi digabung dalam satu tabel, composition 1:1)
--   kondisi_kembali     -> DetailTransaksi.kondisiKembali
--   jumlah_perpanjangan -> TransaksiPeminjaman.jumlahPerpanjangan
-- ----------------------------------------------------------------------------
CREATE TABLE `transaksi_peminjaman` (
  `id_transaksi`        varchar(20) NOT NULL,
  `id_anggota`          varchar(20) NOT NULL,
  `id_item`             varchar(20) NOT NULL,
  `tanggal_pinjam`      date        NOT NULL,
  `tanggal_jatuh_tempo` date        NOT NULL,
  `tanggal_kembali`     date        DEFAULT NULL,
  `kondisi_kembali`     enum('BAIK','RUSAK_RINGAN','RUSAK_BERAT','HILANG') DEFAULT NULL,
  `jumlah_perpanjangan` int         NOT NULL DEFAULT 0,
  `status_peminjaman`   enum('DIPINJAM','DIKEMBALIKAN','TERLAMBAT') NOT NULL DEFAULT 'DIPINJAM',
  PRIMARY KEY (`id_transaksi`),
  KEY `id_anggota` (`id_anggota`),
  KEY `id_item` (`id_item`),
  CONSTRAINT `transaksi_peminjaman_ibfk_1` FOREIGN KEY (`id_anggota`) REFERENCES `anggota` (`id_anggota`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `transaksi_peminjaman_ibfk_2` FOREIGN KEY (`id_item`) REFERENCES `katalog_item` (`id_item`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- ----------------------------------------------------------------------------
-- DENDA  (Denda 0..* -> 1 TransaksiPeminjaman)
--   Satu transaksi bisa punya 2 denda: KETERLAMBATAN dan KERUSAKAN.
--   jenis_penalti menentukan objek IPenalti yang dibuat di Java.
-- ----------------------------------------------------------------------------
CREATE TABLE `denda` (
  `id_denda`              varchar(20)  NOT NULL,
  `id_transaksi`          varchar(20)  NOT NULL,
  `jenis_penalti`         enum('KETERLAMBATAN','KERUSAKAN') NOT NULL,
  `jumlah_hari_terlambat` int          NOT NULL DEFAULT 0,
  `keterangan`            varchar(255) DEFAULT NULL,
  `total_denda`           double       NOT NULL DEFAULT 0,
  `status_bayar`          tinyint(1)   NOT NULL DEFAULT 0,
  `tanggal_bayar`         date         DEFAULT NULL,
  PRIMARY KEY (`id_denda`),
  UNIQUE KEY `uk_transaksi_penalti` (`id_transaksi`, `jenis_penalti`),
  CONSTRAINT `denda_ibfk_1` FOREIGN KEY (`id_transaksi`) REFERENCES `transaksi_peminjaman` (`id_transaksi`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- ----------------------------------------------------------------------------
-- PEMBAYARAN DENDA / STRUK  (IMetodePembayaran + StrukPembayaranDenda)
--   metode_pembayaran TUNAI    -> PembayaranTunai   (uang_diterima, kembalian)
--   metode_pembayaran MIDTRANS -> PembayaranMidtrans(referensi = orderId, status_transaksi)
-- ----------------------------------------------------------------------------
CREATE TABLE `pembayaran_denda` (
  `nomor_struk`       varchar(30)  NOT NULL,
  `id_denda`          varchar(20)  NOT NULL,
  `metode_pembayaran` enum('TUNAI','MIDTRANS') NOT NULL,
  `referensi`         varchar(100) NOT NULL,
  `jumlah_bayar`      double       NOT NULL,
  `uang_diterima`     double       DEFAULT NULL,
  `kembalian`         double       DEFAULT NULL,
  `status_transaksi`  varchar(30)  NOT NULL DEFAULT 'settlement',
  `waktu_bayar`       datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`nomor_struk`),
  UNIQUE KEY `uk_id_denda` (`id_denda`),
  CONSTRAINT `pembayaran_denda_ibfk_1` FOREIGN KEY (`id_denda`) REFERENCES `denda` (`id_denda`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;


-- ============================================================================
-- DATA CONTOH  (kondisi per 16 Desember 2026)
-- Aturan bisnis yang dipakai:
--   Buku    : 14 hari, Rp 2.000/hari, bisa diperpanjang 1x (+7 hari)
--   Majalah :  3 hari, Rp 5.000/hari
--   Jurnal  :  1 hari, Rp 10.000/hari
--   Mahasiswa maks 3 item (durasi 1x) | Dosen maks 5 item (durasi 1.5x, dibulatkan)
-- ============================================================================

-- Password: AGT-001 mhs123, AGT-002 nadia123, AGT-003 dosen123 (hash lama tetap valid),
--           AGT-004/005/007 mhs123, AGT-006/008 dosen123
INSERT INTO `anggota` (`id_anggota`, `nama`, `email`, `password`, `jumlah_dipinjam`, `total_denda_aktif`, `tipe_anggota`) VALUES
  ('AGT-001', 'Zhafran Pratama',            'zhafran@student.ac.id',        '8683fc599d444c10e77456b17aa75d7178a12684cd177749bb010d9647a0412a', 1, 0,     'MAHASISWA'),
  ('AGT-002', 'Nadia Putri',                'nadia.putri@student.ac.id',    '5ce307f1bfb30f132776251a616d07a38fa886eefe6cc0405163028a47ad0247', 1, 0,     'MAHASISWA'),
  ('AGT-003', 'Dr. Budi Santoso, M.Kom.',   'budi.santoso@lecturer.ac.id',  'b6ba30371b47eef201a6a002b07e9fd3ee5c1ffa9ef2ce800bd3e2cdbee6257c', 1, 0,     'DOSEN'),
  ('AGT-004', 'Rizky Ananda',               'rizky.ananda@student.ac.id',   '501f0db186b80d3e3beede6a473282b6fca6586b1a175eaa1096e64fa951cef2', 0, 0,     'MAHASISWA'),
  ('AGT-005', 'Salsabila Hasna',            'salsabila.hasna@student.ac.id','501f0db186b80d3e3beede6a473282b6fca6586b1a175eaa1096e64fa951cef2', 0, 40000, 'MAHASISWA'),
  ('AGT-006', 'Dr. Siti Rahmawati, M.T.',   'siti.rahmawati@lecturer.ac.id','98bffeb108e6b02de8fbfab922370dc94028c589efa3b40689ea36df61347191', 1, 0,     'DOSEN'),
  ('AGT-007', 'Fajar Nugroho',              'fajar.nugroho@student.ac.id',  '501f0db186b80d3e3beede6a473282b6fca6586b1a175eaa1096e64fa951cef2', 0, 0,     'MAHASISWA'),
  ('AGT-008', 'Andi Wijaya, S.Kom., M.T.',  'andi.wijaya@lecturer.ac.id',   '98bffeb108e6b02de8fbfab922370dc94028c589efa3b40689ea36df61347191', 1, 0,     'DOSEN');

INSERT INTO `mahasiswa` (`id_anggota`, `nim`, `program_studi`) VALUES
  ('AGT-001', '103052400004', 'S1 Sains Data'),
  ('AGT-002', '103052400054', 'S1 Sains Data'),
  ('AGT-004', '103012400121', 'S1 Informatika'),
  ('AGT-005', '102022400087', 'S1 Sistem Informasi'),
  ('AGT-007', '103052400019', 'S1 Sains Data');

INSERT INTO `dosen` (`id_anggota`, `nidn`, `fakultas`) VALUES
  ('AGT-003', '0415088502', 'Fakultas Informatika (FIF)'),
  ('AGT-006', '0420078801', 'Fakultas Rekayasa Industri (FRI)'),
  ('AGT-008', '0403129003', 'Fakultas Informatika (FIF)');

-- stok = jumlah eksemplar yang SEDANG ADA di rak (sudah dikurangi yang dipinjam / hilang)
INSERT INTO `katalog_item` (`id_item`, `judul`, `penerbit`, `tahun_terbit`, `stok`, `kategori`, `lokasi_rak`, `jenis_item`) VALUES
  ('ITM-001', 'Clean Code: A Handbook of Agile Software Craftsmanship', 'Prentice Hall', 2008, 4, 'Rekayasa Perangkat Lunak', 'A-01', 'BUKU'),
  ('ITM-002', 'Head First Java, 3rd Edition',                            'O\'Reilly Media', 2022, 3, 'Pemrograman',              'A-01', 'BUKU'),
  ('ITM-003', 'National Geographic Indonesia',                           'Gramedia Majalah', 2026, 10, 'Sains & Geografi',       'C-03', 'MAJALAH'),
  ('ITM-004', 'IEEE Transactions on Knowledge and Data Engineering',     'IEEE', 2025, 3, 'Sains Data',                           'D-01', 'JURNAL'),
  ('ITM-005', 'Introduction to Algorithms, 4th Edition',                 'MIT Press', 2022, 3, 'Ilmu Komputer',                   'A-02', 'BUKU'),
  ('ITM-006', 'Python for Data Analysis, 3rd Edition',                   'O\'Reilly Media', 2022, 4, 'Sains Data',                'B-01', 'BUKU'),
  ('ITM-007', 'Hands-On Machine Learning with Scikit-Learn, Keras, and TensorFlow, 3rd Edition', 'O\'Reilly Media', 2022, 2, 'Sains Data', 'B-02', 'BUKU'),
  ('ITM-008', 'Design Patterns: Elements of Reusable Object-Oriented Software', 'Addison-Wesley', 1994, 1, 'Rekayasa Perangkat Lunak', 'A-03', 'BUKU'),
  ('ITM-009', 'Database System Concepts, 7th Edition',                   'McGraw-Hill Education', 2019, 2, 'Basis Data',          'A-04', 'BUKU'),
  ('ITM-010', 'Tempo',                                                   'Tempo Media Group', 2026, 6, 'Berita & Politik',        'C-01', 'MAJALAH'),
  ('ITM-011', 'InfoKomputer',                                            'Gramedia Majalah', 2026, 4, 'Teknologi',                'C-02', 'MAJALAH'),
  ('ITM-012', 'Journal of Big Data',                                     'SpringerOpen', 2025, 1, 'Sains Data',                   'D-02', 'JURNAL');

INSERT INTO `buku` (`id_item`, `isbn`, `jumlah_halaman`, `penulis`) VALUES
  ('ITM-001', '978-0132350884', 464,  'Robert C. Martin'),
  ('ITM-002', '978-1491910771', 720,  'Kathy Sierra, Bert Bates, Trisha Gee'),
  ('ITM-005', '978-0262046305', 1312, 'Thomas H. Cormen, Charles E. Leiserson, Ronald L. Rivest, Clifford Stein'),
  ('ITM-006', '978-1098104030', 579,  'Wes McKinney'),
  ('ITM-007', '978-1098125974', 861,  'Aurelien Geron'),
  ('ITM-008', '978-0201633610', 395,  'Erich Gamma, Richard Helm, Ralph Johnson, John Vlissides'),
  ('ITM-009', '978-0078022159', 1376, 'Abraham Silberschatz, Henry F. Korth, S. Sudarshan');

INSERT INTO `majalah` (`id_item`, `nomor_edisi`, `bulan_terbit`) VALUES
  ('ITM-003', 112, 'November'),
  ('ITM-010', 5241, 'November'),
  ('ITM-011', 12, 'Desember');

INSERT INTO `jurnal` (`id_item`, `doi`, `volume`, `penulis`) VALUES
  ('ITM-004', '10.1109/TKDE.2025.340192', 37, 'Berbagai Penulis (IEEE Computer Society)'),
  ('ITM-012', '10.1186/s40537-025-01011-7', 12, 'Berbagai Penulis (SpringerOpen)');

INSERT INTO `transaksi_peminjaman`
  (`id_transaksi`, `id_anggota`, `id_item`, `tanggal_pinjam`, `tanggal_jatuh_tempo`, `tanggal_kembali`, `kondisi_kembali`, `jumlah_perpanjangan`, `status_peminjaman`) VALUES
  -- data lama (dipertahankan)
  ('TRX-001', 'AGT-001', 'ITM-001', '2026-12-01', '2026-12-15', NULL,         NULL,           0, 'DIPINJAM'),
  ('TRX-002', 'AGT-002', 'ITM-003', '2026-11-10', '2026-11-13', '2026-11-12', 'BAIK',         0, 'DIKEMBALIKAN'),
  ('TRX-003', 'AGT-003', 'ITM-002', '2026-11-01', '2026-11-22', '2026-11-27', 'BAIK',         0, 'TERLAMBAT'),
  ('TRX-004', 'AGT-003', 'ITM-004', '2026-12-10', '2026-12-12', NULL,         NULL,           0, 'DIPINJAM'),
  -- data baru
  ('TRX-005', 'AGT-004', 'ITM-006', '2026-10-05', '2026-10-19', '2026-10-18', 'BAIK',         0, 'DIKEMBALIKAN'),
  ('TRX-006', 'AGT-004', 'ITM-007', '2026-10-20', '2026-11-10', '2026-11-10', 'BAIK',         1, 'DIKEMBALIKAN'),
  ('TRX-007', 'AGT-005', 'ITM-010', '2026-11-03', '2026-11-06', '2026-11-09', 'RUSAK_RINGAN', 0, 'TERLAMBAT'),
  ('TRX-008', 'AGT-006', 'ITM-005', '2026-11-15', '2026-12-06', '2026-12-04', 'BAIK',         0, 'DIKEMBALIKAN'),
  ('TRX-009', 'AGT-007', 'ITM-009', '2026-11-20', '2026-12-11', '2026-12-14', 'BAIK',         1, 'TERLAMBAT'),
  ('TRX-010', 'AGT-002', 'ITM-006', '2026-12-08', '2026-12-22', NULL,         NULL,           0, 'DIPINJAM'),
  ('TRX-011', 'AGT-008', 'ITM-008', '2026-12-02', '2026-12-23', NULL,         NULL,           0, 'DIPINJAM'),
  ('TRX-012', 'AGT-006', 'ITM-012', '2026-12-15', '2026-12-17', NULL,         NULL,           0, 'DIPINJAM'),
  ('TRX-013', 'AGT-001', 'ITM-005', '2026-09-10', '2026-09-24', '2026-09-20', 'BAIK',         0, 'DIKEMBALIKAN'),
  ('TRX-014', 'AGT-004', 'ITM-011', '2026-12-01', '2026-12-04', '2026-12-05', 'HILANG',       0, 'TERLAMBAT');

INSERT INTO `denda`
  (`id_denda`, `id_transaksi`, `jenis_penalti`, `jumlah_hari_terlambat`, `keterangan`, `total_denda`, `status_bayar`, `tanggal_bayar`) VALUES
  ('DND-001', 'TRX-003', 'KETERLAMBATAN', 5, 'Terlambat 5 hari x Rp 2.000 (Buku)',        10000, 1, '2026-11-27'),
  ('DND-002', 'TRX-007', 'KETERLAMBATAN', 3, 'Terlambat 3 hari x Rp 5.000 (Majalah)',     15000, 0, NULL),
  ('DND-003', 'TRX-007', 'KERUSAKAN',     0, 'Rusak ringan: sampul sobek',                25000, 0, NULL),
  ('DND-004', 'TRX-009', 'KETERLAMBATAN', 3, 'Terlambat 3 hari x Rp 2.000 (Buku)',         6000, 1, '2026-12-14'),
  ('DND-005', 'TRX-014', 'KETERLAMBATAN', 1, 'Terlambat 1 hari x Rp 5.000 (Majalah)',      5000, 1, '2026-12-05'),
  ('DND-006', 'TRX-014', 'KERUSAKAN',     0, 'Hilang: penggantian eksemplar majalah',     45000, 1, '2026-12-06');

INSERT INTO `pembayaran_denda`
  (`nomor_struk`, `id_denda`, `metode_pembayaran`, `referensi`, `jumlah_bayar`, `uang_diterima`, `kembalian`, `status_transaksi`, `waktu_bayar`) VALUES
  ('STR-20261127-001', 'DND-001', 'TUNAI',    'TUNAI-DND-001-20261127',        10000, 20000, 10000, 'settlement', '2026-11-27 10:15:00'),
  ('STR-20261214-004', 'DND-004', 'MIDTRANS', 'PERPUSKU-DND-004-1797236400000', 6000, NULL,  NULL,  'settlement', '2026-12-14 19:42:00'),
  ('STR-20261205-005', 'DND-005', 'TUNAI',    'TUNAI-DND-005-20261205',         5000,  5000,     0, 'settlement', '2026-12-05 09:05:00'),
  ('STR-20261206-006', 'DND-006', 'MIDTRANS', 'PERPUSKU-DND-006-1796541600000', 45000, NULL,  NULL,  'settlement', '2026-12-06 13:20:00');

SET FOREIGN_KEY_CHECKS = 1;
