Add-Type -AssemblyName System.Net.Http

$url = "https://doanandroid-84166-default-rtdb.asia-southeast1.firebasedatabase.app/categories/cat_07.json"
$client = New-Object System.Net.Http.HttpClient

$fixed = '{"name":"M' + [char]225 + 'y t' + [char]237 + 'nh b' + [char]7843 + 'ng","icon":"ic_category_tablet","order":7}'
$content = New-Object System.Net.Http.StringContent($fixed, [System.Text.Encoding]::UTF8, "application/json")
$patchResponse = $client.PutAsync($url, $content).Result

Write-Host "Status: " $patchResponse.StatusCode
