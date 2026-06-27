package com.example.doanandroid;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import java.util.HashMap;
import java.util.Map;

public class DataSeeder {
    public static void seedData() {
        DatabaseReference ref = FirebaseDatabase.getInstance("https://doanandroid-84166-default-rtdb.asia-southeast1.firebasedatabase.app").getReference("Products");

        // 1
        Map<String, Object> p121 = new HashMap<>();
        p121.put("id", 121);
        p121.put("title", "iPhone 5s");
        p121.put("brand", "Apple");
        p121.put("price", 199.99);
        p121.put("description", "The iPhone 5s is a classic smartphone known for its compact design and advanced features during its release. While it's an older model, it still provides a reliable user experience.");
        p121.put("image", "iphone_5s");
        ref.child("121").setValue(p121);

        // 2
        Map<String, Object> p122 = new HashMap<>();
        p122.put("id", 122);
        p122.put("title", "iPhone 6");
        p122.put("brand", "Apple");
        p122.put("price", 299.99);
        p122.put("description", "The iPhone 6 is a stylish and capable smartphone with a larger display and improved performance. It introduced new features and design elements, making it a popular choice in its time.");
        p122.put("image", "iphone_6");
        ref.child("122").setValue(p122);

        // 3
        Map<String, Object> p123 = new HashMap<>();
        p123.put("id", 123);
        p123.put("title", "iPhone 13 Pro");
        p123.put("brand", "Apple");
        p123.put("price", 1099.99);
        p123.put("description", "The iPhone 13 Pro is a cutting-edge smartphone with a powerful camera system, high-performance chip, and stunning display. It offers advanced features for users who demand top-notch technology.");
        p123.put("image", "iphone_13_pro");
        ref.child("123").setValue(p123);

        // 4
        Map<String, Object> p124 = new HashMap<>();
        p124.put("id", 124);
        p124.put("title", "iPhone X");
        p124.put("brand", "Apple");
        p124.put("price", 899.99);
        p124.put("description", "The iPhone X is a flagship smartphone featuring a bezel-less OLED display, facial recognition technology (Face ID), and impressive performance. It represents a milestone in iPhone design and innovation.");
        p124.put("image", "iphone_x");
        ref.child("124").setValue(p124);

        // 5
        Map<String, Object> p125 = new HashMap<>();
        p125.put("id", 125);
        p125.put("title", "Oppo A57");
        p125.put("brand", "Oppo");
        p125.put("price", 249.99);
        p125.put("description", "The Oppo A57 is a mid-range smartphone known for its sleek design and capable features. It offers a balance of performance and affordability, making it a popular choice.");
        p125.put("image", "oppo_a57");
        ref.child("125").setValue(p125);

        // 6
        Map<String, Object> p126 = new HashMap<>();
        p126.put("id", 126);
        p126.put("title", "Oppo F19 Pro Plus");
        p126.put("brand", "Oppo");
        p126.put("price", 399.99);
        p126.put("description", "The Oppo F19 Pro Plus is a feature-rich smartphone with a focus on camera capabilities. It boasts advanced photography features and a powerful performance for a premium user experience.");
        p126.put("image", "oppo_f19_pro_plus");
        ref.child("126").setValue(p126);

        // 7
        Map<String, Object> p127 = new HashMap<>();
        p127.put("id", 127);
        p127.put("title", "Oppo K1");
        p127.put("brand", "Oppo");
        p127.put("price", 299.99);
        p127.put("description", "The Oppo K1 series offers a range of smartphones with various features and specifications. Known for their stylish design and reliable performance, the Oppo K1 series caters to diverse user preferences.");
        p127.put("image", "oppo_k1");
        ref.child("127").setValue(p127);

        // 8
        Map<String, Object> p128 = new HashMap<>();
        p128.put("id", 128);
        p128.put("title", "Realme C35");
        p128.put("brand", "Realme");
        p128.put("price", 149.99);
        p128.put("description", "The Realme C35 is a budget-friendly smartphone with a focus on providing essential features for everyday use. It offers a reliable performance and user-friendly experience.");
        p128.put("image", "realme_c35");
        ref.child("128").setValue(p128);

        // 9
        Map<String, Object> p129 = new HashMap<>();
        p129.put("id", 129);
        p129.put("title", "Realme X");
        p129.put("brand", "Realme");
        p129.put("price", 299.99);
        p129.put("description", "The Realme X is a mid-range smartphone known for its sleek design and impressive display. It offers a good balance of performance and camera capabilities for users seeking a quality device.");
        p129.put("image", "realme_x");
        ref.child("129").setValue(p129);

        // 10
        Map<String, Object> p130 = new HashMap<>();
        p130.put("id", 130);
        p130.put("title", "Realme XT");
        p130.put("brand", "Realme");
        p130.put("price", 349.99);
        p130.put("description", "The Realme XT is a feature-rich smartphone with a focus on camera technology. It comes equipped with advanced camera sensors, delivering high-quality photos and videos for photography enthusiasts.");
        p130.put("image", "realme_xt");
        ref.child("130").setValue(p130);

        // 11
        Map<String, Object> p131 = new HashMap<>();
        p131.put("id", 131);
        p131.put("title", "Samsung Galaxy S7");
        p131.put("brand", "Samsung");
        p131.put("price", 299.99);
        p131.put("description", "The Samsung Galaxy S7 is a flagship smartphone known for its sleek design and advanced features. It features a high-resolution display, powerful camera, and robust performance.");
        p131.put("image", "samsung_galaxy_s7");
        ref.child("131").setValue(p131);

        // 12
        Map<String, Object> p132 = new HashMap<>();
        p132.put("id", 132);
        p132.put("title", "Samsung Galaxy S8");
        p132.put("brand", "Samsung");
        p132.put("price", 499.99);
        p132.put("description", "The Samsung Galaxy S8 is a premium smartphone with an Infinity Display, offering a stunning visual experience. It boasts advanced camera capabilities and cutting-edge technology.");
        p132.put("image", "samsung_galaxy_s8");
        ref.child("132").setValue(p132);

        // 13
        Map<String, Object> p133 = new HashMap<>();
        p133.put("id", 133);
        p133.put("title", "Samsung Galaxy S10");
        p133.put("brand", "Samsung");
        p133.put("price", 699.99);
        p133.put("description", "The Samsung Galaxy S10 is a flagship device featuring a dynamic AMOLED display, versatile camera system, and powerful performance. It represents innovation and excellence in smartphone technology.");
        p133.put("image", "samsung_galaxy_s10");
        ref.child("133").setValue(p133);

        // 14
        Map<String, Object> p134 = new HashMap<>();
        p134.put("id", 134);
        p134.put("title", "Vivo S1");
        p134.put("brand", "Vivo");
        p134.put("price", 249.99);
        p134.put("description", "The Vivo S1 is a stylish and mid-range smartphone offering a blend of design and performance. It features a vibrant display, capable camera system, and reliable functionality.");
        p134.put("image", "vivo_s1");
        ref.child("134").setValue(p134);

        // 15
        Map<String, Object> p135 = new HashMap<>();
        p135.put("id", 135);
        p135.put("title", "Vivo V9");
        p135.put("brand", "Vivo");
        p135.put("price", 299.99);
        p135.put("description", "The Vivo V9 is a smartphone known for its sleek design and emphasis on capturing high-quality selfies. It features a notch display, dual-camera setup, and a modern design.");
        p135.put("image", "vivo_v9");
        ref.child("135").setValue(p135);
    }
}
