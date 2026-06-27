# Define category names using clean char arrays with -join to avoid UTF8 parsing bugs in Windows PowerShell 5.1
$c01 = -join [char[]]@(0x0110, 0x69, 0x1EC7, 0x6E, 0x20, 0x74, 0x68, 0x6F, 0x1EA1, 0x69)
$c02 = "Laptop"
$c03 = -join [char[]]@(0x54, 0x69, 0x76, 0x69, 0x2C, 0x20, 0xC2, 0x6D, 0x20, 0x74, 0x68, 0x61, 0x6E, 0x68)
$c04 = "Tai nghe"
$c05 = -join [char[]]@(0x0110, 0x1ED3, 0x6E, 0x67, 0x20, 0x68, 0x1ED3, 0x20, 0x74, 0x68, 0x00F4, 0x6E, 0x67, 0x20, 0x6D, 0x69, 0x6E, 0x68)
$c06 = -join [char[]]@(0x4C, 0x69, 0x6E, 0x68, 0x20, 0x6B, 0x69, 0x1EC7, 0x6E, 0x20, 0x6D, 0x00E1, 0x79, 0x20, 0x74, 0x00ED, 0x6E, 0x68)
$c07 = -join [char[]]@(0x4D, 0x00E1, 0x79, 0x20, 0x74, 0x00ED, 0x6E, 0x68, 0x20, 0x62, 0x1EA3, 0x6E, 0x67)
$c08 = -join [char[]]@(0x4D, 0x00E1, 0x79, 0x20, 0x74, 0x00ED, 0x6E, 0x68, 0x20, 0x0111, 0x1EC3, 0x20, 0x62, 0x00E0, 0x6E)
$c09 = "Loa"
$c10 = -join [char[]]@(0x4D, 0x00E1, 0x79, 0x20, 0x1EA3, 0x6E, 0x68, 0x2C, 0x20, 0x4D, 0x00E1, 0x79, 0x20, 0x71, 0x75, 0x61, 0x79)
$c11 = -join [char[]]@(0x50, 0x68, 0x1EE5, 0x20, 0x6B, 0x69, 0x1EC7, 0x6E, 0x2C, 0x20, 0x6D, 0x00E0, 0x6E, 0x20, 0x68, 0x00EC, 0x6E, 0x68)
$c12 = -join [char[]]@(0x54, 0x1EA5, 0x74, 0x20, 0x63, 0x1EA3, 0x20, 0x0110, 0x1ED3, 0x20, 0x0111, 0x69, 0x1EC7, 0x6E, 0x20, 0x74, 0x1EED)

# Helper function to send requests via Invoke-RestMethod with raw UTF-8 bytes (prevents ANSI encoding corruption)
function Send-JsonRequest($requestUrl, $httpMethod, $jsonPayload) {
    $rawBytes = [System.Text.Encoding]::UTF8.GetBytes($jsonPayload)
    $response = Invoke-RestMethod -Uri $requestUrl -Method $httpMethod -Body $rawBytes -ContentType "application/json; charset=utf-8"
    return $response
}

# 1. Update Categories
$categoriesUrl = "https://doanandroid-84166-default-rtdb.asia-southeast1.firebasedatabase.app/categories.json"

$categoriesJson = @{
    "cat_01" = @{ "icon" = "ic_category_phone"; "name" = $c01; "order" = 1 }
    "cat_02" = @{ "icon" = "ic_category_laptop"; "name" = $c02; "order" = 2 }
    "cat_03" = @{ "icon" = "ic_category_tv"; "name" = $c03; "order" = 3 }
    "cat_04" = @{ "icon" = "ic_category_headphone"; "name" = $c04; "order" = 4 }
    "cat_05" = @{ "icon" = "ic_category_watch"; "name" = $c05; "order" = 5 }
    "cat_06" = @{ "icon" = "ic_category_board"; "name" = $c06; "order" = 6 }
    "cat_07" = @{ "icon" = "ic_category_tablet"; "name" = $c07; "order" = 7 }
    "cat_08" = @{ "icon" = "ic_category_pc"; "name" = $c08; "order" = 8 }
    "cat_09" = @{ "icon" = "ic_category_speaker"; "name" = $c09; "order" = 9 }
    "cat_10" = @{ "icon" = "ic_category_camera"; "name" = $c10; "order" = 10 }
    "cat_11" = @{ "icon" = "ic_category_screen"; "name" = $c11; "order" = 11 }
    "cat_12" = @{ "icon" = "ic_category_all"; "name" = $c12; "order" = 12 }
} | ConvertTo-Json -Depth 5 -Compress

Write-Host "Updating categories in Firebase..."
try {
    $res = Send-JsonRequest $categoriesUrl "Put" $categoriesJson
    Write-Host "Categories updated successfully!"
} catch {
    Write-Host "Failed to update categories: $_"
}

