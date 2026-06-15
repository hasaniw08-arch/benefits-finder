# Push to GitHub and trigger the Android Build workflow.
# Requires: git, gh CLI, and a GitHub remote configured.

$ErrorActionPreference = "Stop"
$repoRoot = Split-Path -Parent (Split-Path -Parent $PSScriptRoot)
Set-Location $repoRoot

function Find-Exe($name) {
    $cmd = Get-Command $name -ErrorAction SilentlyContinue
    if ($cmd) { return $cmd.Source }
    $candidates = @(
        "$env:ProgramFiles\Git\bin\$name.exe",
        "$env:ProgramFiles (x86)\Git\bin\$name.exe",
        "$env:LOCALAPPDATA\Programs\Git\bin\$name.exe",
        "$env:ProgramFiles\GitHub CLI\$name.exe"
    )
    foreach ($c in $candidates) { if (Test-Path $c) { return $c } }
    return $null
}

$git = Find-Exe "git"
$gh = Find-Exe "gh"
if (-not $git) { Write-Error "git not found. Install Git for Windows, then retry." }
if (-not $gh) { Write-Error "gh not found. Install GitHub CLI, then retry." }

if (-not (Test-Path ".git")) {
    Write-Host "Initializing git repository..."
    & $git init
    & $git branch -M main
}

& $git add -A
& $git status --short
$status = & $git status --porcelain
if ($status) {
    & $git commit -m "Verify Android build and aesthetics polish"
}

$remote = & $git remote get-url origin 2>$null
if (-not $remote) {
    Write-Error "No git remote 'origin'. Add one first:`n  git remote add origin https://github.com/YOU/benefits-finder.git"
}

& $git push -u origin HEAD
& $gh workflow run "Android Build" --ref main 2>$null
& $gh run list --workflow=android-build.yml --limit 3

Write-Host "Pushed. Check CI: gh run watch"
