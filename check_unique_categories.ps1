$url = "https://doanandroid-84166-default-rtdb.asia-southeast1.firebasedatabase.app/products.json"
$response = Invoke-RestMethod -Uri $url
$cats = @{}
foreach ($prop in $response.psobject.properties) {
    $p = $prop.Value
    if ($p.category) {
        $cats[$p.category] = $true
    }
}
Write-Output "Unique categories found in products:"
foreach ($c in $cats.Keys) {
    Write-Output $c
}
