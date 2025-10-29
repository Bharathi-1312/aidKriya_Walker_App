package com.example.walker;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

public class WalkerScheduleActivity extends AppCompatActivity {

    private RecyclerView rvSchedule;
    private ScheduleAdapter adapter;
    private List<TimeSlot> timeSlots;
    private DBHelper dbHelper;
    private int userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_walker_scheduler);

        dbHelper = new DBHelper(this);
        userId = getIntent().getIntExtra("user_id", -1);

        rvSchedule = findViewById(R.id.rv_schedule);
        Button btnSave = findViewById(R.id.btn_save_schedule);
        TextView tvTitle = findViewById(R.id.tv_title);

        tvTitle.setText("📅 Set Your Availability");
        rvSchedule.setLayoutManager(new GridLayoutManager(this, 4));

        loadSchedule();

        btnSave.setOnClickListener(v -> {
            saveSchedule();
            Toast.makeText(this, "✅ Schedule saved!", Toast.LENGTH_SHORT).show();
        });
    }

    private void loadSchedule() {
        timeSlots = new ArrayList<>();
        String[] times = {"9AM", "10AM", "11AM", "12PM", "1PM", "2PM", "3PM", "4PM",
                "5PM", "6PM", "7PM", "8PM", "9PM"};

        for (String time : times) {
            TimeSlot slot = new TimeSlot();
            slot.time = time;
            slot.isAvailable = false; // Default
            timeSlots.add(slot);
        }

        adapter = new ScheduleAdapter(timeSlots, slot -> {
            slot.isAvailable = !slot.isAvailable;
            adapter.notifyDataSetChanged();
        });
        rvSchedule.setAdapter(adapter);
    }

    private void saveSchedule() {
        // Save to payments table as schedule (reusing existing table)
        for (TimeSlot slot : timeSlots) {
            if (slot.isAvailable) {
                dbHelper.addScheduleSlot(userId, slot.time, 1.0); // 1.0 = available
            }
        }
    }
}