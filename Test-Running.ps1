param([ValidateRange(1,65535)][int]$Port = 8080)
$ErrorActionPreference = 'Stop'
$base = "http://127.0.0.1:$Port"
$passed = 0
function Assert-Check([bool]$Condition, [string]$Name) {
    if (-not $Condition) { throw "FAIL: $Name" }
    $script:passed++
    Write-Host "PASS: $Name" -ForegroundColor Green
}
function Send-Api([string]$Operation, [hashtable]$Data = @{}, [string]$Token = '') {
    $headers = @{}
    if ($Token) { $headers['Authorization'] = "Bearer $Token" }
    Invoke-RestMethod -Uri "$base/api/$Operation" -Method Post -ContentType 'application/json' -Headers $headers -Body ($Data | ConvertTo-Json -Compress) -TimeoutSec 20
}
function Expect-Status([int]$Status, [scriptblock]$Action, [string]$Name) {
    try { $null = & $Action }
    catch {
        $response = $_.Exception.Response
        if ($null -ne $response -and [int]$response.StatusCode -eq $Status) { Assert-Check $true $Name; return }
        throw
    }
    throw "FAIL: $Name (expected HTTP $Status)"
}
try {
    foreach ($path in @('/login','/dashboard','/subscriptions','/optimization','/renewals','/budgets','/requests','/people','/activity','/app.js','/style.css')) {
        $response = Invoke-WebRequest -UseBasicParsing -Uri "$base$path" -TimeoutSec 20
        Assert-Check ($response.StatusCode -eq 200) "GET $path"
    }
    Expect-Status 401 { Send-Api 'state' } 'Authentication required'
    Expect-Status 401 { Send-Api 'login' @{role='Admin';email='admin@demo.in';password='invalid-password'} } 'Wrong password rejected'
    $tokens = @{}
    $states = @{}
    foreach ($role in @('Admin','Finance','Manager','Employee')) {
        $login = Send-Api 'login' @{role=$role;email=($role.ToLowerInvariant()+'@demo.in');password='Glass@123'}
        Assert-Check ([bool]$login.token) "$role login"
        $tokens[$role] = $login.token
        $state = Send-Api 'state' @{} $login.token
        Assert-Check ($state.user.role -ceq $role) "$role authenticated state"
        $states[$role] = $state
    }
    $manager = $states['Manager']
    Assert-Check (@($manager.apps | Where-Object { $_.dept -ne $manager.user.dept }).Count -eq 0) 'Manager department scope'
    $employee = $states['Employee']
    Assert-Check (@($employee.seats | Where-Object { $_.person -ne $employee.user.id }).Count -eq 0) 'Employee licence scope'
    Assert-Check (@($employee.apps | Where-Object { $_.PSObject.Properties.Name -contains 'price' }).Count -eq 0) 'Employee cannot see contract prices'
    Expect-Status 403 { Send-Api 'budget' @{id='1';budget='999999'} $tokens['Employee'] } 'Employee cannot change budgets'
    Write-Host "$passed checks passed. No subscription, approval, or budget records were edited." -ForegroundColor Green
    Write-Host 'For a separate write/rollback integration test, follow README.md.'
    exit 0
} catch {
    Write-Host $_.Exception.Message -ForegroundColor Red
    Write-Host "$passed checks passed before failure."
    exit 1
}
