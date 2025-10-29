package com.example.walker;// PaymentActivity.java
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class PaymentActivity extends AppCompatActivity {

    private DBHelper dbHelper;
    private String email;
    private int userId;
    private String type;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_payment);

        dbHelper = new DBHelper(this);
        email = getIntent().getStringExtra("email");
        userId = dbHelper.getUserId(email);
        type = dbHelper.getUserType(email);

        TextView tvAmount = findViewById(R.id.tv_amount);
        if ("wanderer".equals(type)) {
            double spent = dbHelper.getSpent(userId);
            tvAmount.setText("Spent: $" + spent);
            RecyclerView rvEngaged = findViewById(R.id.rv_engaged_walkers);

            rvEngaged.setLayoutManager(new LinearLayoutManager(this));
            List<DBHelper.User> engagedWalkers = dbHelper.getEngagedWalkersForWanderer(userId);
            WalkerAdapter adapter = new WalkerAdapter(this, engagedWalkers, walker -> payForWalker(walker));
            rvEngaged.setAdapter(adapter);
        } else {
            double earnings = dbHelper.getEarnings(userId);
            tvAmount.setText("Earnings: $" + earnings);
        }
    }

    private void payForWalker(DBHelper.User walker) {
        // Fixed amount for simplicity
        double amount = 50.0;
        dbHelper.addPayment(userId, walker.id, amount);
        dbHelper.updateUserStatus(walker.id, "active");
        dbHelper.updateRequestStatus(userId, walker.id, "paid");
        Toast.makeText(this, "Paid $" + amount + " to " + walker.name, Toast.LENGTH_SHORT).show();
        finish();
    }
}