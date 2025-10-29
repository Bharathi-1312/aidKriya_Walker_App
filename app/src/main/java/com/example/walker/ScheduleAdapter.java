package com.example.walker;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class ScheduleAdapter extends RecyclerView.Adapter<ScheduleAdapter.ViewHolder> {

    private List<TimeSlot> slots;
    private OnSlotClickListener listener;

    public interface OnSlotClickListener {
        void onSlotClick(TimeSlot slot);
    }

    public ScheduleAdapter(List<TimeSlot> slots, OnSlotClickListener listener) {
        this.slots = slots;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_time_slot, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        TimeSlot slot = slots.get(position);
        holder.tvTime.setText(slot.time);

        if (slot.isAvailable) {
            holder.tvTime.setBackgroundColor(Color.GREEN);
            holder.tvTime.setTextColor(Color.WHITE);
        } else {
            holder.tvTime.setBackgroundColor(Color.GRAY);
            holder.tvTime.setTextColor(Color.WHITE);
        }

        holder.itemView.setOnClickListener(v -> listener.onSlotClick(slot));
    }

    @Override
    public int getItemCount() {
        return slots.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTime;
        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTime = itemView.findViewById(R.id.tv_time);
        }
    }
}