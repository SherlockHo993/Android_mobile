package com.example.doanandroid;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.bumptech.glide.Glide;
import com.google.android.material.button.MaterialButton;
import java.text.DecimalFormat;

public class ProductDetailActivity extends AppCompatActivity {

    private ImageView ivImage, btnBack, btnFavorite;
    private TextView tvTitle, tvPrice, tvCondition, tvLocation, tvStats;
    private TextView tvDescription;
    private MaterialButton btnAddToCart, btnBuyNow;
    private Product currentProduct;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_detail);

        initViews();

        Product product = (Product) getIntent().getSerializableExtra("product");
        if (product != null) {
            currentProduct = product;
            bindData(product);
        } else {
            Toast.makeText(this, "Không tải được thông tin sản phẩm", Toast.LENGTH_SHORT).show();
            finish();
        }

        btnBack.setOnClickListener(v -> finish());
        
        btnAddToCart.setOnClickListener(v -> {
            CartManager.getInstance().addToCart(this, currentProduct);
            Toast.makeText(this, "Đã thêm vào giỏ hàng", Toast.LENGTH_SHORT).show();
        });

        btnBuyNow.setOnClickListener(v -> {
            CartManager.getInstance().addToCart(this, currentProduct);
            Intent intent = new Intent(this, CheckoutActivity.class);
            startActivity(intent);
        });
    }

    private void initViews() {
        ivImage = findViewById(R.id.iv_product_image);
        btnBack = findViewById(R.id.btn_back);
        btnFavorite = findViewById(R.id.btn_favorite_detail);
        tvTitle = findViewById(R.id.tv_product_title);
        tvPrice = findViewById(R.id.tv_product_price);
        tvCondition = findViewById(R.id.tv_product_condition);
        tvLocation = findViewById(R.id.tv_product_location);
        tvStats = findViewById(R.id.tv_product_stats);
        tvDescription = findViewById(R.id.tv_product_description);
        btnAddToCart = findViewById(R.id.btn_add_to_cart);
        btnBuyNow = findViewById(R.id.btn_buy_now);
    }

    private void bindData(Product product) {
        tvTitle.setText(product.getTitle());
        
        DecimalFormat formatter = new DecimalFormat("###,###,###");
        tvPrice.setText(formatter.format(product.getPrice()) + " đ");
        
        tvCondition.setText(product.getCondition());
        tvLocation.setText(product.getLocation());
        tvStats.setText("Đăng: " + product.getPostedDate() + " • " + product.getViews() + " lượt xem");
        tvDescription.setText(product.getDescription());
        


        // Load image locally
        int imageId = getResources().getIdentifier(product.getImage(), "drawable", getPackageName());
        if (imageId != 0) {
            Glide.with(this)
                 .load(imageId)
                 .placeholder(R.color.card_bg)
                 .into(ivImage);
        } else {
            Glide.with(this)
                 .load(R.drawable.ic_image)
                 .placeholder(R.color.card_bg)
                 .into(ivImage);
        }

        // Setup Favorite
        updateFavoriteIcon(product.getId());

        btnFavorite.setOnClickListener(v -> {
            FavoritesManager.getInstance().toggleFavorite(this, product.getId());
            updateFavoriteIcon(product.getId());
            
            boolean isLiked = FavoritesManager.getInstance().isFavorite(product.getId());
            if (isLiked) {
                Toast.makeText(this, "Đã thích sản phẩm!", Toast.LENGTH_SHORT).show();
                btnFavorite.setScaleX(0.7f);
                btnFavorite.setScaleY(0.7f);
                btnFavorite.animate().scaleX(1.3f).scaleY(1.3f).setDuration(150).withEndAction(() -> {
                    btnFavorite.animate().scaleX(1.0f).scaleY(1.0f).setDuration(100).start();
                }).start();
            } else {
                Toast.makeText(this, "Đã bỏ thích sản phẩm!", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void updateFavoriteIcon(String productId) {
        boolean isLiked = FavoritesManager.getInstance().isFavorite(productId);
        if (isLiked) {
            btnFavorite.setImageResource(android.R.drawable.btn_star_big_on);
            btnFavorite.setColorFilter(getResources().getColor(R.color.primary_purple));
        } else {
            btnFavorite.setImageResource(android.R.drawable.btn_star);
            btnFavorite.setColorFilter(android.graphics.Color.parseColor("#333333"));
        }
    }
}
