$ErrorActionPreference = "Stop"
$baseUrl = "http://localhost:8080/api/v1"
$headers = @{ "Content-Type" = "application/json" }

# Credentials found in DataInitializer
$email = "admin@test.de"
$password = "password"

# 1. Login
$loginBody = @{
    email = $email
    password = $password
} | ConvertTo-Json

Write-Host "Logging in as $email..."
try {
    $loginResponse = Invoke-RestMethod -Uri "$baseUrl/auth/login" -Method Post -Body $loginBody -Headers $headers
    $token = $loginResponse.token
    Write-Host "Token received (Starts with: $($token.Substring(0, 10))...)"
} catch {
    Write-Host "Login failed: $_"
    exit 1
}

# 2. Get Me
$headers.Add("Authorization", "Bearer $token")
Write-Host "Getting Current User..."
try {
    $meResponse = Invoke-RestMethod -Uri "$baseUrl/auth/me" -Method Get -Headers $headers
    Write-Host "Response Body:"
    $meResponse | ConvertTo-Json -Depth 5
    
    if (-not $meResponse.userRoles -or $meResponse.userRoles.Count -eq 0) {
        Write-Host "FAILURE: userRoles is empty!" -ForegroundColor Red
    } else {
        Write-Host "SUCCESS: userRoles: $($meResponse.userRoles -join ', ')" -ForegroundColor Green
    }
} catch {
    Write-Host "Get Me failed: $_"
    exit 1
}
