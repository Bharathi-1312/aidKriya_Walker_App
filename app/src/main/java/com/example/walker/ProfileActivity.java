package com.example.walker;// ProfileActivity.java
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;

public class ProfileActivity extends AppCompatActivity {

    private DBHelper dbHelper;
    private String email;
    private int userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        dbHelper = new DBHelper(this);
        email = getIntent().getStringExtra("email");
        userId = dbHelper.getUserId(email);

        ImageView ivImage = findViewById(R.id.iv_profile_image);
        TextView tvName = findViewById(R.id.tv_name);
        TextView tvEmail = findViewById(R.id.tv_email);
        TextView tvPhone = findViewById(R.id.tv_phone);
        TextView tvType = findViewById(R.id.tv_type);

        tvName.setText(dbHelper.getUserName(email));
        tvEmail.setText(email);
        tvPhone.setText(dbHelper.getUserPhone(userId));
        tvType.setText(dbHelper.getUserType(email));

        byte[] image = dbHelper.getUserImage(userId);
        if (image != null) {
            Bitmap bitmap = BitmapFactory.decodeByteArray(image, 0, image.length);
            ivImage.setImageBitmap(bitmap);
        }

        Button btnBack = findViewById(R.id.btn_back);
        btnBack.setOnClickListener(v -> finish());
    }
}