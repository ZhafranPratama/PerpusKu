package com.perpusku.model;

/**
 * Penalti keterlambatan: (hari terlambat - masa tenggang) x tarif item,
 * dibatasi maksimal {@code batasMaksimalDenda}.
 */
public class DendaKeterlambatan implements IPenalti {

    public static final int MASA_TENGGANG_DEFAULT = 0;
    public static final double BATAS_MAKSIMAL_DEFAULT = 100000.0;

    private int masaTenggang;
    private double batasMaksimalDenda;

    public DendaKeterlambatan() {
        this(MASA_TENGGANG_DEFAULT, BATAS_MAKSIMAL_DEFAULT);
    }

    public DendaKeterlambatan(int masaTenggang, double batasMaksimalDenda) {
        this.masaTenggang = Math.max(0, masaTenggang);
        this.batasMaksimalDenda = batasMaksimalDenda;
    }

    @Override
    public double hitung(TransaksiPeminjaman t) {
        if (t == null || t.getItem() == null) {
            return 0;
        }
        int hariKenaDenda = t.getDetail().hitungHariTerlambat() - masaTenggang;
        if (hariKenaDenda <= 0) {
            return 0;
        }
        double nominal = t.getItem().hitungDenda(hariKenaDenda);   // polimorfik: Buku/Majalah/Jurnal
        return batasMaksimalDenda > 0 ? Math.min(nominal, batasMaksimalDenda) : nominal;
    }

    @Override
    public String getJenisPenalti() {
        return "KETERLAMBATAN";
    }

    public int getMasaTenggang() {
        return masaTenggang;
    }

    public double getBatasMaksimalDenda() {
        return batasMaksimalDenda;
    }
}
