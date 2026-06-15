# Installs Android SDK command-line tools to Desktop\Android\Sdk (Windows).
# Run once, then: powershell -ExecutionPolicy Bypass -File android/scripts/verify-build.ps1

$ErrorActionPreference = "Stop"
$desktop = [Environment]::GetFolderPath("Desktop")
$androidRoot = Split-Path -Parent $PSScriptRoot
$sdkRoot = Join-Path $desktop "Android\Sdk"
$cmdlineRoot = Join-Path $sdkRoot "cmdline-tools\latest"
$sdkmanager = Join-Path $cmdlineRoot "bin\sdkmanager.bat"

Write-Host "SDK root: $sdkRoot"
New-Item -ItemType Directory -Force -Path $sdkRoot | Out-Null
$licenseTemplateDir = Join-Path $PSScriptRoot "sdk-licenses"
if (Test-Path $licenseTemplateDir) {
    $licenseDest = Join-Path $sdkRoot "licenses"
    New-Item -ItemType Directory -Force -Path $licenseDest | Out-Null
    Copy-Item (Join-Path $licenseTemplateDir "*") $licenseDest -Force
    Write-Host "Copied SDK license hashes to $licenseDest"
}

if (-not (Test-Path $sdkmanager)) {
    $zip = Join-Path $env:TEMP "android-cmdline-tools.zip"
    $uri = "https://dl.google.com/android/repository/commandlinetools-win-13114758_latest.zip"
    Write-Host "Downloading Android command-line tools..."
    Invoke-WebRequest -Uri $uri -OutFile $zip -UseBasicParsing
    $extractDir = Join-Path $env:TEMP "android-cmdline-tools"
    if (Test-Path $extractDir) { Remove-Item $extractDir -Recurse -Force }
    Expand-Archive -Path $zip -DestinationPath $extractDir -Force
    New-Item -ItemType Directory -Force -Path (Split-Path $cmdlineRoot) | Out-Null
    if (Test-Path $cmdlineRoot) { Remove-Item $cmdlineRoot -Recurse -Force }
    Move-Item (Join-Path $extractDir "cmdline-tools") $cmdlineRoot
    Remove-Item $zip -Force
}

$javaExe = Join-Path $androidRoot ".tools\jdk17\bin\java.exe"
if (-not (Test-Path $javaExe)) {
    Write-Error "JDK not found at $javaExe. Run verify-build.ps1 once to bootstrap JDK, then retry."
}
$env:JAVA_HOME = Split-Path (Split-Path $javaExe)
Write-Host "Using JAVA_HOME=$env:JAVA_HOME"

$env:ANDROID_HOME = $sdkRoot
$env:ANDROID_SDK_ROOT = $sdkRoot

Write-Host "Installing SDK packages (platform 35, build-tools)..."
$packages = @(
    "platform-tools",
    "platforms;android-35",
    "build-tools;35.0.0"
)
foreach ($pkg in $packages) {
    & $sdkmanager $pkg
    if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
}

$androidRoot = Split-Path -Parent $PSScriptRoot
$localProps = Join-Path $androidRoot "local.properties"
"sdk.dir=$($sdkRoot -replace '\\','\\')" | Set-Content $localProps -Encoding ASCII
Write-Host "Wrote $localProps"
Write-Host "Desktop SDK ready."
