package com.mycompany.sistemkendaraan;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class SistemKendaraanGUI extends Application {

    private Garasi garasiUtama;

    private Stage primaryStage;
    private Scene sceneLogin;
    private Scene sceneDashboard;

    private Label lblPetugasAktif;
    private Label lblStatistik;
    private Label lblStatusBar;
    private TextArea taDaftarKendaraan;
    private TextField tfCari;

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;

        garasiUtama = new Garasi("Garasi Pusat Unila");
        garasiUtama.bukaGarasi();
        garasiUtama.muatDataDariFile();

        sceneLogin = buatSceneLogin();
        sceneDashboard = buatSceneDashboard();

        primaryStage.setTitle("Sistem Manajemen Kendaraan - Login Petugas");
        primaryStage.setScene(sceneLogin);
        primaryStage.setResizable(false);
        primaryStage.setMinWidth(420);
        primaryStage.setMinHeight(320);
        primaryStage.centerOnScreen();

        primaryStage.setOnCloseRequest(event -> {
            garasiUtama.simpanDataKeFile();
            System.out.println("Aplikasi ditutup. Data otomatis tersimpan.");
        });

        primaryStage.show();
    }

    private Scene buatSceneLogin() {
        VBox rootLogin = new VBox(15);
        rootLogin.setPadding(new Insets(25));
        rootLogin.setAlignment(Pos.CENTER);
        rootLogin.setStyle("-fx-background-color: #f4f6f9;");

        Label lblJudul = new Label("SISTEM MANAJEMEN KENDARAAN");
        lblJudul.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #1f3a5f;");

        Label lblSubjudul = new Label("Login menggunakan akun petugas (admin / 1234)");
        lblSubjudul.setStyle("-fx-font-size: 12px; -fx-text-fill: #555555;");

        GridPane gridForm = new GridPane();
        gridForm.setHgap(10);
        gridForm.setVgap(10);
        gridForm.setAlignment(Pos.CENTER);

        Label lblUser = new Label("Username:");
        TextField tfUsername = new TextField();
        tfUsername.setPromptText("Masukkan username...");
        tfUsername.setPrefWidth(210);

        Label lblPass = new Label("Password:");
        PasswordField pfPassword = new PasswordField();
        pfPassword.setPromptText("Masukkan password...");
        pfPassword.setPrefWidth(210);

        gridForm.add(lblUser, 0, 0);
        gridForm.add(tfUsername, 1, 0);
        gridForm.add(lblPass, 0, 1);
        gridForm.add(pfPassword, 1, 1);

        Label lblInfoLogin = new Label("Tips: Tekan Enter untuk masuk, atau ESC untuk reset form.");
        lblInfoLogin.setStyle("-fx-font-size: 11px; -fx-text-fill: #666666;");

        Button btnLogin = new Button("Masuk");
        btnLogin.setStyle("-fx-background-color: #2563eb; -fx-text-fill: white; -fx-font-weight: bold;");
        btnLogin.setPrefWidth(100);

        Button btnReset = new Button("Reset");
        btnReset.setStyle("-fx-background-color: #e2e8f0; -fx-text-fill: #1e293b;");
        btnReset.setPrefWidth(100);

        HBox boxTombol = new HBox(10, btnLogin, btnReset);
        boxTombol.setAlignment(Pos.CENTER);

        rootLogin.getChildren().addAll(lblJudul, lblSubjudul, gridForm, boxTombol, lblInfoLogin);
        Scene scene = new Scene(rootLogin, 440, 310);

        Runnable aksiLogin = () -> {
            String user = tfUsername.getText().trim();
            String pass = pfPassword.getText();

            if (user.equalsIgnoreCase("admin") && pass.equals("1234")) {
                lblPetugasAktif.setText("Petugas: " + user);
                perbaruiTampilanKendaraan();
                lblStatusBar.setText("Berhasil login sebagai " + user + ".");

                primaryStage.setTitle("Sistem Manajemen Kendaraan - Dashboard Utama");
                primaryStage.setScene(sceneDashboard);
                primaryStage.setResizable(true);
                primaryStage.setMinWidth(840);
                primaryStage.setMinHeight(560);
                primaryStage.centerOnScreen();

                tfUsername.clear();
                pfPassword.clear();
                lblInfoLogin.setText("Tips: Tekan Enter untuk masuk, atau ESC untuk reset form.");
                lblInfoLogin.setStyle("-fx-font-size: 11px; -fx-text-fill: #666666;");
            } else {
                lblInfoLogin.setText("Login gagal! Gunakan username 'admin' dan password '1234'.");
                lblInfoLogin.setStyle("-fx-font-size: 11px; -fx-text-fill: #dc2626;");
            }
        };

        btnLogin.setOnAction(event -> aksiLogin.run());
        pfPassword.setOnAction(event -> aksiLogin.run());
        btnReset.setOnAction(event -> {
            tfUsername.clear();
            pfPassword.clear();
            lblInfoLogin.setText("Form login telah dibersihkan.");
            lblInfoLogin.setStyle("-fx-font-size: 11px; -fx-text-fill: #666666;");
        });

        btnLogin.setOnMouseEntered(event ->
                btnLogin.setStyle("-fx-background-color: #1d4ed8; -fx-text-fill: white; -fx-font-weight: bold;"));
        btnLogin.setOnMouseExited(event ->
                btnLogin.setStyle("-fx-background-color: #2563eb; -fx-text-fill: white; -fx-font-weight: bold;"));

        scene.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ESCAPE) {
                tfUsername.clear();
                pfPassword.clear();
                lblInfoLogin.setText("Shortcut [ESC] ditekan: Form direset.");
                lblInfoLogin.setStyle("-fx-font-size: 11px; -fx-text-fill: #0284c7;");
            }
        });

        return scene;
    }

    private Scene buatSceneDashboard() {
        BorderPane rootDashboard = new BorderPane();

        HBox navbar = new HBox(15);
        navbar.setPadding(new Insets(12, 20, 12, 20));
        navbar.setAlignment(Pos.CENTER_LEFT);
        navbar.setStyle("-fx-background-color: #1f3a5f;");

        Label lblAppTitle = new Label("SISTEM MANAJEMEN KENDARAAN");
        lblAppTitle.setStyle("-fx-text-fill: white; -fx-font-size: 16px; -fx-font-weight: bold;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        lblPetugasAktif = new Label("Petugas: -");
        lblPetugasAktif.setStyle("-fx-text-fill: #e2e8f0; -fx-font-size: 13px;");

        Button btnLogout = new Button("Logout");
        btnLogout.setStyle("-fx-background-color: #ef4444; -fx-text-fill: white; -fx-font-weight: bold;");

        navbar.getChildren().addAll(lblAppTitle, spacer, lblPetugasAktif, btnLogout);
        rootDashboard.setTop(navbar);

        VBox sidebar = new VBox(12);
        sidebar.setPadding(new Insets(15));
        sidebar.setPrefWidth(220);
        sidebar.setStyle("-fx-background-color: #e9eef5; -fx-border-color: #cbd5e1; -fx-border-width: 0 1 0 0;");

        Label lblMenu = new Label("PANEL KONTROL");
        lblMenu.setStyle("-fx-font-weight: bold; -fx-text-fill: #1f3a5f;");

        lblStatistik = new Label();
        lblStatistik.setStyle("-fx-font-size: 12px; -fx-text-fill: #334155;");

        Button btnSimpanFile = new Button("Simpan Data (.dat)");
        btnSimpanFile.setMaxWidth(Double.MAX_VALUE);

        Button btnRefresh = new Button("Muat Ulang Daftar");
        btnRefresh.setMaxWidth(Double.MAX_VALUE);

        Label lblHintMouse = new Label("Tip: Klik ganda area daftar kendaraan untuk refresh cepat.");
        lblHintMouse.setWrapText(true);
        lblHintMouse.setStyle("-fx-font-size: 11px; -fx-text-fill: #64748b;");

        sidebar.getChildren().addAll(lblMenu, lblStatistik, btnSimpanFile, btnRefresh, lblHintMouse);
        rootDashboard.setLeft(sidebar);

        VBox kontenUtama = new VBox(12);
        kontenUtama.setPadding(new Insets(15));

        Label lblFormHeader = new Label("Tambah Kendaraan Baru");
        lblFormHeader.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #1f3a5f;");

        GridPane gridKendaraan = new GridPane();
        gridKendaraan.setHgap(10);
        gridKendaraan.setVgap(8);

        ComboBox<String> cbTipe = new ComboBox<>();
        cbTipe.getItems().addAll("Mobil", "Motor");
        cbTipe.setValue("Mobil");
        cbTipe.setPrefWidth(220);

        TextField tfPlat = new TextField();
        tfPlat.setPromptText("Contoh: BE 1234 AB");
        tfPlat.setPrefWidth(220);

        TextField tfMerk = new TextField();
        tfMerk.setPromptText("Contoh: Toyota Avanza");

        TextField tfTahun = new TextField();
        tfTahun.setPromptText("Contoh: 2023");

        Label lblKhusus = new Label("Jumlah Pintu:");
        TextField tfKhusus = new TextField();
        tfKhusus.setPromptText("Contoh: 4");

        Button btnTambah = new Button("Tambah Kendaraan");
        btnTambah.setStyle("-fx-background-color: #16a34a; -fx-text-fill: white; -fx-font-weight: bold;");

        gridKendaraan.add(new Label("Tipe Kendaraan:"), 0, 0);
        gridKendaraan.add(cbTipe, 1, 0);
        gridKendaraan.add(new Label("Plat Nomor:"), 0, 1);
        gridKendaraan.add(tfPlat, 1, 1);
        gridKendaraan.add(new Label("Merk:"), 0, 2);
        gridKendaraan.add(tfMerk, 1, 2);
        gridKendaraan.add(new Label("Tahun Produksi:"), 0, 3);
        gridKendaraan.add(tfTahun, 1, 3);
        gridKendaraan.add(lblKhusus, 0, 4);
        gridKendaraan.add(tfKhusus, 1, 4);
        gridKendaraan.add(btnTambah, 1, 5);

        HBox barCari = new HBox(10);
        barCari.setAlignment(Pos.CENTER_LEFT);
        tfCari = new TextField();
        tfCari.setPromptText("Ketik plat nomor atau merk untuk Live Search...");
        HBox.setHgrow(tfCari, Priority.ALWAYS);
        barCari.getChildren().addAll(new Label("Cari Kendaraan:"), tfCari);

        taDaftarKendaraan = new TextArea();
        taDaftarKendaraan.setEditable(false);
        taDaftarKendaraan.setPrefRowCount(8);
        taDaftarKendaraan.setStyle("-fx-font-family: 'Monospaced'; -fx-font-size: 12px;");
        VBox.setVgrow(taDaftarKendaraan, Priority.ALWAYS);

        kontenUtama.getChildren().addAll(lblFormHeader, gridKendaraan, barCari, taDaftarKendaraan);
        rootDashboard.setCenter(kontenUtama);

        HBox statusBar = new HBox();
        statusBar.setPadding(new Insets(8, 15, 8, 15));
        statusBar.setStyle("-fx-background-color: #f1f5f9; -fx-border-color: #cbd5e1; -fx-border-width: 1 0 0 0;");

        lblStatusBar = new Label("Siap digunakan.");
        lblStatusBar.setStyle("-fx-font-size: 12px; -fx-text-fill: #334155;");
        statusBar.getChildren().add(lblStatusBar);
        rootDashboard.setBottom(statusBar);

        cbTipe.setOnAction(event -> {
            String tipe = cbTipe.getValue();
            if ("Mobil".equals(tipe)) {
                lblKhusus.setText("Jumlah Pintu:");
                tfKhusus.setPromptText("Contoh: 4");
            } else {
                lblKhusus.setText("Kapasitas CC:");
                tfKhusus.setPromptText("Contoh: 150");
            }
        });

        btnTambah.setOnAction(event -> {
            try {
                String tipe = cbTipe.getValue();
                String plat = tfPlat.getText().trim();
                String merk = tfMerk.getText().trim();
                String tahunStr = tfTahun.getText().trim();
                String khususStr = tfKhusus.getText().trim();

                if (plat.isEmpty() || merk.isEmpty() || tahunStr.isEmpty() || khususStr.isEmpty()) {
                    lblStatusBar.setText("Gagal: Semua kolom wajib diisi!");
                    return;
                }

                int tahun = Integer.parseInt(tahunStr);
                if ("Mobil".equals(tipe)) {
                    int pintu = Integer.parseInt(khususStr);
                    garasiUtama.tambahKendaraan(new Mobil(plat, merk, tahun, pintu));
                } else {
                    int cc = Integer.parseInt(khususStr);
                    garasiUtama.tambahKendaraan(new Motor(plat, merk, tahun, cc));
                }

                tfPlat.clear();
                tfMerk.clear();
                tfTahun.clear();
                tfKhusus.clear();
                perbaruiTampilanKendaraan();
                lblStatusBar.setText("Sukses: Kendaraan \"" + plat + "\" berhasil ditambahkan.");
            } catch (NumberFormatException e) {
                lblStatusBar.setText("Error: Tahun, jumlah pintu, atau kapasitas CC harus berupa angka!");
            } catch (Exception e) {
                lblStatusBar.setText("Error: " + e.getMessage());
            }
        });

        btnSimpanFile.setOnAction(event -> {
            garasiUtama.simpanDataKeFile();
            lblStatusBar.setText("Data kendaraan & pemilik berhasil disimpan ke data_garasi.dat.");
        });

        btnRefresh.setOnAction(event -> {
            tfCari.clear();
            perbaruiTampilanKendaraan();
            lblStatusBar.setText("Daftar kendaraan berhasil dimuat ulang.");
        });

        btnLogout.setOnAction(event -> {
            garasiUtama.simpanDataKeFile();
            primaryStage.setTitle("Sistem Manajemen Kendaraan - Login Petugas");
            primaryStage.setScene(sceneLogin);
            primaryStage.setResizable(false);
            primaryStage.setMinWidth(420);
            primaryStage.setMinHeight(320);
            primaryStage.setWidth(440);
            primaryStage.setHeight(310);
            primaryStage.centerOnScreen();
        });

        tfCari.setOnKeyReleased(event -> {
            String kataKunci = tfCari.getText();
            taDaftarKendaraan.setText(garasiUtama.cariKendaraanLiveTeks(kataKunci));
            lblStatusBar.setText("Filter pencarian aktif: \"" + kataKunci + "\"");
        });

        btnTambah.setOnMouseEntered(event -> {
            btnTambah.setStyle("-fx-background-color: #15803d; -fx-text-fill: white; -fx-font-weight: bold;");
            lblStatusBar.setText("Klik untuk menambahkan kendaraan baru ke garasi.");
        });
        btnTambah.setOnMouseExited(event ->
                btnTambah.setStyle("-fx-background-color: #16a34a; -fx-text-fill: white; -fx-font-weight: bold;"));

        taDaftarKendaraan.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) {
                tfCari.clear();
                perbaruiTampilanKendaraan();
                lblStatusBar.setText("Double-click terdeteksi: Daftar kendaraan disegarkan.");
            }
        });

        return new Scene(rootDashboard, 880, 580);
    }

    private void perbaruiTampilanKendaraan() {
        taDaftarKendaraan.setText(garasiUtama.getSemuaKendaraanTeks());
        lblStatistik.setText(
                "Garasi : " + garasiUtama.getNamaGarasi() + "\n"
                + "Total Unit : " + garasiUtama.getJumlahKendaraan() + "\n"
                + "Total Pemilik: " + garasiUtama.getJumlahPemilik()
        );
    }

    public static void main(String[] args) {
        launch(args);
    }
}