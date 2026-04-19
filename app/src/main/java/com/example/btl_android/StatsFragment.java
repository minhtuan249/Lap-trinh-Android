package com.example.btl_android;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import java.text.DecimalFormat;

public class StatsFragment extends Fragment {

    TextView tvTotalRevenue, tvTotalOrders;
    DatabaseHelper dbHelper;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_stats, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        tvTotalRevenue = view.findViewById(R.id.tvTotalRevenue);
        tvTotalOrders = view.findViewById(R.id.tvTotalOrders);
        dbHelper = new DatabaseHelper(getContext());

        // Mỗi lần mở Tab Thống kê là nó tự chạy hàm này để lấy số liệu mới nhất
        tinhToanThongKe();
    }

    private void tinhToanThongKe() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        // 1. Tính tổng doanh thu: Quét cột TongTien trong bảng HoaDon
        double tongDoanhThu = 0;
        Cursor cursorDoanhThu = db.rawQuery("SELECT SUM(TongTien) FROM HoaDon", null);
        if (cursorDoanhThu.moveToFirst()) {
            tongDoanhThu = cursorDoanhThu.getDouble(0);
        }
        cursorDoanhThu.close();

        // 2. Tính tổng số đơn hàng: Đếm số lượng Mã HD
        int tongDon = 0;
        Cursor cursorDon = db.rawQuery("SELECT COUNT(MaHD) FROM HoaDon", null);
        if (cursorDon.moveToFirst()) {
            tongDon = cursorDon.getInt(0);
        }
        cursorDon.close();

        // 3. Ép kiểu và in lên màn hình
        DecimalFormat formatter = new DecimalFormat("#,###");
        tvTotalRevenue.setText(formatter.format(tongDoanhThu) + " đ");
        tvTotalOrders.setText(String.valueOf(tongDon));
    }
}