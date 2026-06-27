# Define category names using clean char arrays to avoid UTF8 parsing bugs in Windows PowerShell 5.1
$c01 = -join [char[]]@(0x0110, 0x69, 0x1EC7, 0x6E, 0x20, 0x74, 0x68, 0x6F, 0x1EA1, 0x69) # Điện thoại
$c02 = "Laptop"
$c03 = -join [char[]]@(0x54, 0x69, 0x76, 0x69, 0x2C, 0x20, 0xC2, 0x6D, 0x20, 0x74, 0x68, 0x61, 0x6E, 0x68) # Tivi, Âm thanh
$c04 = "Tai nghe"
$c05 = -join [char[]]@(0x0110, 0x1ED3, 0x6E, 0x67, 0x20, 0x68, 0x1ED3, 0x20, 0x74, 0x68, 0x00F4, 0x6E, 0x67, 0x20, 0x6D, 0x69, 0x6E, 0x68) # Đồng hồ thông minh
$c06 = -join [char[]]@(0x4C, 0x69, 0x6E, 0x68, 0x20, 0x6B, 0x69, 0x1EC7, 0x6E, 0x20, 0x6D, 0x00E1, 0x79, 0x20, 0x74, 0x00ED, 0x6E, 0x68) # Linh kiện máy tính
$c07 = -join [char[]]@(0x4D, 0x00E1, 0x79, 0x20, 0x74, 0x00ED, 0x6E, 0x68, 0x20, 0x62, 0x1EA3, 0x6E, 0x67) # Máy tính bảng
$c08 = -join [char[]]@(0x4D, 0x00E1, 0x79, 0x20, 0x74, 0x00ED, 0x6E, 0x68, 0x20, 0x0111, 0x1EC3, 0x20, 0x62, 0x00E0, 0x6E) # Máy tính để bàn
$c09 = "Loa"
$c10 = -join [char[]]@(0x4D, 0x00E1, 0x79, 0x20, 0x1EA3, 0x6E, 0x68, 0x2C, 0x20, 0x4D, 0x00E1, 0x79, 0x20, 0x71, 0x75, 0x61, 0x79) # Máy ảnh, Máy quay
$c11 = -join [char[]]@(0x50, 0x68, 0x1EE5, 0x20, 0x6B, 0x69, 0x1EC7, 0x6E, 0x2C, 0x20, 0x6D, 0x00E0, 0x6E, 0x20, 0x68, 0x00EC, 0x6E, 0x68) # Phụ kiện, màn hình
$c12 = -join [char[]]@(0x54, 0x1EA5, 0x74, 0x20, 0x63, 0x1EA3, 0x20, 0x0110, 0x1ED3, 0x20, 0x0111, 0x69, 0x1EC7, 0x6E, 0x20, 0x74, 0x1EED) # Tất cả Đồ điện tử

$drawable_dir = "c:\Users\Admin\Desktop\DoAnAndroid\app\src\main\res\drawable"

