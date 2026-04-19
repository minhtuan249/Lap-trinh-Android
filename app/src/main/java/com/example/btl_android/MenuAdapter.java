package com.example.btl_android;

import android.content.Context;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.DecimalFormat;
import java.util.ArrayList;

public class MenuAdapter extends RecyclerView.Adapter<MenuAdapter.MenuViewHolder> {

    private Context context;
    private ArrayList<MonAn> listMonAn;

    public MenuAdapter(Context context, ArrayList<MonAn> listMonAn) {
        this.context = context;
        this.listMonAn = listMonAn;
    }

    @NonNull
    @Override
    public MenuViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_menu, parent, false);
        return new MenuViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MenuViewHolder holder, int position) {
        MonAn monAn = listMonAn.get(position);
        holder.tvMenuName.setText(monAn.getTenMon());
        holder.tvMenuCategory.setText(monAn.getPhanLoai());

        DecimalFormat formatter = new DecimalFormat("#,###");
        holder.tvMenuPrice.setText(formatter.format(monAn.getGia()) + " đ");

        // XỬ LÝ ẢNH: Đã đổi thành android.R.drawable... chuẩn cú pháp Java
        String uriAnh = monAn.getHinhAnh();
        if (uriAnh != null && !uriAnh.isEmpty()) {
            try {
                holder.imgMenuThumb.setImageURI(Uri.parse(uriAnh));
            } catch (Exception e) {
                holder.imgMenuThumb.setImageResource(android.R.drawable.ic_menu_gallery);
            }
        } else {
            holder.imgMenuThumb.setImageResource(android.R.drawable.ic_menu_gallery);
        }
    }

    @Override
    public int getItemCount() {
        return listMonAn.size();
    }

    public static class MenuViewHolder extends RecyclerView.ViewHolder {
        TextView tvMenuName, tvMenuCategory, tvMenuPrice;
        ImageView imgMenuThumb;

        public MenuViewHolder(@NonNull View itemView) {
            super(itemView);
            tvMenuName = itemView.findViewById(R.id.tvMenuName);
            tvMenuCategory = itemView.findViewById(R.id.tvMenuCategory);
            tvMenuPrice = itemView.findViewById(R.id.tvMenuPrice);
            imgMenuThumb = itemView.findViewById(R.id.imgMenuThumb);
        }
    }
}