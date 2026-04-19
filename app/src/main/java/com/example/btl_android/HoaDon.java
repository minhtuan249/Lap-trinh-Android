package com.example.btl_android;

public class HoaDon {
    private int maHD;
    private int maBan;
    private String thoiGian;
    private double tongTien;
    private String phuongThucTT;

    public HoaDon(int maHD, int maBan, String thoiGian, double tongTien, String phuongThucTT) {
        this.maHD = maHD;
        this.maBan = maBan;
        this.thoiGian = thoiGian;
        this.tongTien = tongTien;
        this.phuongThucTT = phuongThucTT;
    }

    public int getMaHD() { return maHD; }
    public int getMaBan() { return maBan; }
    public String getThoiGian() { return thoiGian; }
    public double getTongTien() { return tongTien; }
    public String getPhuongThucTT() { return phuongThucTT; }
}