# Curated image IDs for rotating variety
$unsplashIds = @{
    "cat_01" = @( "photo-1511707171634-5f897ff02aa9", "photo-1598327105666-5b89351aff97", "photo-1580910051074-3eb694886505", "photo-1592890288564-76628a30a657", "photo-1565630916779-e303be97b6f5", "photo-1574757565409-e8a287860c3f" )
    "cat_02" = @( "photo-1496181133206-80ce9b88a853", "photo-1588872657578-7efd1f1555ed", "photo-1593642632823-8f785ba67e45", "photo-1531297484001-80022131f5a1", "photo-1484788984921-03950022c9ef", "photo-1517336714731-489689fd1ca8" )
    "cat_03" = @( "photo-1593359677879-a4bb92f829d1", "photo-1558882224-cca166733360", "photo-1607604276583-eef5d076aa5f", "photo-1461151304267-38535e780c79", "photo-1509198397868-475647b2a1e5", "photo-1593305841991-05c297ba4575" )
    "cat_04" = @( "photo-1505740420928-5e560c06d30e", "photo-1546435770-a3e426bf472b", "photo-1583394838336-acd977736f90", "photo-1618384887929-16ec33fab9ef", "photo-1484704849700-f032a568e944", "photo-1524678606370-a47ad25cb82a" )
    "cat_05" = @( "photo-1579586337278-3befd40fd17a", "photo-1508685096489-7aacd43bd3b1", "photo-1434494878577-86c23bcb06b9", "photo-1523275335684-37898b6baf30", "photo-1542496658-e33a6d0d50f6", "photo-1517502884422-41eaaced0168" )
    "cat_06" = @( "photo-1591799264318-7e6ef8ddb7ea", "photo-1587202372634-32705e3bf49c", "photo-1555680202-c86f0e12f086", "photo-1518770660439-4636190af475", "photo-1591488320449-011701bb6704", "photo-1601556109533-d091f3b0c33f" )
    "cat_07" = @( "photo-1544244015-0df4b3ffc6b0", "photo-1589739900243-4b52cd9b104e", "photo-1561154464-82e9adf32764", "photo-1585776245991-cf89dd7fc73a", "photo-1611532736597-ef2dfa1a47f6", "photo-1543269865-cbf427effbad" )
    "cat_08" = @( "photo-1547394765-185e1e68f34e", "photo-1587202372775-e229f172b9d7", "photo-1593640408182-31c70c8268f5", "photo-1525547719571-a2d4ac8945e2", "photo-1542751371-adc38448a05e", "photo-1531297484004-80022131f5a1" )
    "cat_09" = @( "photo-1608043152269-423dbba4e7e1", "photo-1545454675-3531b543be5d", "photo-1612198188060-c7c2a3b567a5", "photo-1506157786151-b8491531f063", "photo-1524368535928-5b5e00ddc76b", "photo-1511671782779-c97d3d27a1d4" )
    "cat_10" = @( "photo-1516035069371-29a1b244cc32", "photo-1502920917128-1fc500650ab9", "photo-1519638399535-1b036603ac77", "photo-1495707902641-75cac588d2e9", "photo-1513836279014-a89f7a76ae86", "photo-1542038784456-1ea8e935640e" )
    "cat_11" = @( "photo-1527443224154-c4a3942d3acf", "photo-1542751371-adc38448a05e", "photo-1586210579191-33b45e38fa2c", "photo-1587829741301-dc798b83add3", "photo-1616440347437-b1c73416efc2", "photo-1547119957-637f8679db1e" )
    "cat_12" = @( "photo-1518770660439-4636190af475", "photo-1498050108023-c5249f4df085", "photo-1526738549149-8e07eca6c147", "photo-1550751827-4bd374c3f58b", "photo-1451187580459-43490279c0fa", "photo-1519389950473-47ba0277781c" )
}

$fallbackIds = @{
    "cat_01" = "photo-1511707171634-5f897ff02aa9"
    "cat_02" = "photo-1496181133206-80ce9b88a853"
    "cat_03" = "photo-1593359677879-a4bb92f829d1"
    "cat_04" = "photo-1505740420928-5e560c06d30e"
    "cat_05" = "photo-1579586337278-3befd40fd17a"
    "cat_06" = "photo-1591799264318-7e6ef8ddb7ea"
    "cat_07" = "photo-1544244015-0df4b3ffc6b0"
    "cat_08" = "photo-1547394765-185e1e68f34e"
    "cat_09" = "photo-1608043152269-423dbba4e7e1"
    "cat_10" = "photo-1516035069371-29a1b244cc32"
    "cat_11" = "photo-1527443224154-c4a3942d3acf"
    "cat_12" = "photo-1518770660439-4636190af475"
}

# Helper function to send requests via Invoke-RestMethod with raw UTF-8 bytes (prevents ANSI encoding corruption)
function Send-JsonRequest($requestUrl, $httpMethod, $jsonPayload) {
    $rawBytes = [System.Text.Encoding]::UTF8.GetBytes($jsonPayload)
    $response = Invoke-RestMethod -Uri $requestUrl -Method $httpMethod -Body $rawBytes -ContentType "application/json; charset=utf-8"
    return $response
}

