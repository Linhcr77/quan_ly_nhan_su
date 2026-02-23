package com.example.qlns;

public class AttendanceItem {
    private Employee employee;
    private boolean isPresent; // true: Đi làm, false: Nghỉ

    public AttendanceItem(Employee employee) {
        this.employee = employee;
        this.isPresent = false; // Mặc định chưa tích
    }

    public Employee getEmployee() {
        return employee;
    }

    public boolean isPresent() {
        return isPresent;
    }

    public void setPresent(boolean present) {
        isPresent = present;
    }
}