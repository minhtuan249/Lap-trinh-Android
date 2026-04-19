package com.example.btl_android;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class TableAdapter extends RecyclerView.Adapter<TableAdapter.TableViewHolder> {

    private Context context;
    private ArrayList<Ban> listBan;

    public TableAdapter(Context context, ArrayList<Ban> listBan) {
        this.context = context;
        this.listBan = listBan;
    }

    @NonNull
    @Override
    public TableViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_table, parent, false);
        return new TableViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TableViewHolder holder, int position) {
        Ban ban = listBan.get(position);
        holder.tvTableName.setText(ban.getTenBan());

        // Xử lý đổi màu: 0 là Trống (Xanh lá), 1 là Có Khách (Đỏ)
        if (ban.getTrangThai() == 0) {
            holder.layoutTableBg.setBackgroundColor(Color.parseColor("#4CAF50")); // Xanh
            holder.tvTableStatus.setText("Trống");
        } else {
            holder.layoutTableBg.setBackgroundColor(Color.parseColor("#E53E3E")); // Đỏ
            holder.tvTableStatus.setText("Có Khách");
        }

        // BẮT SỰ KIỆN CLICK NẰM Ở ĐÂY MỚI ĐÚNG NÈ SẾP
        holder.cardTable.setOnClickListener(v -> {
            Intent intent = new Intent(context, OrderActivity.class);
            intent.putExtra("MA_BAN", ban.getMaBan());
            intent.putExtra("TEN_BAN", ban.getTenBan());
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return listBan.size();
    }

    // CHỖ NÀY CHỈ DÙNG ĐỂ ÁNH XẠ GIAO DIỆN (Đã dọn dẹp sạch sẽ)
    public static class TableViewHolder extends RecyclerView.ViewHolder {
        CardView cardTable;
        LinearLayout layoutTableBg;
        TextView tvTableName, tvTableStatus;

        public TableViewHolder(@NonNull View itemView) {
            super(itemView);
            cardTable = itemView.findViewById(R.id.cardTable);
            layoutTableBg = itemView.findViewById(R.id.layoutTableBg);
            tvTableName = itemView.findViewById(R.id.tvTableName);
            tvTableStatus = itemView.findViewById(R.id.tvTableStatus);
        }
    }
}