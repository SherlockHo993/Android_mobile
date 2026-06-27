$ErrorActionPreference = 'Stop'

$categories = @(
    "smartphones",       # Cat 01
    "laptops",           # Cat 02
    "tablets",           # Cat 03
    "mobile-accessories",# Cat 04
    "mens-watches",      # Cat 05
    "sunglasses",        # Cat 06
    "furniture",         # Cat 07
    "motorcycle"         # Cat 08
)

$outDir = "c:\Users\Admin\Desktop\DoAnAndroid\app\src\main\res\drawable"
if (-not (Test-Path $outDir)) { New-Item -ItemType Directory -Force -Path $outDir }

# Xoá ảnh rác cũ
Remove-Item "$outDir\img_cat_*.jpg" -ErrorAction SilentlyContinue

for ($catIndex = 0; $catIndex -lt $categories.Length; $catIndex++) {
    $catName = $categories[$catIndex]
    $catId = "cat_0" + ($catIndex + 1)
    Write-Host "Fetching URLs for $catName..."
    
    $url = "https://dummyjson.com/products/category/$catName"
    $response = Invoke-RestMethod -Uri $url
    
    $imgUrls = @()
    foreach ($prod in $response.products) {
        foreach ($img in $prod.images) {
            $imgUrls += $img
        }
    }
    
    # Lấy đúng 15 ảnh đầu tiên
    for ($i = 0; $i -lt 15; $i++) {
        if ($i -lt $imgUrls.Length) {
            $imgUrl = $imgUrls[$i]
        } else {
            # Nếu thiếu, lặp lại ảnh cuối
            $imgUrl = $imgUrls[$imgUrls.Length - 1]
        }
        
        $itemNum = $i + 1
        $destPath = "$outDir\img_${catId}_item_${itemNum}.jpg"
        Write-Host "Downloading $catId item $itemNum -> $imgUrl"
        Invoke-WebRequest -Uri $imgUrl -OutFile $destPath -UseBasicParsing
    }
}
Write-Host "Finished downloading 120 PERFECT images!"
