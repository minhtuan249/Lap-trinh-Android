package com.example.btl_android;

import android.app.AlertDialog;
import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class OrderActivity extends AppCompatActivity {

    TextView tvOrderTableName, tvOrderTotal;
    Button btnAddItemToOrder, btnPayCash, btnPayOnline;
    ImageButton btnBack;

    RecyclerView rvOrderItems;
    CartAdapter adapter;

    DatabaseHelper dbHelper;
    int maBan;
    String tenBan;
    ArrayList<CartItem> cartList = new ArrayList<>();
    double tongTien = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order);

        tvOrderTableName = findViewById(R.id.tvOrderTableName);
        tvOrderTotal = findViewById(R.id.tvOrderTotal);
        btnAddItemToOrder = findViewById(R.id.btnAddItemToOrder);
        btnPayCash = findViewById(R.id.btnPayCash);
        btnPayOnline = findViewById(R.id.btnPayOnline);
        btnBack = findViewById(R.id.btnBack);

        // Nút quay lại (Back)
        if(btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        // Cài đặt danh sách món ăn đã gọi
        rvOrderItems = findViewById(R.id.rvOrderItems);
        rvOrderItems.setLayoutManager(new LinearLayoutManager(this));
        adapter = new CartAdapter(this, cartList);
        rvOrderItems.setAdapter(adapter);

        dbHelper = new DatabaseHelper(this);

        // Nhận dữ liệu Bàn từ màn hình trước
        maBan = getIntent().getIntExtra("MA_BAN", -1);
        tenBan = getIntent().getStringExtra("TEN_BAN");
        tvOrderTableName.setText("Đang phục vụ: " + tenBan);

        // Các nút chức năng
        btnAddItemToOrder.setOnClickListener(v -> showDialogChonMon());
        btnPayCash.setOnClickListener(v -> thanhToan("CASH"));
        btnPayOnline.setOnClickListener(v -> thanhToan("ONLINE"));
    }

    private void showDialogChonMon() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT MaMon, TenMon, Gia FROM MonAn", null);

        ArrayList<String> dsTenMon = new ArrayList<>();
        ArrayList<Integer> dsMaMon = new ArrayList<>();
        ArrayList<Double> dsGiaMon = new ArrayList<>();

        if (cursor.moveToFirst()) {
            do {
                dsMaMon.add(cursor.getInt(0));
                DecimalFormat formatter = new DecimalFormat("#,###");
                dsTenMon.add(cursor.getString(1) + " - " + formatter.format(cursor.getDouble(2)) + "đ");
                dsGiaMon.add(cursor.getDouble(2));
            } while (cursor.moveToNext());
        }
        cursor.close();

        if (dsTenMon.isEmpty()) {
            Toast.makeText(this, "Thực đơn trống! Hãy qua tab Menu thêm món trước.", Toast.LENGTH_LONG).show();
            return;
        }

        // Gọi Giao diện Custom Form bo tròn
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_chon_mon, null);
        builder.setView(dialogView);
        AlertDialog dialog = builder.create();

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }

        Spinner spinnerMon = dialogView.findViewById(R.id.spinnerMonAn);
        Button btnTru = dialogView.findViewById(R.id.btnTru);
        Button btnCong = dialogView.findViewById(R.id.btnCong);
        TextView tvSoLuong = dialogView.findViewById(R.id.tvSoLuong);
        Button btnXacNhanThem = dialogView.findViewById(R.id.btnXacNhanThem);

        ArrayAdapter<String> spinAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, dsTenMon);
        spinnerMon.setAdapter(spinAdapter);

        final int[] soLuong = {1};

        btnTru.setOnClickListener(v -> {
            if (soLuong[0] > 1) {
                soLuong[0]--;
                tvSoLuong.setText(String.valueOf(soLuong[0]));
            }
        });

        btnCong.setOnClickListener(v -> {
            soLuong[0]++;
            tvSoLuong.setText(String.valueOf(soLuong[0]));
        });

        btnXacNhanThem.setOnClickListener(v -> {
            int index = spinnerMon.getSelectedItemPosition();
            int maMon = dsMaMon.get(index);
            String tenMon = dsTenMon.get(index).split(" - ")[0];
            double donGia = dsGiaMon.get(index);

            cartList.add(new CartItem(maMon, tenMon, donGia, soLuong[0]));
            adapter.notifyDataSetChanged();
            capNhatTongTien();

            Toast.makeText(this, "Đã thêm " + soLuong[0] + " " + tenMon, Toast.LENGTH_SHORT).show();
            dialog.dismiss();
        });

        dialog.show();
    }

    public void capNhatTongTien() {
        tongTien = 0;
        for (CartItem item : cartList) {
            tongTien += item.getThanhTien();
        }
        DecimalFormat formatter = new DecimalFormat("#,###");
        tvOrderTotal.setText(formatter.format(tongTien) + " đ");
    }

    private void thanhToan(String phuongThuc) {
        if (cartList.isEmpty()) {
            Toast.makeText(this, "Chưa gọi món nào!", Toast.LENGTH_SHORT).show();
            return;
        }

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        String thoiGianHienTai = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date());

        ContentValues cvHoaDon = new ContentValues();
        cvHoaDon.put("MaBan", maBan);
        cvHoaDon.put("ThoiGianVao", thoiGianHienTai);
        cvHoaDon.put("ThoiGianRa", thoiGianHienTai);
        cvHoaDon.put("TongTien", tongTien);
        cvHoaDon.put("PhuongThucTT", phuongThuc);
        long idHoaDon = db.insert("HoaDon", null, cvHoaDon);

        for (CartItem item : cartList) {
            ContentValues cvChiTiet = new ContentValues();
            cvChiTiet.put("MaHD", idHoaDon);
            cvChiTiet.put("MaMon", item.getMaMon());
            cvChiTiet.put("SoLuong", item.getSoLuong());
            cvChiTiet.put("DonGia", item.getDonGia());
            db.insert("ChiTietHoaDon", null, cvChiTiet);
        }

        // Set bàn về Trống (0)
        ContentValues cvBan = new ContentValues();
        cvBan.put("TrangThai", 0);
        db.update("Ban", cvBan, "MaBan=?", new String[]{String.valueOf(maBan)});

        Toast.makeText(this, "Thanh toán thành công!", Toast.LENGTH_LONG).show();
        finish();
    }
}