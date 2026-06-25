$ErrorActionPreference = "Stop"

$Root = Split-Path -Parent $MyInvocation.MyCommand.Path
Set-Location $Root

$MysqlListening = netstat -ano | Select-String "LISTENING" | Select-String ":3306"
if (-not $MysqlListening) {
    $MysqlDir = "D:\soft\mysql-8.4.10-winx64"
    $Ini = "D:\soft\mysql-my.ini"
    $Command = "`"$MysqlDir\bin\mysqld.exe`" --defaults-file=`"$Ini`" --console"
    Invoke-CimMethod -ClassName Win32_Process -MethodName Create -Arguments @{
        CommandLine = $Command
        CurrentDirectory = $MysqlDir
    } | Out-Null
    Start-Sleep -Seconds 5
}

if (-not (netstat -ano | Select-String "LISTENING" | Select-String ":8000")) {
    $PythonScript = Join-Path $Root "start-python.ps1"
    Invoke-CimMethod -ClassName Win32_Process -MethodName Create -Arguments @{
        CommandLine = "powershell.exe -NoProfile -ExecutionPolicy Bypass -File `"$PythonScript`""
        CurrentDirectory = $Root
    } | Out-Null
}

if (-not (netstat -ano | Select-String "LISTENING" | Select-String ":8081")) {
    $SpringScript = Join-Path $Root "start-spring.ps1"
    Invoke-CimMethod -ClassName Win32_Process -MethodName Create -Arguments @{
        CommandLine = "powershell.exe -NoProfile -ExecutionPolicy Bypass -File `"$SpringScript`""
        CurrentDirectory = $Root
    } | Out-Null
}

Write-Host "Started. Open http://localhost:8081/"
