package com.mycompany.sistemkendaraan;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;

public class DashboardKendaraanController {

    private Garasi garasiUtama;
    private Runnable onLogoutCallback;
    private final List<Integer> indeksTampil = new ArrayList<>();

    @FXML private Label lblJudulGarasi;
    @FXML private Label lblPetugasAktif;
    @FXML private Label lblStatusBar;
    @FXML private Label lblStatistik;

    @FXML private ToggleGroup tgTipeKendaraan;
    @FXML private RadioButton rbMobil;
    @FXML private RadioButton rbMotor;

    @FXML private TextField tfPlat;
    @FXML private Label lblErrorPlat;
    @FXML private TextField tfMerk;
    @FXML private Label lblErrorMerk;
    @FXML private ComboBox<String> cbKategori;
    @FXML private Label lblErrorKategori;
    @FXML private TextField tfTahun;
    @FXML private Label lblErrorTahun;
    @FXML private DatePicker dpTanggalMasuk;
    @FXML private Label lblErrorTanggal;
    @FXML private Label lblKhusus;
    @FXML private TextField tfKhusus;
    @FXML private Label lblErrorKhusus;
    @FXML private TextArea taCatatan;
    @FXML private CheckBox chkTersedia;

    @FXML private TextField tfCariKendaraan;
    @FXML private ListView<String> lvKendaraan;

    @FXML private TextField tfNik;
    @FXML private Label lblErrorNik;
    @FXML private TextField tfNamaPemilik;
    @FXML private Label lblErrorNamaPemilik;
    @FXML private TextField tfEmail;
    @FXML private Label lblErrorEmail;
    @FXML private CheckBox chkSetujuPemilik;
    @FXML private Label lblErrorSetujuPemilik;
    @FXML private ListView<String> lvPemilik;

    @FXML private TextField tfNikServis;
    @FXML private ComboBox<String> cbPilihKendaraan;
    @FXML private DatePicker dpTanggalServis;
    @FXML private TextArea taLogServis;

    @FXML
    public void initialize() {
        cbKategori.getItems().addAll("Harian", "Niaga", "Sport", "Keluarga", "Umum");
        dpTanggalMasuk.setValue(LocalDate.now());
        dpTanggalServis.setValue(LocalDate.now());
    }

    public void initData(Garasi garasi, String namaPetugas, Runnable onLogout) {
        this.garasiUtama = garasi;
        this.onLogoutCallback = onLogout;
        lblJudulGarasi.setText(garasiUtama.getNamaGarasi().toUpperCase());
        lblPetugasAktif.setText("Petugas: " + namaPetugas);
        refreshSemuaTampilan();
    }

    @FXML
    private void handlePilihTipe(ActionEvent event) {
        if (rbMobil.isSelected()) {
            lblKhusus.setText("Jumlah Pintu:");
            tfKhusus.setPromptText("Contoh: 4");
        } else {
            lblKhusus.setText("Kapasitas CC:");
            tfKhusus.setPromptText("Contoh: 150");
        }
        lblErrorKhusus.setText("");
        tfKhusus.setStyle("");
    }

    @FXML
    private void handleAksiKendaraan(ActionEvent event) {
        Button sumber = (Button) event.getSource();
        if ("btnTambahKendaraan".equals(sumber.getId())) {
            prosesTambahKendaraan();
        } else if ("btnResetKendaraan".equals(sumber.getId())) {
            resetFormKendaraan();
            lblStatusBar.setText("Form kendaraan dibersihkan.");
        }
    }

    @FXML
    private void handleKeyFormKendaraan(KeyEvent event) {
        if (event.getCode() == KeyCode.ENTER) {
            prosesTambahKendaraan();
        }
    }

