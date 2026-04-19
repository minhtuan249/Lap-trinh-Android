package com.example.btl_android;

public class MonAn {
    private int maMon;
    private String tenMon;
    private double gia;
    private String phanLoai;
    private String hinhAnh; // THÊM DÒNG NÀY

    public MonAn(int maMon, String tenMon, double gia, String phanLoai, String hinhAnh) {
        this.maMon = maMon;
        this.tenMon = tenMon;
        this.gia = gia;
        this.phanLoai = phanLoai;
        this.hinhAnh = hinhAnh; // THÊM DÒNG NÀY
    }

    public int getMaMon() { return maMon; }
    public String getTenMon() { return tenMon; }
    public double getGia() { return gia; }
    public String getPhanLoai() { return phanLoai; }
    public String getHinhAnh() { return hinhAnh; } // THÊM HÀM NÀY
}