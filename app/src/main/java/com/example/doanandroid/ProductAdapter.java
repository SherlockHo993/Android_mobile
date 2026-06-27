package com.example.doanandroid;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import java.text.DecimalFormat;
import java.text.DecimalFormat;
import java.util.List;

public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ProductViewHolder> {

    private List<Product> products;
    private OnProductClickListener listener;

    public interface OnProductClickListener {
        void onProductClick(Product product);
    }

    public ProductAdapter(List<Product> products, OnProductClickListener listener) {
        this.products = products;
        this.listener = listener;
    }

    public void setLikedProducts() {
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_product, parent, false);
        return new ProductViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {
        Product product = products.get(position);

        holder.tvTitle.setText(product.getTitle());
        
        // Format price to Vietnamese Dong (e.g., 1.500.000 đ)
        DecimalFormat formatter = new DecimalFormat("###,###,###");
        holder.tvPrice.setText(formatter.format(product.getPrice()) + " đ");
        
        holder.tvTimestamp.setText(product.getTimestamp());
        holder.tvLikes.setText(String.valueOf(product.getLikes()));

        // Check if item is featured and set background tint for timestamp bar
        if (product.isIsFeatured()) {
            holder.tvTimestamp.setText("Tin Nổi Bật");
            holder.tvTimestamp.setTextColor(ColorParser.parseColor("#FFFFD600")); // Highlight text
        } else {
            holder.tvTimestamp.setTextColor(ColorParser.parseColor("#FFFFFFFF"));
        }

        // Load image locally
        int imageId = holder.itemView.getContext().getResources().getIdentifier(
                product.getImage(), "drawable", holder.itemView.getContext().getPackageName());
        if (imageId != 0) {
            Glide.with(holder.itemView.getContext())
                 .load(imageId)
                 .placeholder(R.color.card_bg)
                 .into(holder.ivImage);
        } else {
            Glide.with(holder.itemView.getContext())
                 .load(R.drawable.ic_image)
                 .placeholder(R.color.card_bg)
                 .into(holder.ivImage);
        }

        // Set Heart Icon State
        final boolean isLiked = FavoritesManager.getInstance().isFavorite(product.getId());
        if (isLiked) {
            holder.ivHeart.setImageResource(R.drawable.ic_heart_filled);
            holder.ivHeart.setColorFilter(null); // Keep red color
        } else {
            holder.ivHeart.setImageResource(R.drawable.ic_heart);
            holder.ivHeart.setColorFilter(ColorParser.parseColor("#FFFFFFFF")); // Make white
        }

        // Favorite Toggle Animation
        holder.btnFavorite.setOnClickListener(v -> {
            boolean currentLiked = FavoritesManager.getInstance().isFavorite(product.getId());
            FavoritesManager.getInstance().toggleFavorite(v.getContext(), product.getId());
            
            if (currentLiked) {
                holder.ivHeart.setImageResource(R.drawable.ic_heart);
                holder.ivHeart.setColorFilter(ColorParser.parseColor("#FFFFFFFF"));
                Toast.makeText(v.getContext(), "Đã bỏ thích sản phẩm!", Toast.LENGTH_SHORT).show();
            } else {
                holder.ivHeart.setImageResource(R.drawable.ic_heart_filled);
                holder.ivHeart.setColorFilter(null);
                
                // Pop scale-up animation for heart
                holder.ivHeart.setScaleX(0.7f);
                holder.ivHeart.setScaleY(0.7f);
                holder.ivHeart.animate().scaleX(1.3f).scaleY(1.3f).setDuration(150).withEndAction(() -> {
                    holder.ivHeart.animate().scaleX(1.0f).scaleY(1.0f).setDuration(100).start();
                }).start();
                Toast.makeText(v.getContext(), "Đã thích sản phẩm!", Toast.LENGTH_SHORT).show();
            }
        });

        // Card Click Animation
        holder.itemView.setOnClickListener(v -> {
            v.animate().scaleX(0.97f).scaleY(0.97f).setDuration(100).withEndAction(() -> {
                v.animate().scaleX(1.0f).scaleY(1.0f).setDuration(100).start();
                if (listener != null) {
                    listener.onProductClick(product);
                }
            }).start();
        });
    }

    @Override
    public int getItemCount() {
        return products != null ? products.size() : 0;
    }

    public static class ProductViewHolder extends RecyclerView.ViewHolder {
        ImageView ivImage;
        FrameLayout btnFavorite;
        ImageView ivHeart;
        TextView tvTimestamp;
        TextView tvLikes;
        TextView tvTitle;
        TextView tvPrice;

        public ProductViewHolder(@NonNull View itemView) {
            super(itemView);
            ivImage = itemView.findViewById(R.id.iv_product_image);
            btnFavorite = itemView.findViewById(R.id.btn_favorite);
            ivHeart = itemView.findViewById(R.id.iv_favorite_heart);
            tvTimestamp = itemView.findViewById(R.id.tv_product_timestamp);
            tvLikes = itemView.findViewById(R.id.tv_product_likes);
            tvTitle = itemView.findViewById(R.id.tv_product_title);
            tvPrice = itemView.findViewById(R.id.tv_product_price);
        }
    }

    // Helper static class to parse color safely in adapter without context dependencies
    private static class ColorParser {
        public static int parseColor(String colorStr) {
            try {
                return android.graphics.Color.parseColor(colorStr);
            } catch (Exception e) {
                return android.graphics.Color.WHITE;
            }
        }
    }
}
