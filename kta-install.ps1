$ErrorActionPreference = "Stop"
$Platform = "claude"; $DryRun = $false; $NoPrune = $false; $Branch = "master"
$Repo = "dan-tech-academy/kotlin-accelerator-ai"

for ($i = 0; $i -lt $args.Count; $i++) {
    switch ($args[$i]) {
        "--platform" { $i++; $Platform = $args[$i] }
        "--dry-run" { $DryRun = $true }
        "--no-prune" { $NoPrune = $true }
        "--branch" { $i++; $Branch = $args[$i] }
        "-y" {}
        "--yes" {}
        "-h" { "Usage: kta-install.ps1 --platform claude|codex|all [--dry-run] [--no-prune] [--branch NAME]"; exit 0 }
        "--help" { "Usage: kta-install.ps1 --platform claude|codex|all [--dry-run] [--no-prune] [--branch NAME]"; exit 0 }
        default { throw "Unknown option: $($args[$i])" }
    }
}
if ($Platform -notin @("claude", "codex", "all")) { throw "--platform must be claude, codex, or all" }

function Find-Python {
    foreach ($cmd in "python", "python3", "py") {
        if (Get-Command $cmd -ErrorAction SilentlyContinue) { return $cmd }
    }
    throw "python or python3 is required."
}

function Get-Token {
    if (Get-Command gh -ErrorAction SilentlyContinue) {
        & gh auth status *> $null
        if ($LASTEXITCODE -eq 0) {
            $token = (& gh auth token 2>$null).Trim()
            if ($token) { return $token }
        }
    }
    if ($env:GITHUB_TOKEN) { return $env:GITHUB_TOKEN }
    throw "Not authenticated. Run gh auth login or set GITHUB_TOKEN."
}

$ProjectRoot = (Get-Location).Path
$ScriptRoot = if ($PSScriptRoot) { $PSScriptRoot } else { $null }
if ($ScriptRoot) {
    $LocalSource = Join-Path $ScriptRoot "ai/kta/manifest.json"
    $LocalInstaller = Join-Path $ScriptRoot "scripts/kta-install-platform.py"
}
$TmpDir = $null

try {
    if ($ScriptRoot -and (Test-Path $LocalSource) -and (Test-Path $LocalInstaller)) {
        $SourceRoot = $ScriptRoot
    } else {
        $TmpDir = Join-Path ([IO.Path]::GetTempPath()) ("kta-ai-" + [guid]::NewGuid())
        New-Item -ItemType Directory -Force -Path $TmpDir | Out-Null
        $zipPath = Join-Path $TmpDir "repo.zip"
        $headers = @{ Authorization = "Bearer $(Get-Token)"; "User-Agent" = "kta-installer" }
        Invoke-WebRequest -Uri "https://api.github.com/repos/$Repo/zipball/$Branch" -Headers $headers -OutFile $zipPath
        Expand-Archive -Path $zipPath -DestinationPath $TmpDir -Force
        $SourceRoot = (Get-ChildItem $TmpDir -Directory | Select-Object -First 1).FullName
    }

    $pythonArgs = @(
        (Join-Path $SourceRoot "scripts/kta-install-platform.py"),
        "--source", (Join-Path $SourceRoot "ai/kta"),
        "--project-root", $ProjectRoot,
        "--platform", $Platform
    )
    if ($DryRun) { $pythonArgs += "--dry-run" }
    if ($NoPrune) { $pythonArgs += "--no-prune" }
    & (Find-Python) @pythonArgs
    exit $LASTEXITCODE
}
finally {
    if ($TmpDir -and (Test-Path $TmpDir)) { Remove-Item $TmpDir -Recurse -Force }
}
