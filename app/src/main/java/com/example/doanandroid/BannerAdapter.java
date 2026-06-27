package com.example.doanandroid;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.button.MaterialButton;
import java.util.List;

public class BannerAdapter extends RecyclerView.Adapter<BannerAdapter.BannerViewHolder> {

    private List<Banner> banners;

    public BannerAdapter(List<Banner> banners) {
        this.banners = banners;
    }

    @NonNull
    @Override
    public BannerViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_banner, parent, false);
        return new BannerViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull BannerViewHolder holder, int position) {
        Banner banner = banners.get(position);

        holder.tvTitle.setText(banner.getTitle().toUpperCase());
        holder.tvSubtitle.setText(banner.getSubtitle());
        holder.btnAction.setText(banner.getActionText());

        // Parse hex color and set background
        try {
            if (banner.getBackgroundColor() != null) {
                holder.layoutBg.setBackgroundColor(Color.parseColor(banner.getBackgroundColor()));
            }
        } catch (Exception e) {
            holder.layoutBg.setBackgroundColor(Color.parseColor("#FFFF6B35")); // Fallback color
        }

        // Set image dynamically
        int imageId = holder.itemView.getContext().getResources().getIdentifier(
                banner.getImage(), "drawable", holder.itemView.getContext().getPackageName());
        
        if (imageId != 0) {
            holder.ivImage.setImageResource(imageId);
        } else {
            // fallback graphic
            holder.ivImage.setImageResource(R.drawable.banner_store);
        }

        holder.btnAction.setOnClickListener(v -> {
            Toast.makeText(holder.itemView.getContext(), "Đang điều hướng đến: " + banner.getActionUrl(), Toast.LENGTH_SHORT).show();
        });
    }

    @Override
    public int getItemCount() {
        return banners != null ? banners.size() : 0;
    }

    public static class BannerViewHolder extends RecyclerView.ViewHolder {
        RelativeLayout layoutBg;
        ImageView ivImage;
        TextView tvTitle;
        TextView tvSubtitle;
        MaterialButton btnAction;

        public BannerViewHolder(@NonNull View itemView) {
            super(itemView);
            layoutBg = itemView.findViewById(R.id.layout_banner_bg);
            ivImage = itemView.findViewById(R.id.iv_banner_image);
            tvTitle = itemView.findViewById(R.id.tv_banner_title);
            tvSubtitle = itemView.findViewById(R.id.tv_banner_subtitle);
            btnAction = itemView.findViewById(R.id.btn_banner_action);
        }
    }
}
