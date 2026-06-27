package com.example.doanandroid;

import android.content.Context;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import java.util.ArrayList;
import java.util.List;

public class CartManager {
    private static final String FIREBASE_DATABASE_URL = "https://doanandroid-84166-default-rtdb.asia-southeast1.firebasedatabase.app";
    private static CartManager instance;
    private List<CartItem> cartItems;

    private CartManager() {
        cartItems = new ArrayList<>();
    }

    public static synchronized CartManager getInstance() {
        if (instance == null) {
            instance = new CartManager();
        }
        return instance;
    }

    private void syncToFirebase(Context context) {
        if (context == null) return;
        SessionManager session = new SessionManager(context);
        String username = session.getUsername();
        if (username.equals("guest")) return;

        DatabaseReference cartRef = FirebaseDatabase.getInstance(FIREBASE_DATABASE_URL).getReference("carts").child(username);
        cartRef.setValue(cartItems);
    }

    public List<CartItem> getCartItems() {
        return cartItems;
    }

    public void addToCart(Context context, Product product) {
        boolean found = false;
        for (CartItem item : cartItems) {
            if (item.getProduct().getId().equals(product.getId())) {
                item.setQuantity(item.getQuantity() + 1);
                found = true;
                break;
            }
        }
        if (!found) {
            cartItems.add(new CartItem(product, 1));
        }
        syncToFirebase(context);
    }

    public void updateQuantity(Context context, String productId, int delta) {
        for (int i = 0; i < cartItems.size(); i++) {
            CartItem item = cartItems.get(i);
            if (item.getProduct().getId().equals(productId)) {
                int newQuantity = item.getQuantity() + delta;
                if (newQuantity <= 0) {
                    cartItems.remove(i);
                } else {
                    item.setQuantity(newQuantity);
                }
                syncToFirebase(context);
                return;
            }
        }
    }

    public void removeItem(Context context, String productId) {
        for (int i = 0; i < cartItems.size(); i++) {
            if (cartItems.get(i).getProduct().getId().equals(productId)) {
                cartItems.remove(i);
                syncToFirebase(context);
                return;
            }
        }
    }

    public long getTotalPrice() {
        long total = 0;
        for (CartItem item : cartItems) {
            total += item.getProduct().getPrice() * item.getQuantity();
        }
        return total;
    }

    public int getTotalItemCount() {
        int count = 0;
        for (CartItem item : cartItems) {
            count += item.getQuantity();
        }
        return count;
    }
    
    public void clearCart(Context context) {
        cartItems.clear();
        syncToFirebase(context);
    }
    
    public void setCartItems(List<CartItem> items) {
        if (items != null) {
            this.cartItems = items;
        }
    }
}
