package com.example.walker;// HomeWandererActivity.java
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

public class HomeWandererActivity extends AppCompatActivity {

    private DBHelper dbHelper;
    private String email;
    private int userId;
    private List<DBHelper.User> walkers;
    private WalkerAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.home_wanderer);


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
            Intent intent = new Intent(HomeWandererActivity.this, ProfileActivity.class);
            intent.putExtra("email", email);
            startActivity(intent);
        });

        Button btnPayment = findViewById(R.id.btn_payment);
        btnPayment.setOnClickListener(v -> {
            Intent intent = new Intent(HomeWandererActivity.this, PaymentActivity.class);
            intent.putExtra("email", email);
            startActivity(intent);
        });

        RecyclerView rvWalkers = findViewById(R.id.rv_walkers);
        rvWalkers.setLayoutManager(new LinearLayoutManager(this));
        walkers = dbHelper.getAllWalkers();
        adapter = new WalkerAdapter(this, walkers, this::showWalkerDetails);
        rvWalkers.setAdapter(adapter);

        Button btnBottomPayment = findViewById(R.id.btn_bottom_payment);
        btnBottomPayment.setOnClickListener(v -> {
            Intent intent = new Intent(HomeWandererActivity.this, PaymentActivity.class);
            intent.putExtra("email", email);
            startActivity(intent);
        });
    }

    private void showWalkerDetails(DBHelper.User walker) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_walker_details, null);
        builder.setView(dialogView);

        ImageView ivImage = dialogView.findViewById(R.id.iv_detail_image);
        TextView tvName = dialogView.findViewById(R.id.tv_detail_name);
        TextView tvEmail = dialogView.findViewById(R.id.tv_detail_email);
        TextView tvPhone = dialogView.findViewById(R.id.tv_detail_phone);
        TextView tvStatus = dialogView.findViewById(R.id.tv_detail_status);
        Button btnRequest = dialogView.findViewById(R.id.btn_request);

        tvName.setText(walker.name);
        tvEmail.setText(walker.email);
        tvPhone.setText(walker.phone);
        tvStatus.setText(walker.status);
        if (walker.image != null) {
            Bitmap bitmap = BitmapFactory.decodeByteArray(walker.image, 0, walker.image.length);
            ivImage.setImageBitmap(bitmap);
        }

        if ("active".equals(walker.status)) {
            btnRequest.setVisibility(View.VISIBLE);
            btnRequest.setOnClickListener(v -> {
                dbHelper.updateUserStatus(walker.id, "engaged");
                dbHelper.addRequest(userId, walker.id);
                Toast.makeText(this, "Request sent", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(HomeWandererActivity.this, MessageActivity.class);
                intent.putExtra("myId", userId);
                intent.putExtra("otherId", walker.id);
                startActivity(intent);
            });
        } else {
            btnRequest.setVisibility(View.GONE);
        }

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
        walkers = dbHelper.getAllWalkers();
        adapter = new WalkerAdapter(this, walkers, this::showWalkerDetails);
        ((RecyclerView) findViewById(R.id.rv_walkers)).setAdapter(adapter);
    }
}