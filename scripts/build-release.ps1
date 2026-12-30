[CmdletBinding()]
param(
    [ValidateSet("1.20.1", "1.21.1", "26.3", "26.4", "26.4.1", "all")]
    [string]$GameVersion = "1.21.1",
    [switch]$Offline
)

$ErrorActionPreference = "Stop"
Push-Location (Split-Path -Parent $PSScriptRoot)
try {
    $games = if ($GameVersion -eq "all") { "1.20.1", "1.21.1", "26.3", "26.4", "26.4.1" } else { $GameVersion }
    foreach ($game in $games) {
        python scripts/release.py --minecraft $game
        if ($LASTEXITCODE) { throw "Release metadata failed validation for $game" }
        $arguments = @("-PminecraftTarget=$game", "check", "build", "--console=plain")
        if ($Offline) { $arguments += "--offline" }
        & ./gradlew.bat @arguments
        if ($LASTEXITCODE) { throw "Build failed for $game" }
        python scripts/release.py --minecraft $game --stage
        if ($LASTEXITCODE) { throw "Staging failed for $game" }
    }
} finally {
    Pop-Location
}
