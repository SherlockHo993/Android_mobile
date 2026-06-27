$ErrorActionPreference = 'Continue'
$keywords = @('iphone', 'television,4k', 'applewatch', 'ipad', 'macbook', 'airpods', 'motherboard', 'imac')

for ($catIndex = 1; $catIndex -le 8; $catIndex++) {
    $keyword = $keywords[$catIndex - 1]
    $catId = "cat_0$catIndex"
    
    for ($i = 1; $i -le 15; $i++) {
        $imgName = "img_${catId}_item_${i}"
        $imgUrl = "https://loremflickr.com/400/400/$keyword?lock=$i"
        $imgPath = "c:\Users\Admin\Desktop\DoAnAndroid\app\src\main\res\drawable\$imgName.jpg"
        
        Write-Host "Downloading $imgName.jpg ($keyword)..."
        try {
            Invoke-WebRequest -Uri $imgUrl -OutFile $imgPath -UseBasicParsing -TimeoutSec 15
        } catch {
            Write-Host "Failed to download $imgUrl"
        }
    }
}

Write-Host "Finished downloading 120 accurate images!"
