package com.mycompany.sistemkendaraan.model;

import java.io.Serializable;
import java.time.LocalDate;

public abstract class Kendaraan implements Serializable {
    private static final long serialVersionUID = 1L;

    private String platNomor;
    private String merk;
    private int tahun;

    private String kategori = "Umum";
    private LocalDate tanggalMasuk;
    private String catatan = "-";
    private boolean tersedia = true;

    public static int totalKendaraan = 0;

    public Kendaraan(String platNomor, String merk, int tahun) {
        if (platNomor == null || platNomor.trim().length() < 3) {
            throw new IllegalArgumentException("Plat nomor minimal 3 karakter.");
        }
        if (merk == null || merk.trim().length() < 2) {
            throw new IllegalArgumentException("Merk kendaraan minimal 2 karakter.");
        }
        if (tahun < 1900 || tahun > 2026) {
            throw new IllegalArgumentException("Tahun produksi harus berada di antara 1900 dan 2026!");
        }
        this.platNomor = platNomor.trim();
        this.merk = merk.trim();
        this.tahun = tahun;
        totalKendaraan++;
    }

    public String getPlatNomor() {
        return platNomor;
    }

    public void setPlatNomor(String platNomor) {
        if (platNomor != null && !platNomor.trim().isEmpty()) {
            this.platNomor = platNomor.trim();
        }
    }

    public String getMerk() {
        return merk;
    }

    public void setMerk(String merk) {
        if (merk != null && !merk.trim().isEmpty()) {
            this.merk = merk.trim();
        }
    }

    public int getTahun() {
        return tahun;
    }

    public void setTahun(int tahun) {
        if (tahun >= 1900 && tahun <= 2026) {
            this.tahun = tahun;
        }
    }

    public String getKategori() {
        return (kategori == null) ? "Umum" : kategori;
    }

    public void setKategori(String kategori) {
        this.kategori = kategori;
    }

    public LocalDate getTanggalMasuk() {
        return tanggalMasuk;
    }

    public void setTanggalMasuk(LocalDate tanggalMasuk) {
        this.tanggalMasuk = tanggalMasuk;
    }

    public String getCatatan() {
        return (catatan == null || catatan.isBlank()) ? "-" : catatan;
    }

    public void setCatatan(String catatan) {
        this.catatan = catatan;
    }

    public boolean isTersedia() {
        return tersedia;
    }

    public void setTersedia(boolean tersedia) {
        this.tersedia = tersedia;
    }

    public void tampilkanInfo() {
        System.out.printf("Plat: %-10s | Merk: %-12s | Tahun: %d", platNomor, merk, tahun);
    }

    public String getInfoTeks() {
        return String.format("Plat: %-10s | Merk: %-12s | Tahun: %d",
                this.platNomor, this.merk, this.tahun);
    }

    public String getDetailLengkap() {
        String tgl = (tanggalMasuk != null) ? tanggalMasuk.toString() : "-";
        String status = tersedia ? "Tersedia untuk servis" : "Dalam perbaikan / Nonaktif";
        return getInfoTeks()
                + "\nKategori     : " + getKategori()
                + "\nTanggal Masuk: " + tgl
                + "\nStatus       : " + status
                + "\nCatatan      : " + getCatatan();
    }

    public abstract void caraServis();
    public abstract void hitungBiayaPajak();
}