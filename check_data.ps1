$url = "https://doanandroid-84166-default-rtdb.asia-southeast1.firebasedatabase.app/products.json"
$response = Invoke-RestMethod -Uri $url

$tablets = @()
foreach ($prop in $response.psobject.properties) {
    $p = $prop.Value
    if ($p.category -match "Máy tính bảng" -or $p.category -match "M.y t.nh b.ng" -or $p.category -match "cat_07") {
        $tablets += [PSCustomObject]@{
            Id = $prop.Name
            Title = $p.title
            Price = $p.price
            Category = $p.category
        }
    }
}

$tablets | ConvertTo-Json -Depth 5
