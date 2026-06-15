# Verifies Android debug build and unit tests on Windows.
# Uses Android Studio JBR, JAVA_HOME, or a project-local JDK in .tools/jdk17.

$ErrorActionPreference = "Stop"
$androidRoot = Split-Path -Parent $PSScriptRoot
Set-Location $androidRoot

function Set-JavaHomeFromPath($javaExe) {
    $env:JAVA_HOME = Split-Path (Split-Path $javaExe)
    Write-Host "Using JAVA_HOME=$env:JAVA_HOME"
}

if (-not $env:JAVA_HOME) {
    $jbrCandidates = @(
        "$env:LOCALAPPDATA\Programs\Android\Android Studio\jbr\bin\java.exe",
        "$env:ProgramFiles\Android\Android Studio\jbr\bin\java.exe",
        "${env:ProgramFiles(x86)}\Android\Android Studio\jbr\bin\java.exe",
        "$env:LOCALAPPDATA\Programs\Android Studio\jbr\bin\java.exe",
        "$androidRoot\.tools\jdk17\bin\java.exe"
    )
    foreach ($java in $jbrCandidates) {
        if (Test-Path $java) {
            Set-JavaHomeFromPath $java
            break
        }
    }
}

if (-not $env:JAVA_HOME) {
    $toolsDir = Join-Path $androidRoot ".tools\jdk17"
    $javaExe = Join-Path $toolsDir "bin\java.exe"
    if (-not (Test-Path $javaExe)) {
        Write-Host "Downloading Temurin JDK 17 into $toolsDir ..."
        New-Item -ItemType Directory -Force -Path $toolsDir | Out-Null
        $zip = Join-Path $androidRoot ".tools\temurin-jdk17.zip"
        $uri = "https://api.adoptium.net/v3/binary/latest/17/ga/windows/x64/jdk/hotspot/normal/eclipse?project=jdk"
        Invoke-WebRequest -Uri $uri -OutFile $zip -UseBasicParsing
        Expand-Archive -Path $zip -DestinationPath (Join-Path $androidRoot ".tools") -Force
        Remove-Item $zip -Force
        $extracted = Get-ChildItem (Join-Path $androidRoot ".tools") -Directory | Where-Object { $_.Name -like "jdk*" } | Select-Object -First 1
        if ($extracted -and $extracted.FullName -ne $toolsDir) {
            if (Test-Path $toolsDir) { Remove-Item $toolsDir -Recurse -Force }
            Rename-Item $extracted.FullName "jdk17"
        }
    }
    if (Test-Path $javaExe) {
        Set-JavaHomeFromPath $javaExe
    }
}

if (-not $env:JAVA_HOME) {
    Write-Error "JAVA_HOME not set. Install Android Studio or OpenJDK 17, then retry."
}

if (-not $env:ANDROID_HOME) {
    $desktopSdk = Join-Path ([Environment]::GetFolderPath("Desktop")) "Android\Sdk"
    $sdkCandidates = @(
        $desktopSdk,
        "$env:LOCALAPPDATA\Android\Sdk",
        "$env:USERPROFILE\Android\Sdk"
    )
    foreach ($sdk in $sdkCandidates) {
        if (Test-Path (Join-Path $sdk "platforms")) {
            $env:ANDROID_HOME = $sdk
            $env:ANDROID_SDK_ROOT = $sdk
            Write-Host "Using ANDROID_HOME=$env:ANDROID_HOME"
            break
        }
    }
}

$localProps = Join-Path $androidRoot "local.properties"
if (-not (Test-Path $localProps) -and $env:ANDROID_HOME) {
    "sdk.dir=$($env:ANDROID_HOME -replace '\\','\\')" | Set-Content $localProps -Encoding ASCII
    Write-Host "Wrote local.properties from ANDROID_HOME"
}

if (-not (Test-Path $localProps) -and -not $env:ANDROID_HOME) {
    Write-Error @"
Android SDK not found. Install to Desktop with:
  powershell -ExecutionPolicy Bypass -File android/scripts/setup-desktop-sdk.ps1

Or set ANDROID_HOME manually, then rerun verify-build.ps1.
CI build verification runs on push via .github/workflows/android-build.yml
"@
}

& .\gradlew.bat testDebugUnitTest assembleDebug --no-daemon
if ($LASTEXITCODE -ne 0) {
    exit $LASTEXITCODE
}

Write-Host "Build verified: assembleDebug + testDebugUnitTest passed."
