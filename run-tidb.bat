@echo off
setlocal
cd /d "%~dp0"
powershell.exe -NoLogo -NoProfile -ExecutionPolicy Bypass -File "%~dp0scripts\run-tidb.ps1"
echo.
echo The application launcher has ended. Review any messages above.
pause
endlocal
