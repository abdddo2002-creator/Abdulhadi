$ErrorActionPreference = "Stop"
$baseUrl = "http://localhost:8080/api/v1"
$headers = @{ "Content-Type" = "application/json" }

# 1. Login as Admin
$email = "admin@test.de"
$password = "password"
$loginBody = @{ email = $email; password = $password } | ConvertTo-Json
$token = (Invoke-RestMethod -Uri "$baseUrl/auth/login" -Method Post -Body $loginBody -Headers $headers).token
$headers.Add("Authorization", "Bearer $token")

# 2. Create Asset Type
$atName = "Type" + (Get-Random)
$atBody = @{ name = $atName } | ConvertTo-Json
$at = Invoke-RestMethod -Uri "$baseUrl/assets/types" -Method Post -Body $atBody -Headers $headers
Write-Host "AssetType created: $($at.uuid)"

# 3. Create Location
$locName = "Loc" + (Get-Random)
$locCode = "C" + (Get-Random)
$locBody = @{ name = $locName; code = $locCode } | ConvertTo-Json
$loc = Invoke-RestMethod -Uri "$baseUrl/locations" -Method Post -Body $locBody -Headers $headers
Write-Host "Location created: $($loc.uuid)"

# 4. Create Asset
$assetName = "Asset" + (Get-Random)
$invNum = "INV" + (Get-Random)
$assetBody = @{
    name = $assetName
    inventoryNumber = $invNum
    assetTypeUuid = $at.uuid
    locationUuid = $loc.uuid
    purchaseDate = "2023-01-01"
} | ConvertTo-Json
$asset = Invoke-RestMethod -Uri "$baseUrl/assets" -Method Post -Body $assetBody -Headers $headers
Write-Host "Asset created: $($asset.uuid)"

# 5. Update Asset
# We update the name, keeping location same / not sending it?
# The failure happens when returning the response.
$updateBody = @{
    name = $assetName + "_Updated"
    locationUuid = $loc.uuid # Sending valid location UUID
} | ConvertTo-Json

Write-Host "Updating Asset..."
try {
    $updatedAsset = Invoke-RestMethod -Uri "$baseUrl/assets/$($asset.uuid)" -Method Put -Body $updateBody -Headers $headers
    Write-Host "Update Success. Checking Location in response..."
    if ($updatedAsset.location) {
        Write-Host "Location is present: $($updatedAsset.location | ConvertTo-Json)" -ForegroundColor Green
    } else {
        Write-Host "FAILURE: Location is NULL in response!" -ForegroundColor Red
    }
} catch {
    Write-Host "Update Failed: $_"
    write-host $_.Exception.Response.data
    exit 1
}
