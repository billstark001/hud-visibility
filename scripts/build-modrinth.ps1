[CmdletBinding()]
param(
    [switch]$SkipBuild,
    [string[]]$ReleaseTargets
)

$ErrorActionPreference = "Stop"
$projectRoot = (Resolve-Path -LiteralPath (Join-Path $PSScriptRoot "..")).Path
$arguments = @("collectModrinthArtifacts", "writeTargetManifest", "--no-parallel")
if ($ReleaseTargets) { $arguments += "-PreleaseTargets=$($ReleaseTargets -join ',')" }
if ($SkipBuild) { $arguments += @("-x", "buildSelected") }

Push-Location -LiteralPath $projectRoot
try {
    & (Join-Path $projectRoot "gradlew.bat") @arguments
    if ($LASTEXITCODE -ne 0) {
        throw "Modrinth bundle failed with exit code $LASTEXITCODE."
    }
    Write-Host "Modrinth upload files: $(Join-Path $projectRoot 'build/modrinth')"
} finally {
    Pop-Location
}
