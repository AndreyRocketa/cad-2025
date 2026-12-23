$ErrorActionPreference = 'Stop'
Push-Location $PSScriptRoot
try {
    if (Test-Path '.lab4-postgres-home') {
        $postgresHome = (Get-Content '.lab4-postgres-home' -Raw).Trim()
        $data = Join-Path $PSScriptRoot '.postgresql-data'
        $pgCtl = Join-Path $postgresHome 'bin\pg_ctl.exe'
        & $pgCtl -D $data status | Out-Null
        if ($LASTEXITCODE -ne 0) {
            & $pgCtl -D $data -l (Join-Path $data 'server.log') -w start
            if ($LASTEXITCODE -ne 0) { throw 'PostgreSQL could not start.' }
        }
    }

    & java -jar 'target/lab4-0.0.1-SNAPSHOT.jar'
    if ($LASTEXITCODE -ne 0) { throw 'Lab4 could not start.' }
} finally {
    Pop-Location
}
