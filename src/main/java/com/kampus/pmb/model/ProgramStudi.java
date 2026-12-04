package com.kampus.pmb.model;

public class ProgramStudi {

    private final String kode;
    private final String nama;

    public ProgramStudi(String kode, String nama) {
        this.kode = kode;
        this.nama = nama;
    }

    public String getKode() {
        return kode;
    }

    public String getNama() {
        return nama;
    }

    @Override
    public String toString() {
        return kode + " - " + nama;
    }
}
