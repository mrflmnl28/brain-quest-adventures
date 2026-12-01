# Build the tile/sprite atlases, copy them next to the classes, then compile.
# Usage:  powershell -ExecutionPolicy Bypass -File tools\build.ps1
param(
    [switch]$SkipAtlas,
    [switch]$SkipCompile,
    [switch]$SkipValidate
)

$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot
$bin = Join-Path $root 'bin'
$src = Join-Path $root 'src'

$jdk = $env:JAVA_HOME
if (-not $jdk -or -not (Test-Path (Join-Path $jdk 'bin\javac.exe'))) {
    $jdk = 'C:\Users\admin\jdks\temurin21\jdk-21.0.13+9'
}
$javac = Join-Path $jdk 'bin\javac.exe'
if (-not (Test-Path $javac)) { $javac = 'javac' }

function Invoke-Step([string]$label, [scriptblock]$body) {
    Write-Host "== $label" -ForegroundColor Cyan
    & $body
    if ($LASTEXITCODE -ne 0) {
        throw "$label failed with exit code $LASTEXITCODE"
    }
}

if (-not $SkipAtlas) {
    Invoke-Step 'pack tiles' { python (Join-Path $PSScriptRoot 'pack_tiles.py') --root $root }
    Invoke-Step 'pack sprites' { python (Join-Path $PSScriptRoot 'pack_sprites.py') --root $root }

    New-Item -ItemType Directory -Force -Path (Join-Path $bin 'tiles\atlas') | Out-Null
    New-Item -ItemType Directory -Force -Path (Join-Path $bin 'sprites\atlas') | Out-Null
    Copy-Item -Force (Join-Path $src 'tiles\atlas\*') (Join-Path $bin 'tiles\atlas')
    Copy-Item -Force (Join-Path $src 'sprites\atlas\*') (Join-Path $bin 'sprites\atlas')
}

# Runtime UI kit (16px PNGs under /uiassets).
New-Item -ItemType Directory -Force -Path (Join-Path $bin 'uiassets') | Out-Null
Copy-Item -Force -Recurse (Join-Path $src 'uiassets\*') (Join-Path $bin 'uiassets')

# Runtime layered hero sprites (native 24x24 PNGs under /playerpic/heroes).
$heroSrc = Join-Path $src 'playerpic\heroes'
if (Test-Path $heroSrc) {
    $heroBin = Join-Path $bin 'playerpic\heroes'
    New-Item -ItemType Directory -Force -Path $heroBin | Out-Null
    Copy-Item -Force -Recurse (Join-Path $heroSrc '*') $heroBin
}

# Runtime pixel-art combat VFX sheets (native integer PNGs under /vfx).
$vfxSrc = Join-Path $src 'vfx'
if (Test-Path $vfxSrc) {
    $vfxBin = Join-Path $bin 'vfx'
    New-Item -ItemType Directory -Force -Path $vfxBin | Out-Null
    Copy-Item -Force -Recurse (Join-Path $vfxSrc '*') $vfxBin
}

if (-not $SkipValidate) {
    Invoke-Step 'validate assets' { python (Join-Path $PSScriptRoot 'validate_assets.py') --root $root }
}

if (-not $SkipCompile) {
    New-Item -ItemType Directory -Force -Path $bin | Out-Null
    $files = Get-ChildItem $src -Recurse -Filter *.java | ForEach-Object { $_.FullName }
    Invoke-Step 'compile' {
        & $javac -encoding UTF-8 -d $bin -cp (Join-Path $root 'lib\*') $files
    }
}

Write-Host "build ok" -ForegroundColor Green
