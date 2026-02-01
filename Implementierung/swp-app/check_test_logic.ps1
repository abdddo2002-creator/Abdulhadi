$ErrorActionPreference = "Stop"
$jdkBin = "C:\Program Files\Java\jdk-25.0.2\bin"
$rootDir = "C:\Users\abddo\Documents\GitHub\Projekt\Implementierung\swp-app"
$jarPath = "$rootDir\vswp-test-suite.jar"
$tempDir = "$rootDir\temp_test_check"

# 1. Extract JAR
if (Test-Path $tempDir) { Remove-Item -Recurse -Force $tempDir }
New-Item -ItemType Directory -Force $tempDir | Out-Null
Set-Location $tempDir
& "$jdkBin\jar.exe" xf "$jarPath"

# 3. Disassemble StatefulAssetCase calls
$classFile = "de\unibremen\informatik\swp\tests\StatefulAssetCase.class"
if (Test-Path $classFile) {
    Write-Host "Disassembling StatefulAssetCase..."
    # We want to see the bytecode of mark_lost method to see if it calls validateResponse implies loop or what.
    & "$jdkBin\javap.exe" -c -p $classFile > stateful_asset_case.txt
}
else {
    Write-Error "StatefulAssetCase.class not found in JAR!"
}

Set-Location $rootDir
# Copy result back
Copy-Item "$tempDir\stateful_asset_case.txt" "$rootDir\stateful_asset_case.txt"
Remove-Item -Recurse -Force $tempDir
