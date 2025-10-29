package com.example.walker;// MessageAdapter.java
import android.content.Context;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class MessageAdapter extends RecyclerView.Adapter<MessageAdapter.ViewHolder> {

    private List<DBHelper.Message> messages;
    private Context context;
    private int myId;

    public MessageAdapter(Context context, List<DBHelper.Message> messages, int myId) {
        this.context = context;
        this.messages = messages;
        this.myId = myId;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.message_item, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        DBHelper.Message msg = messages.get(position);
        holder.tvMessage.setText(msg.message);
        if (msg.senderId == myId) {
            holder.tvMessage.setBackgroundColor(0xFF81C784); // green for sent
            holder.itemView.setPivotY(Gravity.END);
        } else {
            holder.tvMessage.setBackgroundColor(0xFFE0E0E0); // gray for received
            holder.itemView.setPivotY(Gravity.START);
        }
    }

    @Override
    public int getItemCount() {
        return messages.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvMessage;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvMessage = itemView.findViewById(R.id.tv_message);
        }
    }
}