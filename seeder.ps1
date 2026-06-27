$ErrorActionPreference = 'Continue'
$categories = @(
    @{ id='cat_01'; name='Điện thoại'; keyword='smartphone'; brands=@('Apple', 'Samsung', 'Xiaomi', 'Oppo', 'Vivo') },
    @{ id='cat_02'; name='Tivi, Âm thanh'; keyword='television'; brands=@('Sony', 'Samsung', 'LG', 'TCL', 'Casper') },
    @{ id='cat_03'; name='Đồng hồ thông minh'; keyword='smartwatch'; brands=@('Apple', 'Garmin', 'Samsung', 'Huawei', 'Amazfit') },
    @{ id='cat_04'; name='Máy tính bảng'; keyword='tablet'; brands=@('iPad', 'Samsung Galaxy Tab', 'Xiaomi Pad', 'Lenovo', 'Huawei') },
    @{ id='cat_05'; name='Laptop'; keyword='laptop'; brands=@('Dell', 'HP', 'Asus', 'Acer', 'MacBook') },
    @{ id='cat_06'; name='Tai nghe'; keyword='headphone'; brands=@('Sony', 'AirPods', 'JBL', 'Sennheiser', 'Bose') },
    @{ id='cat_07'; name='Linh kiện máy tính'; keyword='cpu'; brands=@('Intel', 'AMD', 'Nvidia', 'Corsair', 'Kingston') },
    @{ id='cat_08'; name='Máy tính để bàn'; keyword='desktop'; brands=@('Dell', 'HP', 'Lenovo', 'Asus', 'Custom PC') }
)

$javaCode = "package com.example.doanandroid;`n`nimport com.google.firebase.database.DatabaseReference;`nimport com.google.firebase.database.FirebaseDatabase;`nimport java.util.HashMap;`nimport java.util.Map;`n`npublic class DataSeederAll {`n    public static void seedData() {`n        DatabaseReference ref = FirebaseDatabase.getInstance(`"https://doanandroid-84166-default-rtdb.asia-southeast1.firebasedatabase.app`").getReference(`"products`");`n`n"

$globalIndex = 1

foreach ($cat in $categories) {
    Write-Host "Processing category $($cat.name)..."
    for ($i = 1; $i -le 15; $i++) {
        $brand = $cat.brands[Get-Random -Maximum $cat.brands.Length]
        $title = "$brand $($cat.keyword) version $i"
        $price = (Get-Random -Minimum 10 -Maximum 500) * 100000
        $originalPrice = $price + 2000000
        $desc = "Sản phẩm $($cat.name) chính hãng $brand. Mới 100%, bảo hành 12 tháng."
        
        $numStr = "{0:D3}" -f $globalIndex
        $imgName = "img_prod_$numStr"
        $imgUrl = "https://loremflickr.com/400/400/$($cat.keyword)?lock=$globalIndex"
        $imgPath = "c:\Users\Admin\Desktop\DoAnAndroid\app\src\main\res\drawable\$imgName.jpg"
        
        # Download image
        try {
            Invoke-WebRequest -Uri $imgUrl -OutFile $imgPath -UseBasicParsing -TimeoutSec 10
        } catch {
            Write-Host "Failed to download $imgUrl"
        }
        
        # Build Java Hashmap
        $pid = "prod_$numStr"
        $javaCode += "        Map<String, Object> p$globalIndex = new HashMap<>();`n"
        $javaCode += "        p$globalIndex.put(`"id`", `"$pid`");`n"
        $javaCode += "        p$globalIndex.put(`"category`", `"$($cat.name)`");`n"
        $javaCode += "        p$globalIndex.put(`"title`", `"$title`");`n"
        $javaCode += "        p$globalIndex.put(`"description`", `"$desc`");`n"
        $javaCode += "        p$globalIndex.put(`"price`", ${price}L);`n"
        $javaCode += "        p$globalIndex.put(`"originalPrice`", ${originalPrice}L);`n"
        $javaCode += "        p$globalIndex.put(`"image`", `"$imgName`");`n"
        $javaCode += "        p$globalIndex.put(`"location`", `"TP. Hồ Chí Minh`");`n"
        $javaCode += "        p$globalIndex.put(`"postedDate`", `"Hôm nay`");`n"
        $javaCode += "        p$globalIndex.put(`"condition`", `"Mới 100%`");`n"
        $javaCode += "        p$globalIndex.put(`"sellerId`", `"Electro Admin`");`n"
        $javaCode += "        p$globalIndex.put(`"views`", 100);`n"
        $javaCode += "        p$globalIndex.put(`"likes`", 10);`n"
        $javaCode += "        p$globalIndex.put(`"isFeatured`", false);`n"
        $javaCode += "        p$globalIndex.put(`"status`", `"Còn hàng`");`n"
        $javaCode += "        ref.child(`"$pid`").setValue(p$globalIndex);`n`n"
        
        $globalIndex++
    }
}

$javaCode += "    }`n}`n"
$javaCode | Out-File -FilePath "c:\Users\Admin\Desktop\DoAnAndroid\app\src\main\java\com\example\doanandroid\DataSeederAll.java" -Encoding UTF8
Write-Host "Finished seeding script!"