    private void prosesTambahKendaraan() {
        bersihkanErrorKendaraan();
        boolean isValid = true;

        String plat = tfPlat.getText().trim();
        String merk = tfMerk.getText().trim();
        String kategori = cbKategori.getValue();
        String teksTahun = tfTahun.getText().trim();
        LocalDate tanggalMasuk = dpTanggalMasuk.getValue();
        String teksKhusus = tfKhusus.getText().trim();

        if (plat.isEmpty()) {
            setErrorField(tfPlat, lblErrorPlat, "Plat nomor wajib diisi.");
            isValid = false;
        } else if (plat.length() < 3) {
            setErrorField(tfPlat, lblErrorPlat, "Plat nomor minimal 3 karakter.");
            isValid = false;
        }

        if (merk.isEmpty()) {
            setErrorField(tfMerk, lblErrorMerk, "Merk kendaraan wajib diisi.");
            isValid = false;
        } else if (merk.length() < 2) {
            setErrorField(tfMerk, lblErrorMerk, "Merk minimal 2 karakter.");
            isValid = false;
        }

        if (kategori == null) {
            cbKategori.setStyle("-fx-border-color: #dc2626;");
            lblErrorKategori.setText("Pilih kategori kendaraan.");
            isValid = false;
        }

        if (tanggalMasuk == null) {
            dpTanggalMasuk.setStyle("-fx-border-color: #dc2626;");
            lblErrorTanggal.setText("Tanggal masuk wajib dipilih.");
            isValid = false;
        } else if (tanggalMasuk.isAfter(LocalDate.now())) {
            dpTanggalMasuk.setStyle("-fx-border-color: #dc2626;");
            lblErrorTanggal.setText("Tanggal masuk tidak boleh melebihi hari ini.");
            isValid = false;
        }

        if (teksTahun.isEmpty()) {
            setErrorField(tfTahun, lblErrorTahun, "Tahun wajib diisi.");
            isValid = false;
        }

        if (teksKhusus.isEmpty()) {
            setErrorField(tfKhusus, lblErrorKhusus, "Kolom ini wajib diisi.");
            isValid = false;
        }

        if (!isValid) {
            DialogHelper.tampilkanAlert(
                    AlertType.WARNING,
                    "Validasi Gagal",
                    "Data Kendaraan Belum Lengkap",
                    "Periksa kembali kolom yang ditandai warna merah sebelum menyimpan."
            );
            return;
        }

        try {
            int tahun = Integer.parseInt(teksTahun);
            Kendaraan unitBaru;

            if (rbMobil.isSelected()) {
                int pintu = Integer.parseInt(teksKhusus);
                unitBaru = new Mobil(plat, merk, tahun, pintu);
            } else {
                int cc = Integer.parseInt(teksKhusus);
                unitBaru = new Motor(plat, merk, tahun, cc);
            }

            unitBaru.setKategori(kategori);
            unitBaru.setTanggalMasuk(tanggalMasuk);
            unitBaru.setCatatan(taCatatan.getText().trim());
            unitBaru.setTersedia(chkTersedia.isSelected());

            garasiUtama.tambahKendaraan(unitBaru);
            resetFormKendaraan();
            refreshSemuaTampilan();
            lblStatusBar.setText("Kendaraan \"" + plat + "\" berhasil ditambahkan.");
            DialogHelper.tampilkanAlert(
                    AlertType.INFORMATION,
                    "Berhasil",
                    "Kendaraan berhasil ditambahkan ke " + garasiUtama.getNamaGarasi() + "."
            );
        } catch (NumberFormatException e) {
            setErrorField(tfTahun, lblErrorTahun, "Pastikan tahun & nilai numerik berupa angka bulat.");
            DialogHelper.tampilkanAlert(
                    AlertType.ERROR,
                    "Kesalahan Tipe Data",
                    "NumberFormatException Terdeteksi",
                    "Kolom Tahun / Jumlah Pintu / CC hanya boleh diisi angka bulat."
            );
        } catch (IllegalArgumentException e) {
            setErrorField(tfTahun, lblErrorTahun, e.getMessage());
            DialogHelper.tampilkanAlert(
                    AlertType.ERROR,
                    "Aturan Bisnis Dilanggar",
                    "Nilai Di Luar Rentang",
                    e.getMessage()
            );
        } catch (Exception e) {
            DialogHelper.tampilkanAlert(
                    AlertType.ERROR,
                    "Kesalahan Sistem",
                    "Gagal Menambahkan Kendaraan",
                    e.getMessage()
            );
            e.printStackTrace();
        }
    }

    @FXML
    private void handleLiveSearch(KeyEvent event) {
        muatListKendaraan(tfCariKendaraan.getText());
        lblStatusBar.setText("Filter aktif: \"" + tfCariKendaraan.getText() + "\"");
    }

