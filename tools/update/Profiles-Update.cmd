@echo off
setlocal
title Profiles Update
set "URL=https://github.com/JoxoTV/profiles/releases/latest/download/profiles-release.jar"
set "ADDONS=%APPDATA%\.minecraft\labymod-neo\addons"
set "STARTUP=%APPDATA%\Microsoft\Windows\Start Menu\Programs\Startup\Profiles-Update.cmd"

if not exist "%ADDONS%" (
  echo LabyMod wurde nicht gefunden: %ADDONS%
  echo Starte LabyMod 4 einmal und versuche es dann nochmal.
  if /i not "%~f0"=="%STARTUP%" pause
  exit /b 1
)

echo Lade die neueste Version...
curl.exe -fsSL --retry 5 --retry-delay 5 -o "%ADDONS%\profiles-release.jar.new" "%URL%"
if errorlevel 1 (
  del "%ADDONS%\profiles-release.jar.new" 2>nul
  echo Download fehlgeschlagen. Deine alte Version bleibt drin.
  if /i not "%~f0"=="%STARTUP%" pause
  exit /b 1
)

move /y "%ADDONS%\profiles-release.jar.new" "%ADDONS%\profiles-release.jar" >nul
if errorlevel 1 (
  del "%ADDONS%\profiles-release.jar.new" 2>nul
  echo Minecraft laeuft noch. Bitte schliessen und nochmal starten.
  if /i not "%~f0"=="%STARTUP%" pause
  exit /b 1
)
echo Fertig. Profiles ist auf dem neuesten Stand.

if /i "%~f0"=="%STARTUP%" exit /b 0
if exist "%STARTUP%" goto end
choice /c JN /m "Ab jetzt bei jedem Windows-Start automatisch updaten"
if errorlevel 2 goto end
copy /y "%~f0" "%STARTUP%" >nul
echo Aktiviert. Zum Abschalten diese Datei loeschen:
echo %STARTUP%

:end
pause
