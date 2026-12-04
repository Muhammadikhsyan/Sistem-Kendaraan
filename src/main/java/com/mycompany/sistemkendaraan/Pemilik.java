package com.mycompany.sistemkendaraan;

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
        this.nik = nik;
        this.nama = nama;
        this.email = email;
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