    @FXML
    private void handleKlikDaftarKendaraan(MouseEvent event) {
        int idxList = lvKendaraan.getSelectionModel().getSelectedIndex();
        if (idxList < 0 || idxList >= indeksTampil.size()) {
            return;
        }

        Kendaraan terpilih = garasiUtama.getKendaraanInt(indeksTampil.get(idxList));
        if (event.getButton() == MouseButton.PRIMARY && event.getClickCount() == 2) {
            DialogHelper.tampilkanAlert(
                    AlertType.INFORMATION,
                    "Detail Kendaraan",
                    terpilih.getPlatNomor(),
                    terpilih.getDetailLengkap()
            );
        } else if (event.getButton() == MouseButton.SECONDARY) {
            lblStatusBar.setText(String.format(
                    "Klik kanan pada '%s' di koordinat (%.0f, %.0f).",
                    terpilih.getPlatNomor(), event.getX(), event.getY()
            ));
        }
    }

    @FXML
    private void handleCariExact(ActionEvent event) {
        Optional<String> hasil = DialogHelper.tampilkanInputTeks(
                "Cari Kendaraan",
                "Pencarian Plat Nomor atau Merk",
                "Masukkan plat nomor atau merk:",
                ""
        );

        hasil.ifPresent(kata -> {
            if (kata.trim().isEmpty()) {
                DialogHelper.tampilkanAlert(AlertType.WARNING, "Input Kosong", "Kata kunci pencarian tidak boleh kosong.");
                return;
            }
            try {
                Kendaraan ditemukan = garasiUtama.cariKendaraanObjek(kata);
                DialogHelper.tampilkanAlert(
                        AlertType.INFORMATION,
                        "Kendaraan Ditemukan",
                        ditemukan.getPlatNomor(),
                        ditemukan.getDetailLengkap()
                );
            } catch (KendaraanTidakDitemukanException e) {
                DialogHelper.tampilkanAlert(
                        AlertType.WARNING,
                        "Tidak Ditemukan",
                        "Custom Exception Tertangkap",
                        e.getMessage()
                );
            }
        });
    }

