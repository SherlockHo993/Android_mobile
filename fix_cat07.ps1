Add-Type -AssemblyName System.Net.Http

$url = "https://doanandroid-84166-default-rtdb.asia-southeast1.firebasedatabase.app/categories/cat_07.json"

$client = New-Object System.Net.Http.HttpClient

# We just need to send {"name":"Máy tính bảng"}
$fixed = '{"name":"Máy tính bảng","icon":"ic_category_tablet","order":7}'
$content = New-Object System.Net.Http.StringContent($fixed, [System.Text.Encoding]::UTF8, "application/json")
$patchResponse = $client.PatchAsync($url, $content).Result

if ($patchResponse.IsSuccessStatusCode) {
    Write-Host "Success! Tablet category name fixed!"
} else {
    Write-Host "Failed to update: $($patchResponse.StatusCode)"
}
