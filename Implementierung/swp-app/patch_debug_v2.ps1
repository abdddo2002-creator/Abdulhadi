$ErrorActionPreference = "Stop"
$jdkBin = "C:\Program Files\Java\jdk-25.0.2\bin"
$rootDir = "C:\Users\abddo\Documents\GitHub\Projekt\Implementierung\swp-app"
$jarPath = "$rootDir\target\Bokerfi.jar"
$tempDir = "$rootDir\temp_compile"
$srcFile = "$rootDir\src\main\java\de\unibremen\cs\swp\bokerfi\api\advice\GlobalExceptionHandler.java"

# 1. Kill java
Get-Process java -ErrorAction SilentlyContinue | Stop-Process -Force
Start-Sleep -Seconds 2

# 2. Extract JAR
if (Test-Path $tempDir) { Remove-Item -Recurse -Force $tempDir }
New-Item -ItemType Directory -Force $tempDir | Out-Null
Set-Location $tempDir
& "$jdkBin\jar.exe" xf "$jarPath"

# 3. Read content
$content = Get-Content $srcFile -Raw

# 4. Replace handleBokerfiException with debug version
# We match everything from @ExceptionHandler(BokerfiException.class) down to the matching brace of the method.
# Since simple regex might fail on nested braces, we'll replace the *start* of the method and insert a try-catch block wrapping the logic?
# Actually simpler: Replace the specific logic lines.
# Logic start: "final BokerfiErrorResponseBody errorResponse = new BokerfiErrorResponseBody(ex.getBokerfiErrorCode());"
# We inject logging before that.

$newLogic = @"
    @ExceptionHandler(BokerfiException.class)
    public ResponseEntity<BokerfiErrorResponseBody> handleBokerfiException(
            final BokerfiException ex) {
        System.out.println("GlobalExceptionHandler: Caught BokerfiException " + ex.getBokerfiErrorCode());
        try {
            final BokerfiErrorResponseBody errorResponse = new BokerfiErrorResponseBody(ex.getBokerfiErrorCode());

            BokerfiErrorCode errorCode = ex.getBokerfiErrorCode();

            if (errorCode == BokerfiErrorCode.VERSION_CONFLICT
                    || errorCode == BokerfiErrorCode.EMAIL_ALREADY_EXISTS
                    || errorCode == BokerfiErrorCode.LOCATION_ALREADY_EXISTS
                    || errorCode == BokerfiErrorCode.ASSET_ALREADY_EXISTS
                    || errorCode == BokerfiErrorCode.ASSET_TYPE_ALREADY_EXISTS
                    || errorCode == BokerfiErrorCode.STATUS_CONFLICT
                    || errorCode == BokerfiErrorCode.RESERVATION_CONFLICT) {
                System.out.println("Returning 409 CONFLICT");
                return ResponseEntity.status(HttpStatus.CONFLICT).body(errorResponse); // 409
            } else if (errorCode == BokerfiErrorCode.ENTITY_DOES_NOT_EXIST
                    || errorCode == BokerfiErrorCode.PERSON_NOT_FOUND) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse); // 404
            } else if (errorCode == BokerfiErrorCode.ACCESS_DENIED) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(errorResponse); // 403
            } else if (errorCode == BokerfiErrorCode.LOGIN_FAILED) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(errorResponse); // 401
            }

            return ResponseEntity.badRequest().body(errorResponse);
        } catch (Throwable t) {
            System.out.println("GlobalExceptionHandler CRASHED:");
            t.printStackTrace();
            throw t;
        }
    }
"@

# We need to construct the file content carefully.
# I will use a placeholder or known substrings to locate the method.
# Original starts with:
#     @ExceptionHandler(BokerfiException.class)
#     public ResponseEntity<BokerfiErrorResponseBody> handleBokerfiException(
#             final BokerfiException ex) {

# I will assume the file formatting matches.
$pattern = '(?s)@ExceptionHandler\(BokerfiException\.class\).*?return ResponseEntity\.badRequest\(\)\.body\(errorResponse\);\s+}'
$newContent = $content -replace $pattern, $newLogic

# Also append the Generic Handler at the end as backup
$lastBraceIndex = $newContent.LastIndexOf("}")
$genericHandler = @"

    @ExceptionHandler(Exception.class)
    public ResponseEntity<String> handleGenericException(Exception ex) {
        System.out.println("CRITICAL EXCEPTION IN CONTROLLER (Generic):");
        ex.printStackTrace();
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(ex.getClass().getName() + ": " + ex.getMessage());
    }
}
"@
$finalContent = $newContent.Substring(0, $lastBraceIndex) + $genericHandler
$finalContent | Set-Content "GlobalExceptionHandler.java"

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
