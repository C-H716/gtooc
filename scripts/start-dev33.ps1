[CmdletBinding()]
param (
    [string] $World,
    [string] $JavaPath = (Join-Path $env:USERPROFILE '.jdks/zulu25.30.17-ca-jdk25.0.1-win_x64/bin/java.exe')
)

$ErrorActionPreference = 'Stop'
$projectDirectory = Split-Path -Parent $PSScriptRoot
$gameDirectory = Join-Path $projectDirectory 'run/dev33'
$runtimeDirectory = Join-Path $gameDirectory '.runtime'
$libraries = Join-Path $runtimeDirectory 'libraries'
$natives = Join-Path $runtimeDirectory 'natives'
$forgeVersion = '1.20.1-forge-47.4.29'
$baseDirectory = Join-Path $runtimeDirectory 'versions/1.20.1'
$baseMetadata = Get-Content -LiteralPath (Join-Path $baseDirectory '1.20.1.json') -Raw | ConvertFrom-Json
$forgeMetadata = Get-Content -LiteralPath (Join-Path $runtimeDirectory "versions/$forgeVersion/$forgeVersion.json") -Raw | ConvertFrom-Json
$java = (Resolve-Path -LiteralPath $JavaPath).Path

if ($World) {
    $save = Get-ChildItem -LiteralPath (Join-Path $gameDirectory 'saves') -Directory |
        Where-Object Name -eq $World | Select-Object -First 1
    if (-not $save -or -not (Test-Path -LiteralPath (Join-Path $save.FullName 'level.dat') -PathType Leaf)) {
        throw "项目内未找到存档 $World"
    }
}

$vanillaLibraries = $baseMetadata.libraries | Where-Object {
    (-not $_.rules -or 'windows' -in $_.rules.os.name) -and $_.name -notmatch ':natives-windows-(x86|arm64)$'
}
# Forge 从安装产物组装 Minecraft 模块，启动类路径仅包含依赖库。
$classpath = @(
    foreach ($library in ($forgeMetadata.libraries + $vanillaLibraries)) {
        $path = Join-Path $libraries $library.downloads.artifact.path
        if (-not (Test-Path -LiteralPath $path -PathType Leaf)) {
            throw "启动库缺失 $path"
        }
        $path
    }
) -join [IO.Path]::PathSeparator

$tokens = @{
    library_directory = $libraries
    natives_directory = $natives
    version_name = $forgeVersion
    launcher_name = 'GTOOC'
    launcher_version = 'dev33'
    classpath_separator = [IO.Path]::PathSeparator
    classpath = $classpath
}
$jvmArguments = foreach ($argument in ($forgeMetadata.arguments.jvm + $baseMetadata.arguments.jvm)) {
    if ($argument -isnot [string]) { continue }
    [regex]::Replace($argument, '\$\{([^}]+)\}', {
        param($match)
        $name = $match.Groups[1].Value
        if (-not $tokens.ContainsKey($name)) { throw "未知启动参数 $name" }
        [string] $tokens[$name]
    })
}

[IO.Directory]::CreateDirectory($natives) | Out-Null
$versionProperty = Get-Content -LiteralPath (Join-Path $projectDirectory 'gradle.properties') |
    Where-Object { $_ -match '^mod_version=' } | Select-Object -First 1
if (-not $versionProperty) {
    throw 'gradle.properties does not define mod_version'
}
$modVersion = ($versionProperty -replace '^mod_version=', '').Trim()
$addon = Join-Path $projectDirectory "build/libs/gtooc-$modVersion.jar"
if (-not (Test-Path -LiteralPath $addon -PathType Leaf)) {
    throw "Reobfuscated GTOOC JAR was not found: $addon"
}
$installedAddon = Join-Path $gameDirectory 'mods/gtooc.jar'
if (-not (Test-Path -LiteralPath $installedAddon -PathType Leaf) -or
    (Get-FileHash -LiteralPath $addon).Hash -ne (Get-FileHash -LiteralPath $installedAddon).Hash) {
    [IO.File]::Copy($addon, $installedAddon, $true)
}

$launchArguments = @(
    '-Xms2G'
    '-Xmx10G'
    '-Dfile.encoding=UTF-8'
    $jvmArguments
    $forgeMetadata.mainClass
    $forgeMetadata.arguments.game
    '--username', 'GTOOCDev'
    '--version', $forgeVersion
    '--gameDir', $gameDirectory
    '--assetsDir', (Join-Path $runtimeDirectory 'assets')
    '--assetIndex', $baseMetadata.assetIndex.id
    '--accessToken', '0'
    '--userType', 'legacy'
    '--versionType', $forgeMetadata.type
)
if ($World) { $launchArguments += @('--quickPlaySingleplayer', $World) }

$stamp = Get-Date -Format 'yyyyMMdd-HHmmss-fff'
$argumentFile = Join-Path $runtimeDirectory "client-$stamp.args"
$lines = $launchArguments | ForEach-Object { '"' + $_.ToString().Replace('\', '\\').Replace('"', '\"') + '"' }
[IO.File]::WriteAllLines($argumentFile, [string[]] $lines)
$startArguments = @{
    FilePath = $java
    ArgumentList = ('"@' + $argumentFile + '"')
    WorkingDirectory = $gameDirectory
    WindowStyle = 'Hidden'
    PassThru = $true
    RedirectStandardOutput = (Join-Path $runtimeDirectory "client-$stamp.stdout.log")
    RedirectStandardError = (Join-Path $runtimeDirectory "client-$stamp.stderr.log")
}
$client = Start-Process @startArguments
Write-Output "GTO dev33 已启动，进程 ID $($client.Id)"
