package com.mycompany.sistemkendaraan;

import com.mycompany.sistemkendaraan.controller.DashboardKendaraanController;
import com.mycompany.sistemkendaraan.controller.DialogHelper;
import com.mycompany.sistemkendaraan.model.GarasiModel;
import java.io.FileNotFoundException;
import java.net.URL;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class MainApp extends Application {

    private static final String FXML_PATH = "/com/mycompany/sistemkendaraan/view/DashboardKendaraanView.fxml";

    private GarasiModel garasiModel;
    private Stage primaryStage;
    private Scene sceneLogin;
    private Scene sceneDashboard;
    private DashboardKendaraanController dashboardController;

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;

        garasiModel = new GarasiModel("Garasi Pusat Unila");
        garasiModel.bukaGarasi();
        try {
            garasiModel.muatDariFile();
            System.out.println("-> [SYSTEM] Data sistem berhasil dimuat ulang dari penyimpanan.");
        } catch (Exception e) {
            System.out.println("Peringatan: Gagal memuat data awal (" + e.getMessage() + ")");
        }

        sceneLogin = buatSceneLogin();
        sceneDashboard = muatSceneDashboardFXML();

        primaryStage.setTitle("Sistem Manajemen Kendaraan MVC - Login Petugas");
        primaryStage.setScene(sceneLogin);
        primaryStage.setResizable(false);
        primaryStage.setMinWidth(420);
        primaryStage.setMinHeight(320);
        primaryStage.centerOnScreen();

        primaryStage.setOnCloseRequest(event -> {
            try {
                garasiModel.simpanKeFile();
                System.out.println("Aplikasi ditutup. Data otomatis tersimpan.");
            } catch (Exception e) {
                System.out.println("Gagal menyimpan data saat menutup aplikasi: " + e.getMessage());
            }
        });

        primaryStage.show();
    }

    private Scene muatSceneDashboardFXML() {
        try {
            URL fxmlUrl = getClass().getResource(FXML_PATH);
            if (fxmlUrl == null) {
                throw new FileNotFoundException("File FXML tidak ditemukan di classpath: " + FXML_PATH);
            }

            FXMLLoader loader = new FXMLLoader(fxmlUrl);
            Parent root = loader.load();
            dashboardController = loader.getController();
            dashboardController.setModel(garasiModel);
            return new Scene(root, 980, 660);
        } catch (Exception e) {
            DialogHelper.tampilkanAlert(
                    AlertType.ERROR,
                    "Gagal Memuat FXML",
                    "Error Memuat DashboardKendaraanView.fxml",
                    e.getMessage()
            );
            return new Scene(new VBox(new Label("Gagal memuat tampilan Dashboard FXML.")), 600, 400);
        }
    }

    private Scene buatSceneLogin() {
        VBox rootLogin = new VBox(15);
        rootLogin.setPadding(new Insets(25));
        rootLogin.setAlignment(Pos.CENTER);
        rootLogin.setStyle("-fx-background-color: #f4f6f9;");

        Label lblJudul = new Label("SISTEM MANAJEMEN KENDARAAN (MVC)");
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
                if (dashboardController != null) {
                    dashboardController.initSession(user, () -> {
                        primaryStage.setTitle("Sistem Manajemen Kendaraan MVC - Login Petugas");
                        primaryStage.setScene(sceneLogin);
                        primaryStage.setResizable(false);
                        primaryStage.setMinWidth(420);
                        primaryStage.setMinHeight(320);
                        primaryStage.setWidth(440);
                        primaryStage.setHeight(310);
                        primaryStage.centerOnScreen();
                    });
                }

                primaryStage.setTitle("Sistem Manajemen Kendaraan MVC - Dashboard Utama");
                primaryStage.setScene(sceneDashboard);
                primaryStage.setResizable(true);
                primaryStage.setMinWidth(900);
                primaryStage.setMinHeight(600);
                primaryStage.centerOnScreen();

                tfUsername.clear();
                pfPassword.clear();
                lblInfoLogin.setText("Tips: Tekan Enter untuk masuk, atau ESC untuk reset form.");
                lblInfoLogin.setStyle("-fx-font-size: 11px; -fx-text-fill: #666666;");
            } else {
                lblInfoLogin.setText("Login gagal! Gunakan username 'admin' dan password '1234'.");
                lblInfoLogin.setStyle("-fx-font-size: 11px; -fx-text-fill: #dc2626;");
                DialogHelper.tampilkanAlert(
                        AlertType.ERROR,
                        "Login Gagal",
                        "Username atau password tidak sesuai. Gunakan admin / 1234."
                );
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

    public static void main(String[] args) {
        launch(args);
    }
}