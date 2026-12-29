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

# Each range is a start frame, exclusive end and stride in the original 20 fps capture.
function Export-Preview([string]$Name, [int]$Rate, [array]$Ranges, [int]$Width = 800) {
    $first = $Ranges[0][0]
    $length = $Ranges[-1][1] - $first
    $parts = foreach ($range in $Ranges) {
        $from = $range[0] - $first
        $to = $range[1] - $first - 1
        if ($to -lt $from -or $range[2] -lt 1) { throw "Invalid range for $Name" }
        "between(n,$from,$to)*not(mod(n-$from,$($range[2])))"
    }
    $dest = Join-Path $OutputDirectory "$Name.webp"
    $filter = "trim=end_frame=$length,select='$($parts -join '+')',setpts=N,scale=${Width}:-2:flags=area+accurate_rnd,format=bgra"
    & $FFmpeg -loglevel error -xerror -y -framerate $Rate -start_number $first -i $sequence -an -vf $filter `
        -c:v libwebp_anim -lossless 1 -compression_level 4 -loop 0 "$dest.tmp.webp"
    if ($LASTEXITCODE -ne 0) { throw "Could not encode $Name" }
    Move-Item -LiteralPath "$dest.tmp.webp" -Destination $dest -Force
    Get-Item -LiteralPath $dest | Select-Object Name,Length
}

if ('the-between' -in $Only) {
    $death = Read-FrameMarker 'decision1'
    Export-Preview 'the-between' 14 @(
        @(80, $death, 2), @($death, ($death+38), 2),
        @(($death+38), ($death+66), 3), @(($death+66), ($death+116), 3)
    ) 768
}
if ('eye' -in $Only) {
    $reply = Read-FrameMarker 'line-1-2'
    $choices = Read-FrameMarker 'line-1-5'
    Export-Preview 'eye' 15 @(
        @(($reply-38), $reply, 2), @($reply, $choices, 2), @($choices, ($choices+38), 2)
    ) 864
}
if ('resurrection' -in $Only) {
    $choice = Read-FrameMarker 'choose1'
    $returnFrame = Read-FrameMarker 'first-person'
    Export-Preview 'resurrection' 12 @(
        @(($choice-10), ($choice+26), 4), @(($choice+26), ($choice+245), 32),
        @(($choice+245), ($returnFrame-65), 20), @(($returnFrame-65), ($returnFrame-41), 8),
        @(($returnFrame-41), $returnFrame, 4), @($returnFrame, ($returnFrame+20), 3)
    ) 736
}
if ('limbo' -in $Only) {
    $release = Read-FrameMarker 'release'
    Export-Preview 'limbo' 13 @(
        @(($release-82), $release, 3), @($release, ($release+57), 2), @(($release+57), ($release+85), 3)
    )
}
if ('spectator' -in $Only) {
    $confirm = Read-FrameMarker 'confirm5'
    $rise = Read-FrameMarker 'spectator'
    Export-Preview 'spectator' 13 @(
        @(($confirm-28), $confirm, 2), @($confirm, ($confirm+24), 2), @(($confirm+24), $rise, 3),
        @($rise, ($rise+13), 3), @(($rise+13), ($rise+67), 3), @(($rise+67), ($rise+77), 5)
    ) 736
}
