package com.example.btl_android;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.DecimalFormat;
import java.util.ArrayList;

public class CartAdapter extends RecyclerView.Adapter<CartAdapter.CartViewHolder> {

    private Context context;
    private ArrayList<CartItem> cartList;
    private OrderActivity activity;

    public CartAdapter(Context context, ArrayList<CartItem> cartList) {
        this.context = context;
        this.cartList = cartList;
        this.activity = (OrderActivity) context;
    }

    @NonNull
    @Override
    public CartViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_cart, parent, false);
        return new CartViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CartViewHolder holder, int position) {
        CartItem item = cartList.get(position);

        holder.tvCartName.setText(item.getTenMon());
        holder.tvCartQty.setText("Số lượng: " + item.getSoLuong());

        DecimalFormat formatter = new DecimalFormat("#,###");
        holder.tvCartPrice.setText(formatter.format(item.getThanhTien()) + " đ");

        // Bấm nút thùng rác -> Xóa món và tính lại tiền
        holder.btnCartRemove.setOnClickListener(v -> {
            cartList.remove(position);
            notifyDataSetChanged();
            activity.capNhatTongTien();
        });
    }

    @Override
    public int getItemCount() {
        return cartList.size();
    }

    public static class CartViewHolder extends RecyclerView.ViewHolder {
        TextView tvCartName, tvCartPrice, tvCartQty;
        ImageButton btnCartRemove;

        public CartViewHolder(@NonNull View itemView) {
            super(itemView);
            tvCartName = itemView.findViewById(R.id.tvCartName);
            tvCartPrice = itemView.findViewById(R.id.tvCartPrice);
            tvCartQty = itemView.findViewById(R.id.tvCartQty);
            btnCartRemove = itemView.findViewById(R.id.btnCartRemove);
        }
    }
}