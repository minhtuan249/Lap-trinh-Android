package com.example.btl_android;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "FoodyManager.db";
    private static final int DATABASE_VERSION = 1;

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // 1. TẠO CÁC BẢNG
        String sqlBan = "CREATE TABLE Ban (MaBan INTEGER PRIMARY KEY AUTOINCREMENT, TenBan TEXT, TrangThai INTEGER)";
        String sqlMonAn = "CREATE TABLE MonAn (MaMon INTEGER PRIMARY KEY AUTOINCREMENT, TenMon TEXT, Gia REAL, PhanLoai TEXT, HinhAnh TEXT)";
        String sqlHoaDon = "CREATE TABLE HoaDon (MaHD INTEGER PRIMARY KEY AUTOINCREMENT, MaBan INTEGER, ThoiGianVao TEXT, ThoiGianRa TEXT, TongTien REAL, PhuongThucTT TEXT)";
        String sqlChiTiet = "CREATE TABLE ChiTietHoaDon (MaCT INTEGER PRIMARY KEY AUTOINCREMENT, MaHD INTEGER, MaMon INTEGER, SoLuong INTEGER, DonGia REAL)";

        db.execSQL(sqlBan);
        db.execSQL(sqlMonAn);
        db.execSQL(sqlHoaDon);
        db.execSQL(sqlChiTiet);

        // ---------------------------------------------------------
        // 2. NẠP DỮ LIỆU KHỦNG ĐỂ DEMO (SEED DATA)
        // ---------------------------------------------------------

        // --- NẠP 12 BÀN ĂN ---
        // Tầng 1
        db.execSQL("INSERT INTO Ban(TenBan, TrangThai) VALUES ('Bàn 1 - Tầng 1', 0)");
        db.execSQL("INSERT INTO Ban(TenBan, TrangThai) VALUES ('Bàn 2 - Tầng 1', 0)");
        db.execSQL("INSERT INTO Ban(TenBan, TrangThai) VALUES ('Bàn 3 - Tầng 1', 0)");
        db.execSQL("INSERT INTO Ban(TenBan, TrangThai) VALUES ('Bàn 4 - Tầng 1', 0)");
        // Tầng 2
        db.execSQL("INSERT INTO Ban(TenBan, TrangThai) VALUES ('Bàn 5 - Tầng 2', 0)");
        db.execSQL("INSERT INTO Ban(TenBan, TrangThai) VALUES ('Bàn 6 - Tầng 2', 0)");
        db.execSQL("INSERT INTO Ban(TenBan, TrangThai) VALUES ('Bàn 7 - Tầng 2', 0)");
        db.execSQL("INSERT INTO Ban(TenBan, TrangThai) VALUES ('Bàn 8 - Tầng 2', 0)");
        // Khu VIP & Ngoài trời
        db.execSQL("INSERT INTO Ban(TenBan, TrangThai) VALUES ('Bàn VIP 1', 0)");
        db.execSQL("INSERT INTO Ban(TenBan, TrangThai) VALUES ('Bàn VIP 2', 0)");
        db.execSQL("INSERT INTO Ban(TenBan, TrangThai) VALUES ('Ban Công 1', 0)");
        db.execSQL("INSERT INTO Ban(TenBan, TrangThai) VALUES ('Ban Công 2', 0)");

        // --- NẠP 20 MÓN ĂN ---
        // Đồ ăn chính
        db.execSQL("INSERT INTO MonAn(TenMon, Gia, PhanLoai, HinhAnh) VALUES ('Phở Bò Đặc Biệt', 55000, 'Đồ ăn', '')");
        db.execSQL("INSERT INTO MonAn(TenMon, Gia, PhanLoai, HinhAnh) VALUES ('Phở Gà Ta', 45000, 'Đồ ăn', '')");
        db.execSQL("INSERT INTO MonAn(TenMon, Gia, PhanLoai, HinhAnh) VALUES ('Cơm Rang Dưa Bò', 50000, 'Đồ ăn', '')");
        db.execSQL("INSERT INTO MonAn(TenMon, Gia, PhanLoai, HinhAnh) VALUES ('Cơm Sườn Nướng', 45000, 'Đồ ăn', '')");
        db.execSQL("INSERT INTO MonAn(TenMon, Gia, PhanLoai, HinhAnh) VALUES ('Bún Chả Hà Nội', 40000, 'Đồ ăn', '')");
        db.execSQL("INSERT INTO MonAn(TenMon, Gia, PhanLoai, HinhAnh) VALUES ('Bún Bò Huế', 45000, 'Đồ ăn', '')");
        db.execSQL("INSERT INTO MonAn(TenMon, Gia, PhanLoai, HinhAnh) VALUES ('Mì Xào Hải Sản', 60000, 'Đồ ăn', '')");
        db.execSQL("INSERT INTO MonAn(TenMon, Gia, PhanLoai, HinhAnh) VALUES ('Lẩu Thái Tomyum', 250000, 'Đồ ăn', '')");
        db.execSQL("INSERT INTO MonAn(TenMon, Gia, PhanLoai, HinhAnh) VALUES ('Gà Rán Phần Trẻ Em', 40000, 'Đồ ăn', '')");
        db.execSQL("INSERT INTO MonAn(TenMon, Gia, PhanLoai, HinhAnh) VALUES ('Salad Cá Hồi', 85000, 'Đồ ăn', '')");

        // Đồ uống
        db.execSQL("INSERT INTO MonAn(TenMon, Gia, PhanLoai, HinhAnh) VALUES ('Trà Đá', 5000, 'Đồ uống', '')");
        db.execSQL("INSERT INTO MonAn(TenMon, Gia, PhanLoai, HinhAnh) VALUES ('Nước Ngọt Coca/Pepsi', 15000, 'Đồ uống', '')");
        db.execSQL("INSERT INTO MonAn(TenMon, Gia, PhanLoai, HinhAnh) VALUES ('Trà Đào Cam Sả', 35000, 'Đồ uống', '')");
        db.execSQL("INSERT INTO MonAn(TenMon, Gia, PhanLoai, HinhAnh) VALUES ('Trà Tắc Xí Muội', 25000, 'Đồ uống', '')");
        db.execSQL("INSERT INTO MonAn(TenMon, Gia, PhanLoai, HinhAnh) VALUES ('Cà Phê Sữa Đá', 25000, 'Đồ uống', '')");
        db.execSQL("INSERT INTO MonAn(TenMon, Gia, PhanLoai, HinhAnh) VALUES ('Sinh Tố Bơ', 40000, 'Đồ uống', '')");
        db.execSQL("INSERT INTO MonAn(TenMon, Gia, PhanLoai, HinhAnh) VALUES ('Nước Ép Dưa Hấu', 30000, 'Đồ uống', '')");

        // Tráng miệng
        db.execSQL("INSERT INTO MonAn(TenMon, Gia, PhanLoai, HinhAnh) VALUES ('Bánh Flan Caramen', 15000, 'Tráng miệng', '')");
        db.execSQL("INSERT INTO MonAn(TenMon, Gia, PhanLoai, HinhAnh) VALUES ('Chè Khúc Bạch', 25000, 'Tráng miệng', '')");
        db.execSQL("INSERT INTO MonAn(TenMon, Gia, PhanLoai, HinhAnh) VALUES ('Sữa Chua Nếp Cẩm', 20000, 'Tráng miệng', '')");
    }
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS ChiTietHoaDon");
        db.execSQL("DROP TABLE IF EXISTS HoaDon");
        db.execSQL("DROP TABLE IF EXISTS MonAn");
        db.execSQL("DROP TABLE IF EXISTS Ban");
        onCreate(db);
    }
}