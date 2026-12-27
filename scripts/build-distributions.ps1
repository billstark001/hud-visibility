[CmdletBinding()]
param(
    [string[]]$ReleaseTargets
)

$ErrorActionPreference = "Stop"
$projectRoot = (Resolve-Path -LiteralPath (Join-Path $PSScriptRoot "..")).Path
$arguments = @("releaseChecks", "--no-parallel")
if ($ReleaseTargets) { $arguments += "-PreleaseTargets=$($ReleaseTargets -join ',')" }

Push-Location -LiteralPath $projectRoot
try {
    & (Join-Path $projectRoot "gradlew.bat") @arguments
    if ($LASTEXITCODE -ne 0) {
        throw "Distribution build failed with exit code $LASTEXITCODE."
    }
    Write-Host "Distributable JARs: $(Join-Path $projectRoot 'build/distributions')"
} finally {
    Pop-Location
}
