$ErrorActionPreference = "Stop"

$projectRoot = Split-Path -Parent $PSScriptRoot

Push-Location $projectRoot
try {
    & ".\mvnw.cmd" spring-boot:run
    if ($LASTEXITCODE -ne 0) {
        throw "Application failed to start."
    }
}
finally {
    Pop-Location
}
