@echo off
cd /d "%~dp0"
powershell.exe -NoProfile -File "%~dp0BUILD_APK.ps1"
pause
