# PowerShell skript: TellyMod folder ko zip karta hai
$ErrorActionPreference = "Stop"

$root = Split-Path -Parent $MyInvocation.MyCommand.Path
$src  = Join-Path $root "TellyMod"
$dst  = Join-Path $root "TellyMod.zip"

if (-not (Test-Path $src)) {
    Write-Host "TellyMod folder not found next to this script." -ForegroundColor Red
    exit 1
}

if (Test-Path $dst) { Remove-Item $dst -Force }

Add-Type -AssemblyName System.IO.Compression.FileSystem
[System.IO.Compression.ZipFile]::CreateFromDirectory($src, $dst)

Write-Host "Created: $dst" -ForegroundColor Green
