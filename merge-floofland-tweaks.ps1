# Builds floofland-tweaks-<version>.jar by combining the compiled jars of the modules in modules\.
# Classes and resources are copied as they are, so every module keeps its own packages, config file,
# block names and network ids. Only these change:
#   fabric.mod.json            -> the combined one in this folder (provides every old mod id)
#   deco_loop_fix.mixins.json  -> overrides\ (required false, so the jar also loads without Decocraft)
#   LICENSE                    -> kept per module as LICENSE-<module>
# Usage: .\merge-floofland-tweaks.ps1 -JarDir <folder with the module jars> [-OutDir build]
param(
    [Parameter(Mandatory = $true)][string]$JarDir,
    [string]$OutDir = (Join-Path $PSScriptRoot 'build')
)
$ErrorActionPreference = 'Stop'
Add-Type -AssemblyName System.IO.Compression, System.IO.Compression.FileSystem
$modules = [ordered]@{
    'toss-to-feed' = 'toss-to-feed-*.jar'; 'free-enchants' = 'free-enchants-*.jar'; 'distracting-trims' = 'distracting-trims-*.jar'
    'elytra-drag' = 'elytra-drag-*.jar'; 'smart-stacks' = 'smart-stacks-*.jar'; 'wider-hoppers' = 'wider-hoppers-*.jar'
    'flat-bedrock' = 'flat-bedrock-*.jar'; 'grindstone-disenchantment' = 'grindstone-disenchantment-*.jar'; 'no-soliciting' = 'no-soliciting-*.jar'
    'rail-placement-fix' = 'rail-placement-fix-*.jar'; 'deco-loop-fix' = 'deco-loop-fix-*.jar'; 'back-slot' = 'back-slot-*.jar'
    'floofland-gui-tweaks' = 'floofland-gui-tweaks-*.jar'; 'floofland-settings' = 'floofland-settings-*.jar'
}
$meta = Get-Content (Join-Path $PSScriptRoot 'fabric.mod.json') -Raw
$version = ($meta | ConvertFrom-Json).version
New-Item -ItemType Directory -Force -Path $OutDir | Out-Null
$outJar = Join-Path $OutDir "floofland-tweaks-$version.jar"
Remove-Item $outJar -ErrorAction SilentlyContinue
$entries = @{}
$manifest = $null
foreach ($module in $modules.Keys) {
    $jar = Get-ChildItem $JarDir -Filter $modules[$module] | Where-Object { $_.Name -notlike '*-sources.jar' } | Sort-Object LastWriteTime -Descending | Select-Object -First 1
    if (-not $jar) { throw "No jar for $module in $JarDir" }
    Write-Output "  $module <- $($jar.Name)"
    $zip = [System.IO.Compression.ZipFile]::OpenRead($jar.FullName)
    try {
        foreach ($e in $zip.Entries) {
            if ($e.FullName.EndsWith('/')) { continue }
            $name = $e.FullName
            if ($name -eq 'fabric.mod.json') { continue }
            if ($name -eq 'META-INF/MANIFEST.MF') { if (-not $manifest) { $manifest = $e } else { continue } }
            if ($name -eq 'LICENSE' -or $name -like 'LICENSE_*' -or $name -like 'LICENSE.*') { $name = "LICENSE-$module" }
            if ($name -eq 'deco_loop_fix.mixins.json') { continue }
            if ($entries.ContainsKey($name) -and $name -ne 'META-INF/MANIFEST.MF') { throw "Two modules both have $name ($($entries[$name].Module) and $module)" }
            $stream = $e.Open(); $buffer = New-Object System.IO.MemoryStream; $stream.CopyTo($buffer); $stream.Dispose()
            $entries[$name] = @{ Module = $module; Bytes = $buffer.ToArray() }
        }
    } finally { $zip.Dispose() }
}
$entries['fabric.mod.json'] = @{ Module = 'merge'; Bytes = [System.IO.File]::ReadAllBytes((Join-Path $PSScriptRoot 'fabric.mod.json')) }
$entries['deco_loop_fix.mixins.json'] = @{ Module = 'merge'; Bytes = [System.IO.File]::ReadAllBytes((Join-Path $PSScriptRoot 'overrides\deco_loop_fix.mixins.json')) }
$entries['LICENSE'] = @{ Module = 'merge'; Bytes = [System.IO.File]::ReadAllBytes((Join-Path $PSScriptRoot 'LICENSE')) }
$fs = [System.IO.File]::Open($outJar, 'CreateNew')
$out = New-Object System.IO.Compression.ZipArchive($fs, [System.IO.Compression.ZipArchiveMode]::Create)
try {
    # Manifest first, like a normal jar.
    foreach ($name in @('META-INF/MANIFEST.MF') + ($entries.Keys | Where-Object { $_ -ne 'META-INF/MANIFEST.MF' } | Sort-Object)) {
        $entry = $out.CreateEntry($name.Replace('\', '/'), [System.IO.Compression.CompressionLevel]::Optimal)
        $s = $entry.Open(); $b = $entries[$name].Bytes; $s.Write($b, 0, $b.Length); $s.Dispose()
    }
} finally { $out.Dispose(); $fs.Dispose() }
Write-Output "MERGED $outJar ($($entries.Count) files, $((Get-Item $outJar).Length) bytes)"
