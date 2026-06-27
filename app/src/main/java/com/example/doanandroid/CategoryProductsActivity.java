package com.example.doanandroid;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.ViewCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class CategoryProductsActivity extends AppCompatActivity {

    private static final String FIREBASE_DATABASE_URL = "https://doanandroid-84166-default-rtdb.asia-southeast1.firebasedatabase.app";
    private ImageView btnBack;
    private EditText etSearch;
    private RecyclerView rvCategoryProducts;
    private ProductVerticalAdapter productAdapter;
    private List<Product> productList = new ArrayList<>();
    private List<Product> fullProductList = new ArrayList<>();
    private String categoryId;
    private String categoryName;

    // Filters
    private TextView btnFilterPrice, btnFilterCondition, btnFilterLocation;
    private String selectedPriceRange = "Tất cả";
    private String selectedCondition = "Tất cả";
    private String selectedLocation = "Tất cả khu vực";
    private int currentSortMode = 0; // 0: None, 1: Low to High, 2: High to Low

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        supportRequestWindowFeature(Window.FEATURE_NO_TITLE);
        super.onCreate(savedInstanceState);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS, WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS);
        setContentView(R.layout.activity_category_products);

        // Receive intent data
        categoryId = getIntent().getStringExtra("CATEGORY_ID");
        categoryName = getIntent().getStringExtra("CATEGORY_NAME");
        if (categoryName == null) categoryName = "Danh mục";

        initViews();
        setupRecyclerView();
        loadProductsFromFirebase();
        
        // Listeners
        btnBack.setOnClickListener(v -> finish());
    }

    private void initViews() {
        btnBack = findViewById(R.id.btn_back);
        ImageView btnFavorite = findViewById(R.id.btn_favorite);
        etSearch = findViewById(R.id.et_search);
        rvCategoryProducts = findViewById(R.id.rv_category_products);

        btnFavorite.setOnClickListener(v -> {
            Intent intent = new Intent(CategoryProductsActivity.this, FavoritesActivity.class);
            startActivity(intent);
        });

        btnFilterPrice = findViewById(R.id.btn_filter_price);
        btnFilterCondition = findViewById(R.id.btn_filter_condition);
        btnFilterLocation = findViewById(R.id.btn_filter_location);

        setupFilterMenus();

        etSearch.setHint("Tìm kiếm trong " + categoryName + "...");

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override
            public void afterTextChanged(Editable s) {
                applyFilters();
            }
        });

        // Adjust Padding for Status Bar
        int statusBarHeight = getStatusBarHeight();
        findViewById(R.id.category_products_root).setPadding(0, statusBarHeight, 0, 0);
    }

    private void setupRecyclerView() {
        rvCategoryProducts.setLayoutManager(new LinearLayoutManager(this));
        productAdapter = new ProductVerticalAdapter(productList, product -> {
            Intent intent = new Intent(CategoryProductsActivity.this, ProductDetailActivity.class);
            intent.putExtra("product", product);
            startActivity(intent);
        });
        rvCategoryProducts.setAdapter(productAdapter);
    }

    private void loadProductsFromFirebase() {
        if (categoryId == null) return;

        DatabaseReference productsRef;
        try {
            productsRef = FirebaseDatabase.getInstance(FIREBASE_DATABASE_URL).getReference("products");
        } catch (Exception e) {
            Toast.makeText(this, "Lỗi kết nối Firebase", Toast.LENGTH_SHORT).show();
            return;
        }

        productsRef.orderByChild("category").equalTo(categoryName).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                productList.clear();
                fullProductList.clear();
                if (snapshot.exists()) {
                    for (DataSnapshot snap : snapshot.getChildren()) {
                        Product prod = snap.getValue(Product.class);
                        if (prod != null) {
                            prod.setId(snap.getKey());
                            productList.add(prod);
                            fullProductList.add(prod);
                        }
                    }
                } else {
                    Toast.makeText(CategoryProductsActivity.this, "Chưa có sản phẩm nào trong mục này!", Toast.LENGTH_SHORT).show();
                }
                productAdapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(CategoryProductsActivity.this, "Lỗi tải dữ liệu: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setupFilterMenus() {
        btnFilterPrice.setOnClickListener(v -> {
            PopupMenu popup = new PopupMenu(CategoryProductsActivity.this, btnFilterPrice);
            popup.getMenu().add("Tất cả giá");
            popup.getMenu().add("Dưới 5 triệu");
            popup.getMenu().add("5 - 15 triệu");
            popup.getMenu().add("Trên 15 triệu");
            popup.getMenu().add("Thấp đến Cao");
            popup.getMenu().add("Cao đến Thấp");
            popup.setOnMenuItemClickListener(item -> {
                String title = item.getTitle().toString();
                if (title.equals("Thấp đến Cao")) {
                    currentSortMode = 1;
                    btnFilterPrice.setText("Thấp đến Cao ▼");
                } else if (title.equals("Cao đến Thấp")) {
                    currentSortMode = 2;
                    btnFilterPrice.setText("Cao đến Thấp ▼");
                } else {
                    currentSortMode = 0;
                    selectedPriceRange = title;
                    btnFilterPrice.setText(title.equals("Tất cả giá") ? "Giá cả ▼" : title + " ▼");
                }
                applyFilters();
                return true;
            });
            popup.show();
        });

        btnFilterCondition.setOnClickListener(v -> {
            PopupMenu popup = new PopupMenu(CategoryProductsActivity.this, btnFilterCondition);
            popup.getMenu().add("Tất cả");
            popup.getMenu().add("Mới");
            popup.getMenu().add("Đã qua sử dụng");
            popup.setOnMenuItemClickListener(item -> {
                selectedCondition = item.getTitle().toString();
                btnFilterCondition.setText(selectedCondition.equals("Tất cả") ? "Tình trạng ▼" : selectedCondition + " ▼");
                applyFilters();
                return true;
            });
            popup.show();
        });

        btnFilterLocation.setOnClickListener(v -> {
            PopupMenu popup = new PopupMenu(CategoryProductsActivity.this, btnFilterLocation);
            popup.getMenu().add("Tất cả khu vực");
            popup.getMenu().add("Hà Nội");
            popup.getMenu().add("TP.HCM");
            popup.getMenu().add("Đà Nẵng");
            popup.setOnMenuItemClickListener(item -> {
                selectedLocation = item.getTitle().toString();
                btnFilterLocation.setText(selectedLocation.equals("Tất cả khu vực") ? "Khu vực ▼" : selectedLocation + " ▼");
                applyFilters();
                return true;
            });
            popup.show();
        });
    }

    private void applyFilters() {
        String query = etSearch.getText().toString().trim().toLowerCase();
        productList.clear();

        for (Product p : fullProductList) {
            boolean matchesSearch = query.isEmpty() || (p.getTitle() != null && p.getTitle().toLowerCase().contains(query));
            boolean matchesCondition = selectedCondition.equals("Tất cả") || (p.getCondition() != null && p.getCondition().equals(selectedCondition));
            boolean matchesLocation = selectedLocation.equals("Tất cả khu vực") || (p.getLocation() != null && p.getLocation().equals(selectedLocation));
            
            boolean matchesPrice = true;
            if (selectedPriceRange.equals("Dưới 5 triệu")) {
                matchesPrice = p.getPrice() < 5000000;
            } else if (selectedPriceRange.equals("5 - 15 triệu")) {
                matchesPrice = p.getPrice() >= 5000000 && p.getPrice() <= 15000000;
            } else if (selectedPriceRange.equals("Trên 15 triệu")) {
                matchesPrice = p.getPrice() > 15000000;
            }

            if (matchesSearch && matchesCondition && matchesLocation && matchesPrice) {
                productList.add(p);
            }
        }

        if (currentSortMode == 1) {
            Collections.sort(productList, (p1, p2) -> Long.compare(p1.getPrice(), p2.getPrice()));
        } else if (currentSortMode == 2) {
            Collections.sort(productList, (p1, p2) -> Long.compare(p2.getPrice(), p1.getPrice()));
        }

        productAdapter.notifyDataSetChanged();
    }

    private int getStatusBarHeight() {
        int result = 0;
        int resourceId = getResources().getIdentifier("status_bar_height", "dimen", "android");
        if (resourceId > 0) {
            result = getResources().getDimensionPixelSize(resourceId);
        }
        return result;
    }
}
