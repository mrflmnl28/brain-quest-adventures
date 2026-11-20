# Stops the Apache Derby network server started for the game.

$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot
$lib = Join-Path $root 'lib'

function Find-Java {
    if ($env:JAVA_HOME) {
        $candidate = Join-Path $env:JAVA_HOME 'bin\java.exe'
        if (Test-Path $candidate) { return $candidate }
    }
    $cmd = Get-Command java.exe -ErrorAction SilentlyContinue
    if ($cmd) { return $cmd.Source }
    $fallback = 'C:\Users\admin\jdks\temurin21\jdk-21.0.13+9\bin\java.exe'
    if (Test-Path $fallback) { return $fallback }
    throw 'Java not found. Set JAVA_HOME or install a JDK.'
}

$java = Find-Java
$cp = @(
    (Join-Path $lib 'derby-10.16.1.1.jar'),
    (Join-Path $lib 'derbynet-10.16.1.1.jar'),
    (Join-Path $lib 'derbyshared-10.16.1.1.jar'),
    (Join-Path $lib 'derbytools-10.16.1.1.jar')
) -join ';'

& $java -cp $cp org.apache.derby.drda.NetworkServerControl shutdown -h localhost -p 1527 2>$null
