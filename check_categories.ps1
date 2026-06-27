$url = "https://doanandroid-84166-default-rtdb.asia-southeast1.firebasedatabase.app/categories.json"
$response = Invoke-RestMethod -Uri $url
$response | ConvertTo-Json -Depth 3 | Out-File -FilePath "c:\Users\Admin\Desktop\DoAnAndroid\categories_raw.json" -Encoding UTF8
