[CmdletBinding()]
param(
    [ValidateSet('1.21.1', '1.21.11', '26.1.2', '26.3', '26.4')]
    [string]$Version,
    [switch]$Clean,
    [switch]$Check
)

$ErrorActionPreference = 'Stop'
Set-StrictMode -Version Latest
$exitCode = 1
$root = $PSScriptRoot
$versions = @('1.21.1', '1.21.11', '26.1.2', '26.3', '26.4')
if ($Version) { $versions = @($Version) }

function Read-Properties([string]$Path) {
    $result = @{}
    foreach ($line in [IO.File]::ReadAllLines($Path)) {
        if ($line -match '^\s*([^#!\s][^=]*?)\s*=\s*(.*?)\s*$') {
            $result[$Matches[1]] = $Matches[2]
        }
    }
    return $result
}

function Find-Jdk([int]$Major, [string]$Override, [string]$JavaRoot) {
    $candidates = @()
    if ($Override) {
        $candidates = @($Override)
    } else {
        if ($JavaRoot -and (Test-Path -LiteralPath $JavaRoot -PathType Container)) {
            $candidates = @(Get-ChildItem -LiteralPath $JavaRoot -Directory | Sort-Object Name -Descending | ForEach-Object { $_.FullName })
        }
    }
    foreach ($candidate in $candidates) {
        $javac = Join-Path $candidate 'bin\javac.exe'
        if (-not (Test-Path -LiteralPath $javac -PathType Leaf)) { continue }
        $savedPreference = $ErrorActionPreference
        try {
            $ErrorActionPreference = 'Continue'
            $output = & $javac -version 2>&1
        } finally { $ErrorActionPreference = $savedPreference }
        if ($LASTEXITCODE -eq 0 -and "$output" -match "^javac $Major(?:\.|\s|$)") {
            return (Resolve-Path -LiteralPath $candidate).Path
        }
    }
    throw "JDK $Major was not found. Set STC_JAVA${Major}_HOME or javaRoot in .build.local.properties."
}

function Read-ZipText($Archive, [string]$Name) {
    $entry = $Archive.GetEntry($Name)
    if ($null -eq $entry) { throw "Missing JAR entry: $Name" }
    $reader = New-Object IO.StreamReader($entry.Open())
    try { return $reader.ReadToEnd() } finally { $reader.Dispose() }
}

