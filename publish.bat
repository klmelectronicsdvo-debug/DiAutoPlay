@echo off
cd /d "%~dp0"
echo %~dp0 | findstr /i "\\Temp\\" >nul
if %errorlevel%==0 (
  echo.
  echo STOP: You are running this from inside the ZIP file ^(Temp folder^).
  echo Close this window, right-click DiAutoPlay.zip, choose "Extract All...",
  echo extract to the Desktop, open the extracted folder, then run publish.bat again.
  echo.
  pause
  exit /b 1
)
powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0publish.ps1"
echo.
echo ===== Script finished. Log: %~dp0publish-log.txt =====
pause
