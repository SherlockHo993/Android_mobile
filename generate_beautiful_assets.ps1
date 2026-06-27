Add-Type -AssemblyName System.Drawing

$drawable_dir = "c:\Users\Admin\Desktop\DoAnAndroid\app\src\main\res\drawable"

# Ensure the drawable directory exists
if (-not (Test-Path $drawable_dir)) {
    New-Item -ItemType Directory -Force -Path $drawable_dir
}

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

$categories = @(
    @{ id = "cat_01"; name = "Smartphone"; prefix = "cat_01"; keyword = "Smartphone"; brands = @("Apple", "Samsung", "Xiaomi", "Oppo", "Vivo") },
    @{ id = "cat_02"; name = "Laptop"; prefix = "cat_02"; keyword = "Laptop"; brands = @("Dell", "HP", "Asus", "Acer", "MacBook") },
    @{ id = "cat_03"; name = "TV Audio"; prefix = "newtv"; keyword = "TV"; brands = @("Sony", "Samsung", "LG", "TCL", "Casper") },
    @{ id = "cat_04"; name = "Headphones"; prefix = "cat_04"; keyword = "Headphone"; brands = @("Sony", "AirPods", "JBL", "Sennheiser", "Bose") },
    @{ id = "cat_05"; name = "Smartwatch"; prefix = "newwatch"; keyword = "Smartwatch"; brands = @("Apple", "Garmin", "Samsung", "Huawei", "Amazfit") },
    @{ id = "cat_06"; name = "PC Parts"; prefix = "newpc"; keyword = "PC Part"; brands = @("Intel", "AMD", "Nvidia", "Corsair", "Kingston") },
    @{ id = "cat_07"; name = "Tablet"; prefix = "cat_03"; keyword = "Tablet"; brands = @("iPad", "Samsung Galaxy Tab", "Xiaomi Pad", "Lenovo", "Huawei") },
    @{ id = "cat_08"; name = "Desktop"; prefix = "newdesk"; keyword = "Desktop"; brands = @("Dell", "HP", "Lenovo", "Asus", "Custom PC") }
)

# Deterministic colors/gradients per category to look extremely clean and premium
$gradient_colors = @(
    @([System.Drawing.Color]::FromArgb(235, 244, 255), [System.Drawing.Color]::FromArgb(200, 218, 245)), # Light blue
    @([System.Drawing.Color]::FromArgb(243, 235, 255), [System.Drawing.Color]::FromArgb(215, 200, 245)), # Light purple
    @([System.Drawing.Color]::FromArgb(255, 235, 235), [System.Drawing.Color]::FromArgb(245, 200, 200)), # Light red
    @([System.Drawing.Color]::FromArgb(235, 255, 240), [System.Drawing.Color]::FromArgb(200, 245, 210)), # Light green
    @([System.Drawing.Color]::FromArgb(255, 248, 230), [System.Drawing.Color]::FromArgb(245, 225, 190)), # Light orange
    @([System.Drawing.Color]::FromArgb(235, 250, 255), [System.Drawing.Color]::FromArgb(200, 235, 245)), # Light cyan
    @([System.Drawing.Color]::FromArgb(250, 240, 255), [System.Drawing.Color]::FromArgb(230, 210, 245)), # Pinkish
    @([System.Drawing.Color]::FromArgb(240, 240, 240), [System.Drawing.Color]::FromArgb(210, 210, 210))  # Light gray
)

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

