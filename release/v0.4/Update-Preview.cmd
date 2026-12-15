@echo off
setlocal EnableExtensions
set "ADB=%ANDROID_HOME%\platform-tools\adb.exe"
if not exist "%ADB%" set "ADB=adb.exe"
set "DEVICE=emulator-5554"
if /i "%~1"=="test" set "DEVICE=emulator-5562"
set "APK=%~dp0DebugCity-v0.4-preview.apk"
if not exist "%APK%" goto error
"%ADB%" -s %DEVICE% shell pm path city.debug.demo.preview | findstr /b /c:"package:" >nul
if errorlevel 1 goto missing
echo Updating Debug City preview on %DEVICE% and keeping its save...
"%ADB%" -s %DEVICE% install -r "%APK%"
if errorlevel 1 goto error
"%ADB%" -s %DEVICE% shell sleep 1
"%ADB%" -s %DEVICE% shell am start -W -n city.debug.demo.preview/city.debug.demo.MainActivity
if errorlevel 1 goto error
exit /b 0
:missing
echo Existing preview not found on %DEVICE%. Nothing was installed.
pause
exit /b 1
:error
echo Could not update or start Debug City. Do not uninstall your existing preview.
pause
exit /b 1
