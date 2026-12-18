package com.perpusku.model;

/**
 * Kelas abstrak induk seluruh koleksi perpustakaan (Buku, Majalah, Jurnal).
 * Mengimplementasikan IBorrowable: logika stok ada di sini, sedangkan durasi pinjam,
 * tarif denda, jenis, dan detail spesifik ditentukan oleh subclass (polimorfisme).
 */
public abstract class KatalogItem implements IBorrowable {

    protected String idItem;
    protected String judul;
    protected String penerbit;
    protected int tahunTerbit;
    protected int stok;
    protected String kategori;
    protected String lokasiRak;

    public KatalogItem() {
    }

    public KatalogItem(String idItem, String judul, String penerbit, int tahunTerbit, int stok,
                       String kategori, String lokasiRak) {
        this.idItem = idItem;
        this.judul = judul;
        this.penerbit = penerbit;
        this.tahunTerbit = tahunTerbit;
        setStok(stok);
        this.kategori = kategori;
        this.lokasiRak = lokasiRak;
    }

    // ===================== IBorrowable =====================

    @Override
    public boolean pinjamItem() {
        if (!isTersedia()) {
            return false;
        }
        kurangiStok(1);
        return true;
    }

    @Override
    public void kembalikanItem() {
        tambahStok(1);
    }

    @Override
    public boolean isTersedia() {
        return stok > 0;
    }

    @Override
    public abstract int getDurasiMaksimalPinjam();

    @Override
    public abstract double hitungDenda(int hari);

    /** Alias untuk halaman JSP (sama dengan isTersedia()). */
    public boolean isStokTersedia() {
        return isTersedia();
    }

    // ===================== Abstrak =====================

    public abstract String getJenis();

    /** Ringkasan metadata khusus subclass untuk UI dan laporan. */
    public abstract String getDetailSpesifik();

    // ===================== Manajemen stok =====================

    public void tambahStok(int jumlah) {
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah penambahan stok harus lebih dari 0.");
        }
        this.stok += jumlah;
    }

    public void kurangiStok(int jumlah) {
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah pengurangan stok harus lebih dari 0.");
        }
        if (jumlah > stok) {
            throw new IllegalStateException("Stok '" + judul + "' tidak mencukupi.");
        }
        this.stok -= jumlah;
    }

    // ===================== Getter / Setter =====================

    public String getIdItem() {
        return idItem;
    }

    public void setIdItem(String idItem) {
        this.idItem = idItem;
    }

    public String getJudul() {
        return judul;
    }

    public void setJudul(String judul) {
        this.judul = judul;
    }

    public String getPenerbit() {
        return penerbit;
    }

    public void setPenerbit(String penerbit) {
        this.penerbit = penerbit;
    }

    public int getTahunTerbit() {
        return tahunTerbit;
    }

    public void setTahunTerbit(int tahunTerbit) {
        this.tahunTerbit = tahunTerbit;
    }

    public int getStok() {
        return stok;
    }

    public void setStok(int stok) {
        if (stok < 0) {
            throw new IllegalArgumentException("Stok tidak boleh negatif.");
        }
        this.stok = stok;
    }

    public String getKategori() {
        return kategori;
    }

    public void setKategori(String kategori) {
        this.kategori = kategori;
    }

    public String getLokasiRak() {
        return lokasiRak;
    }

    public void setLokasiRak(String lokasiRak) {
        this.lokasiRak = lokasiRak;
    }
}
