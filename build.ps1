param(
    [string]$LibrariesDir = '',
    [string]$SlashBladeJar = '',
    [string]$ModsDir = '',
    [string]$EcjJar = '',
    [string]$Java = '',
    [string]$OutDir = '',
    [string]$BuildDir = '',
    [switch]$SkipEcjHashCheck,
    [switch]$Generate
)

$ErrorActionPreference = 'Stop'
Set-Location $PSScriptRoot

$ExpectedEcjSha256 = 'AC0BA5876EAF7EBB47749A0D1BE179C51F194B9DD0B875D1C09E1B530F5A2DB5'
$ArtifactName = 'Kongowood-1.1.5-alpha.jar'

if (-not $Java) {
    $jCmd = Get-Command java -ErrorAction SilentlyContinue
    if ($jCmd) {
        $Java = $jCmd.Source
    } else {
        throw 'Java 17 runtime not found on PATH. Pass -Java <path-to-java.exe>.'
    }
}
if (-not (Test-Path -LiteralPath $Java)) {
    throw "Java runtime not found: $Java"
}

if (-not $EcjJar) {
    foreach ($candidate in @(
        (Join-Path $PSScriptRoot 'tools\ecj-3.26.0.jar'),
        (Join-Path $PSScriptRoot 'ecj.jar')
    )) {
        if (Test-Path -LiteralPath $candidate) {
            $EcjJar = $candidate
            break
        }
    }
}
if (-not $EcjJar -or -not (Test-Path -LiteralPath $EcjJar)) {
    throw (
        'Eclipse ECJ 3.26.0 JAR not found. Pass -EcjJar <path-to-ecj-3.26.0.jar> ' +
        'or place it at tools\ecj-3.26.0.jar. Official Maven Central artifact: ' +
        'https://repo1.maven.org/maven2/org/eclipse/jdt/ecj/3.26.0/ecj-3.26.0.jar ' +
        "(expected SHA-256: $ExpectedEcjSha256)."
    )
}
$ecjHash = (Get-FileHash -LiteralPath $EcjJar -Algorithm SHA256).Hash
if (-not $SkipEcjHashCheck -and $ecjHash -ne $ExpectedEcjSha256) {
    throw "ECJ SHA-256 mismatch. Expected $ExpectedEcjSha256, got $ecjHash. Pass -SkipEcjHashCheck only if intentionally using a different ECJ build."
}

if (-not $LibrariesDir) {
    if ($env:APPDATA) {
        $defaultLibs = Join-Path $env:APPDATA '.minecraft\libraries'
        if (Test-Path -LiteralPath $defaultLibs) {
            $LibrariesDir = $defaultLibs
        }
    }
}
if (-not $LibrariesDir -or -not (Test-Path -LiteralPath $LibrariesDir)) {
    throw 'Minecraft/Forge 1.20.1 (47.4.32) libraries directory not found. Pass -LibrariesDir <path-to-libraries>.'
}

if (-not $SlashBladeJar) {
    if (-not $ModsDir) {
        throw 'SlashBlade: Resharped 1.9.67 JAR not specified. Pass -SlashBladeJar <path-to-jar> or -ModsDir <path-to-mods-dir>.'
    }
    if (-not (Test-Path -LiteralPath $ModsDir)) {
        throw "Mods directory not found: $ModsDir"
    }
    $matches = @(Get-ChildItem -LiteralPath $ModsDir -File -Filter '*SlashBladeResharped-1.20.1-1.9.67*.jar')
    if ($matches.Count -ne 1) {
        throw "Expected exactly one SlashBladeResharped-1.20.1-1.9.67 JAR in '$ModsDir', found $($matches.Count)."
    }
    $SlashBladeJar = $matches[0].FullName
}
if (-not (Test-Path -LiteralPath $SlashBladeJar)) {
    throw "SlashBlade JAR not found: $SlashBladeJar"
}

if (-not $OutDir) { $OutDir = Join-Path $PSScriptRoot 'dist' }
if (-not $BuildDir) { $BuildDir = Join-Path $PSScriptRoot 'build' }
New-Item -ItemType Directory -Path $OutDir -Force | Out-Null
New-Item -ItemType Directory -Path $BuildDir -Force | Out-Null

