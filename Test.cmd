@echo off
cd /d "%~dp0"
powershell.exe -NoProfile -File "%~dp0Test-Running.ps1"
set "RESULT=%ERRORLEVEL%"
pause
exit /b %RESULT%
