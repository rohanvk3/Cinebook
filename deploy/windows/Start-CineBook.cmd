@echo off
setlocal
cd /d "%~dp0..\.." || exit /b 1
if not exist "backend\mvnw.cmd" goto missing
if not exist "frontend\package.json" goto missing
rem Local to this process and its children. No permanent environment changes.
for %%V in (SPRING_APPLICATION_JSON SPRING_DATASOURCE_PASSWORD SPRING_DATASOURCE_HIKARI_JDBC_URL SPRING_DATASOURCE_HIKARI_DRIVER_CLASS_NAME SPRING_DATASOURCE_HIKARI_USERNAME SPRING_DATASOURCE_HIKARI_PASSWORD DB_PASSWORD) do set "%%V="
set "CINEBOOK_DB=cinebook_v2"
set "DB_URL=jdbc:postgresql://localhost:5432/%CINEBOOK_DB%"
set "DB_USER=postgres"
set "SPRING_DATASOURCE_URL=%DB_URL%"
set "SPRING_DATASOURCE_USERNAME=%DB_USER%"
set "SPRING_DATASOURCE_DRIVER_CLASS_NAME=org.postgresql.Driver"
echo CineBook - PostgreSQL on localhost:5432, user postgres
echo Please create %CINEBOOK_DB% in pgAdmin before the first launch.
where java >nul 2>&1 || (echo Install JDK 17 and add java to PATH. & pause & exit /b 1)
where npm.cmd >nul 2>&1 || (echo Install Node.js 22.14+ or 24 LTS. & pause & exit /b 1)
pushd frontend
if not exist node_modules\.bin\next.cmd call npm.cmd ci
if not exist node_modules\.bin\next.cmd (echo npm install failed. & pause & exit /b 1)
start "CineBook UI" cmd.exe /k "npm.cmd run dev"
popd
cd backend
echo Open http://localhost:3000 when the backend prints Started CineBook.
echo Stop both windows using Ctrl+C when finished.
powershell.exe -NoProfile -Command "if (-not $env:DB_PASSWORD) { $pw = Read-Host 'PostgreSQL password' -AsSecureString; $env:DB_PASSWORD = [System.Net.NetworkCredential]::new('', $pw).Password }; $env:SPRING_DATASOURCE_PASSWORD = $env:DB_PASSWORD; & .\mvnw.cmd spring-boot:run '-Dspring-boot.run.arguments=--spring.datasource.url=%DB_URL% --spring.datasource.username=%DB_USER% --spring.datasource.driver-class-name=org.postgresql.Driver'; exit $LASTEXITCODE"
pause
exit /b
:missing
echo Could not locate the frontend and backend. Run this file from deploy\windows in the full CineBook project.
pause
exit /b 1
