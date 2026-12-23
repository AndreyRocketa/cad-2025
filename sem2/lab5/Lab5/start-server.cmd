@echo off
setlocal
pushd "%~dp0" || exit /b 1
call :ensure_postgres
set "status=%errorlevel%"
if not "%status%"=="0" goto done
"%USERPROFILE%\.jdks\openjdk-17.0.2\bin\java.exe" -jar "server\target\lab5-server-0.0.1-SNAPSHOT.jar" %*
set "status=%errorlevel%"

:done
popd
exit /b %status%

:ensure_postgres
if defined LAB5_DB_URL exit /b 0
set "lab4=%~dp0..\..\lab4\Lab4"
if not exist "%lab4%\.lab4-postgres-home" exit /b 0
if not exist "%lab4%\.postgresql-data\PG_VERSION" exit /b 0
set "postgresHome="
set /p "postgresHome="<"%lab4%\.lab4-postgres-home"
if not defined postgresHome exit /b 0
if not exist "%postgresHome%\bin\pg_ctl.exe" exit /b 0
"%postgresHome%\bin\pg_isready.exe" -h 127.0.0.1 -p 5432 -q
if not errorlevel 1 exit /b 0
"%postgresHome%\bin\pg_ctl.exe" -D "%lab4%\.postgresql-data" -l "%TEMP%\lab5-postgresql.log" -w start
exit /b %errorlevel%

