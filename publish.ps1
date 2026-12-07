# One-click: create GitHub repo, push project, build APK in the cloud, download it.
# Errors do NOT close the window; everything is logged to publish-log.txt
$ErrorActionPreference = "Continue"
Set-Location -Path $PSScriptRoot
Start-Transcript -Path "$PSScriptRoot\publish-log.txt" -Force | Out-Null

function Fail($msg) {
    Write-Host ""
    Write-Host "STOPPED: $msg" -ForegroundColor Red
    Stop-Transcript | Out-Null
    exit 1
}
function Ok($cmdline) {   # run a command quietly, return $true if exit code 0
    cmd /c "$cmdline >nul 2>&1"
    return ($LASTEXITCODE -eq 0)
}
function RefreshPath {
    $env:Path = [Environment]::GetEnvironmentVariable("Path","Machine") + ";" +
                [Environment]::GetEnvironmentVariable("Path","User")
    foreach ($p in @("$env:ProgramFiles\GitHub CLI", "$env:ProgramFiles\Git\cmd")) {
        if (Test-Path $p) { $env:Path += ";$p" }
    }
}
function Need($cmd, $wingetId) {
    RefreshPath
    if (Get-Command $cmd -ErrorAction SilentlyContinue) { return }
    if (-not (Get-Command winget -ErrorAction SilentlyContinue)) {
        Fail "$cmd is missing and winget is not available. Install $cmd manually (git-scm.com / cli.github.com), then run again."
    }
    Write-Host "Installing $cmd ..."
    winget install --id $wingetId -e --accept-package-agreements --accept-source-agreements
    RefreshPath
    if (-not (Get-Command $cmd -ErrorAction SilentlyContinue)) {
        Fail "$cmd was installed but is not visible yet. Close this window and double-click publish.bat again."
    }
}

Write-Host "== Step 0: check files =="
foreach ($f in @(".github\workflows\build.yml","settings.gradle.kts","gradlew","app\build.gradle.kts","diauto\build.gradle.kts","common\src\main\AndroidManifest.xml")) {
    if (-not (Test-Path $f)) { Fail "Missing file: $f. Extract the whole ZIP first (right-click > Extract All), then run again." }
}
Write-Host "== Step 1: tools =="
Need git Git.Git
Need gh GitHub.cli

Write-Host "== Step 2: GitHub sign-in =="
if (-not (Ok "gh auth status")) {
    gh auth login --web --git-protocol https
    if (-not (Ok "gh auth status")) { Fail "GitHub sign-in did not complete." }
}
gh auth setup-git | Out-Null

Write-Host "== Step 3: commit =="
if (-not (Test-Path ".git")) { git init -b main | Out-Null }
git config core.autocrlf false
git branch -M main | Out-Null
git add -A 2>$null
git -c user.name="DiAutoPlay" -c user.email="dilauncher@users.noreply.github.com" commit -m "DiAutoPlay" | Out-Null
if (-not (Ok "git rev-parse HEAD")) { Fail "Commit failed (no files?)." }

Write-Host "== Step 4: create repo and upload =="
$login = (gh api user -q .login).Trim()
if (-not $login) { Fail "Could not read your GitHub username." }
$repo = "$login/DiAutoPlay"

if (Ok "gh repo view $repo") {
    Write-Host "Repo exists, updating it."
    if (-not (Ok "git remote get-url origin")) { git remote add origin "https://github.com/$repo.git" }
    git push -u origin main --force
    if ($LASTEXITCODE -ne 0) { Fail "Push failed." }
} else {
    if (Ok "git remote get-url origin") { git remote remove origin }
    gh repo create $repo --public --source . --remote origin --push
    if ($LASTEXITCODE -ne 0) { Fail "Repo creation/push failed." }
}

Write-Host "== Step 5: cloud build (about 3 minutes) =="
$sha = (git rev-parse HEAD).Trim()
function WaitForRun {
    for ($i = 0; $i -lt 24; $i++) {
        Start-Sleep -Seconds 5
        $r = (gh run list --repo $repo --commit $sha --limit 1 --json databaseId -q ".[0].databaseId")
        if ($r) { return $r }
    }
    return $null
}
$id = WaitForRun
if (-not $id) {
    Write-Host "No build started by itself - starting one manually..."
    gh workflow run build.yml --repo $repo
    $id = WaitForRun
}
if (-not $id) { Fail "No build started. Open https://github.com/$repo/actions and click 'Build APK' > 'Run workflow', then run this script again." }
gh run watch $id --repo $repo --exit-status
if ($LASTEXITCODE -ne 0) {
    Write-Host "Build failed. See: https://github.com/$repo/actions/runs/$id" -ForegroundColor Red
    $errFile = "$PSScriptRoot\build-error.txt"
    gh run view $id --repo $repo --log-failed | Out-File -FilePath $errFile -Encoding utf8
    Select-String -Path $errFile -Pattern "^.{0,60}e: |error:|FAILED|What went wrong|Execution failed|Error:" | Select-Object -First 40 | ForEach-Object { Write-Host $_.Line }
    Write-Host ""
    Write-Host "Full error text saved to: $errFile  (send me this file)" -ForegroundColor Yellow
    Fail "Cloud build failed (error text above and in publish-log.txt)."
}

Write-Host "== Step 6: download =="
if (Test-Path out) { Remove-Item out -Recurse -Force }
gh run download $id --repo $repo -n DiAutoPlay-apk -D out
if ($LASTEXITCODE -ne 0) { Fail "Download failed. Get it from https://github.com/$repo/releases" }

Write-Host ""
Write-Host "DONE. APK: $PSScriptRoot\out\DiAutoPlay.apk" -ForegroundColor Green
Write-Host "Phone download page: https://github.com/$repo/releases/latest"
Stop-Transcript | Out-Null