# 1. Update Category Names in Firebase with clean UTF-8
Write-Host "Updating categories in Firebase..."
$categoriesUrl = "https://doanandroid-84166-default-rtdb.asia-southeast1.firebasedatabase.app/categories.json"
$catJson = '{"cat_01":{"icon":"ic_category_phone","name":"' + $c01 + '","order":1},' +
           '"cat_02":{"icon":"ic_category_laptop","name":"' + $c02 + '","order":2},' +
           '"cat_03":{"icon":"ic_category_tv","name":"' + $c03 + '","order":3},' +
           '"cat_04":{"icon":"ic_category_headphone","name":"' + $c04 + '","order":4},' +
           '"cat_05":{"icon":"ic_category_watch","name":"' + $c05 + '","order":5},' +
           '"cat_06":{"icon":"ic_category_board","name":"' + $c06 + '","order":6},' +
           '"cat_07":{"icon":"ic_category_tablet","name":"' + $c07 + '","order":7},' +
           '"cat_08":{"icon":"ic_category_pc","name":"' + $c08 + '","order":8},' +
           '"cat_09":{"icon":"ic_category_speaker","name":"' + $c09 + '","order":9},' +
           '"cat_10":{"icon":"ic_category_camera","name":"' + $c10 + '","order":10},' +
           '"cat_11":{"icon":"ic_category_screen","name":"' + $c11 + '","order":11},' +
           '"cat_12":{"icon":"ic_category_all","name":"' + $c12 + '","order":12}}'

try {
    $res = Send-JsonRequest $categoriesUrl "Put" $catJson
    Write-Host "Categories updated successfully!"
} catch {
    Write-Host "Failed to update categories: $_"
}

# Clean up old drawable images to prevent duplicates
Write-Host "Cleaning up old product images in drawable..."
if (Test-Path $drawable_dir) {
    Get-ChildItem -Path $drawable_dir -Filter "img_*" | Remove-Item -Force
    Write-Host "Old drawable product images removed successfully."
}

# 2. Fetch Products
$productsUrl = "https://doanandroid-84166-default-rtdb.asia-southeast1.firebasedatabase.app/products.json"
Write-Host "Fetching products from Firebase..."
$products = Invoke-RestMethod -Uri $productsUrl

# Define Correct Category function based on clean IDs and Titles
function Get-CorrectCategoryName($productId, $title) {
    $id = $productId.ToLower()
    $t = $title.ToLower()

    # 1. Match by ID patterns first
    if ($id -match "^phone_") { return $c01 }
    if ($id -match "^prod_01" -or $id -match "^prod_02") { return $c02 }
    if ($id -match "^prod_03") { return $c03 }
    if ($id -match "^prod_04") { return $c04 }
    if ($id -match "^prod_05") { return $c05 }
    if ($id -match "^prod_06") { return $c06 }
    if ($id -match "^prod_07") { return $c07 }
    if ($id -match "^prod_08") { return $c08 }
    if ($id -match "^prod_09") { return $c09 }
    if ($id -match "^prod_10") { return $c10 }
    if ($id -match "^prod_11") { return $c11 }

    # 2. Match by title keywords
    if ($t -match "iphone|samsung galaxy s|oppo|realme|vivo|xiaomi|smartphone|pixel|redmi|dien thoai") { return $c01 }
    if ($t -match "macbook|thinkpad|inspiron|vostro|zenbook|laptop|latitude|aspire") { return $c02 }
    if ($t -match "tivi|soundbar|sound bar|tv|lg oled|sony bravia") { return $c03 }
    if ($t -match "airpods|headphone|earbud|tai nghe|galaxy buds|wf-1000xm") { return $c04 }
    if ($t -match "watch|dong ho|fitbit|garmin") { return $c05 }
    if ($t -match "ryzen|core i|rtx|gtx|nvidia|mainboard|motherboard|ram|corsair|kingston|linh kien") { return $c06 }
    if ($t -match "ipad|galaxy tab|mi pad|tablet|may tinh bang") { return $c07 }
    if ($t -match "imac|pc|desktop|optiplex|workstation|may tinh de ban") { return $c08 }
    if ($t -match "loa|speaker|bluetooth speaker|partybox|marshall") { return $c09 }
    if ($t -match "canon|nikon|sony alpha|fujifilm|may anh|camera|lens") { return $c10 }
    if ($t -match "cuong luc|op lung|cap sac|man hinh|phu kien|screen|charger|cable") { return $c11 }

    return $c12
}

