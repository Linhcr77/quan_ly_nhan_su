package com.example.qlns;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class AttendanceFragment extends Fragment {

    RecyclerView recyclerView;
    Button btnSave;
    TextView tvDate;
    Spinner spinnerFilter;

    AttendanceAdapter adapter;
    List<AttendanceItem> attendanceList;
    DatabaseHelper db;

    // Dùng Calendar để quản lý ngày đang chọn
    Calendar calendar = Calendar.getInstance();
    String currentDate;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_attendance, container, false);

        // Ánh xạ
        recyclerView = view.findViewById(R.id.rvAttendance);
        btnSave = view.findViewById(R.id.btnSave);
        tvDate = view.findViewById(R.id.tvDate);
        spinnerFilter = view.findViewById(R.id.spinnerFilter);

        db = new DatabaseHelper(requireContext());

        // Setup Adapter rỗng trước
        attendanceList = new ArrayList<>();
        adapter = new AttendanceAdapter(requireContext(), attendanceList);
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        recyclerView.setAdapter(adapter);

        // Hiển thị ngày hôm nay & Load dữ liệu
        updateDateDisplay();
        loadDataForDate(); // Hàm quan trọng mới

        // Setup bộ lọc
        setupFilter();

        // [MỚI] Sự kiện chọn ngày
        tvDate.setOnClickListener(v -> showDatePicker());

        // Sự kiện Lưu
        btnSave.setOnClickListener(v -> saveAttendance());

        return view;
    }

    // Hiển thị hộp thoại chọn ngày
    private void showDatePicker() {
        DatePickerDialog picker = new DatePickerDialog(requireContext(),
                (view, year, month, dayOfMonth) -> {
                    // Cập nhật Calendar theo ngày người dùng chọn
                    calendar.set(year, month, dayOfMonth);
                    // Cập nhật giao diện và load lại dữ liệu
                    updateDateDisplay();
                    loadDataForDate();
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );
        picker.show();
    }

    // Cập nhật text ngày tháng
    private void updateDateDisplay() {
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
        currentDate = sdf.format(calendar.getTime());
        tvDate.setText("Ngày: " + currentDate + " (Chạm để đổi)");
    }

    // [QUAN TRỌNG] Tải dữ liệu chấm công theo ngày đã chọn
    private void loadDataForDate() {
        attendanceList.clear();
        List<Employee> employees = db.getAllEmployees();

        for (Employee emp : employees) {
            AttendanceItem item = new AttendanceItem(emp);

            // Kiểm tra trong DB xem ngày này nhân viên đã được chấm công chưa
            int status = db.getAttendanceStatus(emp.getId(), currentDate);

            // Nếu status = 1 là Có mặt -> Tích sẵn checkbox
            item.setPresent(status == 1);

            attendanceList.add(item);
        }

        // Tạo lại adapter để refresh dữ liệu
        adapter = new AttendanceAdapter(requireContext(), attendanceList);
        recyclerView.setAdapter(adapter);

        // Áp dụng lại bộ lọc hiện tại (nếu đang lọc chức vụ)
        if (spinnerFilter.getSelectedItem() != null) {
            filterData(spinnerFilter.getSelectedItem().toString());
        }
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
        List<AttendanceItem> filtered = new ArrayList<>();
        for (AttendanceItem item : attendanceList) {
            if (position.equals("Tất cả") || item.getEmployee().getPosition().equals(position)) {
                filtered.add(item);
            }
        }
        // Gọi hàm lọc của adapter
        if(adapter != null) adapter.filterList(filtered);
    }

    private void saveAttendance() {
        int count = 0;
        for (AttendanceItem item : attendanceList) {
            // Lưu trạng thái vào ngày ĐANG CHỌN (currentDate)
            int status = item.isPresent() ? 1 : 0;
            if (db.addTimeSheet(item.getEmployee().getId(), currentDate, status)) {
                count++;
            }
        }
        Toast.makeText(requireContext(), "Đã lưu dữ liệu ngày " + currentDate, Toast.LENGTH_SHORT).show();
    }
}