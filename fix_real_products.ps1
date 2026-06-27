Add-Type -AssemblyName System.Drawing

$url = "https://doanandroid-84166-default-rtdb.asia-southeast1.firebasedatabase.app/products.json"
$response = Invoke-RestMethod -Uri $url

$drawable_dir = "c:\Users\Admin\Desktop\DoAnAndroid\app\src\main\res\drawable"

# Helper to draw rounded rectangle
function Draw-RoundedRect($graphics, $brush, $pen, $x, $y, $w, $h, $r) {
    $path = New-Object System.Drawing.Drawing2D.GraphicsPath
    $d = $r * 2
    $path.AddArc($x, $y, $d, $d, 180, 90)
    $path.AddArc(($x + $w - $d), $y, $d, $d, 270, 90)
    $path.AddArc(($x + $w - $d), ($y + $h - $d), $d, $d, 0, 90)
    $path.AddArc($x, ($y + $h - $d), $d, $d, 90, 90)
    $path.CloseAllFigures()
    if ($brush -ne $null) { $graphics.FillPath($brush, $path) }
    if ($pen -ne $null) { $graphics.DrawPath($pen, $path) }
    $path.Dispose()
}

$fontFamily = New-Object System.Drawing.FontFamily("Arial")
$fontTitle = New-Object System.Drawing.Font($fontFamily, 14, [System.Drawing.FontStyle]::Bold)
$fontSub = New-Object System.Drawing.Font($fontFamily, 9, [System.Drawing.FontStyle]::Regular)
$fontLogo = New-Object System.Drawing.Font($fontFamily, 12, [System.Drawing.FontStyle]::Bold)
$fontTiny = New-Object System.Drawing.Font($fontFamily, 7, [System.Drawing.FontStyle]::Regular)

$penBlack = New-Object System.Drawing.Pen([System.Drawing.Color]::Black, 2)
$penGray = New-Object System.Drawing.Pen([System.Drawing.Color]::Gray, 1)
$penLightGray = New-Object System.Drawing.Pen([System.Drawing.Color]::LightGray, 1)
$penDarkGray = New-Object System.Drawing.Pen([System.Drawing.Color]::FromArgb(60,60,60), 2)
$penWhite = New-Object System.Drawing.Pen([System.Drawing.Color]::White, 2)

$brushBlack = New-Object System.Drawing.SolidBrush([System.Drawing.Color]::Black)
$brushDarkGray = New-Object System.Drawing.SolidBrush([System.Drawing.Color]::FromArgb(40, 40, 40))
$brushGray = New-Object System.Drawing.SolidBrush([System.Drawing.Color]::Gray)
$brushLightGray = New-Object System.Drawing.SolidBrush([System.Drawing.Color]::FromArgb(220, 220, 220))
$brushWhite = New-Object System.Drawing.SolidBrush([System.Drawing.Color]::White)
$brushRed = New-Object System.Drawing.SolidBrush([System.Drawing.Color]::FromArgb(231, 76, 60))
$brushGreen = New-Object System.Drawing.SolidBrush([System.Drawing.Color]::FromArgb(46, 204, 113))
$brushBlue = New-Object System.Drawing.SolidBrush([System.Drawing.Color]::FromArgb(52, 152, 219))
$brushOrange = New-Object System.Drawing.SolidBrush([System.Drawing.Color]::FromArgb(230, 126, 34))

