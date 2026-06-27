$url = "https://doanandroid-84166-default-rtdb.asia-southeast1.firebasedatabase.app/products/prod_091.json"
$response = Invoke-RestMethod -Uri $url
$response | ConvertTo-Json -Depth 5
