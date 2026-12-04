package com.mycompany.sistemkendaraan.model;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Scanner;

public class GarasiModel {
    private static final String FILE_DATABASE = "data_garasi.dat";

    private String namaGarasi;
    private RuangPenyimpanan ruangInternal;
    private ArrayList<Kendaraan> daftarKendaraan;
    private HashMap<String, Pemilik> dataPemilik;

    public GarasiModel(String namaGarasi) {
        this.namaGarasi = namaGarasi;
        this.ruangInternal = new RuangPenyimpanan("Area Parkir Utama", 15);
        this.daftarKendaraan = new ArrayList<>();
        this.dataPemilik = new HashMap<>();
    }

    public void bukaGarasi() {
        System.out.println("\n*** Menginisialisasi sistem " + namaGarasi + " ***");
        ruangInternal.infoRuang();
    }

    public String getNamaGarasi() {
        return this.namaGarasi;
    }

    public void setNamaGarasi(String namaGarasi) throws IOException {
        if (namaGarasi == null || namaGarasi.trim().length() < 3) {
            throw new IllegalArgumentException("Nama garasi minimal 3 karakter.");
        }
        this.namaGarasi = namaGarasi.trim();
        simpanKeFile();
    }

    public boolean isNikTerdaftar(String nik) {
        return dataPemilik.containsKey(nik);
    }

    public Pemilik getPemilik(String nik) {
        return dataPemilik.get(nik);
    }

    public List<Kendaraan> getDaftarKendaraan() {
        return Collections.unmodifiableList(this.daftarKendaraan);
    }

    public List<Pemilik> getDaftarPemilik() {
        return Collections.unmodifiableList(new ArrayList<>(this.dataPemilik.values()));
    }

    public int getJumlahPemilik() {
        return this.dataPemilik.size();
    }

    public int getJumlahKendaraan() {
        return this.daftarKendaraan.size();
    }

    public Kendaraan getKendaraanInt(int index) {
        return this.daftarKendaraan.get(index);
    }

    public void tambahKendaraan(Kendaraan k) throws IOException {
        if (k == null) {
            throw new IllegalArgumentException("Objek kendaraan tidak boleh null.");
        }
        for (Kendaraan existing : daftarKendaraan) {
            if (existing.getPlatNomor().equalsIgnoreCase(k.getPlatNomor())) {
                throw new IllegalArgumentException("Plat nomor '" + k.getPlatNomor() + "' sudah terdaftar!");
            }
        }
        daftarKendaraan.add(k);
        Kendaraan.totalKendaraan = daftarKendaraan.size();
        simpanKeFile();
    }

    public void hapusKendaraan(int index) throws IOException {
        if (index < 0 || index >= daftarKendaraan.size()) {
            throw new IndexOutOfBoundsException("Indeks kendaraan tidak valid.");
        }
        daftarKendaraan.remove(index);
        Kendaraan.totalKendaraan = daftarKendaraan.size();
        simpanKeFile();
    }

    public void perbaruiCatatanKendaraan(int index, String catatanBaru) throws IOException {
        if (index < 0 || index >= daftarKendaraan.size()) {
            throw new IndexOutOfBoundsException("Indeks kendaraan tidak valid.");
        }
        daftarKendaraan.get(index).setCatatan(catatanBaru);
        simpanKeFile();
    }

    public Kendaraan cariKendaraanObjek(String platOrMerk) throws KendaraanTidakDitemukanException {
        if (platOrMerk == null || platOrMerk.trim().isEmpty()) {
            throw new KendaraanTidakDitemukanException("Kata kunci pencarian kosong.");
        }
        String key = platOrMerk.trim();
        for (Kendaraan k : daftarKendaraan) {
            if (k.getPlatNomor().equalsIgnoreCase(key) || k.getMerk().equalsIgnoreCase(key)) {
                return k;
            }
        }
        throw new KendaraanTidakDitemukanException(
                "Kendaraan '" + key + "' tidak terdaftar di sistem."
        );
    }

    public void tambahPemilik(Pemilik p) throws IOException {
        if (p == null) {
            throw new IllegalArgumentException("Data pemilik tidak boleh null.");
        }
        if (dataPemilik.containsKey(p.getNik())) {
            throw new IllegalArgumentException("NIK '" + p.getNik() + "' sudah terdaftar.");
        }
        dataPemilik.put(p.getNik(), p);
        simpanKeFile();
    }

    public void simpanKeFile() throws IOException {
        try (FileOutputStream fileKeluar = new FileOutputStream(FILE_DATABASE);
             ObjectOutputStream mesinPembeku = new ObjectOutputStream(fileKeluar)) {
            mesinPembeku.writeObject(this.namaGarasi);
            mesinPembeku.writeObject(this.daftarKendaraan);
            mesinPembeku.writeObject(this.dataPemilik);
        }
    }

    @SuppressWarnings("unchecked")
    public void muatDariFile() throws IOException, ClassNotFoundException {
        File cekFile = new File(FILE_DATABASE);
        if (!cekFile.exists()) {
            return;
        }
        try (FileInputStream fileMasuk = new FileInputStream(cekFile);
             ObjectInputStream mesinPembangkit = new ObjectInputStream(fileMasuk)) {
            Object firstObj = mesinPembangkit.readObject();
            if (firstObj instanceof String) {
                this.namaGarasi = (String) firstObj;
                this.daftarKendaraan = (ArrayList<Kendaraan>) mesinPembangkit.readObject();
            } else {
                this.daftarKendaraan = (ArrayList<Kendaraan>) firstObj;
            }
            this.dataPemilik = (HashMap<String, Pemilik>) mesinPembangkit.readObject();
            Kendaraan.totalKendaraan = this.daftarKendaraan.size();
        }
    }

    public String bacaLogServisTeks() {
        File fileLog = new File(LayananServis.FILE_LOG_SERVIS);
        if (!fileLog.exists()) {
            return "Belum ada catatan transaksi pada " + LayananServis.FILE_LOG_SERVIS + ".";
        }
        StringBuilder sb = new StringBuilder();
        try (Scanner mesinBaca = new Scanner(fileLog)) {
            while (mesinBaca.hasNextLine()) {
                sb.append(mesinBaca.nextLine()).append("\n");
            }
        } catch (FileNotFoundException e) {
            return "Gagal membaca file log: " + e.getMessage();
        }
        return sb.toString();
    }
}