package com.example.doanandroid;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.bitmap.CenterCrop;
import com.bumptech.glide.load.resource.bitmap.RoundedCorners;
import java.text.NumberFormat;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class ProductVerticalAdapter extends RecyclerView.Adapter<ProductVerticalAdapter.ProductViewHolder> {

    private List<Product> productList;
    private OnProductClickListener listener;

    public interface OnProductClickListener {
        void onProductClick(Product product);
    }

    public ProductVerticalAdapter(List<Product> productList, OnProductClickListener listener) {
        this.productList = productList;
        this.listener = listener;
    }

    public void setLikedProducts() {
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_product_vertical, parent, false);
        return new ProductViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {
        Product product = productList.get(position);
        holder.bind(product, listener);
    }

    @Override
    public int getItemCount() {
        return productList.size();
    }

    class ProductViewHolder extends RecyclerView.ViewHolder {
        ImageView ivImage, btnFavorite;
        TextView tvTitle, tvCondition, tvPrice, tvLocation, tvRating, tvViews, tvFeaturedLabel;

        public ProductViewHolder(@NonNull View itemView) {
            super(itemView);
            ivImage = itemView.findViewById(R.id.iv_product_image);
            tvTitle = itemView.findViewById(R.id.tv_product_title);
            tvCondition = itemView.findViewById(R.id.tv_product_condition);
            tvPrice = itemView.findViewById(R.id.tv_product_price);
            tvLocation = itemView.findViewById(R.id.tv_product_location);
            tvRating = itemView.findViewById(R.id.tv_product_rating);
            tvViews = itemView.findViewById(R.id.tv_product_views);
            btnFavorite = itemView.findViewById(R.id.btn_favorite);
            tvFeaturedLabel = itemView.findViewById(R.id.tv_featured_label);
        }

        public void bind(final Product product, final OnProductClickListener listener) {
            tvTitle.setText(product.getTitle());
            tvCondition.setText(product.getCondition());

            NumberFormat format = NumberFormat.getCurrencyInstance(new Locale("vi", "VN"));
            tvPrice.setText(format.format(product.getPrice()));

            tvLocation.setText(product.getLocation() + " • " + product.getPostedDate());
            tvRating.setText("5.0");
            tvViews.setText(product.getViews() + " đã bán");

            if (product.isIsFeatured()) {
                tvFeaturedLabel.setVisibility(View.VISIBLE);
            } else {
                tvFeaturedLabel.setVisibility(View.GONE);
            }

            // Load image locally
            int imageId = itemView.getContext().getResources().getIdentifier(
                    product.getImage(), "drawable", itemView.getContext().getPackageName());
            if (imageId != 0) {
                Glide.with(itemView.getContext())
                        .load(imageId)
                        .placeholder(R.drawable.ic_image)
                        .error(R.drawable.ic_image)
                        .transform(new CenterCrop(), new RoundedCorners(8))
                        .into(ivImage);
            } else {
                Glide.with(itemView.getContext())
                        .load(R.drawable.ic_image)
                        .transform(new CenterCrop(), new RoundedCorners(8))
                        .into(ivImage);
            }

            // Favorite state
            boolean isLiked = FavoritesManager.getInstance().isFavorite(product.getId());
            if (isLiked) {
                btnFavorite.setImageResource(android.R.drawable.btn_star_big_on);
                btnFavorite.setColorFilter(itemView.getContext().getResources().getColor(R.color.primary_purple));
            } else {
                btnFavorite.setImageResource(android.R.drawable.btn_star);
                btnFavorite.clearColorFilter();
            }

            btnFavorite.setOnClickListener(v -> {
                boolean currentLiked = FavoritesManager.getInstance().isFavorite(product.getId());
                FavoritesManager.getInstance().toggleFavorite(v.getContext(), product.getId());
                
                if (currentLiked) {
                    btnFavorite.setImageResource(android.R.drawable.btn_star);
                    btnFavorite.clearColorFilter();
                } else {
                    btnFavorite.setImageResource(android.R.drawable.btn_star_big_on);
                    btnFavorite.setColorFilter(itemView.getContext().getResources().getColor(R.color.primary_purple));
                }
            });

            itemView.setOnClickListener(v -> listener.onProductClick(product));
        }
    }
}
