$ErrorActionPreference = 'Continue'
$images = @{
    "cat_01" = @(
        "https://cdn.dummyjson.com/product-images/smartphones/iphone-13-pro/thumbnail.webp",
        "https://cdn.dummyjson.com/product-images/smartphones/samsung-galaxy-s10/thumbnail.webp",
        "https://cdn.dummyjson.com/product-images/smartphones/vivo-x21/thumbnail.webp",
        "https://cdn.dummyjson.com/product-images/smartphones/realme-x/thumbnail.webp"
    );
    "cat_02" = @(
        "https://images.unsplash.com/photo-1593359677879-a4bb92f829d1?w=800",
        "https://images.unsplash.com/photo-1522869635100-9f4c5e86aa37?w=800",
        "https://images.unsplash.com/photo-1461151304267-38535e780c79?w=800",
        "https://images.unsplash.com/photo-1601944177325-f3866642602f?w=800"
    );
    "cat_03" = @(
        "https://cdn.dummyjson.com/product-images/mobile-accessories/apple-watch-series-4-gold/thumbnail.webp",
        "https://images.unsplash.com/photo-1579586337278-3befd40fd17a?w=800",
        "https://images.unsplash.com/photo-1508685096489-7aacd43bd3b1?w=800",
        "https://images.unsplash.com/photo-1617043786394-f977fa12eddf?w=800"
    );
    "cat_04" = @(
        "https://cdn.dummyjson.com/product-images/tablets/ipad-mini-2021-starlight/thumbnail.webp",
        "https://cdn.dummyjson.com/product-images/tablets/samsung-galaxy-tab-s8-plus-grey/thumbnail.webp",
        "https://cdn.dummyjson.com/product-images/tablets/samsung-galaxy-tab-white/thumbnail.webp",
        "https://images.unsplash.com/photo-1544244015-0df4b3ffc6b0?w=800"
    );
    "cat_05" = @(
        "https://cdn.dummyjson.com/product-images/laptops/apple-macbook-pro-14-inch-space-grey/thumbnail.webp",
        "https://cdn.dummyjson.com/product-images/laptops/asus-zenbook-pro-dual-screen-laptop/thumbnail.webp",
        "https://cdn.dummyjson.com/product-images/laptops/new-dell-xps-13-9300-laptop/thumbnail.webp",
        "https://images.unsplash.com/photo-1496181133206-80ce9b88a853?w=800"
    );
    "cat_06" = @(
        "https://cdn.dummyjson.com/product-images/mobile-accessories/apple-airpods-max-silver/thumbnail.webp",
        "https://cdn.dummyjson.com/product-images/mobile-accessories/beats-flex-wireless-earphones/thumbnail.webp",
        "https://cdn.dummyjson.com/product-images/mobile-accessories/apple-airpods/thumbnail.webp",
        "https://images.unsplash.com/photo-1505740420928-5e560c06d30e?w=800"
    );
    "cat_07" = @(
        "https://images.unsplash.com/photo-1591799264318-7e6ef8ddb7ea?w=800",
        "https://images.unsplash.com/photo-1587202372634-32705e3bf49c?w=800",
        "https://images.unsplash.com/photo-1555680202-c86f0e12f086?w=800",
        "https://images.unsplash.com/photo-1616588589676-62b3bd4ff6d2?w=800"
    );
    "cat_08" = @(
        "https://images.unsplash.com/photo-1593640408182-31c70c8268f5?w=800",
        "https://images.unsplash.com/photo-1587202372775-e229f172b9d7?w=800",
        "https://images.unsplash.com/photo-1547394765-185e1e68f34e?w=800",
        "https://images.unsplash.com/photo-1525547719571-a2d4ac8945e2?w=800"
    );
}

$drawablePath = "c:\Users\Admin\Desktop\DoAnAndroid\app\src\main\res\drawable"

foreach ($cat in $images.Keys) {
    $urls = $images[$cat]
    for ($i = 0; $i -lt $urls.Length; $i++) {
        $imgName = "img_curated_${cat}_${i}"
        $imgPath = Join-Path $drawablePath "$imgName.jpg"
        Write-Host "Downloading $imgName..."
        try {
            Invoke-WebRequest -Uri $urls[$i] -OutFile $imgPath -UseBasicParsing -TimeoutSec 15
        } catch {
            Write-Host "Failed to download $($urls[$i])"
        }
    }
}
Write-Host "Finished downloading curated images!"
