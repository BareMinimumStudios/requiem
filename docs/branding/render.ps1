$ErrorActionPreference = "Stop"
Add-Type -AssemblyName System.Drawing
$dir=$PSScriptRoot
function Paint-Box($x,$y,$w,$h,$color){
 $brush=[Drawing.SolidBrush]::new([Drawing.ColorTranslator]::FromHtml('#'+$color))
 $g.FillRectangle($brush,$x,$y,$w,$h)
 $brush.Dispose()
}
function Set-Lettering($line,$size,$style,$cx,$cy,$color){
 $path=[Drawing.Drawing2D.GraphicsPath]::new()
 $font=[Drawing.FontFamily]::new('Georgia')
 $path.AddString($line,$font,[int]$style,$size,[Drawing.PointF]::new(0,0),[Drawing.StringFormat]::GenericTypographic)
 $bounds=$path.GetBounds()
 $g.TranslateTransform(($cx-$bounds.X-$bounds.Width/2),($cy-$bounds.Y-$bounds.Height/2))
 $brush=[Drawing.SolidBrush]::new([Drawing.ColorTranslator]::FromHtml('#'+$color))
 $g.FillPath($brush,$path)
 $g.ResetTransform()
 $brush.Dispose()
 $path.Dispose()
 $font.Dispose()
}
$ink='0B0E21'
$frame='455178'
$ivory='EFF4FF'
$leaf='CBD9FF'

function Draw-Capture($file,$dest,$source) {
 $image=[Drawing.Image]::FromFile("$dir/$file.png")
 try {
  $g.DrawImage($image,$dest,$source,[Drawing.GraphicsUnit]::Pixel)
 } finally { $image.Dispose() }
}

# Keep the original pixel art intact inside the same inset frame as the other mods.
$bmp=[Drawing.Bitmap]::new(512,512)
$g=[Drawing.Graphics]::FromImage($bmp)
$full=[Drawing.Rectangle]::new(0,0,512,512)
Draw-Capture 'eye' $full $full
Paint-Box 16 16 480 16 $frame
Paint-Box 16 480 480 16 $frame
Paint-Box 16 32 16 448 $frame
Paint-Box 480 32 16 448 $frame
$bmp.Save("$dir/icon.png",[Drawing.Imaging.ImageFormat]::Png)
$g.Dispose()
$bmp.Dispose()

$bmp=[Drawing.Bitmap]::new(1800,600)
$g=[Drawing.Graphics]::FromImage($bmp)
Paint-Box 0 0 1800 600 $ink
Paint-Box 18 18 1764 564 $frame
Paint-Box 20 20 1760 560 $ink
Paint-Box 27 27 1746 546 '2B3354'
Paint-Box 29 29 1742 542 $ink
$g.InterpolationMode=[Drawing.Drawing2D.InterpolationMode]::HighQualityBicubic
Draw-Capture 'stars' ([Drawing.Rectangle]::new(29,29,986,542)) ([Drawing.Rectangle]::new(0,8,1280,704))
$veil=[Drawing.SolidBrush]::new([Drawing.Color]::FromArgb(98,8,10,28))
$g.FillRectangle($veil,29,29,986,542)
$veil.Dispose()
Draw-Capture 'icon' ([Drawing.Rectangle]::new(431,61,160,160)) $full

# The seven rows of the original REQUIEM wordmark.
$rows=@(
 '####..#####..###..#...#.#####.#####.#...#'
 '#...#.#.....#...#.#...#...#...#.....##.##'
 '#...#.#.....#...#.#...#...#...#.....#.#.#'
 '####..####..#...#.#...#...#...####..#.#.#'
 '#.#...#.....#.#.#.#...#...#...#.....#...#'
 '#..#..#.....#..#..#...#...#...#.....#...#'
 '#...#.#####..##.#..###..#####.#####.#...#'
)
for($y=0;$y -lt 7;$y++){
 $color=if($y -lt 3){$ivory}else{'B8C8EC'}
 for($x=0;$x -lt 41;$x++){
  if($rows[$y][$x] -eq '#'){Paint-Box (142+18*$x) (250+18*$y) 18 18 $color}
 }
}
Paint-Box 142 411 246 6 '7E8EB6'
Paint-Box 388 411 150 6 '94A4CC'
Paint-Box 538 411 165 6 'ADB8DF'
Paint-Box 703 411 177 6 'AA9DC8'
$g.SmoothingMode=[Drawing.Drawing2D.SmoothingMode]::AntiAlias
Set-Lettering 'A second chance among the stars' 39 0 511 474 'D4DCF8'
Paint-Box 1015 40 746 521 '8697C4'
Draw-Capture 'return' ([Drawing.Rectangle]::new(1019,43,738,515)) ([Drawing.Rectangle]::new(218,4,844,589))
$bmp.Save("$dir/../assets/requiem-banner.png",[Drawing.Imaging.ImageFormat]::Png)
$g.Dispose()
$bmp.Dispose()

Copy-Item "$dir/icon.png" "$dir/../../src/main/resources/assets/requiem_cinematics/icon.png" -Force

# Export at display size so storefronts can use the PNGs without HTML scaling.
foreach($key in @('modrinth','curseforge','guide','source','community')){
 $width=@{modrinth=126;curseforge=145;guide=97;source=108;community=144}[$key]
 $bmp=[Drawing.Bitmap]::new($width,30)
 $g=[Drawing.Graphics]::FromImage($bmp)
 Paint-Box 0 0 $width 30 $ink
 Paint-Box 0 0 30 30 $frame
 $glyph=@{
  modrinth=@('001111100','011000110','110111011','101100101','101011101','001010101','110111011','011000110','001111100')
  curseforge=@('111111111','011111111','001111110','000111100','000111000','001111100','011001110','110000111','000000000')
  guide=@('000000000','111101111','100111001','100010001','100010001','100010001','111010111','000111000','000000000')
  source=@('000000000','000001000','001001100','010010010','100010001','010010010','001100100','000100000','000000000')
  community=@('000000000','111111111','100000001','101010101','100000001','111101111','001110000','001100000','000000000')
 }[$key]
 for($i=0;$i -lt 9;$i++){
    for($j=0;$j -lt 9;$j++){
        if($glyph[$i][$j] -eq '1'){Paint-Box (6+2*$j) (6+2*$i) 2 2 $leaf}
    }
 }
 $g.SmoothingMode=[Drawing.Drawing2D.SmoothingMode]::AntiAlias
 Set-Lettering ($key.ToUpperInvariant()) 12 1 (($width+30)/2) 15 $ivory
 $bmp.Save("$dir/$key.png",[Drawing.Imaging.ImageFormat]::Png)
 $g.Dispose()
 $bmp.Dispose()
}
