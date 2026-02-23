package com.example.qlns;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.bumptech.glide.Glide;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import de.hdodenhof.circleimageview.CircleImageView;

public class AccountFragment extends Fragment {

    CircleImageView imgAccountAvatar;
    TextView tvAccountName;
    Button btnLogout;
    DatabaseHelper db;
    String currentUsername;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_account, container, false);

        imgAccountAvatar = view.findViewById(R.id.imgAccountAvatar);
        tvAccountName = view.findViewById(R.id.tvAccountName);
        btnLogout = view.findViewById(R.id.btnLogoutFragment);
        db = new DatabaseHelper(requireContext());

        // 1. Lấy tên user đang đăng nhập
        SharedPreferences prefs = requireActivity().getSharedPreferences("UserSession", Context.MODE_PRIVATE);
        currentUsername = prefs.getString("username", "Admin");
        tvAccountName.setText(currentUsername);

        // 2. Load ảnh hiện tại (Nếu không có thì Glide tự hiện ảnh placeholder mặc định)
        loadUserAvatar();

        // 3. Sự kiện click vào ảnh để đổi
        imgAccountAvatar.setOnClickListener(v -> openImagePicker());

        // 4. Đăng xuất
        btnLogout.setOnClickListener(v -> {
            // Xóa session
            SharedPreferences.Editor editor = prefs.edit();
            editor.clear();
            editor.apply();

            Intent intent = new Intent(getActivity(), LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            if (getActivity() != null) getActivity().finish();
        });

        return view;
    }

    private void loadUserAvatar() {
        String path = db.getUserAvatar(currentUsername);

        // Dùng Glide để load. Nếu path rỗng, nó sẽ hiện placeholder
        Glide.with(this)
                .load(path)
                .placeholder(android.R.drawable.ic_menu_myplaces) // Ảnh mặc định có sẵn của Android
                .error(android.R.drawable.ic_menu_myplaces)
                .into(imgAccountAvatar);
    }

    // --- XỬ LÝ CHỌN ẢNH ---
    ActivityResultLauncher<Intent> imagePickerLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                    Uri sourceUri = result.getData().getData();
                    // Copy ảnh vào bộ nhớ trong
                    String newPath = saveImageToInternalStorage(sourceUri);

                    // Lưu đường dẫn vào Database
                    if (db.updateUserAvatar(currentUsername, newPath)) {
                        Toast.makeText(requireContext(), "Đã cập nhật ảnh!", Toast.LENGTH_SHORT).show();
                        // Load lại ảnh lên giao diện
                        loadUserAvatar();
                    }
                }
            });

    private void openImagePicker() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("image/*");
        imagePickerLauncher.launch(intent);
    }

    private String saveImageToInternalStorage(Uri uri) {
        try {
            InputStream inputStream = requireActivity().getContentResolver().openInputStream(uri);
            String fileName = "user_" + currentUsername + "_" + System.currentTimeMillis() + ".jpg";
            File file = new File(requireContext().getFilesDir(), fileName);
            FileOutputStream outputStream = new FileOutputStream(file);
            byte[] buffer = new byte[1024];
            int length;
            while ((length = inputStream.read(buffer)) > 0) outputStream.write(buffer, 0, length);
            outputStream.close();
            inputStream.close();
            return file.getAbsolutePath();
        } catch (Exception e) { return ""; }
    }
}