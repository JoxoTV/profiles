# Runs the real updater on Windows against a throwaway LabyMod folder. Used by GitHub Actions.
$ErrorActionPreference = "Stop"
$script = Join-Path $PSScriptRoot "Profiles-Update.cmd"
$root = Join-Path ([IO.Path]::GetTempPath()) "profiles updater test"
Remove-Item $root -Recurse -Force -ErrorAction SilentlyContinue
New-Item $root -ItemType Directory | Out-Null
$env:APPDATA = $root
$addons = Join-Path $root ".minecraft\labymod-neo\addons"
$jar = Join-Path $addons "profiles-release.jar"

$instanceJar = ""

function Run([string]$argument, [int]$expected, [string]$name, [string]$file = $script) {
  & cmd.exe /c "`"$file`" $argument < nul"
  if ($LASTEXITCODE -ne $expected) { throw "${name}: exit code $LASTEXITCODE instead of $expected" }
  if ((Test-Path "$jar.new") -or (Test-Path "$instanceJar.new")) { throw "${name}: left a temporary file behind" }
  Write-Host "ok: $name"
}

Run "/quiet" 1 "missing LabyMod folder is reported"

$instance = Join-Path $root "LabyMod\instances\11111111-2222-3333-4444-555555555555\addons"
$instanceJar = Join-Path $instance "profiles-release.jar"
New-Item $instance -ItemType Directory | Out-Null
New-Item (Join-Path $root "LabyMod\instances\without-addons") -ItemType Directory | Out-Null
Run "/quiet" 0 "an instance of the Laby Launcher is enough"
if ((Get-Item $instanceJar).Length -lt 100000) { throw "the instance got no jar" }
if (Test-Path (Join-Path $root "LabyMod\instances\without-addons\addons")) { throw "an instance without addons was changed" }
Set-Content $instanceJar "old version"

New-Item $addons -ItemType Directory | Out-Null
Set-Content $jar "old version"
$lock = [IO.File]::Open($jar, "Open", "Read", "Read")
try { Run "/quiet" 1 "a running game keeps the old version" } finally { $lock.Close() }
if ((Get-Content $jar) -ne "old version") { throw "the locked jar was changed" }
if ((Get-Item $instanceJar).Length -lt 100000) { throw "a locked folder stopped the update of the other one" }
Set-Content $instanceJar "old version"

Run "/quiet" 0 "the newest jar is installed"
$bytes = [IO.File]::ReadAllBytes($jar)
if ($bytes.Length -lt 100000 -or $bytes[0] -ne 0x50 -or $bytes[1] -ne 0x4B) { throw "the download is not a jar" }
if ((Get-FileHash $jar).Hash -ne (Get-FileHash $instanceJar).Hash) { throw "the instance got a different version" }

$menu = Join-Path $root "Microsoft\Windows\Start Menu\Programs\LabyMod"
New-Item $menu -ItemType Directory | Out-Null
$marker = Join-Path $root "started.txt"
$shell = New-Object -ComObject WScript.Shell
foreach ($entry in @(@("Uninstall LabyMod", "wrong"), @("LabyMod Launcher", "right"))) {
  $link = $shell.CreateShortcut((Join-Path $menu "$($entry[0]).lnk"))
  $link.TargetPath = "$env:SystemRoot\System32\cmd.exe"
  $link.Arguments = "/c echo $($entry[1])>`"$marker`""
  $link.Save()
}
Run "/start" 0 "the starter updates and opens LabyMod"
for ($i = 0; $i -lt 50 -and -not (Test-Path $marker); $i++) { Start-Sleep -Milliseconds 200 }
Start-Sleep -Milliseconds 300
if ((Get-Content $marker) -notmatch "right") { throw "the starter opened the wrong shortcut" }
Write-Host "ok: the LabyMod shortcut was opened"

# Automatic updates: both copies work on their own and stay valid after they replaced themselves.
$starter = Join-Path ([Environment]::GetFolderPath("Desktop")) "LabyMod mit Profiles.cmd"
$autostart = Join-Path $root "Microsoft\Windows\Start Menu\Programs\Startup\Profiles-Update.cmd"
Run "/install" 0 "automatic updates are set up without a question"
foreach ($copy in @($starter, $autostart)) {
  if ((Get-FileHash $copy).Hash -ne (Get-FileHash $script).Hash) { throw "missing copy: $copy" }
}
Set-Content $instanceJar "old version"
Run "" 0 "the autostart copy updates on its own" $autostart
if ((Get-Item $instanceJar).Length -lt 100000) { throw "the autostart copy did not update" }
Remove-Item $marker
Set-Content $instanceJar "old version"
Run "" 0 "the desktop starter updates and opens LabyMod" $starter
for ($i = 0; $i -lt 50 -and -not (Test-Path $marker); $i++) { Start-Sleep -Milliseconds 200 }
if (-not (Test-Path $marker)) { throw "the desktop starter did not open LabyMod" }
if ((Get-Item $instanceJar).Length -lt 100000) { throw "the desktop starter did not update" }
foreach ($copy in @($starter, $autostart)) {
  if (-not (Select-String -Path $copy -SimpleMatch "Installs the newest Profiles addon" -Quiet)) { throw "broken copy: $copy" }
}
Remove-Item $starter
Write-Host "ok: both copies replaced themselves with a working updater"
