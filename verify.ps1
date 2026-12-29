param(
    [string]$JarPath = '',
    [string]$LibrariesDir = '',
    [string]$SlashBladeJar = '',
    [string]$ModsDir = '',
    [string]$EcjJar = '',
    [string]$Java = '',
    [string]$BuildDir = '',
    [switch]$SkipEcjHashCheck
)

$ErrorActionPreference = 'Stop'
Set-Location $PSScriptRoot

$ExpectedEcjSha256 = 'AC0BA5876EAF7EBB47749A0D1BE179C51F194B9DD0B875D1C09E1B530F5A2DB5'

if (-not $JarPath) { $JarPath = Join-Path $PSScriptRoot 'dist\Kongowood-1.1.5.jar' }
if (-not (Test-Path -LiteralPath $JarPath)) {
    throw "Artifact JAR not found: $JarPath. Run build.ps1 first or pass -JarPath <path-to-jar>."
}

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
    throw "ECJ SHA-256 mismatch. Expected $ExpectedEcjSha256, got $ecjHash."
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

if (-not $BuildDir) { $BuildDir = Join-Path $PSScriptRoot 'build' }
New-Item -ItemType Directory -Path $BuildDir -Force | Out-Null

Add-Type -AssemblyName System.IO.Compression.FileSystem
function Read-EntryBytes($zip, $name) {
    $entry = $zip.GetEntry($name)
    if (-not $entry) { throw "Missing JAR entry: $name" }
    $s = $entry.Open()
    $ms = New-Object IO.MemoryStream
    try { $s.CopyTo($ms); return $ms.ToArray() } finally { $s.Dispose(); $ms.Dispose() }
}
function Get-BytesSha256([byte[]]$bytes) {
    $sha = [Security.Cryptography.SHA256]::Create()
    try { return ([BitConverter]::ToString($sha.ComputeHash($bytes))).Replace('-', '') } finally { $sha.Dispose() }
}
function Read-EntryText($zip, $name) {
    return [Text.UTF8Encoding]::new($false).GetString((Read-EntryBytes $zip $name))
}

$expectedStaticHashes = [ordered]@{
    'assets/sblegends/lang/en_us.json'                     = '6038EC6314B83EC032CC9D45906B4F09085303F59B26983B34C6E9E484A7A0DE'
    'assets/sblegends/lang/zh_cn.json'                     = '390B11DAA3F635D7B5214A4574899A76F67426F1FB8ACF393F0C4FBFE88A5FA2'
    'assets/sblegends/model/kongowood.obj'                 = '099039F094AA56F0C6E01C1A35B2D02209DB0A9342B65AD88D6C2E1BB0E41215'
    'assets/sblegends/model/kongowood.png'                 = 'AAE6968484FDB54BB49199CE692D1F8C15596CD07E4E50873AE9BC1BC98653FA'
    'data/sblegends/advancements/kongowood.json'           = '64066F7ED30FE1A8766DE31BF4351E5CA3478EEE48EBA68B7825569A17ED8A5E'
    'data/sblegends/recipes/kongowood.json'                = '1417DFB46FE9DEECD488CA48EE7958D430BAE665BD9ADC2BB0457A83BC019FEF'
    'data/sblegends/slashblade/named_blades/kongowood.json' = '013DBB2781596029FD73514A393B8C5A53773A1E44F5911ACE5B2F0F0174ED99'
    'logo.png'                                             = '005FC25BF21CC25DBF2F845364BF9F9AF08266E525A60A636078F77F08F6634D'
    'META-INF/mods.toml'                                   = '9760102D68C473FC867F1677F5D587174D9C54D6975D504434A98992F44A40B7'
    'pack.mcmeta'                                          = '083239B5F12BC863B02E647625BD0F718CB775DE65E7A6A9CBB0070A2D57D7ED'
}

