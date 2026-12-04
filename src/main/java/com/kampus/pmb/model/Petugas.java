package com.kampus.pmb.model;

public class Petugas {

    private final int id;
    private final String nama;
    private final String username;

    public Petugas(int id, String nama, String username) {
        this.id = id;
        this.nama = nama;
        this.username = username;
    }

    public int getId() {
        return id;
    }

    public String getNama() {
        return nama;
    }

    public String getUsername() {
        return username;
    }
}
