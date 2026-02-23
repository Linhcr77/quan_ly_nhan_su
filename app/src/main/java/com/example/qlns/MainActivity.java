package com.example.qlns;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import com.bumptech.glide.Glide;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import de.hdodenhof.circleimageview.CircleImageView;

public class MainActivity extends AppCompatActivity {

    BottomNavigationView bottomNavigationView;
    TextView tvHeaderUsername;
    CircleImageView imgHeaderAvatar;
    DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        bottomNavigationView = findViewById(R.id.bottomNavigation);
        tvHeaderUsername = findViewById(R.id.tvHeaderUsername);
        imgHeaderAvatar = findViewById(R.id.imgHeaderAvatar);

        db = new DatabaseHelper(this);

        loadHeaderInfo();

        // Mặc định load Home
        if (savedInstanceState == null) {
            getSupportFragmentManager().beginTransaction().replace(R.id.fragment_container, new HomeFragment()).commit();
        }

        bottomNavigationView.setOnItemSelectedListener(new BottomNavigationView.OnItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                Fragment selectedFragment = null;
                int id = item.getItemId();

                if (id == R.id.nav_home) {
                    selectedFragment = new HomeFragment();
                } else if (id == R.id.nav_attendance) {
                    // ĐÃ CHUYỂN THÀNH FRAGMENT
                    selectedFragment = new AttendanceFragment();
                } else if (id == R.id.nav_salary) {
                    // ĐÃ CHUYỂN THÀNH FRAGMENT
                    selectedFragment = new SalaryFragment();
                } else if (id == R.id.nav_statistic) {
                    // ĐÃ CHUYỂN THÀNH FRAGMENT
                    selectedFragment = new StatisticFragment();
                } else if (id == R.id.nav_account) {
                    selectedFragment = new AccountFragment();
                }

                if (selectedFragment != null) {
                    getSupportFragmentManager().beginTransaction()
                            .replace(R.id.fragment_container, selectedFragment)
                            .commit();
                    return true;
                }
                return false;
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadHeaderInfo();
    }

    private void loadHeaderInfo() {
        SharedPreferences prefs = getSharedPreferences("UserSession", MODE_PRIVATE);
        String username = prefs.getString("username", "Admin");
        tvHeaderUsername.setText(username);

        String avatarPath = db.getUserAvatar(username);
        Glide.with(this)
                .load(avatarPath)
                .placeholder(android.R.drawable.ic_menu_myplaces)
                .error(android.R.drawable.ic_menu_myplaces)
                .into(imgHeaderAvatar);
    }
}