package com.example.btl_android;

import android.app.AlertDialog;
import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;

public class OrderFragment extends Fragment {

    RecyclerView rvTables;
    FloatingActionButton fabAddTable;
    EditText edtSearchTable; // Khai báo thanh tìm kiếm
    TableAdapter adapter;
    ArrayList<Ban> listBan;
    DatabaseHelper dbHelper;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_order, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        rvTables = view.findViewById(R.id.rvTables);
        fabAddTable = view.findViewById(R.id.fabAddTable);
        edtSearchTable = view.findViewById(R.id.edtSearchTable); // Ánh xạ

        dbHelper = new DatabaseHelper(getContext());
        listBan = new ArrayList<>();

        rvTables.setLayoutManager(new GridLayoutManager(getContext(), 2));
        adapter = new TableAdapter(getContext(), listBan);
        rvTables.setAdapter(adapter);

        // Nạp toàn bộ bàn khi mới vào
        loadDanhSachBan("");

        fabAddTable.setOnClickListener(v -> showDialogAddTable());

        // BẮT SỰ KIỆN GÕ PHÍM ĐỂ TÌM KIẾM
        edtSearchTable.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                // Truyền từ khóa sếp vừa gõ vào hàm load dữ liệu
                loadDanhSachBan(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    // HÀM LOAD CÓ TRANG BỊ CÔNG CỤ TÌM KIẾM (LIKE)
    private void loadDanhSachBan(String keyword) {
        listBan.clear();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        // Tìm tên bàn có chứa từ khóa
        String sql = "SELECT * FROM Ban WHERE TenBan LIKE ?";
        Cursor cursor = db.rawQuery(sql, new String[]{"%" + keyword + "%"});

        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(0);
                String ten = cursor.getString(1);
                int trangThai = cursor.getInt(2);
                listBan.add(new Ban(id, ten, trangThai));
            } while (cursor.moveToNext());
        }
        cursor.close();
        adapter.notifyDataSetChanged();
    }

    private void showDialogAddTable() {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        builder.setTitle("Thêm Bàn Mới");

        final EditText input = new EditText(getContext());
        input.setHint("Nhập tên bàn (VD: Bàn 11)");
        builder.setView(input);

        builder.setPositiveButton("Thêm", (dialog, which) -> {
            String tenBanMoi = input.getText().toString().trim();
            if (!tenBanMoi.isEmpty()) {
                SQLiteDatabase db = dbHelper.getWritableDatabase();
                ContentValues values = new ContentValues();
                values.put("TenBan", tenBanMoi);
                values.put("TrangThai", 0);

                long result = db.insert("Ban", null, values);
                if (result != -1) {
                    Toast.makeText(getContext(), "Đã thêm " + tenBanMoi, Toast.LENGTH_SHORT).show();
                    // Load lại danh sách dựa trên từ khóa đang gõ (nếu có)
                    loadDanhSachBan(edtSearchTable.getText().toString());
                }
            } else {
                Toast.makeText(getContext(), "Tên bàn không được để trống!", Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton("Hủy", (dialog, which) -> dialog.cancel());
        builder.show();
    }
}