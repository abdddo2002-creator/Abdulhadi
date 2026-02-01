$ErrorActionPreference = "Stop"
$jdkBin = "C:\Program Files\Java\jdk-25.0.2\bin"
$rootDir = "C:\Users\abddo\Documents\GitHub\Projekt\Implementierung\swp-app"
$jarPath = "$rootDir\target\Bokerfi.jar"
$tempDir = "$rootDir\temp_asset_debug"
$srcFile = "$rootDir\src\main\java\de\unibremen\cs\swp\bokerfi\service\AssetService.java"

# 1. Kill java
Get-Process java -ErrorAction SilentlyContinue | Stop-Process -Force
Start-Sleep -Seconds 2

# 2. Extract JAR
if (Test-Path $tempDir) { Remove-Item -Recurse -Force $tempDir }
New-Item -ItemType Directory -Force $tempDir | Out-Null
Set-Location $tempDir
& "$jdkBin\jar.exe" xf "$jarPath"

# 3. Modify AssetService.java
$content = Get-Content $srcFile -Raw
# Inject logging at start of markAsLost
$newContent = $content -replace 'public de.unibremen.cs.swp.bokerfi.dto.VersionedDTO<AssetDTO> markAsLost\(Long assetUuid\) \{', 'public de.unibremen.cs.swp.bokerfi.dto.VersionedDTO<AssetDTO> markAsLost(Long assetUuid) { System.out.println("DEBUG: markAsLost called for " + assetUuid);'
# Inject status logging
$newContent = $newContent -replace 'Asset asset = repository.findByUuid\(.*?orElseThrow.*?;', '$& System.out.println("DEBUG: Asset loaded for " + assetUuid + ". Status: " + asset.getStatus());'

$newContent | Set-Content "AssetService.java"

# 4. Compile
$cp = "BOOT-INF\classes;BOOT-INF\lib\*"
Write-Host "Compiling..."
& "$jdkBin\javac.exe" -d BOOT-INF\classes -cp $cp AssetService.java

# 5. Pack JAR
Write-Host "Repacking JAR..."
& "$jdkBin\jar.exe" cf0M "$jarPath" .
Write-Host "Done."
Set-Location $rootDir
Remove-Item -Recurse -Force $tempDir
