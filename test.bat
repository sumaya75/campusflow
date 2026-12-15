@echo off
REM ============================================================
REM  CampusFlow - Automatisierte Tests unter Windows ausfuehren
REM ============================================================
setlocal EnableExtensions
cd /d "%~dp0"
chcp 65001 >nul
call "%~dp0mvnw.cmd" test
echo.
if errorlevel 1 (echo [FEHLER] Mindestens ein Test ist fehlgeschlagen.) else (echo [OK] Alle Tests erfolgreich.)
pause
endlocal