$requiredLibs = @(
    'forge-1.20.1-47.4.32-client.jar',
    'forge-1.20.1-47.4.32-universal.jar',
    'javafmllanguage-1.20.1-47.4.32.jar',
    'fmlcore-1.20.1-47.4.32.jar',
    'fmlloader-1.20.1-47.4.32.jar',
    'mergetool-1.1.5-api.jar',
    'client-1.20.1-20230612.114412-srg.jar',
    'mixin-0.8.5.jar',
    'joml-1.10.5.jar',
    'log4j-api-2.19.0.jar',
    'eventbus-6.0.5.jar',
    'forgespi-7.0.1.jar',
    'maven-artifact-3.8.5.jar'
)

$allLibs = @(Get-ChildItem -LiteralPath $LibrariesDir -Recurse -File -Filter '*.jar')
$cp = @((Resolve-Path -LiteralPath $SlashBladeJar).Path)
foreach ($pattern in $requiredLibs) {
    $lib = $allLibs | Where-Object { $_.Name -eq $pattern } | Select-Object -First 1
    if (-not $lib) {
        throw "Missing required library '$pattern' under '$LibrariesDir'."
    }
    $cp += $lib.FullName
}

if ($Generate) {
    $nodeCmd = Get-Command node -ErrorAction SilentlyContinue
    if (-not $nodeCmd) {
        throw 'Node.js is required for -Generate, but "node" was not found on PATH.'
    }
    Write-Output "Running model.js using $($nodeCmd.Source)..."
    & $nodeCmd.Source (Join-Path $PSScriptRoot 'model.js')
    if ($LASTEXITCODE -ne 0) {
        throw "model.js failed with exit code $LASTEXITCODE"
    }
}

$classesDir = Join-Path $BuildDir ('classes-' + [guid]::NewGuid().ToString('N'))
New-Item -ItemType Directory -Path $classesDir -Force | Out-Null

$cpStr = $cp -join ';'
Write-Output "Java: $Java"
Write-Output "ECJ:  $EcjJar (SHA-256: $ecjHash)"
Write-Output "Libs: $LibrariesDir"
Write-Output "SB:   $SlashBladeJar"

& $Java -jar $EcjJar -proc:none -encoding UTF-8 -8 -classpath $cpStr -d $classesDir (Join-Path $PSScriptRoot 'src')
if ($LASTEXITCODE -ne 0) {
    throw "Compilation failed with exit code $LASTEXITCODE"
}

Copy-Item -Path (Join-Path $PSScriptRoot 'res\*') -Destination $classesDir -Recurse -Force

Add-Type -AssemblyName System.IO.Compression.FileSystem
$tempJar = Join-Path $BuildDir ($ArtifactName + '.' + [guid]::NewGuid().ToString('N') + '.tmp')
$targetJar = Join-Path $OutDir $ArtifactName
$archive = [IO.Compression.ZipFile]::Open($tempJar, 'Create')
try {
    $classesFull = (Resolve-Path -LiteralPath $classesDir).Path
    $files = Get-ChildItem -LiteralPath $classesDir -Recurse -File |
        Sort-Object @{ Expression = { if ($_.Name -eq 'MANIFEST.MF') { 0 } else { 1 } } }, FullName
    foreach ($f in $files) {
        $entryName = $f.FullName.Substring($classesFull.Length + 1).Replace('\', '/')
        [IO.Compression.ZipFileExtensions]::CreateEntryFromFile($archive, $f.FullName, $entryName) | Out-Null
    }
} finally {
    $archive.Dispose()
}

Move-Item -LiteralPath $tempJar -Destination $targetJar -Force
$item = Get-Item -LiteralPath $targetJar
$hash = (Get-FileHash -LiteralPath $targetJar -Algorithm SHA256).Hash
Write-Output "Artifact: $($item.FullName)"
Write-Output "SizeBytes: $($item.Length)"
Write-Output "SHA256: $hash"
