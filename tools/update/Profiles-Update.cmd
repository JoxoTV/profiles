@echo off
setlocal EnableExtensions
rem Installs the newest Profiles addon. On request it puts a starter on the desktop
rem that updates first and then opens LabyMod.
rem   Profiles-Update.cmd          update, then offer the starter
rem   Profiles-Update.cmd /start   update, then open LabyMod
rem   Profiles-Update.cmd /quiet   update only, no questions
title Profiles Update

set "URL=https://github.com/JoxoTV/profiles/releases/latest/download/profiles-release.jar"
set "ADDONS=%APPDATA%\.minecraft\labymod-neo\addons"
rem The Laby Launcher gives every instance its own addons folder.
set "INSTANCES=%APPDATA%\LabyMod\instances"
set "NEW=%TEMP%\profiles-release-%RANDOM%.jar"
set "STARTER=LabyMod mit Profiles.cmd"
set "STARTMENU=Microsoft\Windows\Start Menu\Programs"

set "MODE=%~1"
if /i "%~nx0"=="%STARTER%" set "MODE=/start"
if /i "%~dp0"=="%APPDATA%\%STARTMENU%\Startup\" set "MODE=/quiet"

call :update
set "RESULT=%errorlevel%"
if /i "%MODE%"=="/quiet" exit /b %RESULT%
if /i "%MODE%"=="/start" goto start
if not "%RESULT%"=="0" (
  pause
  exit /b %RESULT%
)

echo.
echo Soll ein Starter auf den Desktop? Er holt bei jedem Start erst das neueste
echo Profiles und oeffnet dann LabyMod.
choice /c JN /m "Starter anlegen"
if errorlevel 2 exit /b 0
set "DESKTOP=%USERPROFILE%\Desktop"
for /f "usebackq delims=" %%D in (`powershell -NoProfile -Command "[Environment]::GetFolderPath('Desktop')"`) do set "DESKTOP=%%D"
copy /y "%~f0" "%DESKTOP%\%STARTER%" >nul
if errorlevel 1 (
  echo Der Starter konnte nicht angelegt werden.
) else (
  echo Fertig. Starte LabyMod ab jetzt ueber "LabyMod mit Profiles" auf dem Desktop.
)
pause
exit /b 0

:start
for /f "delims=" %%L in ('dir /s /b "%APPDATA%\%STARTMENU%\*Laby*.lnk" "%ProgramData%\%STARTMENU%\*Laby*.lnk" "%USERPROFILE%\Desktop\*Laby*.lnk" 2^>nul ^| findstr /v /i "uninstall deinstall"') do (
  start "" "%%L"
  exit /b 0
)
echo LabyMod wurde im Startmenue nicht gefunden. Bitte oeffne es selbst, das Update ist schon drin.
pause
exit /b 1

:update
set "FOUND="
set "BUSY="
if exist "%ADDONS%\" set "FOUND=1"
for /d %%I in ("%INSTANCES%\*") do if exist "%%~I\addons\" set "FOUND=1"
if not defined FOUND (
  echo LabyMod wurde nicht gefunden: %ADDONS%
  echo Starte LabyMod einmal und versuche es dann nochmal.
  exit /b 1
)
echo Hole die neueste Version von Profiles...
curl.exe -fsSL --connect-timeout 5 --max-time 60 --retry 2 -o "%NEW%" "%URL%"
if errorlevel 1 (
  del "%NEW%" 2>nul
  echo Download fehlgeschlagen. Deine bisherige Version bleibt drin.
  exit /b 1
)
if exist "%ADDONS%\" call :install "%ADDONS%"
for /d %%I in ("%INSTANCES%\*") do if exist "%%~I\addons\" call :install "%%~I\addons"
del "%NEW%" 2>nul
if defined BUSY (
  echo Minecraft laeuft noch. Schliesse es und starte das Update nochmal.
  exit /b 1
)
echo Profiles ist auf dem neuesten Stand.
exit /b 0

:install
copy /y "%NEW%" "%~1\profiles-release.jar.new" >nul 2>nul
move /y "%~1\profiles-release.jar.new" "%~1\profiles-release.jar" >nul 2>nul
if not errorlevel 1 exit /b 0
del "%~1\profiles-release.jar.new" 2>nul
set "BUSY=1"
exit /b 1
