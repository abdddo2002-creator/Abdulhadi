$ErrorActionPreference = "Stop"
$jdkBin = "C:\Program Files\Java\jdk-25.0.2\bin"
$rootDir = "C:\Users\abddo\Documents\GitHub\Projekt\Implementierung\swp-app"
$jarPath = "$rootDir\target\Bokerfi.jar"
$tempDir = "$rootDir\temp_patch_asset"
$classSource = "$rootDir\target\classes\de\unibremen\cs\swp\bokerfi\service\AssetService.class"
$classDestRel = "BOOT-INF\classes\de\unibremen\cs\swp\bokerfi\service\AssetService.class"

# 1. Kill java
Get-Process java -ErrorAction SilentlyContinue | Stop-Process -Force
Start-Sleep -Seconds 2

# 2. Extract JAR
if (Test-Path $tempDir) { Remove-Item -Recurse -Force $tempDir }
New-Item -ItemType Directory -Force $tempDir | Out-Null
Set-Location $tempDir
& "$jdkBin\jar.exe" xf "$jarPath"

# 3. Copy AssetService.class
Write-Host "Copying AssetService.class..."
Copy-Item $classSource -Destination $classDestRel -Force

# 4. Pack JAR
Write-Host "Repacking JAR..."
& "$jdkBin\jar.exe" cf0M "$jarPath" .
Write-Host "Done."
Set-Location $rootDir
Remove-Item -Recurse -Force $tempDir
