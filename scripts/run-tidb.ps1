$ErrorActionPreference = 'Stop'
$projectRoot = Split-Path -Parent $PSScriptRoot
$settingsPath = Join-Path $projectRoot '.local-tidb-settings.xml'
$defaultJdbcUrl = 'jdbc:mysql://gateway01.ap-southeast-1.prod.aws.tidbcloud.com:4000/feedback_system?sslMode=VERIFY_IDENTITY'

function Read-SecretValue([string]$Prompt) {
    $secure = Read-Host $Prompt -AsSecureString
    if ($secure.Length -lt 1) { throw 'A required password was left blank.' }
    return $secure
}

function Convert-SecureStringToPlainText([Security.SecureString]$Value) {
    $pointer = [Runtime.InteropServices.Marshal]::SecureStringToBSTR($Value)
    try { return [Runtime.InteropServices.Marshal]::PtrToStringBSTR($pointer) }
    finally { [Runtime.InteropServices.Marshal]::ZeroFreeBSTR($pointer) }
}

function Read-Settings {
    Write-Host 'First-time setup: enter your TiDB and staff account settings.' -ForegroundColor Cyan
    Write-Host 'Passwords are saved encrypted for this Windows account only.'
    $jdbcUrl = Read-Host "TiDB JDBC URL [$defaultJdbcUrl]"
    if ([string]::IsNullOrWhiteSpace($jdbcUrl)) { $jdbcUrl = $defaultJdbcUrl }
    if (-not $jdbcUrl.StartsWith('jdbc:mysql://')) { throw 'The database URL must start with jdbc:mysql://.' }

    $dbUsername = Read-Host 'TiDB username'
    if ([string]::IsNullOrWhiteSpace($dbUsername)) { throw 'TiDB username is required.' }
    $dbPassword = Read-SecretValue 'TiDB password'

    $adminEmail = Read-Host 'Administrator email [demo.admin@example.test]'
    if ([string]::IsNullOrWhiteSpace($adminEmail)) { $adminEmail = 'demo.admin@example.test' }
    $adminPassword = Read-SecretValue 'Administrator password'
    $deanEmail = Read-Host 'Dean email [demo.dean@example.test]'
    if ([string]::IsNullOrWhiteSpace($deanEmail)) { $deanEmail = 'demo.dean@example.test' }
    $deanPassword = Read-SecretValue 'Dean password'

    [pscustomobject]@{
        JdbcUrl = $jdbcUrl
        DbUsername = $dbUsername
        DbPassword = $dbPassword
        AdminEmail = $adminEmail
        AdminPassword = $adminPassword
        DeanEmail = $deanEmail
        DeanPassword = $deanPassword
    } | Export-Clixml -LiteralPath $settingsPath
    Write-Host "Saved encrypted local settings: $settingsPath" -ForegroundColor Green
}

try {
    if (-not (Get-Command java -ErrorAction SilentlyContinue)) { throw 'Java was not found. Install Java 17 or newer, then try again.' }
    if (-not (Get-Command mvn -ErrorAction SilentlyContinue)) { throw 'Maven was not found. Install Maven 3.9 or newer, then try again.' }

    $javaVersion = (& java -version 2>&1 | Select-Object -First 1) -join ''
    Write-Host "Using $javaVersion"

    if (Test-Path -LiteralPath $settingsPath) {
        $settings = Import-Clixml -LiteralPath $settingsPath
    } else {
        Read-Settings
        $settings = Import-Clixml -LiteralPath $settingsPath
    }

    $env:SPRING_PROFILES_ACTIVE = 'mysql'
    $env:FEEDBACK_MYSQL_URL = [string]$settings.JdbcUrl
    $env:FEEDBACK_MYSQL_USERNAME = [string]$settings.DbUsername
    $env:FEEDBACK_MYSQL_PASSWORD = Convert-SecureStringToPlainText $settings.DbPassword
    $env:FEEDBACK_ADMIN_EMAIL = [string]$settings.AdminEmail
    $env:FEEDBACK_ADMIN_PASSWORD = Convert-SecureStringToPlainText $settings.AdminPassword
    $env:FEEDBACK_DEAN_EMAIL = [string]$settings.DeanEmail
    $env:FEEDBACK_DEAN_PASSWORD = Convert-SecureStringToPlainText $settings.DeanPassword
    $env:FEEDBACK_DEMO_LOGIN_HINT = 'false'

    $port = 8081
    $listener = [Net.Sockets.TcpListener]::new([Net.IPAddress]::Loopback, $port)
    try {
        $listener.Start()
        $listener.Stop()
    } catch {
        $listener.Stop()
        throw "Port $port is already in use. Stop the other app window first, then run this launcher again."
    }

    Write-Host ''
    Write-Host 'Starting the app with the online TiDB database...' -ForegroundColor Cyan
    Write-Host 'The app creates missing staff accounts on first run; it does not change existing accounts.'
    Write-Host 'Keep this window open while using the app. Press Ctrl+C here to stop it.'

    $browserJob = Start-Job -ArgumentList $port -ScriptBlock {
        param($waitPort)
        $deadline = (Get-Date).AddSeconds(90)
        while ((Get-Date) -lt $deadline) {
            $client = [Net.Sockets.TcpClient]::new()
            try {
                $connection = $client.BeginConnect('127.0.0.1', $waitPort, $null, $null)
                if ($connection.AsyncWaitHandle.WaitOne(500) -and $client.Connected) {
                    $client.EndConnect($connection)
                    Start-Process "http://localhost:$waitPort"
                    break
                }
            } catch { }
            finally { $client.Dispose() }
            Start-Sleep -Milliseconds 500
        }
    }

    Push-Location $projectRoot
    try { & mvn spring-boot:run }
    finally {
        Pop-Location
        Stop-Job $browserJob -ErrorAction SilentlyContinue
        Remove-Job $browserJob -Force -ErrorAction SilentlyContinue
    }
    if ($LASTEXITCODE -ne 0) { throw 'The app stopped with an error. Read the first ERROR or Caused by line above.' }
} catch {
    Write-Host ''
    Write-Host $_.Exception.Message -ForegroundColor Red
    exit 1
} finally {
    Remove-Item Env:FEEDBACK_MYSQL_PASSWORD -ErrorAction SilentlyContinue
    Remove-Item Env:FEEDBACK_ADMIN_PASSWORD -ErrorAction SilentlyContinue
    Remove-Item Env:FEEDBACK_DEAN_PASSWORD -ErrorAction SilentlyContinue
}
