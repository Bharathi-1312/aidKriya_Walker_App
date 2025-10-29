package com.example.walker;// HomeWalkerActivity.java
import android.content.Intent;
import android.location.LocationManager;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.app.AlertDialog;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.Toast;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;

import java.util.List;

public class HomeWalkerActivity extends AppCompatActivity {

    private DBHelper dbHelper;
    private String email;
    private int userId;
    private List<DBHelper.User> wanderers;
    private WandererAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home_walker);

        dbHelper = new DBHelper(this);
        email = getIntent().getStringExtra("email");
        userId = dbHelper.getUserId(email);

        // Location Button
        Button btnShowLocation = findViewById(R.id.btn_show_location);
        btnShowLocation.setOnClickListener(v -> LocationHandler.getInstance(this).showCurrentLocation());

        TextView tvGreeting = findViewById(R.id.tv_greeting);
        tvGreeting.setText("Hello, " + dbHelper.getUserName(email));

        Button btnProfile = findViewById(R.id.btn_profile);
        btnProfile.setOnClickListener(v -> {
            Intent intent = new Intent(HomeWalkerActivity.this, ProfileActivity.class);
            intent.putExtra("email", email);
            startActivity(intent);
        });

        Button btnPayment = findViewById(R.id.btn_payment);
        btnPayment.setOnClickListener(v -> {
            Intent intent = new Intent(HomeWalkerActivity.this, PaymentActivity.class);
            intent.putExtra("email", email);
            startActivity(intent);
        });
        Button btnSchedule = findViewById(R.id.btn_schedule);
        btnSchedule.setOnClickListener(v -> {
            startActivity(new Intent(this, WalkerScheduleActivity.class));
        });

        RecyclerView rvRequests = findViewById(R.id.rv_requests);
        rvRequests.setLayoutManager(new LinearLayoutManager(this));
        wanderers = dbHelper.getRequestsForWalker(userId);
        adapter = new WandererAdapter(this, wanderers, this::showWandererDetails);
        rvRequests.setAdapter(adapter);
    }

    private void showWandererDetails(DBHelper.User wanderer) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_wanderer_details, null);
        builder.setView(dialogView);

        ImageView ivImage = dialogView.findViewById(R.id.iv_detail_image);
        TextView tvName = dialogView.findViewById(R.id.tv_detail_name);
        TextView tvEmail = dialogView.findViewById(R.id.tv_detail_email);
        TextView tvPhone = dialogView.findViewById(R.id.tv_detail_phone);
        Button btnAccept = dialogView.findViewById(R.id.btn_accept);

        tvName.setText(wanderer.name);
        tvEmail.setText(wanderer.email);
        tvPhone.setText(wanderer.phone);
        if (wanderer.image != null) {
            Bitmap bitmap = BitmapFactory.decodeByteArray(wanderer.image, 0, wanderer.image.length);
            ivImage.setImageBitmap(bitmap);
        }

        btnAccept.setOnClickListener(v -> {
            dbHelper.updateRequestStatus(wanderer.id, userId, "accepted");
            Toast.makeText(this, "Request accepted", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(HomeWalkerActivity.this, MessageActivity.class);
            intent.putExtra("myId", userId);
            intent.putExtra("otherId", wanderer.id);
            startActivity(intent);
        });

        builder.setPositiveButton("Close", null);
        builder.show();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        LocationHandler.handlePermissionResult(this, requestCode, grantResults);
    }

    @Override
    protected void onStop() {
        super.onStop();
        // Clean up location updates
        LocationManager locationManager = (LocationManager) getSystemService(LOCATION_SERVICE);
        locationManager.removeUpdates(LocationHandler.getInstance(this));
    }
    @Override
    protected void onResume() {
        super.onResume();
        wanderers = dbHelper.getRequestsForWalker(userId);
        adapter = new WandererAdapter(this, wanderers, this::showWandererDetails);
        ((RecyclerView) findViewById(R.id.rv_requests)).setAdapter(adapter);
    }
}