package com.example.doanandroid;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.ViewCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.ViewPager2;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

public class HomeActivity extends AppCompatActivity {

    private static final String FIREBASE_DATABASE_URL = "https://doanandroid-84166-default-rtdb.asia-southeast1.firebasedatabase.app";

    // Header Views
    private ImageView btnBack;
    private TextView tvAppName, tvAppSlogan;
    private ImageView btnFavoritesList, btnNotifications;
    private EditText etSearch;
    private FrameLayout btnSearchSubmit;

    // Categories
    private RecyclerView rvCategories;
    private List<Category> categoryList = new ArrayList<>();
    private CategoryAdapter categoryAdapter;

    // Banners Slider
    private ViewPager2 vpBanners;
    private LinearLayout layoutBannerIndicators;
    private List<Banner> bannerList = new ArrayList<>();
    private BannerAdapter bannerAdapter;
    private final Handler bannerHandler = new Handler(Looper.getMainLooper());
    private Runnable bannerRunnable;

    // Products
    private TextView tvSectionTitle, tvSectionSubtitle;
    private TextView btnSeeMore;
    private RecyclerView rvProducts;
    private List<Product> allProductsList = new ArrayList<>();
    private List<Product> displayedProductsList = new ArrayList<>();
    private ProductAdapter productAdapter;

    // Bottom Navigation Custom
    private LinearLayout tabHome, tabManage, tabContact, tabAccount;
    private ImageView ivTabHome, ivTabManage, ivTabContact, ivTabAccount;
    private TextView tvTabHome, tvTabManage, tvTabContact, tvTabAccount;
    private FloatingActionButton fabPost;

    // Current category filtering (Default: cat_09 for Speakers/Loa as in the screenshot)
    private String selectedCategoryId = "cat_09";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Fullscreen translucent status bar for immersive header
        supportRequestWindowFeature(Window.FEATURE_NO_TITLE);
        
