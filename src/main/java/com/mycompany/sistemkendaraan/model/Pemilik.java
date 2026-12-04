package com.mycompany.sistemkendaraan.model;

import java.io.Serializable;

public class Pemilik implements Serializable {
    private static final long serialVersionUID = 1L;
    private String nik;
    private String nama;
    private String email;

    public Pemilik(String nik, String nama) {
        this(nik, nama, "-");
    }

    public Pemilik(String nik, String nama, String email) {
        if (nik == null || !nik.trim().matches("\\d{16}")) {
            throw new IllegalArgumentException("NIK harus terdiri dari tepat 16 digit angka.");
        }
        if (nama == null || nama.trim().length() < 3) {
            throw new IllegalArgumentException("Nama pemilik minimal 3 karakter.");
        }
        this.nik = nik.trim();
        this.nama = nama.trim();
        this.email = (email == null || email.isBlank()) ? "-" : email.trim();
    }

    public String getNik() {
        return nik;
    }

    public String getNama() {
        return nama;
    }

    public String getEmail() {
        return (email == null || email.isBlank()) ? "-" : email;
    }
}

class RuangPenyimpanan implements Serializable {
    private static final long serialVersionUID = 1L;
    private String namaRuang;
    private int kapasitasMax;

    public RuangPenyimpanan(String namaRuang, int kapasitasMax) {
        this.namaRuang = namaRuang;
        this.kapasitasMax = kapasitasMax;
    }

    public void infoRuang() {
        System.out.println("-> Komponen Internal: " + namaRuang + " (Kapasitas: " + kapasitasMax + " Unit)");
    }
}