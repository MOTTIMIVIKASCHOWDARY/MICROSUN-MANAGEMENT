Add-Type -AssemblyName System.Drawing

$imgMap = @(
    @{ label = "black-sigatoka";     path = "c:\Users\welcome\OneDrive\Desktop\PDD\web_app\disease_images\black_sigatoka.jpg" },
    @{ label = "black-sigatoka";     path = "c:\Users\welcome\OneDrive\Desktop\PDD\APP\android_app\app\src\main\res\drawable\black_sigatoka_disease.png" },
    @{ label = "panama-wilt";        path = "c:\Users\welcome\OneDrive\Desktop\PDD\web_app\disease_images\panama_wilt.jpg" },
    @{ label = "panama-wilt";        path = "c:\Users\welcome\OneDrive\Desktop\PDD\APP\android_app\app\src\main\res\drawable\panama_wilt_disease.png" },
    @{ label = "bunchy-top";         path = "c:\Users\welcome\OneDrive\Desktop\PDD\APP\android_app\app\src\main\res\drawable\bunchy_top_disease.png" },
    @{ label = "anthracnose";        path = "c:\Users\welcome\OneDrive\Desktop\PDD\APP\android_app\app\src\main\res\drawable\anthracnose_disease.png" },
    @{ label = "weevil-borer";       path = "c:\Users\welcome\OneDrive\Desktop\PDD\web_app\disease_images\banana_weevil_borer.jpg" },
    @{ label = "erwinia-rot";        path = "c:\Users\welcome\OneDrive\Desktop\PDD\web_app\disease_images\erwinia_corm_rot.jpg" },
    @{ label = "burrowing-nematode"; path = "c:\Users\welcome\OneDrive\Desktop\PDD\web_app\disease_images\burrowing_nematode.jpg" },
    @{ label = "healthy-banana";     path = "c:\Users\welcome\OneDrive\Desktop\PDD\APP\android_app\app\src\main\res\drawable\banana_seedling.png" },
    @{ label = "healthy-banana";     path = "c:\Users\welcome\OneDrive\Desktop\PDD\APP\android_app\app\src\main\res\drawable\banana_vegetative.png" },
    @{ label = "healthy-banana";     path = "c:\Users\welcome\OneDrive\Desktop\PDD\APP\android_app\app\src\main\res\drawable\banana_flowering.png" },
    @{ label = "healthy-banana";     path = "c:\Users\welcome\OneDrive\Desktop\PDD\APP\android_app\app\src\main\res\drawable\banana_fruiting.png" }
)

