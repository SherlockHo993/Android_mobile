$url = "https://doanandroid-84166-default-rtdb.asia-southeast1.firebasedatabase.app/products.json"
$response = Invoke-RestMethod -Uri $url

$sellers = @("admin", "user_thanh99", "user_hoang88", "store_official", "shop_uytin")
$locations = @("Hà Nội", "Hà Nội", "TP.HCM", "TP.HCM", "Đà Nẵng") # 40/40/20 ratio

$count = 0
foreach ($prop in $response.psobject.properties) {
    $productKey = $prop.Name
    $product = $prop.Value

    # Generate random data
    $likes = Get-Random -Minimum 12 -Maximum 500
    $views = Get-Random -Minimum ($likes + 50) -Maximum 2500
    
    $isSold = (Get-Random -Minimum 1 -Maximum 100) -le 15
    $status = if ($isSold) { "Đã bán" } else { "Đang bán" }

    $featuredRoll = (Get-Random -Minimum 1 -Maximum 100) -le 20
    $isFeatured = if ($featuredRoll) { $true } else { $false }

    $locIndex = Get-Random -Minimum 0 -Maximum 5
    $location = $locations[$locIndex]

    $sellerIndex = Get-Random -Minimum 0 -Maximum 5
    $sellerId = $sellers[$sellerIndex]

    $condRoll = Get-Random -Minimum 1 -Maximum 100
    $condition = if ($condRoll -le 60) { "Mới" } else { "Đã qua sử dụng" }

    # Generate a random date within the last 90 days
    $daysAgo = Get-Random -Minimum 0 -Maximum 90
    $randomDate = (Get-Date).AddDays(-$daysAgo)
    $postedDate = $randomDate.ToString("dd/MM/yyyy")
    $timestamp = $randomDate.ToString("yyyy-MM-ddTHH:mm:ssZ")

    # Update object
    $updateDataString = @{
        likes = $likes
        views = $views
        status = $status
        isFeatured = $isFeatured
        location = $location
        sellerId = $sellerId
        condition = $condition
        postedDate = $postedDate
        timestamp = $timestamp
    } | ConvertTo-Json -Depth 5 -Compress

    $jsonBytes = [System.Text.Encoding]::UTF8.GetBytes($updateDataString)

    $updateUrl = "https://doanandroid-84166-default-rtdb.asia-southeast1.firebasedatabase.app/products/$productKey.json"
    Invoke-RestMethod -Uri $updateUrl -Method Patch -Body $jsonBytes -ContentType "application/json; charset=utf-8" | Out-Null
    
    $count++
    if ($count % 20 -eq 0) {
        Write-Host "Updated $count products..."
    }
}

Write-Host "Successfully updated $count products with realistic metadata!"