# 3. Process products, update categories and download real images
$count = 0
$index = 0
foreach ($prop in $products.psobject.properties) {
    $productId = $prop.Name
    $p = $prop.Value
    
    $cleanId = $productId.Replace("-", "_").Replace(".", "_")
    $imageName = "img_$cleanId"
    
    # 1. Determine correct category name
    $newCat = Get-CorrectCategoryName $productId $p.title
    
    # Map category name to Unsplash category ID
    $catId = "cat_12"
    if ($newCat -eq $c01) { $catId = "cat_01" }
    elseif ($newCat -eq $c02) { $catId = "cat_02" }
    elseif ($newCat -eq $c03) { $catId = "cat_03" }
    elseif ($newCat -eq $c04) { $catId = "cat_04" }
    elseif ($newCat -eq $c05) { $catId = "cat_05" }
    elseif ($newCat -eq $c06) { $catId = "cat_06" }
    elseif ($newCat -eq $c07) { $catId = "cat_07" }
    elseif ($newCat -eq $c08) { $catId = "cat_08" }
    elseif ($newCat -eq $c09) { $catId = "cat_09" }
    elseif ($newCat -eq $c10) { $catId = "cat_10" }
    elseif ($newCat -eq $c11) { $catId = "cat_11" }
    
    # Pick a rotating image ID
    $imgIds = $unsplashIds[$catId]
    $imgId = $imgIds[$index % $imgIds.Count]
    
    $imgUrl = "https://images.unsplash.com/" + $imgId + "?w=400"
    $fileName = "$imageName.jpg"
    $filePath = Join-Path $drawable_dir $fileName
    
    Write-Host "Product '$($p.title)' -> Category: '$newCat', Image: $fileName"
    
    $success = $false
    # Try specific ID first
    try {
        Invoke-WebRequest -Uri $imgUrl -OutFile $filePath -UseBasicParsing -TimeoutSec 15 -UserAgent "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36"
        if ((Test-Path $filePath) -and ((Get-Item $filePath).Length -gt 100)) {
            $success = $true
        }
    } catch {
        Write-Host "  Unsplash specific ID $imgId failed. Trying fallback..."
    }
    
    # Try fallback
    if (-not $success) {
        $fallbackId = $fallbackIds[$catId]
        $fallbackUrl = "https://images.unsplash.com/" + $fallbackId + "?w=400"
        try {
            Invoke-WebRequest -Uri $fallbackUrl -OutFile $filePath -UseBasicParsing -TimeoutSec 15 -UserAgent "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36"
            if ((Test-Path $filePath) -and ((Get-Item $filePath).Length -gt 100)) {
                $success = $true
            }
        } catch {
            Write-Host "  Unsplash fallback failed for category $catId"
        }
    }
    
    if ($success) {
        # Update product category and image field in Firebase
        $updateJson = '{"category":"' + $newCat + '","image":"' + $imageName + '"}'
        $prodUrl = "https://doanandroid-84166-default-rtdb.asia-southeast1.firebasedatabase.app/products/$productId.json"
        try {
            $res = Send-JsonRequest $prodUrl "Patch" $updateJson
            $count++
            $index++
        } catch {
            Write-Host "  Failed to update database for $productId - $_"
        }
        Start-Sleep -Milliseconds 100
    } else {
        Write-Host "  Failed to download image for $productId after attempts"
    }
}

Write-Host "Done! Successfully processed and updated $count products with clean UTF-8 categories and real product photos!"
