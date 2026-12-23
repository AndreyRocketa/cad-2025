@echo off
setlocal
powershell.exe -NoProfile -Command "$ErrorActionPreference='Stop'; $listener=Get-NetTCPConnection -LocalAddress 192.168.1.100 -LocalPort 8085 -State Listen -ErrorAction SilentlyContinue; if (!$listener) { Write-Output 'Lab5 is already stopped (port 8085).'; exit 0 }; $serverId=$listener.OwningProcess; $server=Get-CimInstance Win32_Process -Filter ('ProcessId=' + $serverId); if (!$server -or $server.Name -notin @('java.exe','javaw.exe') -or $server.CommandLine -notmatch '\blab5-server-0\.0\.1-SNAPSHOT\.jar\b|\bcom\.example\.lab5\.Lab5Application\b') { Write-Error 'Port 8085 is occupied by a different process. Nothing was stopped.'; exit 1 }; Stop-Process -Id $serverId; Write-Output 'Lab5 server stopped.'"
exit /b %errorlevel%


