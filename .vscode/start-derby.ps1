# Starts the Apache Derby network server used by the game's save/leaderboard system.
# Safe to run repeatedly: exits immediately if port 1527 is already listening.

$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot
$lib = Join-Path $root 'lib'
$data = Join-Path $root 'derby-data'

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

function Test-DerbyPort {
    try {
        $client = New-Object System.Net.Sockets.TcpClient
        $task = $client.ConnectAsync('localhost', 1527)
        if (-not $task.Wait(700)) { return $false }
        return $client.Connected
    } catch {
        return $false
    } finally {
        if ($client) { $client.Dispose() }
    }
}

if (-not (Test-DerbyPort)) {
    $java = Find-Java
    $cp = @(
        (Join-Path $lib 'derby-10.16.1.1.jar'),
        (Join-Path $lib 'derbynet-10.16.1.1.jar'),
        (Join-Path $lib 'derbyshared-10.16.1.1.jar'),
        (Join-Path $lib 'derbytools-10.16.1.1.jar')
    ) -join ';'
    New-Item -ItemType Directory -Force $data | Out-Null
    $argString = ('"-Dderby.system.home={0}" -cp "{1}" org.apache.derby.drda.NetworkServerControl start -h localhost -p 1527' -f $data, $cp)
    Start-Process -FilePath $java -WindowStyle Hidden -ArgumentList $argString -RedirectStandardOutput (Join-Path $data 'derby-stdout.log') -RedirectStandardError (Join-Path $data 'derby-stderr.log')
    for ($i = 0; $i -lt 60; $i++) {
        Start-Sleep -Milliseconds 500
        if (Test-DerbyPort) { break }
    }
}

if (-not (Test-DerbyPort)) {
    throw 'Derby did not start on localhost:1527 within 30 seconds.'
}
