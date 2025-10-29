package com.example.walker;// WelcomeActivity.java
import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import android.widget.Button;

public class WelcomeActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_welcome);

        Button btnSignIn = findViewById(R.id.btn_signin);
        btnSignIn.setOnClickListener(v -> startActivity(new Intent(WelcomeActivity.this, SignInActivity.class)));

        Button btnSignUp = findViewById(R.id.btn_signup);
        btnSignUp.setOnClickListener(v -> startActivity(new Intent(WelcomeActivity.this, SignupActivity.class)));
    }
}