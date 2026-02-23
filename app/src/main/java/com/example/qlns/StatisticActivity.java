package com.example.qlns;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import java.text.DecimalFormat;
import java.util.List;

public class StatisticActivity extends AppCompatActivity {

    TextView tvTotalEmp, tvTotalSalary, tvBestEmp;
    Button btnClose;
    DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_statistic);

        // Ánh xạ View
        tvTotalEmp = findViewById(R.id.tvTotalEmp);
        tvTotalSalary = findViewById(R.id.tvTotalSalary);
        tvBestEmp = findViewById(R.id.tvBestEmp);
        btnClose = findViewById(R.id.btnClose);
        db = new DatabaseHelper(this);

        // 1. Hiển thị tổng số nhân viên
        int count = db.getEmployeeCount();
        tvTotalEmp.setText(String.valueOf(count));

        // 2. Hiển thị nhân viên chăm chỉ nhất
        String bestEmp = db.getBestEmployee();
        tvBestEmp.setText(bestEmp);

        // 3. Tính tổng quỹ lương (Duyệt qua list nhân viên và cộng dồn)
        calculateTotalSalary();

        // Nút đóng
        btnClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }

    private void calculateTotalSalary() {
        List<Employee> list = db.getAllEmployees();
        long totalBudget = 0;
        long salaryPerDay = 500000; // Lương 500k/ngày

        for (Employee emp : list) {
            int workDays = db.countWorkDays(emp.getId());
            totalBudget += (workDays * salaryPerDay);
        }

        // Định dạng tiền tệ
        DecimalFormat formatter = new DecimalFormat("#,### VNĐ");
        tvTotalSalary.setText(formatter.format(totalBudget));
    }
}