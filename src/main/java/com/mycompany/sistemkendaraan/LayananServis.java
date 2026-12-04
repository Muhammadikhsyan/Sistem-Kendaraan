package com.mycompany.sistemkendaraan;

import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;

public class LayananServis {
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

        System.out.println("\n=== STRUK BUKTI BOOKING SERVIS ===");
        System.out.println(struk);
        kendaraan.caraServis();
        System.out.println("=================================");

        try (FileWriter pipaTulis = new FileWriter("log_servis.txt", true)) {
            String logEntry = "[" + tanggalServis + "] Pemilik: " + pemilik.getNama()
                    + " (" + pemilik.getNik() + ") | Unit: " + kendaraan.getMerk()
                    + " (" + kendaraan.getPlatNomor() + ")\n";
            pipaTulis.write(logEntry);
        } catch (IOException e) {
            struk.append("\n[Peringatan Log] Gagal menulis log_servis.txt: ").append(e.getMessage());
        }

        return struk.toString();
    }
}