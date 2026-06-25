$ErrorActionPreference = "Continue"

$Root = Split-Path -Parent $MyInvocation.MyCommand.Path
$VenvPython = "D:\soft\aiqa-venv\Scripts\python.exe"
$Log = Join-Path $Root "python-agent.log"
$PidFile = Join-Path $Root "python-agent.pid"

Set-Location $Root
$PID | Set-Content -LiteralPath $PidFile
& $VenvPython (Join-Path $Root "python-agent\app.py") *> $Log
