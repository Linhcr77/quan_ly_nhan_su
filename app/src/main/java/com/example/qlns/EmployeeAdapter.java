package com.example.qlns;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import java.util.List;
import de.hdodenhof.circleimageview.CircleImageView;

public class EmployeeAdapter extends RecyclerView.Adapter<EmployeeAdapter.ViewHolder> {

    private Context context;
    private List<Employee> listEmployee;
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(Employee emp);
    }

    public EmployeeAdapter(Context context, List<Employee> listEmployee, OnItemClickListener listener) {
        this.context = context;
        this.listEmployee = listEmployee;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_employee, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Employee emp = listEmployee.get(position);
        holder.tvName.setText(emp.getName());
        holder.tvPosition.setText(emp.getPosition());

        // SỬA LẠI ĐOẠN NÀY (Thêm chữ R vào android.R.drawable...)
        Glide.with(context)
                .load(emp.getImagePath())
                .placeholder(android.R.drawable.ic_menu_gallery) // Ảnh chờ
                .error(android.R.drawable.ic_delete) // Ảnh lỗi (dùng tạm icon xóa nếu lỗi)
                .into(holder.imgAvatar);

        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                listener.onItemClick(emp);
            }
        });
    }

    @Override
    public int getItemCount() {
        return listEmployee.size();
    }

    public void filterList(List<Employee> filteredList) {
        this.listEmployee = filteredList;
        notifyDataSetChanged();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvPosition;
        CircleImageView imgAvatar;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvName);
            tvPosition = itemView.findViewById(R.id.tvPosition);
            imgAvatar = itemView.findViewById(R.id.imgAvatar);
        }
    }
}