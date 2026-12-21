# Validate the actual build boundary using non-personal, non-navigated fixtures.
$ErrorActionPreference = 'Stop'
$repoRoot = Split-Path -Parent $PSScriptRoot
$fixtureDir = Join-Path $repoRoot '.cache/config-check'
New-Item -ItemType Directory -Force -Path $fixtureDir | Out-Null
$example = Get-Content -LiteralPath (Join-Path $repoRoot 'config/support.example.json') -Raw
$preview = Get-Content -LiteralPath (Join-Path $repoRoot 'examples/android-demo/src/main/assets/support-preview.json') -Raw
$invalid = $example | ConvertFrom-Json
$invalid.supportEnabled = $true
$invalid | ConvertTo-Json -Depth 10 | Set-Content -LiteralPath (Join-Path $fixtureDir 'enabled-placeholder.json') -Encoding utf8NoBOM
$confused = $preview | ConvertFrom-Json
$confused.supportUrl = 'https://buymeacoffee.com.unrelated.org/profile'
$confused | ConvertTo-Json -Depth 10 | Set-Content -LiteralPath (Join-Path $fixtureDir 'wrong-host.json') -Encoding utf8NoBOM
$preview | Set-Content -LiteralPath (Join-Path $fixtureDir 'valid-preview.json') -Encoding utf8NoBOM

Push-Location $repoRoot
try {
    $cases = @(
        @{ Name='enabled-placeholder'; Path='.cache/config-check/enabled-placeholder.json'; Pass=$false },
        @{ Name='wrong-host'; Path='.cache/config-check/wrong-host.json'; Pass=$false },
        @{ Name='missing'; Path='.cache/config-check/does-not-exist.json'; Pass=$false },
        @{ Name='valid-preview'; Path='.cache/config-check/valid-preview.json'; Pass=$true }
    )
    foreach ($case in $cases) {
        $log = Join-Path $fixtureDir ($case.Name + '.log')
        & './gradlew.bat' ':opensource-support:generateSupportResources' "-PopensourceSupportConfig=$($case.Path)" '--no-daemon' '--console=plain' *> $log
        $passed = $LASTEXITCODE -eq 0
        if ($passed -ne $case.Pass) { throw "Unexpected build result: $($case.Name). Inspect ignored config-check logs." }
        if (-not $passed) {
            $content = Get-Content -LiteralPath $log -Raw
            if ($content -notmatch "Enabled support requires|does(n't| not) exist") { throw "Fixture failed for an unexpected reason: $($case.Name)" }
        }
        Write-Output "PASS: $($case.Name)"
    }
} finally {
    # Restore the packaged resource to its disabled default even if a fixture fails.
    & './gradlew.bat' ':opensource-support:generateSupportResources' '--no-daemon' '--console=plain' *> (Join-Path $fixtureDir 'restore.log')
    $restored = $LASTEXITCODE -eq 0
    Pop-Location
    if (-not $restored) { throw 'Could not restore the disabled default support resources' }
}
