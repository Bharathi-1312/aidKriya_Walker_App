package com.example.walker;// SignupActivity.java
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;

public class SignupActivity extends AppCompatActivity {

    private ImageView ivProfileImage;
    private EditText etFullName, etEmail, etPassword, etPhone;
    private RadioGroup rgType;
    private DBHelper dbHelper;
    private byte[] imageBytes;

    private final ActivityResultLauncher<Intent> pickImageLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Uri imageUri = result.getData().getData();
                    ivProfileImage.setImageURI(imageUri);
                    imageBytes = getBytesFromUri(imageUri);
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);

        dbHelper = new DBHelper(this);

        ivProfileImage = findViewById(R.id.iv_profile_image);
        etFullName = findViewById(R.id.et_full_name);
        etEmail = findViewById(R.id.et_email);
        etPassword = findViewById(R.id.et_password);
        etPhone = findViewById(R.id.et_phone);
        rgType = findViewById(R.id.rg_type);
        Button btnSignup = findViewById(R.id.btn_signup);

        ivProfileImage.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
            intent.setType("image/*");
            pickImageLauncher.launch(intent);
        });

        btnSignup.setOnClickListener(v -> {
            String name = etFullName.getText().toString().trim();
            String email = etEmail.getText().toString().trim();
            String password = etPassword.getText().toString().trim();
            String phone = etPhone.getText().toString().trim();
            int selectedId = rgType.getCheckedRadioButtonId();
            String type = "";
            if (selectedId == R.id.rb_wanderer) {
                type = "wanderer";
            } else if (selectedId == R.id.rb_walker) {
                type = "walker";
            }

            if (name.isEmpty() || email.isEmpty() || password.isEmpty() || phone.isEmpty() || type.isEmpty() || imageBytes == null) {
                Toast.makeText(this, "Fill all fields and select image", Toast.LENGTH_SHORT).show();
            } else {
                long id = dbHelper.addUser(name, email, password, type, imageBytes, phone);
                if (id > 0) {
                    Toast.makeText(this, "Signup successful", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(this, "Signup failed (email may be in use)", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private byte[] getBytesFromUri(Uri uri) {
        try {
            InputStream inputStream = getContentResolver().openInputStream(uri);
            ByteArrayOutputStream byteBuffer = new ByteArrayOutputStream();
            int bufferSize = 1024;
            byte[] buffer = new byte[bufferSize];
            int len;
            while ((len = inputStream.read(buffer)) != -1) {
                byteBuffer.write(buffer, 0, len);
            }
            inputStream.close();
            return byteBuffer.toByteArray();
        } catch (Exception e) {
            Toast.makeText(this, "Error loading image", Toast.LENGTH_SHORT).show();
            return null;
        }
    }
}