package com.example.walker;// WalkerAdapter.java (for HomeWandererActivity RecyclerView)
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

public class WalkerAdapter extends RecyclerView.Adapter<WalkerAdapter.ViewHolder> {

    private List<DBHelper.User> walkers;
    private Context context;
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(DBHelper.User walker);
    }

    public WalkerAdapter(Context context, List<DBHelper.User> walkers, OnItemClickListener listener) {
        this.context = context;
        this.walkers = walkers;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.walker_item, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        DBHelper.User walker = walkers.get(position);
        holder.tvName.setText(walker.name);
        holder.tvEmail.setText(walker.email);
        holder.tvStatus.setText(walker.status);
        if (walker.image != null) {
            Bitmap bitmap = BitmapFactory.decodeByteArray(walker.image, 0, walker.image.length);
            holder.ivImage.setImageBitmap(bitmap);
        }
        holder.itemView.setOnClickListener(v -> listener.onItemClick(walker));
    }

    @Override
    public int getItemCount() {
        return walkers.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivImage;
        TextView tvName, tvEmail, tvStatus;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            ivImage = itemView.findViewById(R.id.iv_walker_image);
            tvName = itemView.findViewById(R.id.tv_walker_name);
            tvEmail = itemView.findViewById(R.id.tv_walker_email);
            tvStatus = itemView.findViewById(R.id.tv_walker_status);
        }
    }
}