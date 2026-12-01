param([switch]$SkipBuild, [string]$Image = 'ltm-judge-sandbox:local')
$ErrorActionPreference = 'Stop'
Push-Location (Join-Path $PSScriptRoot '..')
try {
    if (-not $SkipBuild) {
        docker build -t $Image -f judge/sandbox/Dockerfile .
        if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
    }
    node --experimental-strip-types scripts/sandbox-smoke.mjs $Image
    exit $LASTEXITCODE
} finally { Pop-Location }