Write-Output '=== 1. JAR Entries & Structure ==='
$zip = [IO.Compression.ZipFile]::OpenRead((Resolve-Path -LiteralPath $JarPath).Path)
try {
    $entries = @($zip.Entries | ForEach-Object { $_.FullName } | Sort-Object)
    foreach ($e in $entries) {
        Write-Output "  $e ($($zip.GetEntry($e).Length) B)"
    }
    if ($entries.Count -ne 13) { throw "Expected 13 JAR entries, found $($entries.Count)" }
    $bad = @($entries | Where-Object { $_ -match '(?i)test|mixin' })
    if ($bad.Count -gt 0) { throw "Unexpected test/mixin entries: $($bad -join ', ')" }
    foreach ($cls in 'dev/sblegends/Kongowood.class', 'dev/sblegends/KongowoodRecipe.class', 'dev/sblegends/KongowoodRecipeRules.class') {
        if ($entries -notcontains $cls) { throw "Missing required class entry: $cls" }
    }

    Write-Output '=== 2. Static Baseline Resource/Data SHA-256 Manifest ==='
    foreach ($kv in $expectedStaticHashes.GetEnumerator()) {
        $actual = Get-BytesSha256 (Read-EntryBytes $zip $kv.Key)
        if ($actual -ne $kv.Value) {
            throw "SHA-256 mismatch for '$($kv.Key)': expected $($kv.Value), got $actual"
        }
        Write-Output "PASS: $($kv.Key) -> $actual"
    }

    Write-Output '=== 3. Bytecode Reference & Purity Checks ==='
    $iso = [Text.Encoding]::GetEncoding(28591)
    $krText = $iso.GetString((Read-EntryBytes $zip 'dev/sblegends/KongowoodRecipe.class'))
    foreach ($sym in 'SlashBladeShapedRecipe', 'SlashBladeShapedRecipeSerializer', 'f_44076_', 'f_44977_', 'f_44978_', 'f_44979_', 'f_44986_', 'f_44988_', 'KongowoodRecipeRules', 'SERIALIZER', 'm_7707_', 'm_5874_') {
        if (-not $krText.Contains($sym)) { throw "KongowoodRecipe.class missing expected bytecode ref: $sym" }
    }
    $krrText = $iso.GetString((Read-EntryBytes $zip 'dev/sblegends/KongowoodRecipeRules.class'))
    foreach ($forbiddenRef in 'RecipeSerializer', 'BuiltInRegistries', 'SlashBladeShapedRecipe') {
        if ($krrText.Contains($forbiddenRef)) { throw "KongowoodRecipeRules.class must stay registry-free, found: $forbiddenRef" }
    }
    Write-Output 'PASS: KongowoodRecipe bytecode refs & KongowoodRecipeRules purity verified.'

    Write-Output '=== 4. Metadata & JSON Validation ==='
    $mcmeta = Read-EntryText $zip 'pack.mcmeta' | ConvertFrom-Json
    if ($mcmeta.pack.pack_format -ne 15) { throw "Unexpected pack_format: $($mcmeta.pack.pack_format)" }
    $toml = Read-EntryText $zip 'META-INF/mods.toml'
    if (-not $toml.Contains('version="1.1.5"')) { throw 'mods.toml missing version="1.1.5"' }
    if ($toml.Contains('1.1.5-alpha')) { throw 'mods.toml must not contain 1.1.5-alpha' }
    if (-not $toml.Contains('license="All Rights Reserved"')) { throw 'mods.toml license changed unexpectedly' }
    foreach ($forbiddenDep in 'slashblade_useful_addon', 'legendreliclib', 'godbladepilot', 'sbro') {
        if ($toml.ToLower().Contains($forbiddenDep)) { throw "Unexpected dependency in mods.toml: $forbiddenDep" }
    }
    $recipe = Read-EntryText $zip 'data/sblegends/recipes/kongowood.json' | ConvertFrom-Json
    if ($recipe.type -ne 'sblegends:kongowood_shaped') { throw "Unexpected recipe type: $($recipe.type)" }
    if ($recipe.blade -ne 'sblegends:kongowood') { throw "Unexpected recipe blade: $($recipe.blade)" }
    if ($recipe.key.B.request.name -ne 'last_smith:sagequoia' -or $recipe.key.B.request.kill -ne 5000 -or $recipe.key.B.request.proud_soul -ne 50000 -or $recipe.key.B.request.refine -ne 50) {
        throw 'Unexpected Sagequoia request conditions in recipe JSON'
    }
    $enLang = Read-EntryText $zip 'assets/sblegends/lang/en_us.json' | ConvertFrom-Json
    $zhLang = Read-EntryText $zip 'assets/sblegends/lang/zh_cn.json' | ConvertFrom-Json
    if ($enLang.'enchantment.level.11' -ne 'XI' -or $enLang.'enchantment.level.12' -ne 'XII') { throw 'en_us missing enchantment.level.11/12' }
    if ($zhLang.'enchantment.level.11' -ne 'XI' -or $zhLang.'enchantment.level.12' -ne 'XII') { throw 'zh_cn missing enchantment.level.11/12' }
    $blade = Read-EntryText $zip 'data/sblegends/slashblade/named_blades/kongowood.json' | ConvertFrom-Json
    $powerEntry = @($blade.enchantments | Where-Object { $_.id -eq 'minecraft:power' -and $_.lvl -eq 5 })
    if ($blade.enchantments.Count -ne 5 -or $powerEntry.Count -ne 1) { throw 'named_blades/kongowood.json must have 5 enchantments including minecraft:power lvl 5' }
    $adv = Read-EntryText $zip 'data/sblegends/advancements/kongowood.json' | ConvertFrom-Json
    if (-not $adv.display.icon.nbt.Contains('id:"minecraft:power",lvl:5s')) { throw 'advancements/kongowood.json icon NBT missing power 5' }
    Write-Output 'PASS: pack.mcmeta, mods.toml (1.1.5), recipe JSON, 5 enchantments incl. Power V, XI/XII lang, and all JSON validated.'
} finally {
    $zip.Dispose()
}

