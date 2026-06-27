$url = "https://doanandroid-84166-default-rtdb.asia-southeast1.firebasedatabase.app/products.json"
$response = Invoke-RestMethod -Uri $url
$cats = @{}
foreach ($prop in $response.psobject.properties) {
    $p = $prop.Value
    if ($p.category) {
        $cats[$p.category] = ($cats[$p.category] + 1)
    }
}
$cats | ConvertTo-Json | Out-File -FilePath "c:\Users\Admin\Desktop\DoAnAndroid\products_categories_summary.json" -Encoding UTF8
