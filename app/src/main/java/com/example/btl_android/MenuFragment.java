package com.example.btl_android;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ContentValues;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;

public class MenuFragment extends Fragment {

    RecyclerView rvMenu;
    FloatingActionButton fabAddMenu;
    EditText edtSearchMenu;
    Spinner spinnerSortMenu;
    MenuAdapter adapter;
    ArrayList<MonAn> listMonAn;
    DatabaseHelper dbHelper;

    String selectedImageUri = "";
    ImageView imgPreviewDialog;

    // Bộ chọn ảnh từ thư viện
    ActivityResultLauncher<Intent> pickImageLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                    Uri uri = result.getData().getData();
                    if (uri != null) {
                        getContext().getContentResolver().takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
                        selectedImageUri = uri.toString();
                        if (imgPreviewDialog != null) {
                            imgPreviewDialog.setImageURI(uri);
                        }
                    }
                }
            }
    );

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_menu, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        rvMenu = view.findViewById(R.id.rvMenu);
        fabAddMenu = view.findViewById(R.id.fabAddMenu);
        edtSearchMenu = view.findViewById(R.id.edtSearchMenu);
        spinnerSortMenu = view.findViewById(R.id.spinnerSortMenu);

        dbHelper = new DatabaseHelper(getContext());
        listMonAn = new ArrayList<>();

        rvMenu.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new MenuAdapter(getContext(), listMonAn);
        rvMenu.setAdapter(adapter);

        // 1. Cài đặt cho Spinner Sắp xếp
        String[] sortOptions = {"Mặc định", "Giá thấp đến cao", "Giá cao đến thấp"};
        ArrayAdapter<String> sortAdapter = new ArrayAdapter<>(getContext(), android.R.layout.simple_spinner_dropdown_item, sortOptions);
        spinnerSortMenu.setAdapter(sortAdapter);

        // 2. Bắt sự kiện khi chọn kiểu Sắp xếp
        spinnerSortMenu.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                loadDanhSachMonAn(edtSearchMenu.getText().toString(), position);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        // 3. Bắt sự kiện Gõ tìm kiếm
        edtSearchMenu.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                loadDanhSachMonAn(s.toString(), spinnerSortMenu.getSelectedItemPosition());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        fabAddMenu.setOnClickListener(v -> showDialogAddMenu());

        // Load mặc định lần đầu tiên
        loadDanhSachMonAn("", 0);
    }

    // HÀM LOAD KẾT HỢP TÌM KIẾM (Keyword) & SẮP XẾP (SortOption)
    private void loadDanhSachMonAn(String keyword, int sortOption) {
        listMonAn.clear();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        String orderBy = "MaMon DESC"; // 0: Mặc định
        if (sortOption == 1) {
            orderBy = "Gia ASC"; // 1: Tăng dần
        } else if (sortOption == 2) {
            orderBy = "Gia DESC"; // 2: Giảm dần
        }

        String sql = "SELECT MaMon, TenMon, Gia, PhanLoai, HinhAnh FROM MonAn WHERE TenMon LIKE ? ORDER BY " + orderBy;
        Cursor cursor = db.rawQuery(sql, new String[]{"%" + keyword + "%"});

        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(0);
                String ten = cursor.getString(1);
                double gia = cursor.getDouble(2);
                String loai = cursor.getString(3);
                String hinhAnh = cursor.getString(4);
                listMonAn.add(new MonAn(id, ten, gia, loai, hinhAnh));
            } while (cursor.moveToNext());
        }
        cursor.close();
        adapter.notifyDataSetChanged();
    }

    private void showDialogAddMenu() {
        selectedImageUri = "";
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        builder.setTitle("Thêm Món Ăn Mới");

        LinearLayout layout = new LinearLayout(getContext());
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(40, 20, 40, 20);

        TextView tvChonAnh = new TextView(getContext());
        tvChonAnh.setText("Chạm vào khung dưới để chọn ảnh (Tùy chọn)");
        tvChonAnh.setTextSize(12);
        layout.addView(tvChonAnh);

        imgPreviewDialog = new ImageView(getContext());
        imgPreviewDialog.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 300));
        imgPreviewDialog.setBackgroundColor(android.graphics.Color.parseColor("#E2E8F0"));
        imgPreviewDialog.setScaleType(ImageView.ScaleType.CENTER_CROP);
        imgPreviewDialog.setImageResource(android.R.drawable.ic_menu_add);

        imgPreviewDialog.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType("image/*");
            pickImageLauncher.launch(intent);
        });
        layout.addView(imgPreviewDialog);

        final EditText edtTenMon = new EditText(getContext());
        edtTenMon.setHint("Tên món ăn (Bắt buộc)");
        layout.addView(edtTenMon);

        final EditText edtGia = new EditText(getContext());
        edtGia.setHint("Giá tiền (VNĐ)");
        edtGia.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        layout.addView(edtGia);

        final Spinner spinnerLoai = new Spinner(getContext());
        String[] loaiArr = {"Đồ ăn", "Đồ uống", "Tráng miệng"};
        ArrayAdapter<String> spinAdapter = new ArrayAdapter<>(getContext(), android.R.layout.simple_spinner_dropdown_item, loaiArr);
        spinnerLoai.setAdapter(spinAdapter);
        layout.addView(spinnerLoai);

        builder.setView(layout);

        builder.setPositiveButton("Lưu", (dialog, which) -> {
            String ten = edtTenMon.getText().toString().trim();
            String giaStr = edtGia.getText().toString().trim();
            String loai = spinnerLoai.getSelectedItem().toString();

            if (!ten.isEmpty() && !giaStr.isEmpty()) {
                double gia = Double.parseDouble(giaStr);
                SQLiteDatabase db = dbHelper.getWritableDatabase();
                ContentValues values = new ContentValues();
                values.put("TenMon", ten);
                values.put("Gia", gia);
                values.put("PhanLoai", loai);
                values.put("HinhAnh", selectedImageUri);

                long result = db.insert("MonAn", null, values);
                if (result != -1) {
                    Toast.makeText(getContext(), "Đã thêm " + ten, Toast.LENGTH_SHORT).show();
                    // Load lại danh sách sau khi thêm thành công
                    loadDanhSachMonAn(edtSearchMenu.getText().toString(), spinnerSortMenu.getSelectedItemPosition());
                }
            } else {
                Toast.makeText(getContext(), "Vui lòng nhập đủ tên và giá!", Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton("Hủy", (dialog, which) -> dialog.cancel());
        builder.show();
    }
}