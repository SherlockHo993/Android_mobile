$c01 = -join [char[]]@(0x0110, 0x69, 0x1EC7, 0x6E, 0x20, 0x74, 0x68, 0x6F, 0x1EA1, 0x69)
$unsplashIds = @{
    "cat_01" = @(
        "photo-1511707171634-5f897ff02aa9", "photo-1598327105666-5b89351aff97"
    )
}

$productsUrl = "https://doanandroid-84166-default-rtdb.asia-southeast1.firebasedatabase.app/products.json"
$products = Invoke-RestMethod -Uri $productsUrl

foreach ($prop in $products.psobject.properties) {
    $p = $prop.Value
    if ($p.category -eq $c01) {
        $imgIds = $unsplashIds["cat_01"]
        $imgId = $imgIds[0]
        $imgUrl = "https://images.unsplash.com/" + $imgId + "?w=400"
        Write-Host "Constructed URL: [$imgUrl]"
        
        try {
            $dest = "c:\Users\Admin\Desktop\DoAnAndroid\test_out.jpg"
            # Explicit User Agent to prevent CDN blocking
            Invoke-WebRequest -Uri $imgUrl -OutFile $dest -UseBasicParsing -UserAgent "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36"
            Write-Host "Success!"
            Get-Item $dest
        } catch {
            Write-Host "Failed: $_"
        }
        break
    }
}
