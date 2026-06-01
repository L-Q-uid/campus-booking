$ErrorActionPreference = "Stop"

$projectRoot = Split-Path -Parent $PSScriptRoot

Push-Location $projectRoot
try {
    & ".\mvnw.cmd" test
    if ($LASTEXITCODE -ne 0) {
        throw "Tests failed."
    }
}
finally {
    Pop-Location
}
