@echo off
REM ============================================================
REM  CampusFlow - Stoppen unter Windows
REM  Beendet den Java-Prozess, der auf dem Port lauscht (Standard 8080).
REM  Aufruf: stop.bat [PORT]
REM ============================================================
setlocal EnableExtensions
if "%PORT%"=="" set "PORT=8080"
if not "%~1"=="" set "PORT=%~1"

powershell -NoProfile -ExecutionPolicy Bypass -Command "$c = Get-NetTCPConnection -LocalPort %PORT% -State Listen -ErrorAction SilentlyContinue; if (-not $c) { Write-Host 'CampusFlow laeuft nicht auf Port %PORT%.'; exit 0 }; foreach ($id in ($c.OwningProcess | Sort-Object -Unique)) { $p = Get-Process -Id $id -ErrorAction SilentlyContinue; if ($p -and $p.ProcessName -like 'java*') { Stop-Process -Id $id -Force; Write-Host ('CampusFlow gestoppt (Prozess ' + $id + ').') } else { Write-Host ('Port %PORT% wird von ' + $p.ProcessName + ' genutzt - das ist nicht CampusFlow, wird nicht beendet.') } }"

echo.
pause
endlocal
