package com.example.walker;// MessageActivity.java
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class MessageActivity extends AppCompatActivity {

    private DBHelper dbHelper;
    private int myId, otherId;
    private List<DBHelper.Message> messages;
    private MessageAdapter adapter;
    private EditText etMessage;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_message);

        dbHelper = new DBHelper(this);
        myId = getIntent().getIntExtra("myId", -1);
        otherId = getIntent().getIntExtra("otherId", -1);

        RecyclerView rvMessages = findViewById(R.id.rv_messages);
        rvMessages.setLayoutManager(new LinearLayoutManager(this));
        loadMessages();

        etMessage = findViewById(R.id.et_message);
        Button btnSend = findViewById(R.id.btn_send);
        btnSend.setOnClickListener(v -> {
            String message = etMessage.getText().toString().trim();
            if (!message.isEmpty()) {
                dbHelper.addMessage(myId, otherId, message);
                etMessage.setText("");
                loadMessages();
            }
        });
    }

    private void loadMessages() {
        messages = dbHelper.getMessagesBetween(myId, otherId);
        adapter = new MessageAdapter(this, messages, myId);
        ((RecyclerView) findViewById(R.id.rv_messages)).setAdapter(adapter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadMessages();
    }
}