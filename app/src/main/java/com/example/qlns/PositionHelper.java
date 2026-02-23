package com.example.qlns;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PositionHelper {

    // Định nghĩa mức lương cho từng chức vụ (Ví dụ)
    private static final Map<String, Long> SALARY_MAP = new HashMap<>();

    static {
        SALARY_MAP.put("Giám đốc", 2000000L);    // 2 triệu/ngày
        SALARY_MAP.put("Trưởng phòng", 1000000L);// 1 triệu/ngày
        SALARY_MAP.put("Team Leader", 800000L);  // 800k/ngày
        SALARY_MAP.put("Nhân viên", 500000L);    // 500k/ngày
        SALARY_MAP.put("Thực tập sinh", 200000L);// 200k/ngày
        SALARY_MAP.put("Bảo vệ", 300000L);       // 300k/ngày
    }

    // Lấy danh sách tên chức vụ để đổ vào Spinner
    public static List<String> getPositionList() {
        return new ArrayList<>(SALARY_MAP.keySet());
    }

    // Lấy mức lương dựa trên tên chức vụ
    public static long getSalaryByPosition(String position) {
        if (SALARY_MAP.containsKey(position)) {
            return SALARY_MAP.get(position);
        }
        return 0; // Mặc định nếu không tìm thấy
    }
}