for ($c = 0; $c -lt $categories.Count; $c++) {
    $cat = $categories[$c]
    Write-Host "Generating images for Category: $($cat.name)..."
    
    # Gradient background colors
    $colorStart = $gradient_colors[$c][0]
    $colorEnd = $gradient_colors[$c][1]
    
    for ($i = 1; $i -le 15; $i++) {
        $brand = $cat.brands[($i - 1) % $cat.brands.Count]
        
        $title = ""
        if ($brand -eq "iPad") {
            $title = "iPad Pro Series $i"
        } elseif ($brand -eq "AirPods") {
            $title = "AirPods Pro Series $i"
        } else {
            $title = "$brand $($cat.keyword) Pro Series $i"
        }
        
        $fileName = "img_$($cat.prefix)_item_$i.png"
        $filePath = Join-Path $drawable_dir $fileName
        
        # Bitmap canvas 400x400
        $bmp = New-Object System.Drawing.Bitmap(400, 400)
        $g = [System.Drawing.Graphics]::FromImage($bmp)
        $g.SmoothingMode = [System.Drawing.Drawing2D.SmoothingMode]::AntiAlias
        
        # Draw background gradient
        $rectBg = New-Object System.Drawing.Rectangle(0, 0, 400, 400)
        $brushBg = New-Object System.Drawing.Drawing2D.LinearGradientBrush($rectBg, $colorStart, $colorEnd, 90.0)
        $g.FillRectangle($brushBg, $rectBg)
        $brushBg.Dispose()
        
        # Render clean illustration based on Category
        switch ($cat.id) {
            "cat_01" { # Điện thoại
                # Phone outer body
                $phoneBrush = New-Object System.Drawing.SolidBrush([System.Drawing.Color]::FromArgb(30, 30, 30))
                $phonePen = New-Object System.Drawing.Pen([System.Drawing.Color]::FromArgb(100, 100, 100), 3)
                Draw-RoundedRect $g $phoneBrush $phonePen 130 60 140 260 20
                $phoneBrush.Dispose()
                $phonePen.Dispose()
                
                # Screen
                $screenRect = New-Object System.Drawing.Rectangle(136, 66, 128, 248)
                # Colorful screen gradient
                # Make wallpaper gradient change dynamically depending on series index $i
                $rStart = [System.Math]::Abs([System.Math]::Sin($i * 0.5) * 150 + 105)
                $gStart = [System.Math]::Abs([System.Math]::Sin($i * 0.9) * 150 + 105)
                $bStart = [System.Math]::Abs([System.Math]::Cos($i * 1.3) * 150 + 105)
                $scrColor1 = [System.Drawing.Color]::FromArgb($rStart, $gStart, $bStart)
                $scrColor2 = [System.Drawing.Color]::FromArgb(($bStart + 50) % 256, ($rStart + 50) % 256, ($gStart + 100) % 256)
                
                $brushScr = New-Object System.Drawing.Drawing2D.LinearGradientBrush($screenRect, $scrColor1, $scrColor2, 45.0)
                Draw-RoundedRect $g $brushScr $null 136 66 128 248 16
                $brushScr.Dispose()
                
                # Top Notch / Camera
                $g.FillEllipse($brushBlack, 192, 72, 16, 16)
                
                # Screen details (time, battery)
                $g.DrawString("09:41", $fontTiny, $brushWhite, 142, 74)
                $g.FillRectangle($brushWhite, 246, 75, 12, 6)
                
                # Brand Logo Text on screen center
                $g.DrawString($brand, $fontTiny, $brushWhite, 145, 180)
            }
            "cat_02" { # Laptop
                # Laptop Screen
                $laptopBody = New-Object System.Drawing.SolidBrush([System.Drawing.Color]::FromArgb(45, 45, 45))
                $g.FillRectangle($laptopBody, 100, 90, 200, 130)
                $g.DrawRectangle($penBlack, 100, 90, 200, 130)
                
                # Inner screen (wallpaper)
                $scrRect = New-Object System.Drawing.Rectangle(106, 96, 188, 118)
                $rStart = [System.Math]::Abs([System.Math]::Sin($i * 0.7) * 120 + 80)
                $gStart = [System.Math]::Abs([System.Math]::Sin($i * 1.1) * 120 + 80)
                $bStart = [System.Math]::Abs([System.Math]::Cos($i * 0.4) * 120 + 80)
                $scrColor1 = [System.Drawing.Color]::FromArgb($rStart, $gStart, $bStart)
                $scrColor2 = [System.Drawing.Color]::FromArgb(($bStart + 30) % 256, ($rStart + 70) % 256, ($gStart + 40) % 256)
                
                $brushScr = New-Object System.Drawing.Drawing2D.LinearGradientBrush($scrRect, $scrColor1, $scrColor2, 30.0)
                $g.FillRectangle($brushScr, $scrRect)
                $brushScr.Dispose()
                
                # Laptop hinge and base trapezoid
                $points = @(
                    (New-Object System.Drawing.PointF(80, 220)),
                    (New-Object System.Drawing.PointF(320, 220)),
                    (New-Object System.Drawing.PointF(340, 240)),
                    (New-Object System.Drawing.PointF(60, 240))
                )
                $baseBrush = New-Object System.Drawing.SolidBrush([System.Drawing.Color]::FromArgb(180, 180, 180))
                $g.FillPolygon($baseBrush, $points)
                $g.DrawPolygon($penDarkGray, $points)
                $baseBrush.Dispose()
                
                # Hinge line
                $g.DrawLine($penBlack, 98, 220, 302, 220)
                
                # Keyboard detail (lines)
                $g.DrawLine($penGray, 110, 225, 290, 225)
                $g.DrawLine($penGray, 105, 230, 295, 230)
                
                # Trackpad
                $g.FillRectangle($brushLightGray, 185, 233, 30, 6)
                $g.DrawRectangle($penGray, 185, 233, 30, 6)
                
                # Brand logo text
                $g.DrawString($brand, $fontTiny, $brushWhite, 110, 100)
                $laptopBody.Dispose()
            }
            "cat_03" { # Tivi, Âm thanh
                # TV screen frame
                $tvBody = New-Object System.Drawing.SolidBrush([System.Drawing.Color]::FromArgb(25, 25, 25))
                $g.FillRectangle($tvBody, 70, 80, 260, 160)
                $g.DrawRectangle($penBlack, 70, 80, 260, 160)
                
                # TV Screen Wallpaper showing movie play
                $scrRect = New-Object System.Drawing.Rectangle(76, 86, 248, 148)
                $rStart = [System.Math]::Abs([System.Math]::Sin($i * 0.3) * 100 + 100)
                $gStart = [System.Math]::Abs([System.Math]::Sin($i * 0.8) * 100 + 40)
                $bStart = [System.Math]::Abs([System.Math]::Cos($i * 1.5) * 120 + 80)
                $scrColor1 = [System.Drawing.Color]::FromArgb($rStart, $gStart, $bStart)
                $scrColor2 = [System.Drawing.Color]::FromArgb(($bStart + 20) % 256, ($rStart + 100) % 256, ($gStart + 30) % 256)
                
                $brushScr = New-Object System.Drawing.Drawing2D.LinearGradientBrush($scrRect, $scrColor1, $scrColor2, 0.0)
                $g.FillRectangle($brushScr, $scrRect)
                $brushScr.Dispose()
                
                # Stand
                $standPoints = @(
                    (New-Object System.Drawing.PointF(185, 240)),
                    (New-Object System.Drawing.PointF(215, 240)),
                    (New-Object System.Drawing.PointF(230, 265)),
                    (New-Object System.Drawing.PointF(170, 265))
                )
                $g.FillPolygon($brushDarkGray, $standPoints)
                $g.DrawPolygon($penBlack, $standPoints)
                
                # Play button overlay (semi-transparent white)
                $playBrush = New-Object System.Drawing.SolidBrush([System.Drawing.Color]::FromArgb(180, 255, 255, 255))
                $g.FillEllipse($playBrush, 185, 145, 30, 30)
                $playBrush.Dispose()
                # Play triangle
                $triPoints = @(
                    (New-Object System.Drawing.PointF(197, 153)),
                    (New-Object System.Drawing.PointF(197, 167)),
                    (New-Object System.Drawing.PointF(209, 160))
                )
                $g.FillPolygon($brushDarkGray, $triPoints)
                
                # Soundbar under the TV
                $sbBrush = New-Object System.Drawing.SolidBrush([System.Drawing.Color]::FromArgb(40, 40, 40))
                $g.FillRectangle($sbBrush, 85, 275, 230, 12)
                $g.DrawRectangle($penGray, 85, 275, 230, 12)
                $sbBrush.Dispose()
                
                # Brand logo text
                $g.DrawString($brand, $fontTiny, $brushWhite, 80, 90)
                $tvBody.Dispose()
            }
            "cat_04" { # Tai nghe
                if ($brand -eq "AirPods") {
                    # Draw AirPods Case
                    $caseBrush = New-Object System.Drawing.SolidBrush([System.Drawing.Color]::White)
                    Draw-RoundedRect $g $caseBrush $penGray 150 120 100 120 18
                    $caseBrush.Dispose()
                    
                    # Charging case status light (Green LED glow)
                    $g.FillEllipse($brushGreen, 197, 175, 6, 6)
                    
                    # Lid line
                    $g.DrawLine($penLightGray, 150, 150, 250, 150)
                    
                    # Draw left airpod earpiece
                    $g.FillEllipse($brushWhite, 120, 140, 20, 20)
                    $g.DrawEllipse($penLightGray, 120, 140, 20, 20)
                    # Stem
                    $g.FillRectangle($brushWhite, 132, 155, 6, 30)
                    $g.DrawRectangle($penLightGray, 132, 155, 6, 30)
                    
                    # Draw right airpod earpiece
                    $g.FillEllipse($brushWhite, 260, 140, 20, 20)
                    $g.DrawEllipse($penLightGray, 260, 140, 20, 20)
                    # Stem
                    $g.FillRectangle($brushWhite, 262, 155, 6, 30)
                    $g.DrawRectangle($penLightGray, 262, 155, 6, 30)
                } else {
                    # Draw premium over-ear headphones
                    # Band
                    $penHeadband = New-Object System.Drawing.Pen([System.Drawing.Color]::FromArgb(40, 40, 40), 10)
                    $g.DrawArc($penHeadband, 110, 80, 180, 180, 180, 180)
                    $penHeadband.Dispose()
                    
                    # Left Earcup Cushion
                    $cushionBrush = New-Object System.Drawing.SolidBrush([System.Drawing.Color]::FromArgb(70, 70, 70))
                    Draw-RoundedRect $g $cushionBrush $penBlack 95 180 32 70 12
                    
                    # Left Earcup Outer
                    $cupBrush = New-Object System.Drawing.SolidBrush([System.Drawing.Color]::FromArgb(35, 35, 35))
                    Draw-RoundedRect $g $cupBrush $penBlack 80 185 18 60 10
                    
                    # Right Earcup Cushion
                    Draw-RoundedRect $g $cushionBrush $penBlack 273 180 32 70 12
                    
                    # Right Earcup Outer
                    Draw-RoundedRect $g $cupBrush $penBlack 302 185 18 60 10
                    
                    $cushionBrush.Dispose()
                    $cupBrush.Dispose()
                    
                    # Metal extension forks
                    $g.DrawLine($penBlack, 110, 180, 110, 200)
                    $g.DrawLine($penBlack, 290, 180, 290, 200)
                }
                # Brand logo text
                $g.DrawString($brand, $fontSub, $brushDarkGray, 150, 60)
            }
            "cat_05" { # Đồng hồ thông minh
                # Watch Straps extending top/bottom
                $strapBrush = New-Object System.Drawing.SolidBrush([System.Drawing.Color]::FromArgb(60, 60, 60))
                $g.FillRectangle($strapBrush, 175, 40, 50, 100) # top strap
                $g.FillRectangle($strapBrush, 175, 260, 50, 100) # bottom strap
                $g.DrawRectangle($penBlack, 175, 40, 50, 100)
                $g.DrawRectangle($penBlack, 175, 260, 50, 100)
                $strapBrush.Dispose()
                
                # Watch body and dial shape
                $watchBrush = New-Object System.Drawing.SolidBrush([System.Drawing.Color]::FromArgb(25, 25, 25))
                $watchPen = New-Object System.Drawing.Pen([System.Drawing.Color]::FromArgb(120, 120, 120), 4)
                
                if ($brand -eq "Apple") {
                    # Rounded Rect body
                    Draw-RoundedRect $g $watchBrush $watchPen 150 115 100 120 20
                    
                    # Screen face (Dark background)
                    $faceBrush = New-Object System.Drawing.SolidBrush([System.Drawing.Color]::FromArgb(10, 10, 10))
                    Draw-RoundedRect $g $faceBrush $null 155 120 90 110 16
                    $faceBrush.Dispose()
                    
                    # Apple Watch Activity Rings (arc drawing)
                    $penRing1 = New-Object System.Drawing.Pen([System.Drawing.Color]::FromArgb(231, 76, 60), 6) # Red
                    $penRing2 = New-Object System.Drawing.Pen([System.Drawing.Color]::FromArgb(46, 204, 113), 6) # Green
                    $penRing3 = New-Object System.Drawing.Pen([System.Drawing.Color]::FromArgb(52, 152, 219), 6) # Blue
                    
                    # Draw concentric semi-arcs
                    $g.DrawArc($penRing1, 168, 170, 64, 52, -90, (($i * 30) % 360))
                    $g.DrawArc($penRing2, 175, 176, 50, 40, -90, (($i * 45) % 360))
                    $g.DrawArc($penRing3, 182, 182, 36, 28, -90, (($i * 60) % 360))
                    
                    $penRing1.Dispose(); $penRing2.Dispose(); $penRing3.Dispose()
                    
                    # Time
                    $g.DrawString("10:09", $fontSub, $brushWhite, 182, 130)
                } else {
                    # Circular body
                    $g.FillEllipse($watchBrush, 140, 110, 120, 120)
                    $g.DrawEllipse($watchPen, 140, 110, 120, 120)
                    
                    # Inner face
                    $faceBrush = New-Object System.Drawing.SolidBrush([System.Drawing.Color]::FromArgb(15, 15, 15))
                    $g.FillEllipse($faceBrush, 146, 116, 108, 108)
                    $faceBrush.Dispose()
                    
                    # Sports watch dial dials
                    $g.DrawEllipse($penLightGray, 150, 120, 100, 100)
                    
                    # Heart rate line or sports metric graph
                    $g.DrawLine($penWhite, 165, 190, 185, 190)
                    $g.DrawLine($penWhite, 185, 190, 190, 170)
                    $g.DrawLine($penWhite, 190, 170, 198, 205)
                    $g.DrawLine($penWhite, 198, 205, 205, 180)
                    $g.DrawLine($penWhite, 205, 180, 235, 180)
                    
                    # Step count and time
                    $g.DrawString("7,420", $fontTiny, $brushGreen, 187, 135)
                    $g.DrawString("08:30", $fontSub, $brushWhite, 183, 150)
                }
                
                # Brand logo text
                $g.DrawString($brand, $fontTiny, $brushWhite, 185, 210)
                
                $watchBrush.Dispose()
                $watchPen.Dispose()
            }
            "cat_06" { # Linh kiện máy tính
                if ($brand -eq "Intel" -or $brand -eq "AMD") {
                    # Draw CPU chip
                    # Green/grey PCB Base
                    $pcbBrush = New-Object System.Drawing.SolidBrush([System.Drawing.Color]::FromArgb(39, 110, 80))
                    Draw-RoundedRect $g $pcbBrush $penBlack 110 110 180 180 8
                    $pcbBrush.Dispose()
                    
                    # Gold corner notch
                    $notchPoints = @(
                        (New-Object System.Drawing.PointF(110, 120)),
                        (New-Object System.Drawing.PointF(120, 110)),
                        (New-Object System.Drawing.PointF(110, 110))
                    )
                    $g.FillPolygon($brushOrange, $notchPoints)
                    
                    # CPU Silver heat spreader
                    $metalBrush = New-Object System.Drawing.SolidBrush([System.Drawing.Color]::FromArgb(210, 210, 212))
                    Draw-RoundedRect $g $metalBrush $penDarkGray 130 130 140 140 6
                    $metalBrush.Dispose()
                    
                    # Inner text / Logo badge
                    $badgeBrush = New-Object System.Drawing.SolidBrush([System.Drawing.Color]::FromArgb(20, 20, 20))
                    $g.FillRectangle($badgeBrush, 145, 175, 110, 45)
                    $badgeBrush.Dispose()
                    
                    if ($brand -eq "Intel") {
                        $g.DrawString("Intel Core", $fontTiny, $brushBlue, 175, 180)
                        $g.DrawString("i9-X", $fontSub, $brushWhite, 187, 192)
                    } else {
                        $g.DrawString("RYZEN 9", $fontSub, $brushOrange, 175, 185)
                    }
                } elseif ($brand -eq "Nvidia") {
                    # Draw Graphics Card (GPU)
                    $gpuBrush = New-Object System.Drawing.SolidBrush([System.Drawing.Color]::FromArgb(20, 20, 20))
                    Draw-RoundedRect $g $gpuBrush $penBlack 80 130 240 130 6
                    $gpuBrush.Dispose()
                    
                    # Fan 1
                    $g.FillEllipse($brushDarkGray, 110, 150, 70, 70)
                    $g.DrawEllipse($penWhite, 110, 150, 70, 70)
                    # Blades
                    $g.DrawLine($penWhite, 145, 150, 145, 220)
                    $g.DrawLine($penWhite, 110, 185, 180, 185)
                    
                    # Fan 2
                    $g.FillEllipse($brushDarkGray, 215, 150, 70, 70)
                    $g.DrawEllipse($penWhite, 215, 150, 70, 70)
                    # Blades
                    $g.DrawLine($penWhite, 250, 150, 250, 220)
                    $g.DrawLine($penWhite, 215, 185, 285, 185)
                    
                    # Nvidia Green RGB light line
                    $greenPen = New-Object System.Drawing.Pen([System.Drawing.Color]::FromArgb(118, 185, 0), 4)
                    $g.DrawLine($greenPen, 90, 245, 310, 245)
                    $greenPen.Dispose()
                    
                    $g.DrawString("GEFORCE RTX", $fontTiny, $brushWhite, 160, 135)
                } else {
                    # RAM Stick or generic component (Corsair / Kingston)
                    # Main stick
                    $ramBrush = New-Object System.Drawing.SolidBrush([System.Drawing.Color]::FromArgb(35, 35, 35))
                    Draw-RoundedRect $g $ramBrush $penBlack 70 170 260 50 4
                    $ramBrush.Dispose()
                    
                    # Gold contact teeth at bottom
                    for ($x = 75; $x -le 320; $x += 10) {
                        $g.FillRectangle($brushOrange, $x, 222, 6, 8)
                    }
                    
                    # Glowing RGB bar on top
                    # Rainbow gradient brush
                    $ramRect = New-Object System.Drawing.Rectangle(75, 160, 250, 8)
                    $rStart = [System.Drawing.Color]::FromArgb(231, 76, 60)
                    $rEnd = [System.Drawing.Color]::FromArgb(52, 152, 219)
                    $brushRGB = New-Object System.Drawing.Drawing2D.LinearGradientBrush($ramRect, $rStart, $rEnd, 0.0)
                    $g.FillRectangle($brushRGB, $ramRect)
                    $brushRGB.Dispose()
                    
                    # Label
                    $g.DrawString($brand, $fontSub, $brushWhite, 160, 185)
                }
            }
            "cat_07" { # Máy tính bảng
                # Tablet frame
                $tabBrush = New-Object System.Drawing.SolidBrush([System.Drawing.Color]::FromArgb(40, 40, 40))
                $tabPen = New-Object System.Drawing.Pen([System.Drawing.Color]::FromArgb(100, 100, 100), 4)
                Draw-RoundedRect $g $tabBrush $tabPen 80 90 240 180 18
                $tabBrush.Dispose(); $tabPen.Dispose()
                
                # Screen Wallpaper
                $scrRect = New-Object System.Drawing.Rectangle(88, 98, 224, 164)
                $rStart = [System.Math]::Abs([System.Math]::Sin($i * 0.9) * 120 + 80)
                $gStart = [System.Math]::Abs([System.Math]::Cos($i * 0.2) * 120 + 80)
                $bStart = [System.Math]::Abs([System.Math]::Sin($i * 1.5) * 120 + 80)
                $scrColor1 = [System.Drawing.Color]::FromArgb($rStart, $gStart, $bStart)
                $scrColor2 = [System.Drawing.Color]::FromArgb(($bStart + 60) % 256, ($rStart + 10) % 256, ($gStart + 80) % 256)
                
                $brushScr = New-Object System.Drawing.Drawing2D.LinearGradientBrush($scrRect, $scrColor1, $scrColor2, 135.0)
                Draw-RoundedRect $g $brushScr $null 88 98 224 164 12
                $brushScr.Dispose()
                
                # Stylus pen resting on top (white line)
                $penStylus = New-Object System.Drawing.Pen([System.Drawing.Color]::FromArgb(240, 240, 240), 4)
                $g.DrawLine($penStylus, 110, 75, 270, 75)
                # Stylus tip
                $g.DrawLine($penBlack, 270, 75, 274, 75)
                $penStylus.Dispose()
                
                # Brand logo text
                $g.DrawString($brand, $fontTiny, $brushWhite, 98, 108)
            }
            "cat_08" { # Máy tính để bàn
                # Monitor screen
                $monBrush = New-Object System.Drawing.SolidBrush([System.Drawing.Color]::FromArgb(30, 30, 30))
                $g.FillRectangle($monBrush, 60, 110, 180, 110)
                $g.DrawRectangle($penBlack, 60, 110, 180, 110)
                
                # Screen Content
                $scrRect = New-Object System.Drawing.Rectangle(64, 114, 172, 92)
                $rStart = [System.Math]::Abs([System.Math]::Sin($i * 0.4) * 80 + 20)
                $gStart = [System.Math]::Abs([System.Math]::Cos($i * 0.6) * 100 + 40)
                $bStart = [System.Math]::Abs([System.Math]::Sin($i * 1.2) * 120 + 80)
                $scrColor1 = [System.Drawing.Color]::FromArgb($rStart, $gStart, $bStart)
                $scrColor2 = [System.Drawing.Color]::FromArgb(($bStart + 30) % 256, ($rStart + 20) % 256, ($gStart + 50) % 256)
                
                $brushScr = New-Object System.Drawing.Drawing2D.LinearGradientBrush($scrRect, $scrColor1, $scrColor2, 45.0)
                $g.FillRectangle($brushScr, $scrRect)
                $brushScr.Dispose()
                
                # Stand
                $g.FillRectangle($brushGray, 140, 220, 20, 30)
                $g.DrawRectangle($penBlack, 140, 220, 20, 30)
                $g.FillRectangle($brushDarkGray, 110, 250, 80, 8)
                $g.DrawRectangle($penBlack, 110, 250, 80, 8)
                
                # PC Chassis Tower
                $caseBrush = New-Object System.Drawing.SolidBrush([System.Drawing.Color]::FromArgb(45, 45, 45))
                $g.FillRectangle($caseBrush, 260, 90, 80, 160)
                $g.DrawRectangle($penBlack, 260, 90, 80, 160)
                $caseBrush.Dispose()
                
                # RGB fans glowing side window
                $windowRect = New-Object System.Drawing.Rectangle(266, 100, 68, 140)
                $winBrush = New-Object System.Drawing.SolidBrush([System.Drawing.Color]::FromArgb(25, 25, 25))
                $g.FillRectangle($winBrush, $windowRect)
                $winBrush.Dispose()
                
                # Glow circular fans
                # Colorful fan colors depending on $i
                $fanColors = @($brushRed, $brushGreen, $brushBlue, $brushOrange)
                $fanC1 = $fanColors[$i % 4]
                $fanC2 = $fanColors[($i + 1) % 4]
                $g.FillEllipse($fanC1, 280, 115, 40, 40)
                $g.FillEllipse($fanC2, 280, 175, 40, 40)
                # Black centers
                $g.FillEllipse($brushBlack, 295, 130, 10, 10)
                $g.FillEllipse($brushBlack, 295, 190, 10, 10)
                
                # Brand logo text
                $g.DrawString($brand, $fontTiny, $brushWhite, 68, 120)
                $monBrush.Dispose()
            }
        }
        
        # Save output image
        $bmp.Save($filePath, [System.Drawing.Imaging.ImageFormat]::Png)
        
        # Dispose of resources
        $g.Dispose()
        $bmp.Dispose()
    }
}

# Clean up pens and brushes
$fontTitle.Dispose()
$fontSub.Dispose()
$fontLogo.Dispose()
$fontTiny.Dispose()
$fontFamily.Dispose()
$penBlack.Dispose()
$penGray.Dispose()
$penLightGray.Dispose()
$penDarkGray.Dispose()
$penWhite.Dispose()
$brushBlack.Dispose()
$brushDarkGray.Dispose()
$brushGray.Dispose()
$brushLightGray.Dispose()
$brushWhite.Dispose()
$brushRed.Dispose()
$brushGreen.Dispose()
$brushBlue.Dispose()
$brushOrange.Dispose()

Write-Host "Success! Programmatically drew all 120 product-specific vector illustrations and saved to app/src/main/res/drawable."
