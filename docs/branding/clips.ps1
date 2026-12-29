param(
    [Parameter(Mandatory)][string]$CaptureRoot,
    [string]$FFmpeg = 'ffmpeg',
    [string]$OutputDirectory = "$PSScriptRoot/../assets/gameplay",
    [string[]]$Only = @('the-between', 'eye', 'resurrection', 'limbo', 'spectator')
)
$ErrorActionPreference = 'Stop'
$sequence = Join-Path $CaptureRoot 'frame-%04d.png'
New-Item -ItemType Directory -Force -Path $OutputDirectory | Out-Null

function Read-FrameMarker([string]$Name) {
    [int](Get-Content -LiteralPath (Join-Path $CaptureRoot "$Name-frame.txt") -Raw)
}

# The source is 40 rendered frames per second. Keep every frame in each real-time excerpt.
function Export-Preview([string]$Name, [int]$First, [int]$End) {
    $length = $End - $First
    if ($First -lt 0 -or $length -lt 1) { throw "Invalid range for $Name" }
    $dest = Join-Path $OutputDirectory "$Name.webp"
    & $FFmpeg -loglevel error -xerror -y -framerate 40 -start_number $First -start_number_range 1 `
        -i $sequence -an -vf "trim=end_frame=$length,scale=736:414:flags=area+accurate_rnd,format=bgra" `
        -c:v libwebp_anim -lossless 1 -compression_level 3 -loop 0 "$dest.tmp.webp"
    if ($LASTEXITCODE -ne 0) { throw "Could not encode $Name" }
    Move-Item -LiteralPath "$dest.tmp.webp" -Destination $dest -Force
    Get-Item -LiteralPath $dest | Select-Object Name,Length
}

if ('the-between' -in $Only) {
    $death = Read-FrameMarker 'decision1'
    Export-Preview 'the-between' ($death-186) ($death+94)
}
if ('eye' -in $Only) {
    $thought = Read-FrameMarker 'line-1-1'
    $choices = Read-FrameMarker 'line-1-5'
    Export-Preview 'eye' ($thought+10) ($choices+64)
}
if ('resurrection' -in $Only) {
    $returnFrame = Read-FrameMarker 'first-person'
    Export-Preview 'resurrection' ($returnFrame-150) ($returnFrame+71)
}
if ('limbo' -in $Only) {
    $release = Read-FrameMarker 'release'
    Export-Preview 'limbo' ($release-62) ($release+211)
}
if ('spectator' -in $Only) {
    $rise = Read-FrameMarker 'spectator'
    Export-Preview 'spectator' ($rise-94) ($rise+117)
}