# Process all products
$count = 0
foreach ($prop in $response.psobject.properties) {
    $id = $prop.Name
    $p = $prop.Value
    
    # 1. Clean up dummy data (prod_XXX)
    if ($id -match "^prod_\d+$") {
        Write-Host "Deleting dummy product $id from Firebase..."
        Invoke-RestMethod -Uri "https://doanandroid-84166-default-rtdb.asia-southeast1.firebasedatabase.app/products/$id.json" -Method Delete
        continue
    }
    
    # 2. Process real product
    $title = $p.title
    $cat = $p.category
    Write-Host "Processing Real Product: $title"
    
    # Generate image name
    $imgName = "img_$id"
    $fileName = "$imgName.png"
    $filePath = Join-Path $drawable_dir $fileName
    
    # Draw image based on category and title keywords
    $bmp = New-Object System.Drawing.Bitmap(400, 400)
    $g = [System.Drawing.Graphics]::FromImage($bmp)
    $g.SmoothingMode = [System.Drawing.Drawing2D.SmoothingMode]::AntiAlias
    
    # Background
    # Generate a hash from the title to make deterministic colors
    $hash = 0; foreach ($char in $title.ToCharArray()) { $hash = ($hash * 31 + [int]$char) % 1000000 }
    $i = $hash % 100
    
    $rStart = [System.Math]::Abs([System.Math]::Sin($i * 0.5) * 40 + 215)
    $gStart = [System.Math]::Abs([System.Math]::Sin($i * 0.9) * 40 + 215)
    $bStart = [System.Math]::Abs([System.Math]::Cos($i * 1.3) * 40 + 215)
    $colorStart = [System.Drawing.Color]::FromArgb($rStart, $gStart, $bStart)
    $colorEnd = [System.Drawing.Color]::FromArgb(($rStart - 20), ($gStart - 20), ($bStart - 20))
    
    $rectBg = New-Object System.Drawing.Rectangle(0, 0, 400, 400)
    $brushBg = New-Object System.Drawing.Drawing2D.LinearGradientBrush($rectBg, $colorStart, $colorEnd, 90.0)
    $g.FillRectangle($brushBg, $rectBg)
    $brushBg.Dispose()
    
    $titleLower = $title.ToLower()
    
    $drawn = $false

    if ($titleLower -match "soundbar") {
        # Draw a sleek Soundbar
        $barBrush = New-Object System.Drawing.SolidBrush([System.Drawing.Color]::FromArgb(20, 20, 20))
        Draw-RoundedRect $g $barBrush $penBlack 60 180 280 40 10
        $grillPen = New-Object System.Drawing.Pen([System.Drawing.Color]::FromArgb(50, 50, 50), 2)
        for ($x = 70; $x -le 330; $x += 10) { $g.DrawLine($grillPen, $x, 185, $x, 215) }
        $g.DrawString("SOUNDBAR", $fontTiny, $brushWhite, 170, 230)
        $drawn = $true
    } elseif ($titleLower -match "bluetooth|mini|charge") {
        # Draw a portable pill Bluetooth speaker
        $pillBrush = New-Object System.Drawing.SolidBrush([System.Drawing.Color]::FromArgb(35, 100, 200))
        Draw-RoundedRect $g $pillBrush $penBlack 100 140 200 100 50
        $grillBrush = New-Object System.Drawing.SolidBrush([System.Drawing.Color]::FromArgb(25, 70, 150))
        Draw-RoundedRect $g $grillBrush $null 120 150 160 80 40
        $g.FillEllipse($brushWhite, 190, 180, 20, 20)
        $g.DrawString("PORTABLE", $fontTiny, $brushWhite, 175, 250)
        $drawn = $true
    } elseif ($titleLower -match "loa|kéo|party") {
        # Draw a large party/karaoke speaker
        $spkBrush = New-Object System.Drawing.SolidBrush([System.Drawing.Color]::FromArgb(30, 30, 30))
        Draw-RoundedRect $g $spkBrush $penBlack 120 70 160 260 15
        # Woofers with RGB rings
        $rgbPen = New-Object System.Drawing.Pen([System.Drawing.Color]::Orange, 6)
        $g.DrawEllipse($rgbPen, 140, 90, 120, 120); $g.FillEllipse($brushBlack, 140, 90, 120, 120)
        $g.DrawEllipse($rgbPen, 140, 210, 120, 120); $g.FillEllipse($brushBlack, 140, 210, 120, 120)
        $g.FillEllipse($brushDarkGray, 180, 130, 40, 40); $g.FillEllipse($brushDarkGray, 180, 250, 40, 40)
        $g.DrawString("BASS", $fontTiny, $brushWhite, 185, 340)
        $drawn = $true
    } elseif ($cat -match "cat_01|dien thoai|phone") {
        # Phone
        $phoneBrush = New-Object System.Drawing.SolidBrush([System.Drawing.Color]::FromArgb(30, 30, 30))
        $phonePen = New-Object System.Drawing.Pen([System.Drawing.Color]::FromArgb(100, 100, 100), 3)
        Draw-RoundedRect $g $phoneBrush $phonePen 130 60 140 260 20
        $scrRect = New-Object System.Drawing.Rectangle(136, 66, 128, 248)
        $brushScr = New-Object System.Drawing.Drawing2D.LinearGradientBrush($scrRect, [System.Drawing.Color]::DarkMagenta, [System.Drawing.Color]::DarkBlue, 45.0)
        Draw-RoundedRect $g $brushScr $null 136 66 128 248 16
        if ($titleLower -match "fold|z fold") { $g.DrawLine($penWhite, 200, 66, 200, 314) }
        $g.FillEllipse($brushBlack, 192, 72, 16, 16)
        $g.DrawString("09:41", $fontTiny, $brushWhite, 142, 74)
        $g.DrawString($title.Substring(0, [System.Math]::Min(12, $title.Length)), $fontTiny, $brushWhite, 145, 180)
        $drawn = $true
    } elseif ($cat -match "cat_02|laptop") {
        # Laptop
        $laptopBody = New-Object System.Drawing.SolidBrush([System.Drawing.Color]::FromArgb(45, 45, 45))
        $g.FillRectangle($laptopBody, 100, 90, 200, 130); $g.DrawRectangle($penBlack, 100, 90, 200, 130)
        $scrRect = New-Object System.Drawing.Rectangle(106, 96, 188, 118)
        $brushScr = New-Object System.Drawing.Drawing2D.LinearGradientBrush($scrRect, [System.Drawing.Color]::Teal, [System.Drawing.Color]::Navy, 30.0)
        $g.FillRectangle($brushScr, $scrRect)
        $points = @((New-Object System.Drawing.PointF(80, 220)), (New-Object System.Drawing.PointF(320, 220)), (New-Object System.Drawing.PointF(340, 240)), (New-Object System.Drawing.PointF(60, 240)))
        $baseBrush = New-Object System.Drawing.SolidBrush([System.Drawing.Color]::FromArgb(180, 180, 180))
        $g.FillPolygon($baseBrush, $points); $g.DrawPolygon($penDarkGray, $points)
        $g.DrawString($title.Substring(0, [System.Math]::Min(12, $title.Length)), $fontTiny, $brushWhite, 110, 100)
        $drawn = $true
    } elseif ($cat -match "Tivi|thanh|TV") {
        # Draw TV
        $tvBody = New-Object System.Drawing.SolidBrush([System.Drawing.Color]::FromArgb(25, 25, 25))
        $g.FillRectangle($tvBody, 70, 80, 260, 160); $g.DrawRectangle($penBlack, 70, 80, 260, 160)
        $scrRect = New-Object System.Drawing.Rectangle(76, 86, 248, 148)
        $brushScr = New-Object System.Drawing.Drawing2D.LinearGradientBrush($scrRect, [System.Drawing.Color]::DarkBlue, [System.Drawing.Color]::Orange, 0.0)
        $g.FillRectangle($brushScr, $scrRect)
        $standPoints = @((New-Object System.Drawing.PointF(185, 240)), (New-Object System.Drawing.PointF(215, 240)), (New-Object System.Drawing.PointF(230, 265)), (New-Object System.Drawing.PointF(170, 265)))
        $g.FillPolygon($brushDarkGray, $standPoints)
        $drawn = $true
    } elseif ($cat -match "Tai nghe|Headphone") {
        $penHeadband = New-Object System.Drawing.Pen([System.Drawing.Color]::FromArgb(40, 40, 40), 10)
        $g.DrawArc($penHeadband, 110, 80, 180, 180, 180, 180)
        $cushionBrush = New-Object System.Drawing.SolidBrush([System.Drawing.Color]::FromArgb(70, 70, 70))
        Draw-RoundedRect $g $cushionBrush $penBlack 95 180 32 70 12
        $cupBrush = New-Object System.Drawing.SolidBrush([System.Drawing.Color]::FromArgb(35, 35, 35))
        Draw-RoundedRect $g $cupBrush $penBlack 80 185 18 60 10
        Draw-RoundedRect $g $cushionBrush $penBlack 273 180 32 70 12
        Draw-RoundedRect $g $cupBrush $penBlack 302 185 18 60 10
        $drawn = $true
    } elseif ($cat -match "ho|Watch|Dong") {
        $strapBrush = New-Object System.Drawing.SolidBrush([System.Drawing.Color]::FromArgb(60, 60, 60))
        $g.FillRectangle($strapBrush, 175, 40, 50, 100); $g.FillRectangle($strapBrush, 175, 260, 50, 100)
        $watchBrush = New-Object System.Drawing.SolidBrush([System.Drawing.Color]::FromArgb(25, 25, 25))
        $g.FillEllipse($watchBrush, 140, 110, 120, 120); $g.DrawEllipse($penGray, 140, 110, 120, 120)
        $g.DrawString("10:09", $fontSub, $brushWhite, 183, 150)
        $drawn = $true
    } elseif ($cat -match "kien|PC Part|Linh") {
        $gpuBrush = New-Object System.Drawing.SolidBrush([System.Drawing.Color]::FromArgb(20, 20, 20))
        Draw-RoundedRect $g $gpuBrush $penBlack 80 130 240 130 6
        $g.FillEllipse($brushDarkGray, 110, 150, 70, 70); $g.FillEllipse($brushDarkGray, 215, 150, 70, 70)
        $drawn = $true
    } elseif ($cat -match "bang|Tablet") {
        $tabBrush = New-Object System.Drawing.SolidBrush([System.Drawing.Color]::FromArgb(40, 40, 40))
        Draw-RoundedRect $g $tabBrush $penBlack 80 90 240 180 18
        $scrRect = New-Object System.Drawing.Rectangle(88, 98, 224, 164)
        $brushScr = New-Object System.Drawing.Drawing2D.LinearGradientBrush($scrRect, [System.Drawing.Color]::Cyan, [System.Drawing.Color]::Magenta, 135.0)
        Draw-RoundedRect $g $brushScr $null 88 98 224 164 12
        $drawn = $true
    }
    
    if (-not $drawn) {
        # Desktop or fallback
        $monBrush = New-Object System.Drawing.SolidBrush([System.Drawing.Color]::FromArgb(30, 30, 30))
        $g.FillRectangle($monBrush, 60, 110, 180, 110); $g.DrawRectangle($penBlack, 60, 110, 180, 110)
        $scrRect = New-Object System.Drawing.Rectangle(64, 114, 172, 92)
        $g.FillEllipse($brushRed, 280, 115, 40, 40); $g.FillEllipse($brushBlue, 280, 175, 40, 40)
    }
    
    $bmp.Save($filePath, [System.Drawing.Imaging.ImageFormat]::Png)
    $g.Dispose()
    $bmp.Dispose()
    
    # Update Firebase to point to the new local image!
    $updateData = @{ image = $imgName } | ConvertTo-Json
    Invoke-RestMethod -Uri "https://doanandroid-84166-default-rtdb.asia-southeast1.firebasedatabase.app/products/$id.json" -Method Patch -Body $updateData -ContentType "application/json"
    
    $count++
}

$fontTitle.Dispose(); $fontSub.Dispose(); $fontLogo.Dispose(); $fontTiny.Dispose(); $fontFamily.Dispose()
$penBlack.Dispose(); $penGray.Dispose(); $penLightGray.Dispose(); $penDarkGray.Dispose(); $penWhite.Dispose()
$brushBlack.Dispose(); $brushDarkGray.Dispose(); $brushGray.Dispose(); $brushLightGray.Dispose()
$brushWhite.Dispose(); $brushRed.Dispose(); $brushGreen.Dispose(); $brushBlue.Dispose(); $brushOrange.Dispose()

Write-Host "Processed $count real products, cleaned dummy data, generated hyper-realistic local vector assets based on titles, and updated Firebase!"
