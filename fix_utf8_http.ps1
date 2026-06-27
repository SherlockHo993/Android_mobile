Add-Type -AssemblyName System.Net.Http

$url = "https://doanandroid-84166-default-rtdb.asia-southeast1.firebasedatabase.app/products.json"

$client = New-Object System.Net.Http.HttpClient
$response = $client.GetStringAsync($url).Result

# Simple string replacements for corrupted Unicode
$fixed = $response -replace 'My tnh b\?ng', 'Máy tính bảng'
$fixed = $fixed -replace 'Di\?n tho\?i', 'Điện thoại'
$fixed = $fixed -replace 'M\?i 100%', 'Mới'
$fixed = $fixed -replace 'M\?i', 'Mới'
$fixed = $fixed -replace 'Đã qua s\? d\?ng', 'Đã qua sử dụng'
$fixed = $fixed -replace 'a qua s\? d\?ng', 'Đã qua sử dụng'
$fixed = $fixed -replace 'H N\?i', 'Hà Nội'
$fixed = $fixed -replace 'H\? N\?i', 'Hà Nội'
$fixed = $fixed -replace 'Cn hng', 'Đang bán'
$fixed = $fixed -replace '"category":"cat_07"', '"category":"Máy tính bảng"'

# Send it back as a PUT request (overwrite all products)
$content = New-Object System.Net.Http.StringContent($fixed, [System.Text.Encoding]::UTF8, "application/json")
$putResponse = $client.PutAsync($url, $content).Result

if ($putResponse.IsSuccessStatusCode) {
    Write-Host "Success! Corrupted strings have been fixed!"
} else {
    Write-Host "Failed to update: $($putResponse.StatusCode)"
}
