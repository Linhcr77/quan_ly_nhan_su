package com.example.qlns;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class StatisticFragment extends Fragment {

    TextView tvTotalEmp, tvBestEmp, tvTotalSalary, tvAttendanceText, tvAttendancePercent;
    ProgressBar progressBar;
    DatabaseHelper db;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_statistic, container, false);

        tvTotalEmp = view.findViewById(R.id.tvStatTotalEmp);
        tvBestEmp = view.findViewById(R.id.tvStatBestEmp);
        tvTotalSalary = view.findViewById(R.id.tvStatTotalSalary);
        tvAttendanceText = view.findViewById(R.id.tvStatAttendanceText);
        tvAttendancePercent = view.findViewById(R.id.tvStatAttendancePercent);
        progressBar = view.findViewById(R.id.progressBarAttendance);

        db = new DatabaseHelper(requireContext());

        // Load dữ liệu mỗi khi view được tạo
        loadStatistics();

        return view;
    }

    // Gọi lại khi fragment hiển thị lại để cập nhật số liệu mới nhất
    @Override
    public void onResume() {
        super.onResume();
        loadStatistics();
    }

    private void loadStatistics() {
        // 1. Tổng nhân sự
        int count = db.getEmployeeCount();
        tvTotalEmp.setText(String.valueOf(count));

        // 2. Nhân viên xuất sắc
        String best = db.getBestEmployee();
        tvBestEmp.setText(best);

        // 3. Tổng lương
        calculateTotalSalary();

        // 4. Tiến độ chấm công hôm nay (ĐÃ SỬA LOGIC THẬT)
        calculateTodayAttendance(count);
    }

    private void calculateTotalSalary() {
        List<Employee> list = db.getAllEmployees();
        long totalBudget = 0;

        for (Employee emp : list) {
            int workDays = db.countWorkDays(emp.getId());
            long salaryPerDay = emp.getSalary();
            totalBudget += (workDays * salaryPerDay);
        }

        DecimalFormat formatter = new DecimalFormat("#,### VNĐ");
        tvTotalSalary.setText(formatter.format(totalBudget));
    }

    private void calculateTodayAttendance(int totalEmp) {
        if (totalEmp == 0) {
            tvAttendanceText.setText("Đã chấm công: 0/0");
            tvAttendancePercent.setText("0%");
            progressBar.setProgress(0);
            return;
        }

        // Lấy ngày hôm nay
        String today = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(new Date());

        // Đếm số người đi làm hôm nay từ Database
        int presentCount = db.countPresentOnDate(today);

        // Tính phần trăm
        int percent = (int) ((float) presentCount / totalEmp * 100);

        tvAttendanceText.setText("Đã chấm công: " + presentCount + "/" + totalEmp);
        tvAttendancePercent.setText(percent + "%");
        progressBar.setProgress(percent);
    }
}