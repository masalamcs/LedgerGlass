@echo off
setlocal
cd /d "%~dp0"
docker info >nul 2>&1
if errorlevel 1 (
 echo Start Docker Desktop in Linux container mode, then retry.
 echo For a native JDK 21 + Maven + MySQL installation see README.md.
 pause
 exit /b 1
)
if not exist .env (
 powershell.exe -NoProfile -Command "Set-Content -LiteralPath .env -Encoding ASCII -Value @(('DB_PASSWORD='+[guid]::NewGuid().ToString('N')),('ROOT_PASSWORD='+[guid]::NewGuid().ToString('N')))"
 if errorlevel 1 exit /b 1
)
if not exist import mkdir import
set "IMPORT_FILE="
if exist import\local-snapshot.json set "IMPORT_FILE=/data/local-snapshot.json"
docker compose up --build -d
if errorlevel 1 goto failed
echo Waiting for the Java application...
powershell.exe -NoProfile -Command "for($i=0; $i -lt 90; $i++){try{if((Invoke-WebRequest -UseBasicParsing -TimeoutSec 2 http://127.0.0.1:8080/login).StatusCode -eq 200){exit 0}}catch{}; Start-Sleep 2};exit 1"
if errorlevel 1 goto failed
start "" "http://127.0.0.1:8080/login"
exit /b 0
:failed
docker compose logs --tail=50
echo Startup failed. Check Docker Desktop and the output above.
pause
exit /b 1
