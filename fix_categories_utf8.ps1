Add-Type -AssemblyName System.Net.Http

$url = "https://doanandroid-84166-default-rtdb.asia-southeast1.firebasedatabase.app/categories.json"

$client = New-Object System.Net.Http.HttpClient
$response = $client.GetStringAsync($url).Result

# Simple string replacements for corrupted Unicode in categories
$fixed = $response -replace 'Di\?n tho\?i', 'Điện thoại'
$fixed = $fixed -replace 'Tivi, Am thanh', 'Tivi, Âm thanh'
$fixed = $fixed -replace 'D\?ng h\? th.ng minh', 'Đồng hồ thông minh'
$fixed = $fixed -replace 'Linh ki\?n m.y t.nh', 'Linh kiện máy tính'
$fixed = $fixed -replace 'M.y t.nh b\?ng', 'Máy tính bảng'
$fixed = $fixed -replace 'M.y t.nh d\? b.n', 'Máy tính để bàn'
$fixed = $fixed -replace 'M.y \?nh, M.y quay', 'Máy ảnh, Máy quay'
$fixed = $fixed -replace 'Ph\? ki\?n, m.n h.nh', 'Phụ kiện, màn hình'
$fixed = $fixed -replace 'T\?t c\? D\? di\?n t\?', 'Tất cả Đồ điện tử'

# Send it back as a PUT request
$content = New-Object System.Net.Http.StringContent($fixed, [System.Text.Encoding]::UTF8, "application/json")
$putResponse = $client.PutAsync($url, $content).Result

if ($putResponse.IsSuccessStatusCode) {
    Write-Host "Success! Categories fixed!"
} else {
    Write-Host "Failed to update: $($putResponse.StatusCode)"
}
