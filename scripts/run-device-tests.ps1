param([string]$Serial)
$ErrorActionPreference = 'Stop'
$repoRoot = Split-Path -Parent $PSScriptRoot
$adb = if ($env:ANDROID_HOME) { Join-Path $env:ANDROID_HOME 'platform-tools/adb.exe' } else { 'adb' }
$targetArgs = if ($Serial) { @('-s', $Serial) } else { @() }
foreach ($relative in @(
    'examples/android-demo/build/outputs/apk/debug/android-demo-debug.apk',
    'examples/android-demo/build/outputs/apk/androidTest/debug/android-demo-debug-androidTest.apk'
)) {
    & $adb @targetArgs install -r (Join-Path $repoRoot $relative)
    if ($LASTEXITCODE -ne 0) { throw 'Test APK installation failed' }
}
$result = & $adb @targetArgs shell am instrument -r -w org.opensourcesupport.demo.test/org.opensourcesupport.SupportDeviceTests
$code = $LASTEXITCODE
$result | Write-Output
if ($code -ne 0 -or ($result -join "`n") -notmatch 'PASS: \d+ native assertions' -or ($result -join "`n") -notmatch 'INSTRUMENTATION_CODE: -1' -or ($result -join "`n") -match 'FAIL|INSTRUMENTATION_FAILED') {
    throw 'Native support tests failed'
}
