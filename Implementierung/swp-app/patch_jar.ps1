Add-Type -AssemblyName System.IO.Compression.FileSystem
$jarPath = "target/Bokerfi.jar"
$classPath = "target/classes/de/unibremen/cs/swp/bokerfi/api/controller/AssetController.class"
$entryName = "BOOT-INF/classes/de/unibremen/cs/swp/bokerfi/api/controller/AssetController.class"
$fullPath = Join-Path $PWD $jarPath
$fullClassPath = Join-Path $PWD $classPath

try {
    Write-Host "Opening JAR: $fullPath"
    $zip = [System.IO.Compression.ZipFile]::Open($fullPath, "Update")
    
    $entry = $zip.GetEntry($entryName)
    if ($entry) {
        Write-Host "Deleting existing entry: $entryName"
        $entry.Delete()
    }
    else {
        Write-Host "Entry not found (maybe already deleted): $entryName"
    }
    
    Write-Host "Creating new entry..."
    $newEntry = $zip.CreateEntry($entryName)
    
    Write-Host "Copying content from: $fullClassPath"
    $entryStream = $newEntry.Open()
    $fileStream = [System.IO.File]::OpenRead($fullClassPath)
    $fileStream.CopyTo($entryStream)
    
    $fileStream.Dispose()
    $entryStream.Dispose()
    
    $zip.Dispose()
    Write-Host "Patched Bokerfi.jar successfully"
}
catch {
    Write-Error "Failed to patch JAR: $_"
    exit 1
}
