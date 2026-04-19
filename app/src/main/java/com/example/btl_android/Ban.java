package com.example.btl_android;

public class Ban {
    private int maBan;
    private String tenBan;
    private int trangThai; // 0 là Trống (Xanh), 1 là Có Khách (Đỏ)

    public Ban(int maBan, String tenBan, int trangThai) {
        this.maBan = maBan;
        this.tenBan = tenBan;
        this.trangThai = trangThai;
    }

    public int getMaBan() { return maBan; }
    public String getTenBan() { return tenBan; }
    public int getTrangThai() { return trangThai; }
}