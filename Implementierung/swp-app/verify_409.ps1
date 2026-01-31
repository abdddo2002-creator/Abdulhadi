$ErrorActionPreference = "Stop"
$baseUrl = "http://localhost:8080/api/v1"
$headers = @{ "Content-Type" = "application/json" }

# Login
$email = "admin@test.de"
$password = "password"
$loginBody = @{ email = $email; password = $password } | ConvertTo-Json
$token = (Invoke-RestMethod -Uri "$baseUrl/auth/login" -Method Post -Body $loginBody -Headers $headers).token
$headers.Add("Authorization", "Bearer $token")

function Test-Conflict {
    param($resource, $name1, $name2, $bodyGen)
    
    Write-Host "Testing Conflict for $resource..." -NoNewline
    
    # Create 1
    $b1 = & $bodyGen $name1
    $r1 = Invoke-RestMethod -Uri "$baseUrl/$resource" -Method Post -Body ($b1 | ConvertTo-Json) -Headers $headers
    
    # Create 2
    $b2 = & $bodyGen $name2
    $r2 = Invoke-RestMethod -Uri "$baseUrl/$resource" -Method Post -Body ($b2 | ConvertTo-Json) -Headers $headers
    
    # Update 2 to 1's name
    $uBody = & $bodyGen $name1
    try {
        Invoke-RestMethod -Uri "$baseUrl/$resource/$($r2.uuid)" -Method Put -Body ($uBody | ConvertTo-Json) -Headers $headers
        Write-Host " FAILED! Expected 409 but success." -ForegroundColor Red
    }
    catch {
        if ($_.Exception.Response.StatusCode -eq [System.Net.HttpStatusCode]::Conflict) {
            Write-Host " SUCCESS (409 Received)" -ForegroundColor Green
        }
        else {
            Write-Host " FAILED! Status: $($_.Exception.Response.StatusCode)" -ForegroundColor Red
        }
    }
}

# AssetType
Test-Conflict "assets/types" "AT_A_$(Get-Random)" "AT_B_$(Get-Random)" { param($n) @{ name = $n } }

# Location
Test-Conflict "locations" "Loc_A_$(Get-Random)" "Loc_B_$(Get-Random)" { param($n) @{ name = $n; code = "C_$(Get-Random)" } }

# User (Update email)
# Note: User endpoint is /users
# Create User via /users (assuming admin)
# Body usually { email, password, role, ... }
Write-Host "Testing User Email Conflict..." -NoNewline
$email1 = "u1_$(Get-Random)@test.com"
$email2 = "u2_$(Get-Random)@test.com"
$uBody1 = @{ email = $email1; password = "pw"; role = "EMPLOYEE"; firstName = "F"; lastName = "L" } | ConvertTo-Json
$u1 = Invoke-RestMethod -Uri "$baseUrl/users" -Method Post -Body $uBody1 -Headers $headers

$uBody2 = @{ email = $email2; password = "pw"; role = "EMPLOYEE"; firstName = "F"; lastName = "L" } | ConvertTo-Json
$u2 = Invoke-RestMethod -Uri "$baseUrl/users" -Method Post -Body $uBody2 -Headers $headers

$updateBody = @{ email = $email1 } | ConvertTo-Json
try {
    Invoke-RestMethod -Uri "$baseUrl/users/$($u2.uuid)" -Method Put -Body $updateBody -Headers $headers
    Write-Host " FAILED! Expected 409 but success." -ForegroundColor Red
}
catch {
    if ($_.Exception.Response.StatusCode -eq [System.Net.HttpStatusCode]::Conflict) {
        Write-Host " SUCCESS (409 Received)" -ForegroundColor Green
    }
    else {
        Write-Host " FAILED! Status: $($_.Exception.Response.StatusCode)" -ForegroundColor Red
    }
}
