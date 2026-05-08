package com.tracker.tracker.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.tracker.tracker.R;
import com.tracker.tracker.models.Habit;

import java.util.List;

public class HabitAdapter extends RecyclerView.Adapter<HabitAdapter.HabitViewHolder> {

    private List<Habit> habitList;
    private OnHabitCheckedListener listener;
    private OnHabitLongClickListener longClickListener;

    public interface OnHabitCheckedListener {
        void onHabitChecked(Habit habit, boolean isChecked);
    }

    public interface OnHabitLongClickListener {
        void onHabitLongClick(Habit habit);
    }

    public HabitAdapter(List<Habit> habitList, OnHabitCheckedListener listener, OnHabitLongClickListener longClickListener) {
        this.habitList = habitList;
        this.listener = listener;
        this.longClickListener = longClickListener;
    }

    @NonNull
    @Override
    public HabitViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_habit, parent, false);
        return new HabitViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull HabitViewHolder holder, int position) {
        Habit habit = habitList.get(position);
        holder.tvHabitName.setText(habit.getName());
        holder.tvHabitDesc.setText(habit.getDescription());

        // Display category and priority if available
        if (habit.getCategory() != null) {
            holder.tvCategory.setText(habit.getCategory());
            holder.tvCategory.setVisibility(View.VISIBLE);
        } else {
            holder.tvCategory.setVisibility(View.GONE);
        }

        if (habit.getPriority() != null) {
            holder.tvPriority.setText("Priorité: " + habit.getPriority());
            holder.tvPriority.setVisibility(View.VISIBLE);
        } else {
            holder.tvPriority.setVisibility(View.GONE);
        }
        
        holder.cbDone.setOnCheckedChangeListener(null);
        holder.cbDone.setChecked(habit.getDone() > 0); // Simplification: done > 0 means done today
        
        holder.cbDone.setOnCheckedChangeListener((buttonView, isChecked) -> {
            listener.onHabitChecked(habit, isChecked);
        });

        holder.itemView.setOnLongClickListener(v -> {
            if (longClickListener != null) {
                longClickListener.onHabitLongClick(habit);
            }
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return habitList.size();
    }

    public static class HabitViewHolder extends RecyclerView.ViewHolder {
        TextView tvHabitName, tvHabitDesc, tvCategory, tvPriority;
        CheckBox cbDone;

        public HabitViewHolder(@NonNull View itemView) {
            super(itemView);
            tvHabitName = itemView.findViewById(R.id.tvHabitName);
            tvHabitDesc = itemView.findViewById(R.id.tvHabitDesc);
            tvCategory = itemView.findViewById(R.id.tvCategory);
            tvPriority = itemView.findViewById(R.id.tvPriority);
            cbDone = itemView.findViewById(R.id.cbDone);
        }
    }
}
