package com.example.qlns;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import de.hdodenhof.circleimageview.CircleImageView;

public class HomeFragment extends Fragment {

    RecyclerView recyclerView;
    FloatingActionButton fabAdd;
    EditText edtSearch;
    Spinner spinnerFilter;

    EmployeeAdapter adapter;
    List<Employee> employeeList;
    DatabaseHelper db;

    Uri selectedImageUri = null;
    CircleImageView tempImageViewInDialog;
    String currentSearchText = "";
    String currentFilterPosition = "Tất cả";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        recyclerView = view.findViewById(R.id.recyclerView);
        fabAdd = view.findViewById(R.id.fabAdd);
        edtSearch = view.findViewById(R.id.edtSearch);
        spinnerFilter = view.findViewById(R.id.spinnerFilter);

        db = new DatabaseHelper(requireContext());
        employeeList = new ArrayList<>();

        adapter = new EmployeeAdapter(requireContext(), employeeList, this::showActionDialog);
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        recyclerView.setAdapter(adapter);

        loadDataFromDB();
        setupFilterSpinner();

        fabAdd.setOnClickListener(v -> showAddDialog());

        edtSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override
            public void afterTextChanged(Editable s) {
                currentSearchText = s.toString();
                applyFilter();
            }
        });

        spinnerFilter.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                currentFilterPosition = parent.getItemAtPosition(position).toString();
                applyFilter();
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        return view;
    }

    private void setupFilterSpinner() {
        List<String> filters = new ArrayList<>();
        filters.add("Tất cả");
        filters.addAll(PositionHelper.getPositionList());
        ArrayAdapter<String> dataAdapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, filters);
        dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerFilter.setAdapter(dataAdapter);
    }

    private void applyFilter() {
        List<Employee> filteredList = new ArrayList<>();
        for (Employee emp : employeeList) {
            boolean matchName = emp.getName().toLowerCase().contains(currentSearchText.toLowerCase());
            boolean matchPos = currentFilterPosition.equals("Tất cả") || emp.getPosition().equals(currentFilterPosition);
            if (matchName && matchPos) filteredList.add(emp);
        }
        adapter.filterList(filteredList);
    }

    private void loadDataFromDB() {
        employeeList.clear();
        employeeList.addAll(db.getAllEmployees());
        applyFilter();
    }

    ActivityResultLauncher<Intent> imagePickerLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                    Uri sourceUri = result.getData().getData();
                    String newPath = saveImageToInternalStorage(sourceUri);
                    selectedImageUri = Uri.parse(newPath);
                    if (tempImageViewInDialog != null) {
                        Glide.with(this).load(newPath).into(tempImageViewInDialog);
                    }
                }
            });

    private String saveImageToInternalStorage(Uri uri) {
        try {
            InputStream inputStream = requireActivity().getContentResolver().openInputStream(uri);
            String fileName = "emp_" + System.currentTimeMillis() + ".jpg";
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

    private void openImagePicker() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("image/*");
        imagePickerLauncher.launch(intent);
    }

    private void showAddDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        View view = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_add, null);
        builder.setView(view);

        final EditText edtName = view.findViewById(R.id.edtName);
        final EditText edtPhone = view.findViewById(R.id.edtPhone);
        final EditText edtSalary = view.findViewById(R.id.edtSalary);
        final Spinner spinnerPos = view.findViewById(R.id.spinnerPosition);
        tempImageViewInDialog = view.findViewById(R.id.imgAvatarInput);

        selectedImageUri = null;

        List<String> positions = PositionHelper.getPositionList();
        ArrayAdapter<String> posAdapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, positions);
        posAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerPos.setAdapter(posAdapter);

        // Auto-fill salary
        spinnerPos.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String selectedPos = positions.get(position);
                long suggestSalary = PositionHelper.getSalaryByPosition(selectedPos);
                edtSalary.setText(String.valueOf(suggestSalary));
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        tempImageViewInDialog.setOnClickListener(v -> openImagePicker());

        builder.setPositiveButton("Lưu", (dialog, which) -> {
            String name = edtName.getText().toString();
            String pos = spinnerPos.getSelectedItem().toString();
            String phone = edtPhone.getText().toString();
            String strSalary = edtSalary.getText().toString();

            // Xử lý lương an toàn
            long salary = 0;
            try {
                salary = strSalary.isEmpty() ? 0 : Long.parseLong(strSalary.replace(".", "").replace(",", ""));
            } catch (Exception e) {
                salary = 0;
            }

            String imagePath = (selectedImageUri != null) ? selectedImageUri.toString() : "";

            if (!name.isEmpty()) {
                if (db.addEmployee(new Employee(name, pos, phone, imagePath, salary))) {
                    Toast.makeText(requireContext(), "Đã thêm!", Toast.LENGTH_SHORT).show();
                    // QUAN TRỌNG: Load lại dữ liệu
                    loadDataFromDB();
                }
            }
        });
        builder.setNegativeButton("Hủy", null);
        builder.show();
    }

    private void showActionDialog(Employee emp) {
        String[] options = {"Sửa", "Xóa"};
        new AlertDialog.Builder(requireContext())
                .setTitle(emp.getName())
                .setItems(options, (dialog, which) -> {
                    if(which == 0) showUpdateDialog(emp);
                    else showDeleteConfirm(emp);
                }).show();
    }

    private void showUpdateDialog(final Employee emp) {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        View view = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_add, null);
        builder.setView(view);

        final EditText edtName = view.findViewById(R.id.edtName);
        final EditText edtPhone = view.findViewById(R.id.edtPhone);
        final EditText edtSalary = view.findViewById(R.id.edtSalary);
        final Spinner spinnerPos = view.findViewById(R.id.spinnerPosition);
        tempImageViewInDialog = view.findViewById(R.id.imgAvatarInput);

        List<String> positions = PositionHelper.getPositionList();
        ArrayAdapter<String> posAdapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, positions);
        posAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerPos.setAdapter(posAdapter);

        edtName.setText(emp.getName());
        edtPhone.setText(emp.getPhone());
        edtSalary.setText(String.valueOf(emp.getSalary()));
        spinnerPos.setSelection(posAdapter.getPosition(emp.getPosition()));

        selectedImageUri = null;
        if (emp.getImagePath() != null && !emp.getImagePath().isEmpty()) {
            Glide.with(this).load(emp.getImagePath()).into(tempImageViewInDialog);
            selectedImageUri = Uri.parse(emp.getImagePath());
        }

        tempImageViewInDialog.setOnClickListener(v -> openImagePicker());

        builder.setPositiveButton("Cập nhật", (dialog, which) -> {
            String name = edtName.getText().toString();
            String pos = spinnerPos.getSelectedItem().toString();
            String phone = edtPhone.getText().toString();
            String strSalary = edtSalary.getText().toString();

            long salary = 0;
            try {
                salary = strSalary.isEmpty() ? 0 : Long.parseLong(strSalary.replace(".", "").replace(",", ""));
            } catch (Exception e) { salary = 0; }

            String imagePath = (selectedImageUri != null) ? selectedImageUri.toString() : "";

            Employee updatedEmp = new Employee(emp.getId(), name, pos, phone, imagePath, salary);
            if (db.updateEmployee(updatedEmp)) {
                Toast.makeText(requireContext(), "Cập nhật thành công!", Toast.LENGTH_SHORT).show();
                loadDataFromDB();
            }
        });
        builder.setNegativeButton("Hủy", null);
        builder.show();
    }

    private void showDeleteConfirm(final Employee emp) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Cảnh báo")
                .setMessage("Xóa " + emp.getName() + "?")
                .setPositiveButton("Xóa", (dialog, which) -> {
                    if (db.deleteEmployee(emp.getId())) {
                        Toast.makeText(requireContext(), "Đã xóa!", Toast.LENGTH_SHORT).show();
                        loadDataFromDB();
                    }
                })
                .setNegativeButton("Hủy", null).show();
    }
}