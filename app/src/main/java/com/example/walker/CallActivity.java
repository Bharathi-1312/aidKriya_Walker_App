package com.example.walker;// CallActivity.java (new file)
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class CallActivity extends AppCompatActivity {

    private String phoneNumber;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_call);

        String contactName = getIntent().getStringExtra("contact_name");
        phoneNumber = getIntent().getStringExtra("phone_number");

        TextView tvStatus = findViewById(R.id.tv_call_status);
        TextView tvName = findViewById(R.id.tv_contact_name);
        TextView tvNumber = findViewById(R.id.tv_phone_number);
        Button btnEnd = findViewById(R.id.btn_end_call);

        tvName.setText(contactName);
        tvNumber.setText(phoneNumber);

        // Start the actual call immediately
        makeCall();

        btnEnd.setOnClickListener(v -> {
            // Note: Can't easily end system call from here; this just finishes the activity
            finish();
        });
    }

    private void makeCall() {
        Intent intent = new Intent(Intent.ACTION_CALL, Uri.parse("tel:" + phoneNumber));
        if (intent.resolveActivity(getPackageManager()) != null) {
            startActivity(intent);
        }
        // Finish after starting call to let system UI take over
        finish();
    }
}