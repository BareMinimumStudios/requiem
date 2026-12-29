param(
    [Parameter(Mandatory)][string]$CaptureRoot,
    [string]$FFmpeg = 'ffmpeg'
)
$ErrorActionPreference = 'Stop'

function Export-Preview($name, $path, $first, $length, $speed) {
    $sequence = Join-Path $CaptureRoot "capture-$path/frame-%04d.png"
    $dest = "$PSScriptRoot/../assets/gameplay/$name.webp"
    $filter = "trim=end_frame=$length,setpts=(PTS-STARTPTS)/$speed,fps=12,scale=864:486:flags=area,format=bgra"
    & $FFmpeg -loglevel error -xerror -y -framerate 20 -start_number $first -i $sequence -an -vf $filter `
        -c:v libwebp_anim -lossless 1 -quality 80 -compression_level 5 -loop 0 "$dest.tmp.webp"
    if ($LASTEXITCODE -ne 0) { throw "Could not encode $name" }
    Move-Item -LiteralPath "$dest.tmp.webp" -Destination $dest -Force
}

Export-Preview 'the-between' 'return' 406 238 2.25
Export-Preview 'resurrection' 'return' 1042 210 3.1
Export-Preview 'spectator' 'spectator' 692 133 1.75
Export-Preview 'limbo' 'limbo' 709 232 2.5
