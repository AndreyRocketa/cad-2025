@echo off
setlocal
pushd "%~dp0" || exit /b 1
call :launch
set "exitCode=%errorlevel%"
popd
exit /b %exitCode%

:launch
if not exist ".lab4-postgres-home" goto run_app
set "postgresHome="
set /p "postgresHome="<".lab4-postgres-home"
if not defined postgresHome exit /b 1
set "pgCtl=%postgresHome%\bin\pg_ctl.exe"
"%pgCtl%" -D ".postgresql-data" status >nul
if errorlevel 1 (
    "%pgCtl%" -D ".postgresql-data" -l ".postgresql-data\server.log" -w start || exit /b 1
)

:run_app
java -jar "target\lab4-0.0.1-SNAPSHOT.jar"
exit /b %errorlevel%
