package com.example.walker;// WandererAdapter.java (similar to WalkerAdapter for HomeWalkerActivity)
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class WandererAdapter extends RecyclerView.Adapter<WandererAdapter.ViewHolder> {

    private List<DBHelper.User> wanderers;
    private Context context;
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(DBHelper.User wanderer);
    }

    public WandererAdapter(Context context, List<DBHelper.User> wanderers, OnItemClickListener listener) {
        this.context = context;
        this.wanderers = wanderers;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.wanderer_item, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        DBHelper.User wanderer = wanderers.get(position);
        holder.tvName.setText(wanderer.name);
        holder.tvEmail.setText(wanderer.email);
        if (wanderer.image != null) {
            Bitmap bitmap = BitmapFactory.decodeByteArray(wanderer.image, 0, wanderer.image.length);
            holder.ivImage.setImageBitmap(bitmap);
        }
        holder.itemView.setOnClickListener(v -> listener.onItemClick(wanderer));
    }

    @Override
    public int getItemCount() {
        return wanderers.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivImage;
        TextView tvName, tvEmail;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            ivImage = itemView.findViewById(R.id.iv_wanderer_image);
            tvName = itemView.findViewById(R.id.tv_wanderer_name);
            tvEmail = itemView.findViewById(R.id.tv_wanderer_email);
        }
    }
}