Write-Output '=== 5. model.js Drift & UTF-8 No-BOM Check ==='
$modelText = [IO.File]::ReadAllText((Join-Path $PSScriptRoot 'model.js'), [Text.UTF8Encoding]::new($false))
foreach ($mustHave in 'version="1.1.5"', "type:'sblegends:kongowood_shaped'", "['smite',10],['bane_of_arthropods',8],['unbreaking',12],['power',5]", 'smite",lvl:10s},{id:"minecraft:bane_of_arthropods",lvl:8s},{id:"minecraft:unbreaking",lvl:12s},{id:"minecraft:power",lvl:5s', "'enchantment.level.11':'XI','enchantment.level.12':'XII'", "'Kongowood-1.1.5-logo.png'") {
    if (-not $modelText.Contains($mustHave)) { throw "model.js missing expected text: $mustHave" }
}
foreach ($mustNotHave in '1.1.3-alpha', '1.1.4-alpha', '1.1.5-alpha', 'slashblade:shaped_blade', "['smite',6]", 'smite",lvl:6s', 'Kongowood-1.1.3-logo.png') {
    if ($modelText.Contains($mustNotHave)) { throw "model.js still contains stale text: $mustNotHave" }
}
Write-Output 'PASS: model.js synced to 1.1.5 (Power V + XI/XII lang) with no stale drift.'

$textFiles = @(
    Get-ChildItem -LiteralPath (Join-Path $PSScriptRoot 'src'), (Join-Path $PSScriptRoot 'res'), (Join-Path $PSScriptRoot 'test') -Recurse -File |
        Where-Object { $_.Extension -in '.java', '.json', '.toml', '.mcmeta' }
)
$textFiles += Get-Item -LiteralPath (Join-Path $PSScriptRoot 'model.js'), (Join-Path $PSScriptRoot 'preview.js')
foreach ($f in $textFiles) {
    $b = [IO.File]::ReadAllBytes($f.FullName)
    if ($b.Length -ge 3 -and $b[0] -eq 0xEF -and $b[1] -eq 0xBB -and $b[2] -eq 0xBF) {
        throw "BOM detected in $($f.FullName)"
    }
}
Write-Output 'PASS: all .java/.json/.toml/.mcmeta/.js files are UTF-8 without BOM.'

Write-Output '=== 6. Offline Unit Test Suite (KongowoodRecipeTest) ==='
$testPatterns = @(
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
    'log4j-core-2.19.0.jar',
    'logging-1.1.1.jar',
    'slf4j-api-2.0.1.jar',
    'eventbus-6.0.5.jar',
    'forgespi-7.0.1.jar',
    'maven-artifact-3.8.5.jar',
    'guava-31.1-jre.jar',
    'failureaccess-1.0.1.jar',
    'fastutil-8.5.9.jar',
    'gson-2.10.jar',
    'commons-lang3-3.12.0.jar',
    'commons-io-2.11.0.jar',
    'datafixerupper-6.0.8.jar',
    'brigadier-1.1.8.jar',
    'netty-buffer-4.1.82.Final.jar',
    'netty-codec-4.1.82.Final.jar',
    'netty-common-4.1.82.Final.jar',
    'authlib-4.0.43.jar'
)

$allLibs = @(Get-ChildItem -LiteralPath $LibrariesDir -Recurse -File -Filter '*.jar')
$cp = @((Resolve-Path -LiteralPath $JarPath).Path, (Resolve-Path -LiteralPath $SlashBladeJar).Path)
foreach ($p in $testPatterns) {
    $lib = $allLibs | Where-Object { $_.Name -eq $p } | Select-Object -First 1
    if ($lib) {
        $cp += $lib.FullName
    } else {
        throw "Missing required test library '$p' under '$LibrariesDir'."
    }
}

$testClassesDir = Join-Path $BuildDir ('test-classes-' + [guid]::NewGuid().ToString('N'))
New-Item -ItemType Directory -Path $testClassesDir -Force | Out-Null
$cpStr = $cp -join ';'

& $Java -jar $EcjJar -proc:none -encoding UTF-8 -8 -classpath $cpStr -d $testClassesDir (Join-Path $PSScriptRoot 'test')
if ($LASTEXITCODE -ne 0) {
    throw "Test compilation failed with exit code $LASTEXITCODE"
}

Push-Location $BuildDir
try {
    & $Java -cp "$testClassesDir;$cpStr" dev.sblegends.KongowoodRecipeTest
    $testExit = $LASTEXITCODE
} finally {
    Pop-Location
}
if ($testExit -ne 0) {
    throw "Offline unit tests failed with exit code $testExit"
}

Write-Output '=== 7. Optional Generator Runtime Check ==='
$hasNode = $null -ne (Get-Command node -ErrorAction SilentlyContinue)
Write-Output "Node.js installed: $hasNode"
if (-not $hasNode) {
    Write-Output 'NOTE: Optional "build.ps1 -Generate" requires Node.js on PATH (not installed in this run).'
}
Write-Output 'PASS: All offline verification checks completed.'