        super.onCreate(savedInstanceState);
        
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS);
        
        setContentView(R.layout.activity_home);

        // Bind Views
        initViews();

        // Adjust Padding for Status Bar
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.home_root), (v, insets) -> {
            // Apply padding to root view layout_header
            View header = findViewById(R.id.layout_header);
            if (header != null) {
                header.setPadding(0, getStatusBarHeight(), 0, dpToPx(24));
            }
            return insets;
        });

        // Initialize lists and adapters
        setupRecyclerViews();

        // 1. First load from offline JSON assets to render UI instantly (Cache-first design)
        loadOfflineData();

        // 2. Fetch live data from Firebase Database to update dynamically
        loadFirebaseData();

        // Setup Interactions & Listeners
        setupListeners();

        // Setup Banner Auto Scroll
        setupBannerAutoScroll();

        // Sync 120 products to Firebase (Runs once)
        DataSeederAll.seedData();
    }

    // Removed old sync method

    private void initViews() {
        btnBack = findViewById(R.id.btn_back);
        tvAppName = findViewById(R.id.tv_app_name);
        tvAppSlogan = findViewById(R.id.tv_app_slogan);
        View btnCart = findViewById(R.id.btn_cart);
        if (btnCart != null) {
            btnCart.setOnClickListener(v -> {
                Intent intent = new Intent(HomeActivity.this, CartActivity.class);
                startActivity(intent);
            });
        }

        btnFavoritesList = findViewById(R.id.btn_favorites_list);
        
        etSearch = findViewById(R.id.et_search);
        btnSearchSubmit = findViewById(R.id.btn_search_submit);

        rvCategories = findViewById(R.id.rv_categories);
        vpBanners = findViewById(R.id.vp_banners);
        layoutBannerIndicators = findViewById(R.id.layout_banner_indicators);

        tvSectionTitle = findViewById(R.id.tv_section_title);
        tvSectionSubtitle = findViewById(R.id.tv_section_subtitle);
        btnSeeMore = findViewById(R.id.btn_see_more);
        rvProducts = findViewById(R.id.rv_products);

        tabHome = findViewById(R.id.tab_home);
        tabManage = findViewById(R.id.tab_manage);
        tabContact = findViewById(R.id.tab_contact);
        tabAccount = findViewById(R.id.tab_account);

        ivTabHome = findViewById(R.id.iv_tab_home);
        ivTabManage = findViewById(R.id.iv_tab_manage);
        ivTabContact = findViewById(R.id.iv_tab_contact);
        ivTabAccount = findViewById(R.id.iv_tab_account);

        tvTabHome = findViewById(R.id.tv_tab_home);
        tvTabManage = findViewById(R.id.tv_tab_manage);
        tvTabContact = findViewById(R.id.tv_tab_contact);
        tvTabAccount = findViewById(R.id.tv_tab_account);

        fabPost = findViewById(R.id.fab_post);
    }

    private void setupRecyclerViews() {
        // Categories list: 2-Row Horizontal Scroll Grid
        GridLayoutManager categoriesLayout = new GridLayoutManager(this, 2, GridLayoutManager.HORIZONTAL, false);
        rvCategories.setLayoutManager(categoriesLayout);
        
        categoryAdapter = new CategoryAdapter(categoryList, category -> {
            Intent intent = new Intent(HomeActivity.this, CategoryProductsActivity.class);
            intent.putExtra("CATEGORY_ID", category.getId());
            intent.putExtra("CATEGORY_NAME", category.getName());
            startActivity(intent);
        });
        rvCategories.setAdapter(categoryAdapter);

        // Banners slider
        bannerAdapter = new BannerAdapter(bannerList);
        vpBanners.setAdapter(bannerAdapter);

        // Products horizontal list
        rvProducts.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        productAdapter = new ProductAdapter(displayedProductsList, product -> {
            Intent intent = new Intent(HomeActivity.this, ProductDetailActivity.class);
            intent.putExtra("product", product);
            startActivity(intent);
        });
        rvProducts.setAdapter(productAdapter);
    }

    private void setupListeners() {
        // Back press finishes activity (goes to login)
        btnBack.setOnClickListener(v -> finish());

        // Header Top Actions
        btnFavoritesList.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, FavoritesActivity.class);
            startActivity(intent);
        });

        // Search action
        btnSearchSubmit.setOnClickListener(v -> {
            // Eye-catching spin animation for the loading_ring background
            android.animation.ObjectAnimator spinAnim = android.animation.ObjectAnimator.ofInt(btnSearchSubmit.getBackground(), "level", 0, 10000);
            spinAnim.setDuration(600);
            spinAnim.setInterpolator(new android.view.animation.AccelerateDecelerateInterpolator());
            spinAnim.start();

            // Satisfying bounce scale animation
            btnSearchSubmit.animate().scaleX(0.8f).scaleY(0.8f).setDuration(150).withEndAction(() -> {
                btnSearchSubmit.animate().scaleX(1.0f).scaleY(1.0f).setDuration(150).start();
                performSearch();
            }).start();
        });
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                performSearch();
            }
            @Override
            public void afterTextChanged(Editable s) {}
        });

        // Bottom Tab Clicks
        tabHome.setOnClickListener(v -> selectTab(v, ivTabHome, tvTabHome, "Trang chủ"));
        tabManage.setOnClickListener(v -> selectTab(v, ivTabManage, tvTabManage, "Quản lý tin"));
        tabContact.setOnClickListener(v -> selectTab(v, ivTabContact, tvTabContact, "Liên hệ"));
        tabAccount.setOnClickListener(v -> selectTab(v, ivTabAccount, tvTabAccount, "Tài khoản"));

        // Floating Action Button (Post) Animation
        fabPost.setOnClickListener(v -> {
            fabPost.animate().scaleX(0.8f).scaleY(0.8f).rotation(45).setDuration(150).withEndAction(() -> {
                fabPost.animate().scaleX(1.0f).scaleY(1.0f).rotation(0).setDuration(150).start();
                Toast.makeText(HomeActivity.this, "Mở màn hình đăng tin đồ điện tử!", Toast.LENGTH_SHORT).show();
            }).start();
        });

        // See More Button Click
        btnSeeMore.setOnClickListener(v -> {
            Toast.makeText(this, "Xem thêm toàn bộ danh sách " + tvSectionTitle.getText(), Toast.LENGTH_SHORT).show();
        });
    }

    private void selectTab(View tab, ImageView iv, TextView tv, String label) {
        // Subtle click scale animation
        tab.animate().scaleX(0.9f).scaleY(0.9f).setDuration(100).withEndAction(() -> {
            tab.animate().scaleX(1.0f).scaleY(1.0f).setDuration(100).start();
        }).start();

        // Reset all tabs colors to grey
        int grey = Color.parseColor("#FF777777");
        ivTabHome.setColorFilter(grey);
        tvTabHome.setTextColor(grey);
        tvTabHome.setTypeface(null, android.graphics.Typeface.NORMAL);

        ivTabManage.setColorFilter(grey);
        tvTabManage.setTextColor(grey);
        tvTabManage.setTypeface(null, android.graphics.Typeface.NORMAL);

        ivTabContact.setColorFilter(grey);
        tvTabContact.setTextColor(grey);
        tvTabContact.setTypeface(null, android.graphics.Typeface.NORMAL);

        ivTabAccount.setColorFilter(grey);
        tvTabAccount.setTextColor(grey);
        tvTabAccount.setTypeface(null, android.graphics.Typeface.NORMAL);

        // Highlight selected tab with Golden Yellow
        int highlight = Color.parseColor("#FFFFD600");
        iv.setColorFilter(highlight);
        tv.setTextColor(highlight);
        tv.setTypeface(null, android.graphics.Typeface.BOLD);

        Toast.makeText(this, "Chuyển sang mục: " + label, Toast.LENGTH_SHORT).show();
    }

    private String getCategoryNameById(String id) {
        for (Category cat : categoryList) {
            if (cat.getId().equals(id)) {
                return cat.getName();
            }
        }
        if ("cat_09".equals(id)) return "Loa";
        return "";
    }

    private void performSearch() {
        String query = etSearch.getText().toString().trim().toLowerCase();
        displayedProductsList.clear();

        String selectedCategoryName = getCategoryNameById(selectedCategoryId);

        for (Product product : allProductsList) {
            // Apply category filter if search is empty, otherwise search globally in title
            if (query.isEmpty()) {
                if (product.getCategory() != null && product.getCategory().equals(selectedCategoryName)) {
                    displayedProductsList.add(product);
                }
            } else {
                if (product.getTitle() != null && product.getTitle().toLowerCase().contains(query)) {
                    displayedProductsList.add(product);
                }
            }
        }
        productAdapter.notifyDataSetChanged();
    }

    private void filterProducts(String categoryName) {
        tvSectionTitle.setText(categoryName);
        tvSectionSubtitle.setText("Vì bạn đã xem gần đây");
        performSearch();
    }

    private void loadOfflineData() {
        try {
            String json = loadJSONFromAsset();
            if (json != null) {
                parseJSON(json);
            }
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Không thể tải dữ liệu offline!", Toast.LENGTH_SHORT).show();
        }
    }

    private String loadJSONFromAsset() {
        String json;
        try {
            InputStream is = getAssets().open("firebase_marketplace_data.json");
            int size = is.available();
            byte[] buffer = new byte[size];
            is.read(buffer);
            is.close();
            json = new String(buffer, StandardCharsets.UTF_8);
        } catch (Exception ex) {
            ex.printStackTrace();
            return null;
        }
        return json;
    }

    private void parseJSON(String jsonString) {
        try {
            JSONObject root = new JSONObject(jsonString);

            // Parse App Config
            if (root.has("appConfig")) {
                JSONObject appConfig = root.getJSONObject("appConfig");
                tvAppName.setText(appConfig.optString("appName", "Đồ điện tử"));
                tvAppSlogan.setText(appConfig.optString("appSlogan", "Mua thì hời, bán thì lời"));
            }

            // Parse Categories
            if (root.has("categories")) {
                categoryList.clear();
                JSONObject categoriesJson = root.getJSONObject("categories");
                Iterator<String> keys = categoriesJson.keys();
                while (keys.hasNext()) {
                    String id = keys.next();
                    JSONObject item = categoriesJson.getJSONObject(id);
                    categoryList.add(new Category(
                            id,
                            item.getString("name"),
                            item.getString("icon"),
                            item.getInt("order")
                    ));
                }
                // Sort by order field
                Collections.sort(categoryList, (c1, c2) -> Integer.compare(c1.getOrder(), c2.getOrder()));
                categoryAdapter.notifyDataSetChanged();
            }

            // Parse Banners
            if (root.has("banners")) {
                bannerList.clear();
                JSONObject bannersJson = root.getJSONObject("banners");
                Iterator<String> keys = bannersJson.keys();
                while (keys.hasNext()) {
                    String id = keys.next();
                    JSONObject item = bannersJson.getJSONObject(id);
                    bannerList.add(new Banner(
                            id,
                            item.getString("title"),
                            item.getString("subtitle"),
                            item.getString("image"),
                            item.getString("actionText"),
                            item.getString("actionUrl"),
                            item.getString("backgroundColor"),
                            item.getInt("order"),
                            item.getBoolean("isActive")
                    ));
                }
                Collections.sort(bannerList, (b1, b2) -> Integer.compare(b1.getOrder(), b2.getOrder()));
                bannerAdapter.notifyDataSetChanged();
                setupBannerIndicators(bannerList.size());
            }

            // Parse Products
            if (root.has("products")) {
                allProductsList.clear();
                JSONObject productsJson = root.getJSONObject("products");
                Iterator<String> keys = productsJson.keys();
                while (keys.hasNext()) {
                    String id = keys.next();
                    JSONObject item = productsJson.getJSONObject(id);

                    List<String> subImages = new ArrayList<>();
                    if (item.has("images")) {
                        JSONArray subImgArr = item.getJSONArray("images");
                        for (int i = 0; i < subImgArr.length(); i++) {
                            subImages.add(subImgArr.getString(i));
                        }
                    }

                    allProductsList.add(new Product(
                            id,
                            item.getString("category"),
                            item.getString("title"),
                            item.getString("description"),
                            item.getLong("price"),
                            item.getLong("originalPrice"),
                            item.getString("image"),
                            subImages,
                            item.getString("timestamp"),
                            item.getString("postedDate"),
                            item.getInt("likes"),
                            item.getInt("views"),
                            item.getString("location"),
                            item.getString("sellerId"),
                            item.getString("condition"),
                            item.getBoolean("isFeatured"),
                            item.getString("status")
                    ));
                }
                
                // Local favorites parsing removed, handled by Firebase now.

                // Initial filtering for default category (Loa)
                filterProducts("Loa");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void loadFirebaseData() {
        FirebaseDatabase database;
        try {
            database = FirebaseDatabase.getInstance(FIREBASE_DATABASE_URL);
        } catch (Exception e) {
            // Firebase setup missing or offline, keep using local cache
            return;
        }

        SessionManager session = new SessionManager(this);
        String username = session.getUsername();
        if (!username.equals("guest")) {
            DatabaseReference cartRef = database.getReference("carts").child(username);
            cartRef.addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    if (snapshot.exists()) {
                        List<CartItem> items = new ArrayList<>();
                        for (DataSnapshot snap : snapshot.getChildren()) {
                            CartItem item = snap.getValue(CartItem.class);
                            if (item != null) {
                                items.add(item);
                            }
                        }
                        CartManager.getInstance().setCartItems(items);
                        updateCartBadge();
                    }
                }
                @Override
                public void onCancelled(@NonNull DatabaseError error) {}
            });

            DatabaseReference favRef = database.getReference("favorites").child(username);
            favRef.addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    if (snapshot.exists()) {
                        List<String> favs = new ArrayList<>();
                        for (DataSnapshot snap : snapshot.getChildren()) {
                            String productId = snap.getValue(String.class);
                            if (productId != null) {
                                favs.add(productId);
                            }
                        }
                        FavoritesManager.getInstance().setFavoriteProductIds(favs);
                        if (productAdapter != null) productAdapter.notifyDataSetChanged();
                    }
                }
                @Override
                public void onCancelled(@NonNull DatabaseError error) {}
            });
        }

        // Fetch categories
        DatabaseReference categoriesRef = database.getReference("categories");
        categoriesRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    List<Category> firebaseCategories = new ArrayList<>();
                    for (DataSnapshot snap : snapshot.getChildren()) {
                        Category cat = snap.getValue(Category.class);
                        if (cat != null) {
                            cat.setId(snap.getKey());
                            firebaseCategories.add(cat);
                        }
                    }
                    if (!firebaseCategories.isEmpty()) {
                        categoryList.clear();
                        categoryList.addAll(firebaseCategories);
                        Collections.sort(categoryList, (c1, c2) -> Integer.compare(c1.getOrder(), c2.getOrder()));
                        categoryAdapter.notifyDataSetChanged();
                    }
                }
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });

        // Fetch banners
        DatabaseReference bannersRef = database.getReference("banners");
        bannersRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    List<Banner> firebaseBanners = new ArrayList<>();
                    for (DataSnapshot snap : snapshot.getChildren()) {
                        Banner banner = snap.getValue(Banner.class);
                        if (banner != null) {
                            banner.setId(snap.getKey());
                            if (banner.isIsActive()) {
                                firebaseBanners.add(banner);
                            }
                        }
                    }
                    if (!firebaseBanners.isEmpty()) {
                        bannerList.clear();
                        bannerList.addAll(firebaseBanners);
                        Collections.sort(bannerList, (b1, b2) -> Integer.compare(b1.getOrder(), b2.getOrder()));
                        bannerAdapter.notifyDataSetChanged();
                        setupBannerIndicators(bannerList.size());
                    }
                }
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });

        // Fetch products
        DatabaseReference productsRef = database.getReference("products");
        productsRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    List<Product> firebaseProducts = new ArrayList<>();
                    for (DataSnapshot snap : snapshot.getChildren()) {
                        Product prod = snap.getValue(Product.class);
                        if (prod != null) {
                            prod.setId(snap.getKey());
                            firebaseProducts.add(prod);
                        }
                    }
                    if (!firebaseProducts.isEmpty()) {
                        allProductsList.clear();
                        allProductsList.addAll(firebaseProducts);
                        performSearch(); // update UI with search query & current category filter
                    }
                }
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    private void setupBannerIndicators(int count) {
        layoutBannerIndicators.removeAllViews();
        if (count <= 0) return;

        ImageView[] indicators = new ImageView[count];
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.setMargins(8, 0, 8, 0);

        for (int i = 0; i < count; i++) {
            indicators[i] = new ImageView(this);
            indicators[i].setImageResource(android.R.drawable.radiobutton_off_background);
            indicators[i].setColorFilter(Color.parseColor("#CCCCCC")); // inactive dot
            layoutBannerIndicators.addView(indicators[i], params);
        }

        // Mark first indicator active
        if (indicators.length > 0) {
            indicators[0].setImageResource(android.R.drawable.radiobutton_on_background);
            indicators[0].setColorFilter(Color.parseColor("#FFFFD600")); // active dot
        }

        vpBanners.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                super.onPageSelected(position);
                for (int i = 0; i < count; i++) {
                    indicators[i].setImageResource(android.R.drawable.radiobutton_off_background);
                    indicators[i].setColorFilter(Color.parseColor("#CCCCCC"));
                }
                if (position < count) {
                    indicators[position].setImageResource(android.R.drawable.radiobutton_on_background);
                    indicators[position].setColorFilter(Color.parseColor("#FFFFD600"));
                }
            }
        });
    }

    private void setupBannerAutoScroll() {
        bannerRunnable = new Runnable() {
            @Override
            public void run() {
                if (bannerList.isEmpty()) return;
                int currentItem = vpBanners.getCurrentItem();
                int nextItem = (currentItem + 1) % bannerList.size();
                vpBanners.setCurrentItem(nextItem, true);
                bannerHandler.postDelayed(this, 4000); // cycle every 4 seconds
            }
        };
        bannerHandler.postDelayed(bannerRunnable, 4000);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        bannerHandler.removeCallbacks(bannerRunnable);
    }

    // Helper functions for layouts measurements
    private int getStatusBarHeight() {
        int result = 0;
        int resourceId = getResources().getIdentifier("status_bar_height", "dimen", "android");
        if (resourceId > 0) {
            result = getResources().getDimensionPixelSize(resourceId);
        }
        return result;
    }

    private int dpToPx(int dp) {
        float density = getResources().getDisplayMetrics().density;
        return Math.round((float) dp * density);
    }
    private void updateCartBadge() {
        TextView tvCartBadge = findViewById(R.id.tv_cart_badge);
        if (tvCartBadge != null) {
            int count = CartManager.getInstance().getTotalItemCount();
            if (count > 0) {
                tvCartBadge.setVisibility(View.VISIBLE);
                tvCartBadge.setText(String.valueOf(count));
            } else {
                tvCartBadge.setVisibility(View.GONE);
            }
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateCartBadge();
    }
}
