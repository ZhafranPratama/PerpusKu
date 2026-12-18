package com.perpusku.model;

/**
 * Strategi perhitungan sanksi (Strategy Pattern).
 * Implementasi: DendaKeterlambatan dan DendaKerusakan.
 */
public interface IPenalti {

    double hitung(TransaksiPeminjaman t);

    String getJenisPenalti();
}
