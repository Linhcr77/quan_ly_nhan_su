package com.example.qlns;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class AttendanceActivity extends AppCompatActivity {

    RecyclerView recyclerView;
    Button btnSave;
    TextView tvDate;
    Spinner spinnerFilter;

    AttendanceAdapter adapter;
    List<AttendanceItem> attendanceList; // List gốc
    DatabaseHelper db;
    String currentDate;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_attendance);

        recyclerView = findViewById(R.id.rvAttendance);
        btnSave = findViewById(R.id.btnSave);
        tvDate = findViewById(R.id.tvDate);
        spinnerFilter = findViewById(R.id.spinnerFilter);
        db = new DatabaseHelper(this);

        currentDate = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(new Date());
        tvDate.setText("Ngày: " + currentDate);

        prepareData();

        // Setup Adapter
        adapter = new AttendanceAdapter(this, attendanceList);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        // Setup Spinner
        setupFilter();

        btnSave.setOnClickListener(v -> saveAttendance());
    }

    private void prepareData() {
        attendanceList = new ArrayList<>();
        List<Employee> employees = db.getAllEmployees();
        for (Employee emp : employees) {
            attendanceList.add(new AttendanceItem(emp));
        }
    }

    private void setupFilter() {
        List<String> filters = new ArrayList<>();
        filters.add("Tất cả");
        filters.addAll(PositionHelper.getPositionList());

        ArrayAdapter<String> adapterSpinner = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, filters);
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
        adapter.filterList(filtered);
    }

    private void saveAttendance() {
        int count = 0;
        for (AttendanceItem item : attendanceList) {
            int status = item.isPresent() ? 1 : 0;
            if (db.addTimeSheet(item.getEmployee().getId(), currentDate, status)) {
                count++;
            }
        }
        Toast.makeText(this, "Đã lưu " + count + " dòng!", Toast.LENGTH_SHORT).show();
        finish();
    }
}