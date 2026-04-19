package com.example.btl_android;

import android.app.AlertDialog;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.DecimalFormat;
import java.util.ArrayList;

public class HistoryAdapter extends RecyclerView.Adapter<HistoryAdapter.HistoryViewHolder> {

    private Context context;
    private ArrayList<HoaDon> listHoaDon;

    public HistoryAdapter(Context context, ArrayList<HoaDon> listHoaDon) {
        this.context = context;
        this.listHoaDon = listHoaDon;
    }

    @NonNull
    @Override
    public HistoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_history, parent, false);
        return new HistoryViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull HistoryViewHolder holder, int position) {
        HoaDon hd = listHoaDon.get(position);

        holder.tvHisMaHD.setText("Hóa đơn #" + hd.getMaHD());
        holder.tvHisBan.setText("Bàn " + hd.getMaBan());
        holder.tvHisThoiGian.setText("Thời gian: " + hd.getThoiGian());

        DecimalFormat formatter = new DecimalFormat("#,###");
        holder.tvHisTongTien.setText(formatter.format(hd.getTongTien()) + " đ");

        String pttt = hd.getPhuongThucTT();
        holder.tvHisPTTT.setText(pttt);
        if (pttt != null && pttt.equals("ONLINE")) {
            holder.tvHisPTTT.setTextColor(Color.parseColor("#4CAF50"));
        } else {
            holder.tvHisPTTT.setTextColor(Color.parseColor("#3182CE"));
        }

        // BẮT SỰ KIỆN: Bấm vào 1 dòng Hóa đơn sẽ mở ra Chi tiết
        holder.itemView.setOnClickListener(v -> {
            DatabaseHelper dbHelper = new DatabaseHelper(context);
            SQLiteDatabase db = dbHelper.getReadableDatabase();

            // Lệnh SQL moi Tên món, Số lượng, Giá từ 2 bảng
            String sql = "SELECT m.TenMon, c.SoLuong, c.DonGia " +
                    "FROM ChiTietHoaDon c JOIN MonAn m ON c.MaMon = m.MaMon " +
                    "WHERE c.MaHD = ?";
            Cursor cursor = db.rawQuery(sql, new String[]{String.valueOf(hd.getMaHD())});

            StringBuilder billDetails = new StringBuilder();
            billDetails.append("Danh sách món đã gọi:\n\n");

            if (cursor.moveToFirst()) {
                do {
                    String tenMon = cursor.getString(0);
                    int sl = cursor.getInt(1);
                    double gia = cursor.getDouble(2);
                    double tong = sl * gia;

                    billDetails.append("- ").append(tenMon).append("\n");
                    billDetails.append("   ").append(sl).append(" x ").append(formatter.format(gia))
                            .append(" = ").append(formatter.format(tong)).append(" đ\n\n");
                } while (cursor.moveToNext());
            }
            cursor.close();

            // Hiển thị Dialog như 1 tờ Bill
            new AlertDialog.Builder(context)
                    .setTitle("Chi Tiết Hóa Đơn #" + hd.getMaHD())
                    .setMessage(billDetails.toString())
                    .setPositiveButton("ĐÓNG", null)
                    .show();
        });
    }

    @Override
    public int getItemCount() {
        return listHoaDon.size();
    }

    public static class HistoryViewHolder extends RecyclerView.ViewHolder {
        TextView tvHisMaHD, tvHisBan, tvHisThoiGian, tvHisTongTien, tvHisPTTT;

        public HistoryViewHolder(@NonNull View itemView) {
            super(itemView);
            tvHisMaHD = itemView.findViewById(R.id.tvHisMaHD);
            tvHisBan = itemView.findViewById(R.id.tvHisBan);
            tvHisThoiGian = itemView.findViewById(R.id.tvHisThoiGian);
            tvHisTongTien = itemView.findViewById(R.id.tvHisTongTien);
            tvHisPTTT = itemView.findViewById(R.id.tvHisPTTT);
        }
    }
}