package com.example.doanandroid;

import android.content.Context;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class FavoritesManager {
    private static final String FIREBASE_DATABASE_URL = "https://doanandroid-84166-default-rtdb.asia-southeast1.firebasedatabase.app";
    private static FavoritesManager instance;
    private Set<String> favoriteProductIds;

    private FavoritesManager() {
        favoriteProductIds = new HashSet<>();
    }

    public static synchronized FavoritesManager getInstance() {
        if (instance == null) {
            instance = new FavoritesManager();
        }
        return instance;
    }

    private void syncToFirebase(Context context) {
        if (context == null) return;
        SessionManager session = new SessionManager(context);
        String username = session.getUsername();
        if (username.equals("guest")) return;

        DatabaseReference favRef = FirebaseDatabase.getInstance(FIREBASE_DATABASE_URL).getReference("favorites").child(username);
        // Firebase database saves Lists better than Sets, convert to List
        List<String> favList = new ArrayList<>(favoriteProductIds);
        favRef.setValue(favList);
    }

    public Set<String> getFavoriteProductIds() {
        return favoriteProductIds;
    }

    public boolean isFavorite(String productId) {
        return favoriteProductIds.contains(productId);
    }

    public void toggleFavorite(Context context, String productId) {
        if (favoriteProductIds.contains(productId)) {
            favoriteProductIds.remove(productId);
        } else {
            favoriteProductIds.add(productId);
        }
        syncToFirebase(context);
    }

    public void setFavoriteProductIds(List<String> ids) {
        favoriteProductIds.clear();
        if (ids != null) {
            favoriteProductIds.addAll(ids);
        }
    }
}
