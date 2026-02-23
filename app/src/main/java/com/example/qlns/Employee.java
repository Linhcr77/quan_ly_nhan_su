package com.example.qlns;

public class Employee {
    private int id;
    private String name;
    private String position;
    private String phone;
    private String imagePath;
    private long salary; // MỚI: Lương cơ bản

    // Constructor thêm mới (không cần ID)
    public Employee(String name, String position, String phone, String imagePath, long salary) {
        this.name = name;
        this.position = position;
        this.phone = phone;
        this.imagePath = imagePath;
        this.salary = salary;
    }

    // Constructor đầy đủ (có ID, dùng khi load từ DB)
    public Employee(int id, String name, String position, String phone, String imagePath, long salary) {
        this.id = id;
        this.name = name;
        this.position = position;
        this.phone = phone;
        this.imagePath = imagePath;
        this.salary = salary;
    }

    // Getter và Setter
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getPosition() { return position; }
    public void setPosition(String position) { this.position = position; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getImagePath() { return imagePath; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }
    public long getSalary() { return salary; }
    public void setSalary(long salary) { this.salary = salary; }
}