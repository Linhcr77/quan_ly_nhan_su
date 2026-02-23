package com.example.qlns;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import java.text.DecimalFormat;
import java.util.List;
import de.hdodenhof.circleimageview.CircleImageView;

public class SalaryAdapter extends RecyclerView.Adapter<SalaryAdapter.ViewHolder> {

    private Context context;
    private List<Employee> listEmp;
    private DatabaseHelper db;
    private OnItemClickListener listener; // [MỚI] Biến listener

    // [MỚI] Interface để bắn sự kiện click ra ngoài
    public interface OnItemClickListener {
        void onItemClick(Employee emp);
    }

    // [MỚI] Cập nhật Constructor thêm listener
    public SalaryAdapter(Context context, List<Employee> listEmp, DatabaseHelper db, OnItemClickListener listener) {
        this.context = context;
        this.listEmp = listEmp;
        this.db = db;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_salary, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Employee emp = listEmp.get(position);
        holder.tvName.setText(emp.getName());

        Glide.with(context)
                .load(emp.getImagePath())
                .placeholder(android.R.drawable.ic_menu_gallery)
                .error(android.R.drawable.ic_menu_report_image)
                .into(holder.imgAvatar);

        // Tính công và lương
        int workDays = db.countWorkDays(emp.getId());
        holder.tvWorkDays.setText("Công: " + workDays);

        long salaryPerDay = emp.getSalary();
        long totalSalary = workDays * salaryPerDay;

        DecimalFormat formatter = new DecimalFormat("#,###");
        holder.tvTotalSalary.setText(formatter.format(totalSalary) + " VNĐ");

        holder.tvPosInfo.setText(emp.getPosition() + " (" + formatter.format(salaryPerDay) + "/ngày)");

        // [MỚI] Bắt sự kiện Click vào dòng item
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemClick(emp);
            }
        });
    }

    @Override
    public int getItemCount() {
        return listEmp.size();
    }

    public void filterList(List<Employee> filteredList) {
        this.listEmp = filteredList;
        notifyDataSetChanged();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvWorkDays, tvTotalSalary, tvPosInfo;
        CircleImageView imgAvatar;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvName);
            tvWorkDays = itemView.findViewById(R.id.tvWorkDays);
            tvTotalSalary = itemView.findViewById(R.id.tvTotalSalary);
            tvPosInfo = itemView.findViewById(R.id.tvPosInfo);
            imgAvatar = itemView.findViewById(R.id.imgAvatar);
        }
    }
}