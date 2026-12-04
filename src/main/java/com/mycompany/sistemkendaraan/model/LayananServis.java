package com.mycompany.sistemkendaraan.model;

import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;

public class LayananServis {
    public static final String FILE_LOG_SERVIS = "log_servis.txt";

    public static void prosesBookingServis(Pemilik pemilik, Kendaraan kendaraan) {
        prosesBookingServisGUI(pemilik, kendaraan, LocalDate.now());
    }

    public static String prosesBookingServisGUI(Pemilik pemilik, Kendaraan kendaraan, LocalDate tanggalServis) {
        StringBuilder struk = new StringBuilder();
        struk.append("Pemilik : ").append(pemilik.getNama())
                .append(" (NIK: ").append(pemilik.getNik()).append(")\n");
        struk.append("Unit    : ").append(kendaraan.getMerk())
                .append(" [").append(kendaraan.getPlatNomor()).append("]\n");
        struk.append("Tanggal : ").append(tanggalServis).append("\n");
        struk.append("Status  : Jadwal servis berhasil dicatat di sistem.\n");

        if (kendaraan instanceof DapatDiAsuransikan) {
            struk.append("Catatan : Unit mendukung klaim asuransi bila diperlukan.");
        } else {
            struk.append("Catatan : Servis rutin standar bengkel.");
        }

        try (FileWriter pipaTulis = new FileWriter(FILE_LOG_SERVIS, true)) {
            String logEntry = "[" + tanggalServis + "] Pemilik: " + pemilik.getNama()
                    + " (" + pemilik.getNik() + ") | Unit: " + kendaraan.getMerk()
                    + " (" + kendaraan.getPlatNomor() + ")\n";
            pipaTulis.write(logEntry);
        } catch (IOException e) {
            struk.append("\n[Peringatan Log] Gagal menulis ").append(FILE_LOG_SERVIS).append(": ").append(e.getMessage());
        }

        return struk.toString();
    }
}