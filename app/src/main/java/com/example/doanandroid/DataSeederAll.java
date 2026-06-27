package com.example.doanandroid;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

public class DataSeederAll {

    private static final String FIREBASE_DATABASE_URL = "https://doanandroid-84166-default-rtdb.asia-southeast1.firebasedatabase.app";

    public static void seedData() {
        DatabaseReference ref;
        try {
            ref = FirebaseDatabase.getInstance(FIREBASE_DATABASE_URL).getReference("products");
        } catch (Exception e) {
            return;
        }

        String[] categoryIds = {"cat_01", "cat_02", "cat_03", "cat_04", "cat_05", "cat_06", "cat_07", "cat_08"};
        String[] categoryNames = {
                "\u0110i\u1EC7n tho\u1EA1i", "Laptop", "Tivi, \u00C2m thanh", "Tai nghe",
                "\u0110\u1ED3ng h\u1ED3 th\u00F4ng minh", "Linh ki\u1EC7n m\u00E1y t\u00EDnh", "M\u00E1y t\u00EDnh b\u1EA3ng", "M\u00E1y t\u00EDnh \u0111\u1EC3 b\u00E0n"
        };
        String[] imagePrefixes = {
                "cat_01",   // 0: Điện thoại
                "cat_02",   // 1: Laptop
                "newtv",    // 2: Tivi, Âm thanh
                "cat_04",   // 3: Tai nghe
                "newwatch", // 4: Đồng hồ thông minh
                "newpc",    // 5: Linh kiện máy tính
                "cat_03",   // 6: Máy tính bảng
                "newdesk"   // 7: Máy tính để bàn
        };
        String[][] brands = {
                {"Apple", "Samsung", "Xiaomi", "Oppo", "Vivo"},
                {"Dell", "HP", "Asus", "Acer", "MacBook"},
                {"Sony", "Samsung", "LG", "TCL", "Casper"},
                {"Sony", "AirPods", "JBL", "Sennheiser", "Bose"},
                {"Apple", "Garmin", "Samsung", "Huawei", "Amazfit"},
                {"Intel", "AMD", "Nvidia", "Corsair", "Kingston"},
                {"iPad", "Samsung Galaxy Tab", "Xiaomi Pad", "Lenovo", "Huawei"},
                {"Dell", "HP", "Lenovo", "Asus", "Custom PC"}
        };
        String[] keywords = {
                "Smartphone", "Laptop", "TV", "Headphone",
                "Smartwatch", "PC Part", "Tablet", "Desktop"
        };

        Random random = new Random();
        int globalIndex = 1;

        for (int c = 0; c < categoryIds.length; c++) {
            String catId = categoryIds[c];
            String catName = categoryNames[c];
            String imgPrefix = imagePrefixes[c];
            String[] catBrands = brands[c];
            String keyword = keywords[c];

            for (int i = 1; i <= 15; i++) {
                String brand = catBrands[(i - 1) % catBrands.length];
                // Custom name handling for iPad
                String title;
                if (brand.equals("iPad")) {
                    title = "iPad Pro Series " + i;
                } else if (brand.equals("AirPods")) {
                    title = "AirPods Pro Series " + i;
                } else {
                    title = brand + " " + keyword + " Pro Series " + i;
                }

                long price = (((i * 7) % 35) + 10) * 500000L; // Deterministic: 5M to 22M
                long originalPrice = price + 2000000L;
                String desc = "Sản phẩm " + catName + " chính hãng " + brand + ". Thiết kế sang trọng, hiệu năng vượt trội. Bảo hành 12 tháng tại hệ thống.";
                
                String imgName = "img_prod_" + String.format("%03d", globalIndex);

                String pid = "prod_" + String.format("%03d", globalIndex);

                Map<String, Object> product = new HashMap<>();
                product.put("id", pid);
                product.put("category", catName);
                product.put("title", title);
                product.put("description", desc);
                product.put("price", price);
                product.put("originalPrice", originalPrice);
                product.put("image", imgName);
                product.put("location", "Hà Nội");
                product.put("postedDate", "Vừa xong");
                product.put("condition", "Mới 100%");
                product.put("sellerId", "Electro Admin");
                product.put("views", (i * 29) % 500);
                product.put("likes", (i * 3) % 50);
                product.put("isFeatured", i % 4 == 0);
                product.put("status", "Còn hàng");

                ref.child(pid).setValue(product);
                globalIndex++;
            }
        }
    }
}
