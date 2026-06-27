package com.example.doanandroid;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class FavoritesActivity extends AppCompatActivity {
    private static final String FIREBASE_DATABASE_URL = "https://doanandroid-84166-default-rtdb.asia-southeast1.firebasedatabase.app";
    private ImageView btnBack;
    private TextView tvEmptyState;
    private ProgressBar progressBar;
    private RecyclerView rvFavorites;
    private ProductVerticalAdapter productAdapter;
    private List<Product> favoriteProducts = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_favorites);

        btnBack = findViewById(R.id.btn_back);
        tvEmptyState = findViewById(R.id.tv_empty_state);
        progressBar = findViewById(R.id.progress_bar);
        rvFavorites = findViewById(R.id.rv_favorites);

        // Setup RecyclerView
        rvFavorites.setLayoutManager(new LinearLayoutManager(this));
        productAdapter = new ProductVerticalAdapter(favoriteProducts, product -> {
            Intent intent = new Intent(FavoritesActivity.this, ProductDetailActivity.class);
            intent.putExtra("product", product);
            startActivity(intent);
        });
        rvFavorites.setAdapter(productAdapter);

        // Click listeners
        btnBack.setOnClickListener(v -> finish());

        loadFavoriteProducts();
    }

    private void loadFavoriteProducts() {
        Set<String> favIds = FavoritesManager.getInstance().getFavoriteProductIds();
        
        if (favIds == null || favIds.isEmpty()) {
            progressBar.setVisibility(View.GONE);
            tvEmptyState.setVisibility(View.VISIBLE);
            return;
        }

        DatabaseReference ref = FirebaseDatabase.getInstance(FIREBASE_DATABASE_URL).getReference("products");
        ref.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                favoriteProducts.clear();
                for (DataSnapshot child : snapshot.getChildren()) {
                    if (favIds.contains(child.getKey())) {
                        Product p = child.getValue(Product.class);
                        if (p != null) {
                            p.setId(child.getKey());
                            favoriteProducts.add(p);
                        }
                    }
                }
                
                progressBar.setVisibility(View.GONE);
                productAdapter.notifyDataSetChanged();
                
                if (favoriteProducts.isEmpty()) {
                    tvEmptyState.setVisibility(View.VISIBLE);
                } else {
                    tvEmptyState.setVisibility(View.GONE);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(FavoritesActivity.this, "Lỗi tải danh sách: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
