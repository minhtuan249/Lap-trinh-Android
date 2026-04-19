package com.example.btl_android;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class HistoryFragment extends Fragment {

    RecyclerView rvHistory;
    EditText edtSearchHistory;
    Spinner spinnerSortHistory;
    HistoryAdapter adapter;
    ArrayList<HoaDon> listHoaDon;
    DatabaseHelper dbHelper;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_history, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        rvHistory = view.findViewById(R.id.rvHistory);
        edtSearchHistory = view.findViewById(R.id.edtSearchHistory);
        spinnerSortHistory = view.findViewById(R.id.spinnerSortHistory);

        dbHelper = new DatabaseHelper(getContext());
        listHoaDon = new ArrayList<>();

        rvHistory.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new HistoryAdapter(getContext(), listHoaDon);
        rvHistory.setAdapter(adapter);

        // 1. Cài đặt danh sách Sắp xếp
        String[] sortOptionsHis = {"Mới nhất", "Tổng tiền tăng dần", "Tổng tiền giảm dần"};
        ArrayAdapter<String> sortAdapterHis = new ArrayAdapter<>(getContext(), android.R.layout.simple_spinner_dropdown_item, sortOptionsHis);
        spinnerSortHistory.setAdapter(sortAdapterHis);

        // 2. Bắt sự kiện chọn Sắp xếp
        spinnerSortHistory.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                loadLichSu(edtSearchHistory.getText().toString(), position);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        // 3. Bắt sự kiện gõ tìm kiếm
        edtSearchHistory.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                loadLichSu(s.toString(), spinnerSortHistory.getSelectedItemPosition());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        // Load mặc định
        loadLichSu("", 0);
    }

    // HÀM KẾT HỢP TÌM MÃ HÓA ĐƠN & LỌC TỔNG TIỀN
    private void loadLichSu(String keyword, int sortOption) {
        listHoaDon.clear();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        String orderBy = "MaHD DESC"; // 0: Mặc định
        if (sortOption == 1) {
            orderBy = "TongTien ASC"; // 1: Tăng dần
        } else if (sortOption == 2) {
            orderBy = "TongTien DESC"; // 2: Giảm dần
        }

        String sql = "SELECT MaHD, MaBan, ThoiGianVao, TongTien, PhuongThucTT " +
                "FROM HoaDon WHERE MaHD LIKE ? ORDER BY " + orderBy;
        Cursor cursor = db.rawQuery(sql, new String[]{"%" + keyword + "%"});

        if (cursor.moveToFirst()) {
            do {
                int maHD = cursor.getInt(0);
                int maBan = cursor.getInt(1);
                String thoiGian = cursor.getString(2);
                double tongTien = cursor.getDouble(3);
                String pttt = cursor.getString(4);

                listHoaDon.add(new HoaDon(maHD, maBan, thoiGian, tongTien, pttt));
            } while (cursor.moveToNext());
        }
        cursor.close();
        adapter.notifyDataSetChanged();
    }
}