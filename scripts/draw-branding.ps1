$ErrorActionPreference = 'Stop'
Add-Type -AssemblyName System.Drawing
$root = Split-Path $PSScriptRoot
$black = [Drawing.Brushes]::Black
$white = [Drawing.Brushes]::White
function Draw-Stack([int]$size, [int]$padding = 0, [int]$offsetY = 0) {
    $bitmap = [Drawing.Bitmap]::new($size,$size)
    $g = [Drawing.Graphics]::FromImage($bitmap)
    $g.TranslateTransform($padding,($padding+$offsetY))
    $scale = ($size - 2*$padding)/64
    $g.ScaleTransform($scale,$scale)
    function Block($color,$x,$y,$w,$h) { $g.FillRectangle($color,$x,$y,$w,$h) }
    # Stepped roof and three drive bays on a 64-unit grid.
    foreach ($i in 0..5) {
        Block $black (12-2*$i) (4+2*$i) (36+4*$i) 3
        if ($i -ge 2) { Block $white (18-2*$i) (4+2*$i) (24+4*$i) 2 }
    }
    foreach ($y in 14,28,42) {
        Block $black 2 $y 56 18
        Block $black 0 ($y+2) 60 14
        Block $white 4 ($y+4) 52 10
        Block $black 8 ($y+6) 6 6
        Block $black 33 ($y+7) 18 4
    }
    # Cloud silhouette, drawn from horizontal spans.
    foreach ($span in @(@(39,32,12,4),@(35,36,20,4),@(32,40,26,4),@(28,44,34,4),@(26,48,38,10),@(28,58,34,2),@(31,60,28,2))) {
        Block $black @span
    }
    foreach ($span in @(@(40,36,10,4),@(38,40,14,6),@(36,44,20,10),@(32,48,26,8),@(30,50,30,6),@(33,56,24,2))) {
        Block $white @span
    }
    $g.Dispose()
    return $bitmap
}
function Save-Asset($image,$file) {
    $path = Join-Path $root $file
    if ($file.EndsWith('.webp')) {
        # Lossless encoding requires Pillow (python -m pip install Pillow).
        $stream = [IO.MemoryStream]::new()
        $image.Save($stream,[Drawing.Imaging.ImageFormat]::Png)
        [Convert]::ToBase64String($stream.ToArray()) | python -c 'import base64,io,sys; from PIL import Image; im=Image.open(io.BytesIO(base64.b64decode(sys.stdin.read()))); im.save(sys.argv[1],lossless=True,exact=True)' $path
        $stream.Dispose()
        if ($LASTEXITCODE) { throw "WebP encoding failed for $path" }
    } else {
        $image.Save($path,[Drawing.Imaging.ImageFormat]::Png)
    }
}
$icon = Draw-Stack 256 20
# The listing thumbnail needs less padding than the packaged icon.
$pageIcon = Draw-Stack 256 8 -4
$mark = Draw-Stack 256
Save-Asset $pageIcon 'docs/assets/remnant-logo.webp'
Save-Asset $icon 'src/main/resources/assets/remnant/icon.png'
$large = Draw-Stack 1024 32 -16
Save-Asset $large 'docs/assets/remnant-logo-1024.webp'
$banner = [Drawing.Bitmap]::new(1280,400)
$g = [Drawing.Graphics]::FromImage($banner)
$g.DrawImageUnscaled($mark,60,72)
$g.SmoothingMode = 'AntiAlias'
$path = [Drawing.Drawing2D.GraphicsPath]::new()
$font = [Drawing.FontFamily]::new('Arial Black')
$path.AddString('Remnant',$font,0,150,[Drawing.PointF]::Empty,[Drawing.StringFormat]::GenericTypographic)
$bounds = $path.GetBounds()
$m = [Drawing.Drawing2D.Matrix]::new()
$m.Translate(372,142)
$m.Scale((844/$bounds.Width),(116/$bounds.Height))
$m.Translate(-$bounds.X,-$bounds.Y)
$path.Transform($m)
$pen = [Drawing.Pen]::new([Drawing.Color]::Black,24)
$pen.LineJoin = 'Round'
$g.DrawPath($pen,$path)
$g.FillPath($white,$path)
Save-Asset $banner 'docs/assets/remnant-banner.webp'
foreach ($item in $mark,$pageIcon,$icon,$large,$banner,$g,$pen,$m,$path,$font) { $item.Dispose() }