function Get-FeaturesFromBitmap {
    param([System.Drawing.Bitmap]$bmp, [int]$x0, [int]$y0, [int]$w, [int]$h)
    $sub = New-Object System.Drawing.Bitmap(128, 128)
    $g = [System.Drawing.Graphics]::FromImage($sub)
    $g.InterpolationMode = [System.Drawing.Drawing2D.InterpolationMode]::HighQualityBilinear
    $g.DrawImage($bmp, (New-Object System.Drawing.Rectangle(0, 0, 128, 128)), $x0, $y0, $w, $h, [System.Drawing.GraphicsUnit]::Pixel)
    $g.Dispose()

    $N = 128 * 128
    $sumR = 0.0; $sumG = 0.0; $sumB = 0.0
    $sumR2 = 0.0; $sumG2 = 0.0; $sumB2 = 0.0
    $sumSat = 0.0
    $chlorosis = 0; $healthyGreen = 0; $darkNecrosis = 0; $reddishBrown = 0
    $centerDark = 0; $centerN = 0; $borderYellow = 0; $borderN = 0

    $luma = New-Object 'double[]' $N

    for ($y = 0; $y -lt 128; $y++) {
        for ($x = 0; $x -lt 128; $x++) {
            $c = $sub.GetPixel($x, $y)
            $r = $c.R / 255.0; $gr = $c.G / 255.0; $b = $c.B / 255.0
            $sumR += $r; $sumG += $gr; $sumB += $b
            $sumR2 += $r * $r; $sumG2 += $gr * $gr; $sumB2 += $b * $b

            $max = [Math]::Max($r, [Math]::Max($gr, $b))
            $min = [Math]::Min($r, [Math]::Min($gr, $b))
            $delta = $max - $min
            $val = $max
            $sat = if ($max -gt 0.0001) { $delta / $max } else { 0.0 }
            $hue = 0.0
            if ($delta -gt 0.0001) {
                if ($max -eq $r) { $hue = 60.0 * ((($gr - $b) / $delta) % 6.0) }
                elseif ($max -eq $gr) { $hue = 60.0 * ((($b - $r) / $delta) + 2.0) }
                else { $hue = 60.0 * ((($r - $gr) / $delta) + 4.0) }
                if ($hue -lt 0) { $hue += 360.0 }
            }

            $sumSat += $sat
            $luma[$y * 128 + $x] = 0.299 * $r + 0.587 * $gr + 0.114 * $b

            $isYellow = ($hue -ge 35.0 -and $hue -le 72.0 -and $sat -gt 0.22 -and $val -gt 0.32)
            $isGreen  = ($hue -gt 72.0 -and $hue -le 165.0 -and $sat -gt 0.18 -and $val -gt 0.18)
            $isDark   = ($val -lt 0.32)
            $isRedBr  = ((($hue -ge 0.0 -and $hue -lt 35.0) -or $hue -ge 330.0) -and $sat -gt 0.20 -and $val -ge 0.18 -and $val -lt 0.78)

            if ($isYellow) { $chlorosis++ }
            if ($isGreen)  { $healthyGreen++ }
            if ($isDark)   { $darkNecrosis++ }
            if ($isRedBr)  { $reddishBrown++ }

            $inCenter = ($x -ge 32 -and $x -lt 96 -and $y -ge 32 -and $y -lt 96)
            if ($inCenter) {
                $centerN++
                if ($isDark) { $centerDark++ }
            } else {
                $borderN++
                if ($isYellow) { $borderYellow++ }
            }
        }
    }
    $sub.Dispose()

    $edgeSum = 0.0
    for ($y = 1; $y -lt 127; $y++) {
        for ($x = 1; $x -lt 127; $x++) {
            $gx = [Math]::Abs($luma[$y * 128 + ($x + 1)] - $luma[$y * 128 + ($x - 1)])
            $gy = [Math]::Abs($luma[($y + 1) * 128 + $x] - $luma[($y - 1) * 128 + $x])
            $edgeSum += ($gx + $gy) * 0.5
        }
    }

    $meanR = $sumR / $N; $meanG = $sumG / $N; $meanB = $sumB / $N
    $stdR = [Math]::Sqrt([Math]::Max(0.0, ($sumR2 / $N) - ($meanR * $meanR)))
    $stdG = [Math]::Sqrt([Math]::Max(0.0, ($sumG2 / $N) - ($meanG * $meanG)))
    $stdB = [Math]::Sqrt([Math]::Max(0.0, ($sumB2 / $N) - ($meanB * $meanB)))
    $exG = (2.0 * $meanG - $meanR - $meanB + 2.0) / 4.0
    $exR = (1.4 * $meanR - $meanG + 1.0) / 2.4

    return @(
        [Math]::Round($meanR, 5),
        [Math]::Round($meanG, 5),
        [Math]::Round($meanB, 5),
        [Math]::Round($stdR, 5),
        [Math]::Round($stdG, 5),
        [Math]::Round($stdB, 5),
        [Math]::Round($exG, 5),
        [Math]::Round($exR, 5),
        [Math]::Round($chlorosis / $N, 5),
        [Math]::Round($healthyGreen / $N, 5),
        [Math]::Round($darkNecrosis / $N, 5),
        [Math]::Round($reddishBrown / $N, 5),
        [Math]::Round($edgeSum / (126 * 126), 5),
        [Math]::Round($centerDark / $centerN, 5),
        [Math]::Round($borderYellow / $borderN, 5),
        [Math]::Round($sumSat / $N, 5)
    )
}

$cropNames = @("full_frame", "top_left_75", "top_right_75", "bottom_left_75", "center_focus_76")
$records = @()
foreach ($item in $imgMap) {
    if (-not (Test-Path $item.path)) {
        Write-Warning ("Missing: " + $item.path)
        continue
    }
    $bmp = [System.Drawing.Bitmap]::FromFile($item.path)
    $W = $bmp.Width; $H = $bmp.Height
    $crops = @(
        @(0, 0, $W, $H),
        @(0, 0, [int]($W * 0.75), [int]($H * 0.75)),
        @([int]($W * 0.25), 0, [int]($W * 0.75), [int]($H * 0.75)),
        @(0, [int]($H * 0.25), [int]($W * 0.75), [int]($H * 0.75)),
        @([int]($W * 0.12), [int]($H * 0.12), [int]($W * 0.76), [int]($H * 0.76))
    )
    for ($ci = 0; $ci -lt $crops.Count; $ci++) {
        $cr = $crops[$ci]
        $feats = Get-FeaturesFromBitmap -bmp $bmp -x0 $cr[0] -y0 $cr[1] -w $cr[2] -h $cr[3]
        $records += @{
            label    = $item.label
            source   = [System.IO.Path]::GetFileName($item.path)
            crop     = $cropNames[$ci]
            features = $feats
        }
    }
    $bmp.Dispose()
}

$outDir = "c:\Users\welcome\OneDrive\Desktop\PDD\ml_training"
if (-not (Test-Path $outDir)) { New-Item -ItemType Directory -Path $outDir | Out-Null }
$outPath = Join-Path $outDir "extracted_leaf_features.json"
$records | ConvertTo-Json -Depth 4 | Set-Content -Path $outPath -Encoding UTF8
Write-Output ("EXTRACTED_SAMPLES=" + $records.Count + " -> " + $outPath)
