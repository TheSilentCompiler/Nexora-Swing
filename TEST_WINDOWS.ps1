Set-Location $PSScriptRoot
$ErrorActionPreference = "Stop"
$classes = Join-Path $PSScriptRoot "out\test-classes"
New-Item -ItemType Directory -Force -Path $classes | Out-Null
$files = @(Get-ChildItem -Path "src\main\java","src\test\java" -Filter "*.java" -Recurse | ForEach-Object { $_.FullName })
& javac -encoding UTF-8 -d $classes $files
if ($LASTEXITCODE -ne 0) { throw "Compilation failed" }
& java -cp $classes swing.SelfTest
if ($LASTEXITCODE -ne 0) { throw "Algorithm test failed" }
& java -cp $classes swing.DashboardViewTest
if ($LASTEXITCODE -ne 0) { throw "Dashboard UI test failed" }