function Test-Jar([string]$Path, [string]$McVersion, $Properties, $Common) {
    $archive = [IO.Compression.ZipFile]::OpenRead($Path)
    try {
        $major = [int]$Properties.java_version + 44
        $classes = @($archive.Entries | Where-Object { $_.FullName -like '*.class' })
        if ($classes.Count -eq 0) { throw "No classes in $Path" }
        foreach ($entry in $classes) {
            $stream = $entry.Open()
            try {
                $header = New-Object byte[] 8
                $offset = 0
                while ($offset -lt 8) {
                    $count = $stream.Read($header, $offset, 8 - $offset)
                    if ($count -eq 0) { throw "Truncated class: $($entry.FullName)" }
                    $offset += $count
                }
                $actual = [int]$header[6] * 256 + [int]$header[7]
                if ($header[0] -ne 0xca -or $header[1] -ne 0xfe -or $header[2] -ne 0xba -or $header[3] -ne 0xbe -or $actual -ne $major) {
                    throw "Invalid class or bytecode version in $($entry.FullName): expected $major, got $actual"
                }
            } finally { $stream.Dispose() }
        }
        foreach ($name in @('LICENSE', 'logo.png', 'sharetocare/ShareToCare.class', 'sharetocare/client/OfferingArmPose$EnumParams.class', 'assets/share_to_care/lang/en_us.json', 'assets/share_to_care/lang/ru_ru.json', 'assets/share_to_care/textures/gui/sprites/hud/gift.png')) {
            if ($null -eq $archive.GetEntry($name)) { throw "Missing JAR entry: $name" }
        }
        $metadata = Read-ZipText $archive 'META-INF/neoforge.mods.toml'
        foreach ($expected in @("modId=`"$($Common.mod_id)`"", "version=`"$($Common.mod_version)+$McVersion`"", "versionRange=`"$($Properties.minecraft_version_range)`"", "versionRange=`"$($Properties.neo_version_range)`"", 'logoFile="logo.png"', 'enumExtensions="META-INF/enumextensions.json"')) {
            if (-not $metadata.Contains($expected)) { throw "Missing metadata '$expected' in $Path" }
        }
        foreach ($field in @(@('authors', 'mod_authors'), @('license', 'mod_license'))) {
            $pattern = '(?m)^\s*' + [regex]::Escape($field[0]) + '\s*=\s*"' + [regex]::Escape($Common[$field[1]]) + '"\s*$'
            if ($metadata -notmatch $pattern) { throw "Incorrect metadata '$($field[0])' in $Path" }
        }
        if ($metadata.Contains('${')) { throw "Unexpanded metadata in $Path" }
        $enum = Read-ZipText $archive 'META-INF/enumextensions.json' | ConvertFrom-Json
        $entries = @($enum.entries | Where-Object { $_.name -eq 'SHARE_TO_CARE_OFFERING' })
        if ($entries.Count -ne 1 -or $entries[0].enum -ne 'net/minecraft/client/model/HumanoidModel$ArmPose' -or $entries[0].constructor -ne $Properties.armpose_constructor -or $entries[0].parameters.class -ne 'sharetocare/client/OfferingArmPose$EnumParams' -or $entries[0].parameters.field -ne 'ENUM_PARAMS') {
            throw "Invalid enum extension in $Path"
        }
        foreach ($name in @('assets/share_to_care/lang/en_us.json', 'assets/share_to_care/lang/ru_ru.json')) {
            $null = Read-ZipText $archive $name | ConvertFrom-Json
        }
        if ($archive.GetEntry('assets/share_to_care/textures/gui/sprites/hud/gift.png').Length -eq 0) { throw "Empty texture in $Path" }
        if ($archive.GetEntry('logo.png').Length -eq 0) { throw "Empty logo in $Path" }
    } finally { $archive.Dispose() }
}

try {
    $wrapper = Join-Path $root 'gradlew.bat'
    foreach ($required in @($wrapper, (Join-Path $root 'gradle\wrapper\gradle-wrapper.jar'), (Join-Path $root 'gradle\wrapper\gradle-wrapper.properties'))) {
        if (-not (Test-Path -LiteralPath $required -PathType Leaf)) { throw "Missing required file: $required" }
    }
    $localConfig = Join-Path $root '.build.local.properties'
    $javaRoot = ''
    if (Test-Path -LiteralPath $localConfig -PathType Leaf) {
        $localProperties = Read-Properties $localConfig
        if ($localProperties.ContainsKey('javaRoot')) { $javaRoot = $localProperties['javaRoot'] }
    }
    $jdk21 = Find-Jdk 21 $env:STC_JAVA21_HOME $javaRoot
    $jdk25 = Find-Jdk 25 $env:STC_JAVA25_HOME $javaRoot
    Write-Host "JDK 21: $jdk21"
    Write-Host "JDK 25: $jdk25"
    Write-Host "Minecraft versions: $($versions -join ', ')"
    if ($Check) { Write-Host 'Environment check passed.'; return }

    Add-Type -AssemblyName System.IO.Compression.FileSystem
    $common = Read-Properties (Join-Path $root 'gradle.properties')
    $artifacts = @()
    foreach ($mc in $versions) {
        $properties = Read-Properties (Join-Path $root "versions\$mc\gradle.properties")
        $name = "$($common.mod_id)-neoforge-$mc-$($common.mod_version).jar"
        $artifacts += [pscustomobject]@{ Version = $mc; Properties = $properties; Name = $name; Path = (Join-Path $root "build\libs\$name") }
    }
    $arguments = @("-Porg.gradle.java.installations.paths=$jdk21,$jdk25", '-Porg.gradle.java.installations.auto-download=false')
    if ($Clean) { $arguments += @($versions | ForEach-Object { ":${_}:clean" }) }
    $arguments += @($versions | ForEach-Object { ":${_}:build" })
    $oldJavaHome = $env:JAVA_HOME
    $oldPath = $env:PATH
    try {
        $env:JAVA_HOME = $jdk25
        $env:PATH = "$(Join-Path $jdk25 'bin');$oldPath"
        Push-Location $root
        try {
            $logDir = Join-Path $root 'build'
            $null = New-Item -ItemType Directory -Path $logDir -Force
            $log = Join-Path $logDir 'build-script.log'
            $savedPreference = $ErrorActionPreference
            try {
                $ErrorActionPreference = 'Continue'
                & $wrapper @arguments 2>&1 | Tee-Object -FilePath $log
                $gradleExitCode = $LASTEXITCODE
            } finally { $ErrorActionPreference = $savedPreference }
            if ($gradleExitCode -ne 0) {
                $exitCode = $gradleExitCode
                throw "Gradle failed with exit code $gradleExitCode. See $log"
            }
        } finally { Pop-Location }
    } finally {
        $env:JAVA_HOME = $oldJavaHome
        $env:PATH = $oldPath
    }
    foreach ($artifact in $artifacts) {
        if (-not (Test-Path -LiteralPath $artifact.Path -PathType Leaf)) { throw "Missing output JAR: $($artifact.Path)" }
        Test-Jar $artifact.Path $artifact.Version $artifact.Properties $common
        Write-Host "Verified: $($artifact.Name)"
    }
    $dist = Join-Path $root 'dist'
    $null = New-Item -ItemType Directory -Path $dist -Force
    foreach ($artifact in $artifacts) {
        Copy-Item -LiteralPath $artifact.Path -Destination (Join-Path $dist $artifact.Name) -Force
    }
    Write-Host "Published $($artifacts.Count) JAR(s) to $dist"
} catch {
    [Console]::Error.WriteLine($_.Exception.Message)
    exit $exitCode
}
