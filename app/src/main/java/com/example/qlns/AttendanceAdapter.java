package com.example.qlns;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import java.util.List;
import de.hdodenhof.circleimageview.CircleImageView;

public class AttendanceAdapter extends RecyclerView.Adapter<AttendanceAdapter.ViewHolder> {

    private Context context;
    private List<AttendanceItem> listItems;

    public AttendanceAdapter(Context context, List<AttendanceItem> listItems) {
        this.context = context;
        this.listItems = listItems;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_attendance, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        final AttendanceItem item = listItems.get(position);
        Employee emp = item.getEmployee();

        holder.tvName.setText(emp.getName());
        holder.tvPosition.setText(emp.getPosition());

        // LOAD ẢNH BẰNG GLIDE
        Glide.with(context)
                .load(emp.getImagePath())
                .placeholder(android.R.drawable.ic_menu_gallery) // Ảnh chờ
                .error(android.R.drawable.ic_menu_report_image) // Ảnh lỗi
                .into(holder.imgAvatar);

        holder.cbStatus.setOnCheckedChangeListener(null);
        holder.cbStatus.setChecked(item.isPresent());
        holder.cbStatus.setOnCheckedChangeListener((buttonView, isChecked) -> item.setPresent(isChecked));
    }

    @Override
    public int getItemCount() {
        return listItems.size();
    }

    public void filterList(List<AttendanceItem> filteredList) {
        this.listItems = filteredList;
        notifyDataSetChanged();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvPosition;
        CheckBox cbStatus;
        CircleImageView imgAvatar;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvName);
            tvPosition = itemView.findViewById(R.id.tvPosition);
            cbStatus = itemView.findViewById(R.id.cbStatus);
            imgAvatar = itemView.findViewById(R.id.imgAvatar);
        }
    }
}