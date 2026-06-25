$ErrorActionPreference = "Continue"

$Root = Split-Path -Parent $MyInvocation.MyCommand.Path
$Jar = Join-Path $Root "target\ai-qa-system-0.0.1-SNAPSHOT.jar"
$Log = Join-Path $Root "spring.log"
$PidFile = Join-Path $Root "spring.pid"

Set-Location $Root
$PID | Set-Content -LiteralPath $PidFile
java -jar $Jar *> $Log
