@echo off
setlocal
set "launcher=%~dp0..\..\lab5\Lab5\start-server.cmd"
if not exist "%launcher%" (
    echo Lab5 launcher not found: "%launcher%"
    pause
    exit /b 1
)
rem A second launch should reuse the running Lab5 instance.
powershell.exe -NoProfile -Command "$ErrorActionPreference='Stop'; $listener=Get-NetTCPConnection -State Listen -LocalPort 8085 -ErrorAction SilentlyContinue; foreach($item in $listener){$proc=Get-CimInstance Win32_Process -Filter ('ProcessId='+$item.OwningProcess); if($proc.Name -notin @('java.exe','javaw.exe') -or $proc.CommandLine -notmatch '\blab5-server-0\.0\.1-SNAPSHOT\.jar\b|\bcom\.example\.lab5\.Lab5Application\b'){continue}; $url='http://'+$item.LocalAddress+':8085/'; try { $client=New-Object Net.WebClient; $client.Proxy=$null; $null=$client.DownloadString($url+'login'); Write-Host ('Lab5 already running: '+$url); exit 0 } catch {Write-Host ('Lab5 is running but login is not ready: '+$url+'login');exit 1} }; exit 2"
if errorlevel 2 goto launch
if errorlevel 1 (
    pause
    exit /b 1
)
timeout /t 5 /nobreak >nul 2>&1
exit /b 0

:launch
call "%launcher%" %*
set "status=%errorlevel%"
if not "%status%"=="0" pause
exit /b %status%