    @FXML
    private void handleBeriPrioritas(ActionEvent event) {
        try {
            int idxList = lvKendaraan.getSelectionModel().getSelectedIndex();
            if (idxList < 0) {
                throw new NullPointerException("Pilih terlebih dahulu satu unit kendaraan pada daftar.");
            }
            Kendaraan terpilih = garasiUtama.getKendaraanInt(indeksTampil.get(idxList));

            List<String> opsiPrioritas = List.of("Normal", "Prioritas Servis", "VIP");
            Optional<String> pilihan = DialogHelper.tampilkanPilihan(
                    "Set Prioritas Unit",
                    "Status untuk: " + terpilih.getPlatNomor(),
                    "Pilih tingkat prioritas:",
                    "Normal",
                    opsiPrioritas
            );

            pilihan.ifPresent(statusBaru -> {
                terpilih.setCatatan("Prioritas: " + statusBaru);
                lblStatusBar.setText("Prioritas \"" + terpilih.getPlatNomor() + "\" diatur ke " + statusBaru + ".");
                DialogHelper.tampilkanAlert(
                        AlertType.INFORMATION,
                        "Prioritas Diperbarui",
                        "Unit " + terpilih.getPlatNomor() + " kini berstatus " + statusBaru + "."
                );
            });
        } catch (NullPointerException e) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Belum Ada Pilihan", e.getMessage());
        }
    }

    @FXML
    private void handleHapusKendaraan(ActionEvent event) {
        int idxList = lvKendaraan.getSelectionModel().getSelectedIndex();
        if (idxList < 0) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Belum Dipilih", "Pilih kendaraan yang ingin dihapus terlebih dahulu.");
            return;
        }

        int idxAsli = indeksTampil.get(idxList);
        Kendaraan target = garasiUtama.getKendaraanInt(idxAsli);

        boolean setuju = DialogHelper.tampilkanKonfirmasi(
                "Konfirmasi Penghapusan",
                "Hapus Kendaraan: " + target.getPlatNomor(),
                "Apakah Anda yakin ingin menghapus data kendaraan ini?"
        );

        if (setuju) {
            garasiUtama.hapusKendaraan(idxAsli);
            refreshSemuaTampilan();
            lblStatusBar.setText("Kendaraan \"" + target.getPlatNomor() + "\" telah dihapus.");
            DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Terhapus", "Data kendaraan berhasil dihapus.");
        }
    }

    @FXML
    private void handleAksiPemilik(ActionEvent event) {
        Button sumber = (Button) event.getSource();
        if ("btnResetPemilik".equals(sumber.getId())) {
            resetFormPemilik();
            return;
        }

        bersihkanErrorPemilik();
        boolean isValid = true;

        String nik = tfNik.getText().trim();
        String nama = tfNamaPemilik.getText().trim();
        String email = tfEmail.getText().trim();

        if (nik.isEmpty()) {
            setErrorField(tfNik, lblErrorNik, "NIK wajib diisi.");
            isValid = false;
        } else if (!nik.matches("\\d{16}")) {
            setErrorField(tfNik, lblErrorNik, "NIK harus terdiri dari tepat 16 digit angka.");
            isValid = false;
        } else if (garasiUtama.isNikTerdaftar(nik)) {
            setErrorField(tfNik, lblErrorNik, "NIK " + nik + " sudah terdaftar.");
            isValid = false;
        }

        if (nama.isEmpty()) {
            setErrorField(tfNamaPemilik, lblErrorNamaPemilik, "Nama lengkap wajib diisi.");
            isValid = false;
        } else if (nama.length() < 3) {
            setErrorField(tfNamaPemilik, lblErrorNamaPemilik, "Nama minimal 3 karakter.");
            isValid = false;
        }

        if (!email.matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$")) {
            setErrorField(tfEmail, lblErrorEmail, "Format email tidak valid (cth: nama@domain.com).");
            isValid = false;
        }

        if (!chkSetujuPemilik.isSelected()) {
            lblErrorSetujuPemilik.setText("Wajib menyetujui ketentuan data pemilik.");
            isValid = false;
        }

        if (!isValid) {
            DialogHelper.tampilkanAlert(
                    AlertType.WARNING,
                    "Validasi Pemilik Gagal",
                    "Periksa kembali kolom NIK, Nama, Email, dan centang persetujuan."
            );
            return;
        }

        garasiUtama.tambahPemilik(nik, new Pemilik(nik, nama, email));
        resetFormPemilik();
        refreshSemuaTampilan();
        lblStatusBar.setText("Pemilik terdaftar: " + nama + " (" + nik + ")");
        DialogHelper.tampilkanAlert(
                AlertType.INFORMATION,
                "Pendaftaran Sukses",
                "Pemilik " + nama + " berhasil didaftarkan ke sistem."
        );
    }

    @FXML
    private void handleProsesServis(ActionEvent event) {
        String nik = tfNikServis.getText().trim();
        int idxKendaraan = cbPilihKendaraan.getSelectionModel().getSelectedIndex();
        LocalDate tglServis = dpTanggalServis.getValue();

        if (nik.isEmpty() || idxKendaraan < 0 || tglServis == null) {
            DialogHelper.tampilkanAlert(
                    AlertType.WARNING,
                    "Form Belum Lengkap",
                    "Lengkapi NIK pemilik, pilihan kendaraan, dan tanggal servis."
            );
            return;
        }

        Pemilik pemesan = garasiUtama.getPemilik(nik);
        if (pemesan == null) {
            DialogHelper.tampilkanAlert(
                    AlertType.ERROR,
                    "Pemilik Tidak Ditemukan",
                    "NIK \"" + nik + "\" belum terdaftar. Daftarkan di tab Manajemen Pemilik terlebih dahulu."
            );
            return;
        }

        Kendaraan unit = garasiUtama.getKendaraanInt(idxKendaraan);
        String struk = LayananServis.prosesBookingServisGUI(pemesan, unit, tglServis);
        taLogServis.setText(garasiUtama.bacaLogServisTeks());
        lblStatusBar.setText("Booking servis dicatat untuk " + pemesan.getNama() + ".");
        DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Struk Booking Servis", "Transaksi Berhasil", struk);
    }

    @FXML
    private void handleMuatLog(ActionEvent event) {
        taLogServis.setText(garasiUtama.bacaLogServisTeks());
        lblStatusBar.setText("File log_servis.txt berhasil dimuat ulang.");
    }

    @FXML
    private void handleUbahNamaGarasi(ActionEvent event) {
        Optional<String> hasil = DialogHelper.tampilkanInputTeks(
                "Ubah Nama Garasi",
                "Pembaruan Identitas Sistem",
                "Masukkan nama garasi baru:",
                garasiUtama.getNamaGarasi()
        );

        hasil.ifPresent(namaBaru -> {
            if (namaBaru.trim().length() < 3) {
                DialogHelper.tampilkanAlert(AlertType.WARNING, "Nama Terlalu Pendek", "Nama garasi minimal 3 karakter.");
                return;
            }
            garasiUtama.setNamaGarasi(namaBaru.trim());
            lblJudulGarasi.setText(garasiUtama.getNamaGarasi().toUpperCase());
            lblStatusBar.setText("Nama garasi diubah menjadi: " + namaBaru.trim());
        });
    }

    @FXML
    public void handleSimpanData() {
        garasiUtama.simpanDataKeFile();
        lblStatusBar.setText("Data kendaraan & pemilik berhasil disimpan ke data_garasi.dat.");
        DialogHelper.tampilkanAlert(
                AlertType.INFORMATION,
                "Penyimpanan Berhasil",
                "Seluruh data kendaraan dan pemilik telah diserialisasi ke data_garasi.dat."
        );
    }

    @FXML
    private void handleLogout(ActionEvent event) {
        boolean setuju = DialogHelper.tampilkanKonfirmasi(
                "Konfirmasi Logout",
                "Keluar dari Dashboard",
                "Data akan disimpan otomatis sebelum kembali ke halaman Login. Lanjutkan?"
        );
        if (setuju && onLogoutCallback != null) {
            garasiUtama.simpanDataKeFile();
            onLogoutCallback.run();
        }
    }

    private void refreshSemuaTampilan() {
        muatListKendaraan(tfCariKendaraan.getText());

        lvPemilik.getItems().clear();
        for (Pemilik p : garasiUtama.getDaftarPemilik()) {
            lvPemilik.getItems().add(p.getNik() + " - " + p.getNama() + " (" + p.getEmail() + ")");
        }

        cbPilihKendaraan.getItems().clear();
        for (Kendaraan k : garasiUtama.getDaftarKendaraan()) {
            cbPilihKendaraan.getItems().add(k.getPlatNomor() + " - " + k.getMerk() + " [" + k.getKategori() + "]");
        }

        taLogServis.setText(garasiUtama.bacaLogServisTeks());
        lblStatistik.setText("Kendaraan: " + garasiUtama.getJumlahKendaraan()
                + " | Pemilik: " + garasiUtama.getJumlahPemilik());
    }

    private void muatListKendaraan(String filter) {
        lvKendaraan.getItems().clear();
        indeksTampil.clear();

        String kunci = (filter == null) ? "" : filter.trim().toLowerCase();
        ArrayList<Kendaraan> semua = garasiUtama.getDaftarKendaraan();

        for (int i = 0; i < semua.size(); i++) {
            Kendaraan k = semua.get(i);
            if (kunci.isEmpty()
                    || k.getPlatNomor().toLowerCase().contains(kunci)
                    || k.getMerk().toLowerCase().contains(kunci)) {
                lvKendaraan.getItems().add((indeksTampil.size() + 1) + ". "
                        + k.getInfoTeks() + " [" + k.getKategori() + "]");
                indeksTampil.add(i);
            }
        }
    }

    private void setErrorField(TextField field, Label labelError, String pesan) {
        field.setStyle("-fx-border-color: #dc2626;");
        labelError.setText(pesan);
    }

    private void bersihkanErrorKendaraan() {
        tfPlat.setStyle("");
        lblErrorPlat.setText("");
        tfMerk.setStyle("");
        lblErrorMerk.setText("");
        cbKategori.setStyle("");
        lblErrorKategori.setText("");
        tfTahun.setStyle("");
        lblErrorTahun.setText("");
        dpTanggalMasuk.setStyle("");
        lblErrorTanggal.setText("");
        tfKhusus.setStyle("");
        lblErrorKhusus.setText("");
    }

    private void resetFormKendaraan() {
        bersihkanErrorKendaraan();
        rbMobil.setSelected(true);
        lblKhusus.setText("Jumlah Pintu:");
        tfKhusus.setPromptText("Contoh: 4");
        tfPlat.clear();
        tfMerk.clear();
        cbKategori.getSelectionModel().clearSelection();
        tfTahun.clear();
        dpTanggalMasuk.setValue(LocalDate.now());
        tfKhusus.clear();
        taCatatan.clear();
        chkTersedia.setSelected(true);
    }

    private void bersihkanErrorPemilik() {
        tfNik.setStyle("");
        lblErrorNik.setText("");
        tfNamaPemilik.setStyle("");
        lblErrorNamaPemilik.setText("");
        tfEmail.setStyle("");
        lblErrorEmail.setText("");
        lblErrorSetujuPemilik.setText("");
    }

    private void resetFormPemilik() {
        bersihkanErrorPemilik();
        tfNik.clear();
        tfNamaPemilik.clear();
        tfEmail.clear();
        chkSetujuPemilik.setSelected(false);
    }
}