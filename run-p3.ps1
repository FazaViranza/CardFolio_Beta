param(
    [Parameter(Mandatory)][string]$ApiDirectory,
    [string]$DeviceA = 'emulator-5554',
    [string]$DeviceB = 'emulator-5556'
)
$ErrorActionPreference = 'Stop'
$mobile = $PSScriptRoot
$api = (Resolve-Path $ApiDirectory).Path
$env:ADB = if ($env:ANDROID_HOME) { Join-Path $env:ANDROID_HOME 'platform-tools/adb.exe' } else { "$env:LOCALAPPDATA/Android/Sdk/platform-tools/adb.exe" }
if ($DeviceA -eq $DeviceB) { throw 'Two different emulators are required' }
foreach ($device in $DeviceA,$DeviceB) {
    if ($device -notmatch '^emulator-\d+$' -or (& $env:ADB -s $device shell getprop sys.boot_completed) -ne '1') {
        throw "Start $device first"
    }
}
Push-Location $mobile
try {
    .\gradlew.bat "-PCARDFOLIO_SYNC_PROBE=true" "-PCARDFOLIO_API_BASE_URL=http://127.0.0.1:14613/" :app:assembleDebug :app:assembleDebugAndroidTest
    if ($LASTEXITCODE) { throw 'Probe build failed' }
    Set-Location $api
    node test/android.mjs $mobile $DeviceA $DeviceB
    if ($LASTEXITCODE) { throw 'API, admin or device sync failed' }
    Set-Location $mobile
    $env:ANDROID_SERIAL = $DeviceA
    .\gradlew.bat :app:testDebugUnitTest --rerun :app:assembleDebug :app:connectedDebugAndroidTest
    if ($LASTEXITCODE) { throw 'Standard tests failed' }
} finally { Pop-Location }
