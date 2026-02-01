$ErrorActionPreference = "Stop"
$jdkBin = "C:\Program Files\Java\jdk-25.0.2\bin"
$rootDir = "C:\Users\abddo\Documents\GitHub\Projekt\Implementierung\swp-app"
$jarPath = "$rootDir\target\Bokerfi.jar"
$tempDir = "$rootDir\temp_full_patch"

$srcService = "$rootDir\src\main\java\de\unibremen\cs\swp\bokerfi\service\AssetService.java"
$srcController = "$rootDir\src\main\java\de\unibremen\cs\swp\bokerfi\api\controller\AssetController.java"

# 1. Kill java
Get-Process java -ErrorAction SilentlyContinue | Stop-Process -Force
Start-Sleep -Seconds 2

# 2. Extract JAR
if (Test-Path $tempDir) { Remove-Item -Recurse -Force $tempDir }
New-Item -ItemType Directory -Force $tempDir | Out-Null
Set-Location $tempDir
& "$jdkBin\jar.exe" xf "$jarPath"

# 3. Compile Service AND Controller
$cp = "BOOT-INF\classes;BOOT-INF\lib\*"

Write-Host "Compiling AssetService..."
& "$jdkBin\javac.exe" -d BOOT-INF\classes -cp $cp "$srcService"

Write-Host "Compiling AssetController..."
& "$jdkBin\javac.exe" -d BOOT-INF\classes -cp $cp "$srcController"

# 4. Pack JAR
Write-Host "Repacking JAR..."
& "$jdkBin\jar.exe" cf0M "$jarPath" .
Write-Host "Done."
Set-Location $rootDir
Remove-Item -Recurse -Force $tempDir
