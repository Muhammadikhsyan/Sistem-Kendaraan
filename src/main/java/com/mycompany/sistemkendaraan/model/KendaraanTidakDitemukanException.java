package com.mycompany.sistemkendaraan.model;

public class KendaraanTidakDitemukanException extends Exception {
    public KendaraanTidakDitemukanException(String message) {
        super(message);
    }
}