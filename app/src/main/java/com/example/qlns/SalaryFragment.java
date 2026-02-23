package com.example.qlns;

import android.app.AlertDialog;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.pdf.PdfDocument;
import android.os.Bundle;
import android.text.InputType;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.io.File;
import java.io.FileOutputStream;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;

public class SalaryFragment extends Fragment {

    RecyclerView recyclerView;
    SalaryAdapter adapter;
    DatabaseHelper db;
    FloatingActionButton fabPrint;
    Spinner spinnerFilter;
    List<Employee> listEmp;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_salary, container, false);

        // 1. Ánh xạ
        recyclerView = view.findViewById(R.id.rvSalary);
        fabPrint = view.findViewById(R.id.fabPrint);
        spinnerFilter = view.findViewById(R.id.spinnerFilter);

        db = new DatabaseHelper(requireContext());

        // 2. Load dữ liệu
        loadData();

        // 3. Setup bộ lọc và sự kiện in
        setupFilter();
        fabPrint.setOnClickListener(v -> createPDF());

        return view;
    }

    private void loadData() {
        listEmp = db.getAllEmployees();

        // --- SỬA LỖI TẠI ĐÂY: THÊM THAM SỐ THỨ 4 (LISTENER) ---
        adapter = new SalaryAdapter(requireContext(), listEmp, db, new SalaryAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(Employee emp) {
                // Khi bấm vào nhân viên thì hiện dialog sửa lương
                showEditSalaryDialog(emp);
            }
        });
        // ------------------------------------------------------

        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        recyclerView.setAdapter(adapter);
    }

    // Hàm hiện hộp thoại sửa lương
    private void showEditSalaryDialog(final Employee emp) {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        builder.setTitle("Sửa lương: " + emp.getName());

        final EditText input = new EditText(requireContext());
        input.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        input.setHint("Nhập lương cơ bản mới");
        input.setText(String.valueOf(emp.getSalary()));
        input.setPadding(50, 30, 50, 30);

        builder.setView(input);

        builder.setPositiveButton("Lưu", (dialog, which) -> {
            String strSalary = input.getText().toString();
            if (!strSalary.isEmpty()) {
                long newSalary = Long.parseLong(strSalary);
                emp.setSalary(newSalary);

                if (db.updateEmployee(emp)) {
                    Toast.makeText(requireContext(), "Đã cập nhật lương!", Toast.LENGTH_SHORT).show();
                    loadData(); // Load lại danh sách để cập nhật số liệu
                } else {
                    Toast.makeText(requireContext(), "Lỗi cập nhật!", Toast.LENGTH_SHORT).show();
                }
            }
        });

        builder.setNegativeButton("Hủy", null);
        builder.show();
    }

    private void setupFilter() {
        List<String> filters = new ArrayList<>();
        filters.add("Tất cả");
        filters.addAll(PositionHelper.getPositionList());
        ArrayAdapter<String> adapterSpinner = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, filters);
        adapterSpinner.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerFilter.setAdapter(adapterSpinner);

        spinnerFilter.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String selectedPos = parent.getItemAtPosition(position).toString();
                filterData(selectedPos);
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void filterData(String position) {
        List<Employee> filtered = new ArrayList<>();
        for (Employee emp : listEmp) {
            if (position.equals("Tất cả") || emp.getPosition().equals(position)) {
                filtered.add(emp);
            }
        }
        adapter.filterList(filtered);
    }

    private void createPDF() {
        PdfDocument document = new PdfDocument();
        PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(595, 842, 1).create();
        PdfDocument.Page page = document.startPage(pageInfo);
        Canvas canvas = page.getCanvas();
        Paint paint = new Paint();

        paint.setColor(Color.BLACK);
        paint.setTextSize(24);
        paint.setFakeBoldText(true);
        canvas.drawText("BẢNG LƯƠNG NHÂN VIÊN", 150, 50, paint);

        int y = 100;
        DecimalFormat formatter = new DecimalFormat("#,### VNĐ");

        for (Employee emp : listEmp) {
            paint.setTextSize(16);
            paint.setFakeBoldText(true);
            canvas.drawText("NV: " + emp.getName() + " - " + emp.getPosition(), 20, y, paint);

            paint.setFakeBoldText(false);
            int workDays = db.countWorkDays(emp.getId());
            long salary = workDays * emp.getSalary();

            canvas.drawText("Công: " + workDays + " - Thực lãnh: " + formatter.format(salary), 20, y + 20, paint);

            paint.setColor(Color.LTGRAY);
            canvas.drawLine(20, y + 35, 575, y+35, paint);
            paint.setColor(Color.BLACK);

            y += 50;
        }
        document.finishPage(page);

        File file = new File(requireContext().getExternalFilesDir(null), "BangLuong.pdf");
        try {
            document.writeTo(new FileOutputStream(file));
            Toast.makeText(requireContext(), "Đã in PDF!", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            e.printStackTrace();
        }
        document.close();
    }
}