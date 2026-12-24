@echo off
setlocal EnableExtensions
rem Installs the newest Profiles addon. On request it keeps itself up to date from then on:
rem it runs at every Windows start, and a starter on the desktop updates before LabyMod opens.
rem   Profiles-Update.cmd            update, then offer automatic updates
rem   Profiles-Update.cmd /install   update and set up automatic updates without a question
rem   Profiles-Update.cmd /start     update, then open LabyMod
rem   Profiles-Update.cmd /quiet     update only, no questions
title Profiles Update

set "RELEASE=https://github.com/JoxoTV/profiles/releases/latest/download"
set "ADDONS=%APPDATA%\.minecraft\labymod-neo\addons"
rem The Laby Launcher gives every instance its own addons folder.
set "INSTANCES=%APPDATA%\LabyMod\instances"
set "NEW=%TEMP%\profiles-release-%RANDOM%.jar"
set "STARTER=LabyMod mit Profiles.cmd"
set "STARTMENU=Microsoft\Windows\Start Menu\Programs"

set "AUTOSTART=%APPDATA%\%STARTMENU%\Startup"

rem The copies on the desktop and in the autostart folder know their job by their name and place.
set "MODE=%~1"
set "INSTALLED="
if /i "%~nx0"=="%STARTER%" set "MODE=/start" & set "INSTALLED=1"
if /i "%~dp0"=="%AUTOSTART%\" set "MODE=/quiet" & set "INSTALLED=1"

call :update
set "RESULT=%errorlevel%"
if /i "%MODE%"=="/quiet" goto refresh
if /i "%MODE%"=="/start" goto start
rem Set up the automatic updates even if Minecraft is running right now. The next start catches up.
if /i "%MODE%"=="/install" goto install_copies
if not "%RESULT%"=="0" (
  pause
  exit /b %RESULT%
)

echo.
echo Soll Profiles ab jetzt von selbst aktuell bleiben? Dann holt es bei jedem
echo Windows-Start die neueste Version, und auf dem Desktop liegt ein Starter,
echo der vor LabyMod nachsieht.
choice /c JN /m "Automatische Updates einrichten"
if errorlevel 2 exit /b 0

:install_copies
set "COPIES=1"
set "DESKTOP=%USERPROFILE%\Desktop"
for /f "usebackq delims=" %%D in (`powershell -NoProfile -Command "[Environment]::GetFolderPath('Desktop')"`) do set "DESKTOP=%%D"
if not exist "%AUTOSTART%\" mkdir "%AUTOSTART%"
copy /y "%~f0" "%AUTOSTART%\Profiles-Update.cmd" >nul
if errorlevel 1 set "COPIES="
copy /y "%~f0" "%DESKTOP%\%STARTER%" >nul
if errorlevel 1 set "COPIES="
if defined COPIES (
  echo Automatische Updates sind eingerichtet. Zum Abschalten loesche diese beiden Dateien:
  echo   %AUTOSTART%\Profiles-Update.cmd
  echo   %DESKTOP%\%STARTER%
) else (
  echo Die automatischen Updates konnten nicht eingerichtet werden.
)
if /i not "%MODE%"=="/install" pause
exit /b %RESULT%

:start
for /f "delims=" %%L in ('dir /s /b "%APPDATA%\%STARTMENU%\*Laby*.lnk" "%ProgramData%\%STARTMENU%\*Laby*.lnk" "%USERPROFILE%\Desktop\*Laby*.lnk" 2^>nul ^| findstr /v /i "uninstall deinstall"') do (
  start "" "%%L"
  set "RESULT=0"
  goto refresh
)
echo LabyMod wurde im Startmenue nicht gefunden. Bitte oeffne es selbst, das Update ist schon drin.
set "RESULT=1"
pause

:refresh
rem Installed copies replace themselves with the newest updater, so they never get outdated.
rem The last two commands share one line, because cmd reads this file while it runs.
if not defined INSTALLED exit /b %RESULT%
set "FRESH=%TEMP%\Profiles-Update-%RANDOM%.cmd"
curl.exe -fsSL --connect-timeout 5 --max-time 30 -o "%FRESH%" "%RELEASE%/Profiles-Update.cmd"
if errorlevel 1 exit /b %RESULT%
findstr /c:"Installs the newest Profiles addon" "%FRESH%" >nul
if errorlevel 1 exit /b %RESULT%
move /y "%FRESH%" "%~f0" >nul 2>nul & exit /b %RESULT%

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
set "RETRY=--retry 2"
if defined INSTALLED if /i "%MODE%"=="/quiet" set "RETRY=--retry 12 --retry-delay 10 --retry-all-errors"
curl.exe -fsSL --connect-timeout 5 --max-time 60 %RETRY% -o "%NEW%" "%RELEASE%/profiles-release.jar"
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
