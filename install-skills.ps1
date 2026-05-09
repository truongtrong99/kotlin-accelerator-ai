$ErrorActionPreference = "Stop"
$SkipConfirm = $false; $DryRun = $false; $NoPrune = $false; $Branch = "master"
$Repo = "dan-tech-academy/kotlin-accelerator-ai"; $FilterPrefix = "kta-"; $MigrationScriptRel = "scripts/migrate-claude-to-codex.py"
function Show-Help {
@"
Install Claude Code skills, agents, and Codex migration helper from kotlin-accelerator-ai.
Run from any project directory. Installs only kta-* items into .claude/ and scripts/migrate-claude-to-codex.py.
Options:
  -y, --yes       Skip confirmation
  --dry-run       Show what would be installed without installing
  --no-prune      Keep stale skills/agents (default: remove)
  --branch NAME   Fetch from a specific branch (default: master)
  --help          Show this help
"@
}
for ($i = 0; $i -lt $args.Count; $i++) {
    switch ($args[$i]) {
        "-y" { $SkipConfirm = $true }
        "--yes" { $SkipConfirm = $true }
        "--dry-run" { $DryRun = $true }
        "--no-prune" { $NoPrune = $true }
        "--branch" { $i++; if ($i -ge $args.Count) { throw "--branch requires a value" }; $Branch = $args[$i] }
        "-h" { Show-Help; exit 0 }
        "--help" { Show-Help; exit 0 }
        default { throw "Unknown option: $($args[$i])" }
    }
}
$ProjectRoot = (Get-Location).Path
$TargetDir = Join-Path $ProjectRoot ".claude"
$TargetMigrationScript = Join-Path $ProjectRoot $MigrationScriptRel
$TmpDir = Join-Path ([IO.Path]::GetTempPath()) ("kta-skills-" + [guid]::NewGuid())
$BackupDir = $null
function Get-AuthToken {
    if (Get-Command gh -ErrorAction SilentlyContinue) {
        & gh auth status *> $null
        if ($LASTEXITCODE -eq 0) {
            $token = (& gh auth token 2>$null).Trim()
            if ($LASTEXITCODE -eq 0 -and $token) { return @{ Method = "gh"; Token = $token } }
        }
    }
    if ($env:GITHUB_TOKEN) { return @{ Method = "token"; Token = $env:GITHUB_TOKEN } }
    throw "Not authenticated. Run gh auth login or set GITHUB_TOKEN with repo access."
}
function Get-FilteredItems($Dir, $Kind) {
    if (!(Test-Path $Dir)) { return @() }
    if ($Kind -eq "dirs") { return @(Get-ChildItem $Dir -Directory -Filter "$FilterPrefix*" | Sort-Object Name) }
    return @(Get-ChildItem $Dir -File -Filter "$FilterPrefix*" | Sort-Object Name)
}
function Get-Names($Items) { return @($Items | ForEach-Object Name | Sort-Object) }
function Get-Added($Src, $Tgt) { return @($Src | Where-Object { $Tgt -notcontains $_ }) }
function Get-Removed($Src, $Tgt) { return @($Tgt | Where-Object { $Src -notcontains $_ }) }
function Get-Common($Src, $Tgt) { return @($Src | Where-Object { $Tgt -contains $_ }) }
function Test-FileEqual($A, $B) {
    if (!(Test-Path $A) -or !(Test-Path $B)) { return $false }
    return (Get-FileHash $A).Hash -eq (Get-FileHash $B).Hash
}
function Get-RelativeFiles($Root) {
    if (!(Test-Path $Root)) { return @() }
    return @(Get-ChildItem $Root -Recurse -File | Where-Object {
        $_.Name -ne ".DS_Store" -and $_.FullName -notmatch "\\__pycache__\\"
    } | ForEach-Object { $_.FullName.Substring($Root.Length).TrimStart("\") } | Sort-Object)
}
function Test-TreeEqual($Source, $Target) {
    if ((Test-Path $Source -PathType Leaf) -or (Test-Path $Target -PathType Leaf)) {
        return Test-FileEqual $Source $Target
    }
    if (!(Test-Path $Source) -or !(Test-Path $Target)) { return $false }
    $sourceFiles = Get-RelativeFiles $Source
    $targetFiles = Get-RelativeFiles $Target
    if (@(Compare-Object $sourceFiles $targetFiles).Count -gt 0) { return $false }
    foreach ($file in $sourceFiles) {
        if (!(Test-FileEqual (Join-Path $Source $file) (Join-Path $Target $file))) { return $false }
    }
    return $true
}
function Test-ContentInSync($SourceDir, $TargetDir, $Kind) {
    foreach ($item in Get-FilteredItems $SourceDir $Kind) {
        if (!(Test-TreeEqual $item.FullName (Join-Path $TargetDir $item.Name))) { return $false }
    }
    return $true
}
function Ensure-BackupDir {
    if (!$script:BackupDir) {
        $script:BackupDir = Join-Path $TargetDir (".backup-" + (Get-Date -Format "yyyyMMdd-HHmmss"))
        New-Item -ItemType Directory -Force -Path $script:BackupDir | Out-Null
        Write-Host "i Backup created: $script:BackupDir"
    }
}
function Backup-ClaudeDirs {
    Ensure-BackupDir
    foreach ($dir in "skills", "agents") {
        $path = Join-Path $TargetDir $dir
        if (Test-Path $path) { Copy-Item $path -Destination $script:BackupDir -Recurse -Force }
    }
}
function Test-MigrationScriptInSync {
    return (Test-FileEqual $SourceMigrationScript $TargetMigrationScript)
}
function Backup-MigrationScriptIfNeeded {
    if ((Test-Path $TargetMigrationScript) -and !(Test-MigrationScriptInSync)) {
        Ensure-BackupDir
        $dest = Join-Path $script:BackupDir $MigrationScriptRel
        New-Item -ItemType Directory -Force -Path (Split-Path $dest) | Out-Null
        Copy-Item $TargetMigrationScript $dest -Force
    }
}
function Copy-MigrationScript {
    New-Item -ItemType Directory -Force -Path (Split-Path $TargetMigrationScript) | Out-Null
    Copy-Item $SourceMigrationScript $TargetMigrationScript -Force
}
function Copy-Source {
    New-Item -ItemType Directory -Force -Path $TargetDir | Out-Null
    foreach ($dir in "skills", "agents") {
        $source = Join-Path $SourceDir $dir
        $target = Join-Path $TargetDir $dir
        if (!(Test-Path $source)) { continue }
        New-Item -ItemType Directory -Force -Path $target | Out-Null
        $kind = if ($dir -eq "skills") { "dirs" } else { "files" }
        foreach ($entry in Get-FilteredItems $source $kind) {
            $dest = Join-Path $target $entry.Name
            if (Test-Path $dest) { Remove-Item $dest -Recurse -Force }
            Copy-Item $entry.FullName $dest -Recurse -Force
        }
    }
}
function Show-Diff($Label, $SourceDir, $TargetDir, $Kind) {
    $src = Get-Names (Get-FilteredItems $SourceDir $Kind)
    $tgt = Get-Names (Get-FilteredItems $TargetDir $Kind)
    $added = Get-Added $src $tgt; $removed = Get-Removed $src $tgt; $common = Get-Common $src $tgt
    Write-Host "`n${Label}:"
    Write-Host "  + $($added.Count) added    ~ $($common.Count) unchanged    - $($removed.Count) removed"
    $added | ForEach-Object { Write-Host "    + $_" }
    $suffix = if ($NoPrune) { " (skipped: --no-prune)" } else { "" }
    $removed | ForEach-Object { Write-Host "    - $_$suffix" }
}
function Show-MigrationScriptStatus {
    Write-Host "`nCodex migration script:"
    if (!(Test-Path $TargetMigrationScript)) { Write-Host "  + $MigrationScriptRel" }
    elseif (Test-MigrationScriptInSync) { Write-Host "  ~ $MigrationScriptRel unchanged" }
    else { Write-Host "  ~ $MigrationScriptRel updated" }
}
function Print-Summary {
    Write-Host "`nInstalled skills ($FilterPrefix*):"
    Get-FilteredItems (Join-Path $TargetDir "skills") "dirs" | ForEach-Object { Write-Host "  - $($_.Name)" }
    Write-Host "`nInstalled agents ($FilterPrefix*):"
    Get-FilteredItems (Join-Path $TargetDir "agents") "files" | ForEach-Object { Write-Host "  - $([IO.Path]::GetFileNameWithoutExtension($_.Name))" }
    Write-Host "`nInstalled Codex migration script:`n  - $MigrationScriptRel"
    Write-Host "`nDone! Restart Claude Code to pick up skills."
    Write-Host "Run python $MigrationScriptRel to migrate kta-* skills and agents for Codex."
}
try {
    New-Item -ItemType Directory -Force -Path $TmpDir | Out-Null
    Write-Host "`n=== Claude Code Skills Installer ===`n"
    Write-Host "i Target project: $ProjectRoot"
    Write-Host "i Source: github.com/$Repo ($Branch branch)`n"
    $auth = Get-AuthToken
    $zipPath = Join-Path $TmpDir "repo.zip"
    $headers = @{ Authorization = "Bearer $($auth.Token)"; "User-Agent" = "kta-installer"; Accept = "application/vnd.github+json" }
    Invoke-WebRequest -Uri "https://api.github.com/repos/$Repo/zipball/$Branch" -Headers $headers -OutFile $zipPath
    Expand-Archive -Path $zipPath -DestinationPath $TmpDir -Force
    $Extracted = Get-ChildItem $TmpDir -Directory | Select-Object -First 1
    $SourceDir = Join-Path $Extracted.FullName ".claude"
    $SourceMigrationScript = Join-Path $Extracted.FullName $MigrationScriptRel
    if (!(Test-Path $SourceMigrationScript)) { throw "No $MigrationScriptRel found in repo." }
    $sourceSkills = Get-FilteredItems (Join-Path $SourceDir "skills") "dirs"
    $sourceAgents = Get-FilteredItems (Join-Path $SourceDir "agents") "files"
    if (($sourceSkills.Count + $sourceAgents.Count) -eq 0) { throw "No items matching '$FilterPrefix*' found." }
    $firstInstall = ((Get-FilteredItems (Join-Path $TargetDir "skills") "dirs").Count + (Get-FilteredItems (Join-Path $TargetDir "agents") "files").Count) -eq 0
    if ($firstInstall) {
        Write-Host "Components to install ($FilterPrefix* only):"
        Write-Host "  + .claude/skills/ - $($sourceSkills.Count) items"
        Write-Host "  + .claude/agents/ - $($sourceAgents.Count) items"
        Write-Host "  + $MigrationScriptRel"
        if ($DryRun) { Write-Host "`ni Dry run complete. Nothing changed."; exit 0 }
        if (!$SkipConfirm -and (Read-Host "Install into $ProjectRoot? (y/N)") -notmatch "^[Yy]$") { Write-Host "Cancelled."; exit 0 }
        Backup-MigrationScriptIfNeeded; Copy-Source; Copy-MigrationScript; Print-Summary; exit 0
    }
    Show-Diff "Skills" (Join-Path $SourceDir "skills") (Join-Path $TargetDir "skills") "dirs"
    Show-Diff "Agents" (Join-Path $SourceDir "agents") (Join-Path $TargetDir "agents") "files"
    Show-MigrationScriptStatus
    $removedSkills = Get-Removed (Get-Names $sourceSkills) (Get-Names (Get-FilteredItems (Join-Path $TargetDir "skills") "dirs"))
    $removedAgents = Get-Removed (Get-Names $sourceAgents) (Get-Names (Get-FilteredItems (Join-Path $TargetDir "agents") "files"))
    $inSync = ($removedSkills.Count -eq 0) -and ($removedAgents.Count -eq 0) -and (Test-ContentInSync (Join-Path $SourceDir "skills") (Join-Path $TargetDir "skills") "dirs") -and (Test-ContentInSync (Join-Path $SourceDir "agents") (Join-Path $TargetDir "agents") "files") -and (Test-MigrationScriptInSync)
    if (!$NoPrune -and $inSync) { Write-Host "`nv Already up to date."; exit 0 }
    if ($DryRun) { Write-Host "`ni Dry run complete. Nothing changed."; exit 0 }
    if (!$SkipConfirm -and (Read-Host "Apply changes to $TargetDir? (Y/n)") -match "^[Nn]$") { Write-Host "Cancelled."; exit 0 }
    Backup-ClaudeDirs; Backup-MigrationScriptIfNeeded
    if (!$NoPrune) {
        $removedSkills | ForEach-Object { Remove-Item (Join-Path (Join-Path $TargetDir "skills") $_) -Recurse -Force }
        $removedAgents | ForEach-Object { Remove-Item (Join-Path (Join-Path $TargetDir "agents") $_) -Force }
    }
    Copy-Source; Copy-MigrationScript
    Write-Host "`nv Update complete."
    Write-Host "i Backup: $BackupDir (delete manually when no longer needed)"
    Write-Host "i Codex migration script: $MigrationScriptRel"
}
finally {
    if (Test-Path $TmpDir) { Remove-Item $TmpDir -Recurse -Force }
}
