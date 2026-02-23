package com.example.qlns;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "HRM_Manager.db";
    private static final int DATABASE_VERSION = 6;

    // --- TÊN BẢNG VÀ CỘT ---

    // 1. Bảng Employee (Nhân viên)
    private static final String TABLE_EMPLOYEE = "employees";
    private static final String KEY_ID = "id";
    private static final String KEY_NAME = "name";
    private static final String KEY_POS = "position";
    private static final String KEY_PHONE = "phone";
    private static final String KEY_IMAGE = "image_path";
    private static final String KEY_SALARY = "salary"; // Lương cơ bản

    // 2. Bảng Timesheet (Chấm công)
    private static final String TABLE_TIMESHEET = "timesheets";
    private static final String KEY_TS_ID = "ts_id";
    private static final String KEY_EMP_ID = "emp_id";
    private static final String KEY_DATE = "date";
    private static final String KEY_STATUS = "status"; // 1: Có mặt, 0: Vắng

    // 3. Bảng User (Tài khoản đăng nhập)
    private static final String TABLE_USER = "users";
    private static final String KEY_USER_ID = "user_id";
    private static final String KEY_USERNAME = "username";
    private static final String KEY_PASSWORD = "password";
    private static final String KEY_USER_IMAGE = "user_image";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Tạo bảng Employee
        String createEmp = "CREATE TABLE " + TABLE_EMPLOYEE + "("
                + KEY_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + KEY_NAME + " TEXT,"
                + KEY_POS + " TEXT,"
                + KEY_PHONE + " TEXT,"
                + KEY_IMAGE + " TEXT,"
                + KEY_SALARY + " INTEGER)";
        db.execSQL(createEmp);

        // Tạo bảng Timesheet
        String createTime = "CREATE TABLE " + TABLE_TIMESHEET + "("
                + KEY_TS_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + KEY_EMP_ID + " INTEGER,"
                + KEY_DATE + " TEXT,"
                + KEY_STATUS + " INTEGER)";
        db.execSQL(createTime);

        // Tạo bảng User
        String createUser = "CREATE TABLE " + TABLE_USER + "("
                + KEY_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + KEY_USERNAME + " TEXT,"
                + KEY_PASSWORD + " TEXT,"
                + KEY_USER_IMAGE + " TEXT)";
        db.execSQL(createUser);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_EMPLOYEE);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_TIMESHEET);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USER);
        onCreate(db);
    }

    // ====================================================
    //              1. QUẢN LÝ NHÂN VIÊN
    // ====================================================

    public boolean addEmployee(Employee emp) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(KEY_NAME, emp.getName());
        values.put(KEY_POS, emp.getPosition());
        values.put(KEY_PHONE, emp.getPhone());
        values.put(KEY_IMAGE, emp.getImagePath());
        values.put(KEY_SALARY, emp.getSalary());
        long result = db.insert(TABLE_EMPLOYEE, null, values);
        db.close();
        return result != -1;
    }

    public List<Employee> getAllEmployees() {
        List<Employee> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_EMPLOYEE, null);
        if (cursor.moveToFirst()) {
            do {
                Employee emp = new Employee(
                        cursor.getInt(0), // id
                        cursor.getString(1), // name
                        cursor.getString(2), // position
                        cursor.getString(3), // phone
                        cursor.getString(4), // image_path
                        cursor.getLong(5)    // salary
                );
                list.add(emp);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    public boolean updateEmployee(Employee emp) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(KEY_NAME, emp.getName());
        values.put(KEY_POS, emp.getPosition());
        values.put(KEY_PHONE, emp.getPhone());
        values.put(KEY_IMAGE, emp.getImagePath());
        values.put(KEY_SALARY, emp.getSalary());
        int rows = db.update(TABLE_EMPLOYEE, values, KEY_ID + " = ?", new String[]{String.valueOf(emp.getId())});
        db.close();
        return rows > 0;
    }

    public boolean deleteEmployee(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        // Xóa nhân viên thì xóa luôn dữ liệu chấm công của họ để sạch DB
        db.delete(TABLE_TIMESHEET, KEY_EMP_ID + " = ?", new String[]{String.valueOf(id)});
        int rows = db.delete(TABLE_EMPLOYEE, KEY_ID + " = ?", new String[]{String.valueOf(id)});
        db.close();
        return rows > 0;
    }

    public int getEmployeeCount() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_EMPLOYEE, null);
        int count = cursor.getCount();
        cursor.close();
        return count;
    }

    // ====================================================
    //              2. QUẢN LÝ CHẤM CÔNG
    // ====================================================

    public boolean addTimeSheet(int empId, String date, int status) {
        SQLiteDatabase db = this.getWritableDatabase();

        // Bước 1: Xóa dữ liệu cũ của nhân viên đó trong ngày đó (nếu có)
        // Để tránh việc 1 người có 2 dòng chấm công trong cùng 1 ngày
        db.delete(TABLE_TIMESHEET, KEY_EMP_ID + "=? AND " + KEY_DATE + "=?", new String[]{String.valueOf(empId), date});

        // Bước 2: Thêm dữ liệu mới
        ContentValues values = new ContentValues();
        values.put(KEY_EMP_ID, empId);
        values.put(KEY_DATE, date);
        values.put(KEY_STATUS, status);
        long result = db.insert(TABLE_TIMESHEET, null, values);
        db.close();
        return result != -1;
    }

    // Đếm tổng ngày công để tính lương
    public int countWorkDays(int empId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_TIMESHEET + " WHERE " + KEY_EMP_ID + " = " + empId + " AND " + KEY_STATUS + " = 1", null);
        int count = 0;
        if (cursor.moveToFirst()) count = cursor.getInt(0);
        cursor.close();
        return count;
    }

    // [QUAN TRỌNG] Lấy trạng thái chấm công của 1 nhân viên vào 1 ngày cụ thể
    // Dùng để hiển thị lại checkbox khi chọn ngày trên lịch
    public int getAttendanceStatus(int empId, String date) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT " + KEY_STATUS + " FROM " + TABLE_TIMESHEET +
                " WHERE " + KEY_EMP_ID + " = " + empId + " AND " + KEY_DATE + " = ?", new String[]{date});

        int status = -1; // -1 nghĩa là chưa chấm công ngày này bao giờ
        if (cursor.moveToFirst()) {
            status = cursor.getInt(0);
        }
        cursor.close();
        return status;
    }

    // Đếm số người đi làm trong một ngày cụ thể (Dùng cho Thống kê)
    public int countPresentOnDate(String date) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT COUNT(*) FROM " + TABLE_TIMESHEET +
                " WHERE " + KEY_DATE + " = ? AND " + KEY_STATUS + " = 1";
        Cursor cursor = db.rawQuery(query, new String[]{date});
        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        return count;
    }

    public String getBestEmployee() {
        String result = "Chưa có";
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT " + TABLE_EMPLOYEE + "." + KEY_NAME + ", COUNT(" + TABLE_TIMESHEET + "." + KEY_STATUS + ") as days " +
                "FROM " + TABLE_EMPLOYEE + " JOIN " + TABLE_TIMESHEET +
                " ON " + TABLE_EMPLOYEE + "." + KEY_ID + " = " + TABLE_TIMESHEET + "." + KEY_EMP_ID +
                " WHERE " + TABLE_TIMESHEET + "." + KEY_STATUS + " = 1 " +
                " GROUP BY " + TABLE_EMPLOYEE + "." + KEY_ID +
                " ORDER BY days DESC LIMIT 1";
        Cursor cursor = db.rawQuery(query, null);
        if (cursor.moveToFirst()) result = cursor.getString(0) + " (" + cursor.getInt(1) + ")";
        cursor.close();
        return result;
    }

    // ====================================================
    //              3. QUẢN LÝ TÀI KHOẢN (USER)
    // ====================================================

    public boolean registerUser(String username, String password) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(KEY_USERNAME, username);
        values.put(KEY_PASSWORD, password);
        values.put(KEY_USER_IMAGE, "");
        long result = db.insert(TABLE_USER, null, values);
        db.close();
        return result != -1;
    }

    public boolean checkLogin(String username, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_USER + " WHERE " + KEY_USERNAME + " = ? AND " + KEY_PASSWORD + " = ?", new String[]{username, password});
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        return exists;
    }

    public boolean checkUserExist(String username) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_USER + " WHERE " + KEY_USERNAME + " = ?", new String[]{username});
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        return exists;
    }

    public boolean updateUserAvatar(String username, String imagePath) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(KEY_USER_IMAGE, imagePath);
        int rows = db.update(TABLE_USER, values, KEY_USERNAME + " = ?", new String[]{username});
        db.close();
        return rows > 0;
    }

    public String getUserAvatar(String username) {
        SQLiteDatabase db = this.getReadableDatabase();
        String path = "";
        Cursor cursor = db.rawQuery("SELECT " + KEY_USER_IMAGE + " FROM " + TABLE_USER + " WHERE " + KEY_USERNAME + " = ?", new String[]{username});
        if (cursor.moveToFirst()) path = cursor.getString(0);
        cursor.close();
        return path;
    }
}