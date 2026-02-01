$ErrorActionPreference = "Stop"
$jdkBin = "C:\Program Files\Java\jdk-25.0.2\bin"
$rootDir = "C:\Users\abddo\Documents\GitHub\Projekt\Implementierung\swp-app"
$jarPath = "$rootDir\target\Bokerfi.jar"
$tempDir = "$rootDir\temp_compile"
$srcFile = "$rootDir\src\main\java\de\unibremen\cs\swp\bokerfi\api\advice\GlobalExceptionHandler.java"

# 1. Kill java if running
Get-Process java -ErrorAction SilentlyContinue | Stop-Process -Force
Start-Sleep -Seconds 2

# 2. Extract JAR
if (Test-Path $tempDir) { Remove-Item -Recurse -Force $tempDir }
New-Item -ItemType Directory -Force $tempDir | Out-Null
Set-Location $tempDir
& "$jdkBin\jar.exe" xf "$jarPath"

# 3. Modify GlobalExceptionHandler.java
$content = Get-Content $srcFile -Raw
# Find the last closing brace
$lastBraceIndex = $content.LastIndexOf("}")
$newHandler = @"

    @ExceptionHandler(Exception.class)
    public ResponseEntity<String> handleGenericException(Exception ex) {
        System.out.println("CRITICAL EXCEPTION IN CONTROLLER:");
        ex.printStackTrace();
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(ex.getClass().getName() + ": " + ex.getMessage());
    }
}
"@
$newContent = $content.Substring(0, $lastBraceIndex) + $newHandler
$newContent | Set-Content "GlobalExceptionHandler.java"

# 4. Compile
$cp = "BOOT-INF\classes;BOOT-INF\lib\*"
Write-Host "Compiling..."
& "$jdkBin\javac.exe" -d BOOT-INF\classes -cp $cp GlobalExceptionHandler.java

# 5. Pack JAR
Write-Host "Repacking JAR..."
& "$jdkBin\jar.exe" cf0M "$jarPath" .
Write-Host "Done."
Set-Location $rootDir
Remove-Item -Recurse -Force $tempDir
