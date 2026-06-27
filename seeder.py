import random
import urllib.request
import os
import ssl

ssl._create_default_https_context = ssl._create_unverified_context

categories = [
    {'id':'cat_01', 'name':'Điện thoại', 'keyword':'smartphone', 'brands':['Apple', 'Samsung', 'Xiaomi', 'Oppo', 'Vivo']},
    {'id':'cat_02', 'name':'Tivi, Âm thanh', 'keyword':'television', 'brands':['Sony', 'Samsung', 'LG', 'TCL', 'Casper']},
    {'id':'cat_03', 'name':'Đồng hồ thông minh', 'keyword':'smartwatch', 'brands':['Apple', 'Garmin', 'Samsung', 'Huawei', 'Amazfit']},
    {'id':'cat_04', 'name':'Máy tính bảng', 'keyword':'tablet', 'brands':['iPad', 'Samsung Galaxy Tab', 'Xiaomi Pad', 'Lenovo', 'Huawei']},
    {'id':'cat_05', 'name':'Laptop', 'keyword':'laptop', 'brands':['Dell', 'HP', 'Asus', 'Acer', 'MacBook']},
    {'id':'cat_06', 'name':'Tai nghe', 'keyword':'headphone', 'brands':['Sony', 'AirPods', 'JBL', 'Sennheiser', 'Bose']},
    {'id':'cat_07', 'name':'Linh kiện máy tính', 'keyword':'cpu', 'brands':['Intel', 'AMD', 'Nvidia', 'Corsair', 'Kingston']},
    {'id':'cat_08', 'name':'Máy tính để bàn', 'keyword':'desktop', 'brands':['Dell', 'HP', 'Lenovo', 'Asus', 'Custom PC']}
]

java_code = """package com.example.doanandroid;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import java.util.HashMap;
import java.util.Map;

public class DataSeederAll {
    public static void seedData() {
        DatabaseReference ref = FirebaseDatabase.getInstance("https://doanandroid-84166-default-rtdb.asia-southeast1.firebasedatabase.app").getReference("products");

"""

global_index = 1
drawable_path = r"c:\Users\Admin\Desktop\DoAnAndroid\app\src\main\res\drawable"

for cat in categories:
    print(f"Processing category {cat['name']}...")
    for i in range(1, 16):
        brand = random.choice(cat['brands'])
        title = f"{brand} {cat['keyword']} version {i}"
        price = random.randint(10, 500) * 100000
        orig_price = price + 2000000
        desc = f"Sản phẩm {cat['name']} chính hãng {brand}. Mới 100%, bảo hành 12 tháng."
        
        img_name = f"img_cat_{cat['id']}_item_{i}"
        img_url = f"https://loremflickr.com/400/400/{cat['keyword']}?lock={global_index}"
        img_path = os.path.join(drawable_path, f"{img_name}.jpg")
        
        try:
            urllib.request.urlretrieve(img_url, img_path)
            print(f"  Downloaded {img_name}.jpg")
        except Exception as e:
            print(f"  Failed to download {img_url}: {e}")
        
        pid = f"prod_{global_index:03d}"
        
        java_code += f"""        Map<String, Object> p{global_index} = new HashMap<>();
        p{global_index}.put("id", "{pid}");
        p{global_index}.put("category", "{cat['name']}");
        p{global_index}.put("title", "{title}");
        p{global_index}.put("description", "{desc}");
        p{global_index}.put("price", {price}L);
        p{global_index}.put("originalPrice", {orig_price}L);
        p{global_index}.put("image", "{img_name}");
        p{global_index}.put("location", "TP. Hồ Chí Minh");
        p{global_index}.put("postedDate", "Hôm nay");
        p{global_index}.put("condition", "Mới 100%");
        p{global_index}.put("sellerId", "Electro Admin");
        p{global_index}.put("views", 100);
        p{global_index}.put("likes", 10);
        p{global_index}.put("isFeatured", false);
        p{global_index}.put("status", "Còn hàng");
        ref.child("{pid}").setValue(p{global_index});

"""
        global_index += 1

java_code += """    }
}
"""

with open(r"c:\Users\Admin\Desktop\DoAnAndroid\app\src\main\java\com\example\doanandroid\DataSeederAll.java", "w", encoding="utf-8") as f:
    f.write(java_code)

print("Finished seeding script!")
