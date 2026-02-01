$ErrorActionPreference = "Stop"
$jdkBin = "C:\Program Files\Java\jdk-25.0.2\bin"
$rootDir = "C:\Users\abddo\Documents\GitHub\Projekt\Implementierung\swp-app"
$jarPath = "$rootDir\target\Bokerfi.jar"
$tempDir = "$rootDir\temp_check_controller"

# 1. Kill java
# Get-Process java -ErrorAction SilentlyContinue | Stop-Process -Force
# Start-Sleep -Seconds 2

# 2. Extract JAR
if (Test-Path $tempDir) { Remove-Item -Recurse -Force $tempDir }
New-Item -ItemType Directory -Force $tempDir | Out-Null
Set-Location $tempDir
& "$jdkBin\jar.exe" xf "$jarPath"

# 3. Disassemble AssetController
$classFile = "BOOT-INF\classes\de\unibremen\cs\swp\bokerfi\api\controller\AssetController.class"
if (Test-Path $classFile) {
    Write-Host "Disassembling AssetController..."
    & "$jdkBin\javap.exe" -c -p $classFile | Select-String "markAsLost"
    & "$jdkBin\javap.exe" -c -p $classFile | Select-String "mark-lost"
}
else {
    Write-Error "AssetController.class not found in JAR!"
}

Set-Location $rootDir
Remove-Item -Recurse -Force $tempDir
