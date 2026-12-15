@echo off
REM ============================================================
REM  CampusFlow - Start unter Windows
REM  Aufruf: Doppelklick auf start.bat
REM          oder in der Konsole:  start.bat [PORT]   z. B. start.bat 8081
REM ============================================================
setlocal EnableExtensions
cd /d "%~dp0"
title CampusFlow
chcp 65001 >nul

if "%PORT%"=="" set "PORT=8080"
if not "%~1"=="" set "PORT=%~1"

echo.
echo  ===========================================
echo    CampusFlow - Raumverwaltung und Buchung
echo  ===========================================
echo.

REM ---------- 1. Java pruefen --------------------------------
if defined JAVA_HOME if not exist "%JAVA_HOME%\bin\java.exe" (
  echo [WARNUNG] JAVA_HOME zeigt auf "%JAVA_HOME%", dort gibt es aber kein bin\java.exe.
  echo           JAVA_HOME wird fuer diesen Start ignoriert.
  set "JAVA_HOME="
)

set "JAVA_EXE=java"
if defined JAVA_HOME set "JAVA_EXE=%JAVA_HOME%\bin\java.exe"

"%JAVA_EXE%" -version >nul 2>&1
if errorlevel 1 goto :keinJava

set "JV="
set "MAJOR="
"%JAVA_EXE%" -version 2> "%TEMP%\campusflow_java.txt"
for /f "usebackq tokens=3" %%v in (`findstr /i /c:" version " "%TEMP%\campusflow_java.txt"`) do if not defined JV set "JV=%%~v"
del "%TEMP%\campusflow_java.txt" >nul 2>&1
for /f "delims=.-+_" %%m in ("%JV%") do set "MAJOR=%%m"
if "%MAJOR%"=="1" set "MAJOR=8"
if "%MAJOR%"=="" set "MAJOR=0"
if %MAJOR% LSS 17 goto :javaZuAlt
echo [OK] Java %JV% gefunden.

REM ---------- 2. Port pruefen --------------------------------
powershell -NoProfile -ExecutionPolicy Bypass -Command "if (Get-NetTCPConnection -LocalPort %PORT% -State Listen -ErrorAction SilentlyContinue) { exit 1 } else { exit 0 }"
if errorlevel 1 goto :portBelegt
echo [OK] Port %PORT% ist frei.

REM ---------- 3. Starten ------------------------------------
echo.
echo Starte CampusFlow ...
echo  - Beim ersten Start laedt Maven einmalig ca. 100 MB herunter (Internet noetig).
echo    Das kann einige Minuten dauern. Danach geht es deutlich schneller.
echo  - Der Browser oeffnet sich automatisch, sobald die Anwendung bereit ist:
echo        http://localhost:%PORT%
echo  - Beenden: dieses Fenster schliessen oder Strg+C druecken (oder stop.bat).
echo.

call "%~dp0mvnw.cmd" spring-boot:run
if errorlevel 1 goto :startFehler
goto :ende

REM ---------- Fehlermeldungen --------------------------------
:keinJava
echo.
echo [FEHLER] Java wurde nicht gefunden.
echo.
echo   Bitte ein JDK in Version 17 oder neuer installieren, z. B. Eclipse Temurin 21:
echo     https://adoptium.net/de/temurin/releases/
echo   Im Installer die Optionen "Add to PATH" und "Set JAVA_HOME" aktivieren.
echo   Danach dieses Fenster schliessen und start.bat erneut starten.
goto :fehler

:javaZuAlt
echo.
echo [FEHLER] Gefundene Java-Version: %JV%. CampusFlow braucht Java 17 oder neuer.
echo.
echo   Bitte ein aktuelles JDK installieren, z. B. Eclipse Temurin 21:
echo     https://adoptium.net/de/temurin/releases/
echo   Falls mehrere Java-Versionen installiert sind: JAVA_HOME auf die neue setzen.
goto :fehler

:portBelegt
echo.
echo [FEHLER] Port %PORT% ist bereits belegt.
echo.
echo   Moeglicherweise laeuft CampusFlow schon (dann einfach http://localhost:%PORT% oeffnen)
echo   oder ein anderes Programm nutzt den Port.
echo   Loesungen:
echo     - stop.bat ausfuehren und erneut starten, oder
echo     - anderen Port verwenden:   start.bat 8081
goto :fehler

:startFehler
echo.
echo [FEHLER] CampusFlow konnte nicht gestartet werden. Siehe Meldungen oben.
echo   Haeufige Ursachen und Loesungen stehen in README-Windows.md (Abschnitt "Probleme").
goto :fehler

:fehler
echo.
pause
endlocal
exit /b 1

:ende
endlocal
exit /b 0