# 2. Update Products
$productsUrl = "https://doanandroid-84166-default-rtdb.asia-southeast1.firebasedatabase.app/products.json"
Write-Host "Fetching products..."
$products = Invoke-RestMethod -Uri $productsUrl

function Get-CorrectCategory($catVal, $titleVal) {
    if ($null -eq $catVal) { $catVal = "" }
    if ($null -eq $titleVal) { $titleVal = "" }
    
    $cat = $catVal.ToLower()
    $title = $titleVal.ToLower()
    
    # Priority matches by category key
    if ($cat -eq "cat_01" -or $cat -match "dien thoai" -or $cat -match "di\?n tho\?i" -or $cat -match "tho") { return $c01 }
    if ($cat -eq "cat_02" -or $cat -match "laptop") { return $c02 }
    if ($cat -eq "cat_03" -or $cat -match "tivi" -or $cat -match "am thanh" -or $cat -match "thanh") { return $c03 }
    if ($cat -eq "cat_04" -or $cat -match "tai nghe" -or $cat -match "nghe") { return $c04 }
    if ($cat -eq "cat_05" -or $cat -match "dong ho" -or $cat -match "d\?ng h\?" -or $cat -match "watch" -or $cat -match "ho") { return $c05 }
    if ($cat -eq "cat_06" -or $cat -match "linh kien" -or $cat -match "linh ki\?n" -or $cat -match "board" -or $cat -match "part" -or $cat -match "linh") { return $c06 }
    if ($cat -eq "cat_07" -or $cat -match "tablet" -or $cat -match "bang" -or $cat -match "b\?ng" -or $cat -match "tA-nh" -or $cat -match "tA") { return $c07 }
    if ($cat -eq "cat_08" -or $cat -match "desktop" -or $cat -match "de ban" -or $cat -match "d\? b" -or $cat -match "pc") { return $c08 }
    if ($cat -eq "cat_09" -or $cat -match "loa" -or $cat -match "speaker") { return $c09 }
    if ($cat -eq "cat_10" -or $cat -match "may anh" -or $cat -match "camera" -or $cat -match "my \?" -or $cat -match "anh" -or $cat -match "quay") { return $c10 }
    if ($cat -eq "cat_11" -or $cat -match "phu kien" -or $cat -match "screen" -or $cat -match "ph\?" -or $cat -match "phu") { return $c11 }
    if ($cat -eq "cat_12" -or $cat -match "tat ca" -or $cat -match "t\?t c\?") { return $c12 }

    # Fallback to title keywords
    if ($title -match "iphone|samsung galaxy s|oppo|realme|vivo|xiaomi|smartphone|pixel|redmi") { return $c01 }
    if ($title -match "macbook|thinkpad|inspiron|vostro|zenbook|laptop|latitude|aspire") { return $c02 }
    if ($title -match "tivi|soundbar|sound bar|tv|lg oled|sony bravia") { return $c03 }
    if ($title -match "airpods|headphone|earbud|tai nghe|galaxy buds|wf-1000xm") { return $c04 }
    if ($title -match "apple watch|galaxy watch|smartwatch|fitbit|garmin|dong ho") { return $c05 }
    if ($title -match "ryzen|core i7|core i5|rtx|gtx|nvidia|mainboard|motherboard|ram|corsair|kingston|linh kien") { return $c06 }
    if ($title -match "ipad|galaxy tab|mi pad|tablet|may tinh bang") { return $c07 }
    if ($title -match "imac|pc|desktop|optiplex|workstation|may tinh de ban") { return $c08 }
    if ($title -match "loa|speaker|bluetooth speaker|partybox|marshall") { return $c09 }
    if ($title -match "canon|nikon|sony alpha|fujifilm|may anh|camera|lens") { return $c10 }
    if ($title -match "cuong luc|op lung|cap sac|man hinh|phu kien|screen|charger|cable") { return $c11 }

    return $c12
}

$count = 0
foreach ($prop in $products.psobject.properties) {
    $productId = $prop.Name
    $p = $prop.Value
    $oldCat = $p.category
    $newCat = Get-CorrectCategory $oldCat $p.title
    
    if ($oldCat -ne $newCat) {
        Write-Host "Updating product $productId ($($p.title)) category: '$oldCat' -> '$newCat'"
        $updateJson = @{ category = $newCat } | ConvertTo-Json -Compress
        
        $prodUrl = "https://doanandroid-84166-default-rtdb.asia-southeast1.firebasedatabase.app/products/$productId.json"
        
        try {
            $res = Send-JsonRequest $prodUrl "Patch" $updateJson
            $count++
        } catch {
            Write-Host "Failed to update product $productId - Error: $_"
        }
    }
}

Write-Host "Successfully updated $count products to clean, standard Vietnamese category names!"
