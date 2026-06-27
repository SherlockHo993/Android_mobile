$url = "https://doanandroid-84166-default-rtdb.asia-southeast1.firebasedatabase.app/products.json"
$response = Invoke-RestMethod -Uri $url
$samples = @()
$catsSeen = @{}
foreach ($prop in $response.psobject.properties) {
    $p = $prop.Value
    if ($null -eq $catsSeen[$p.category]) {
        $catsSeen[$p.category] = 0
    }
    if ($catsSeen[$p.category] -lt 2) {
        $samples += [PSCustomObject]@{
            Id = $prop.Name
            Title = $p.title
            Category = $p.category
            Image = $p.image
        }
        $catsSeen[$p.category]++
    }
}
$samples | ConvertTo-Json
