Set-Location $PSScriptRoot
$env:NEXORA_DB_URL = "jdbc:mysql://localhost:3306/nexora_swing?useSSL=false&serverTimezone=UTC"
$env:NEXORA_DB_USER = Read-Host "MySQL username (default root)"
if ([string]::IsNullOrWhiteSpace($env:NEXORA_DB_USER)) { $env:NEXORA_DB_USER = "root" }
$secure = Read-Host "MySQL password" -AsSecureString
$ptr = [Runtime.InteropServices.Marshal]::SecureStringToBSTR($secure)
try { $env:NEXORA_DB_PASSWORD = [Runtime.InteropServices.Marshal]::PtrToStringBSTR($ptr) }
finally { [Runtime.InteropServices.Marshal]::ZeroFreeBSTR($ptr) }
try { & .\mvnw.cmd -q compile exec:java }
finally { Remove-Item Env:NEXORA_DB_PASSWORD -ErrorAction SilentlyContinue }
