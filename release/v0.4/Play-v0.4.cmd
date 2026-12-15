@echo off
setlocal EnableExtensions
set "ADB=%ANDROID_HOME%\platform-tools\adb.exe"
set "EMU=%ANDROID_HOME%\emulator\emulator.exe"
if not exist "%ADB%" set "ADB=H:\Android\Sdk\platform-tools\adb.exe"
if not exist "%EMU%" set "EMU=H:\Android\Sdk\emulator\emulator.exe"
if not exist "%ADB%" goto error
if not exist "%~dp0DebugCity-v0.4-preview.apk" goto error
"%ADB%" devices | findstr /b /c:"emulator-5554 " /c:"emulator-5554	" >nul
if not errorlevel 1 goto wait
if not exist "%EMU%" goto error
echo Opening Pixel_9_API_37...
start "" "%EMU%" -avd Pixel_9_API_37 -port 5554
:wait
set /a tries=0 >nul
echo Waiting for Android...
:check
"%ADB%" -s emulator-5554 shell getprop sys.boot_completed 2>nul | findstr /x "1" >nul
if not errorlevel 1 goto ready
set /a tries+=1 >nul
if %tries% GEQ 90 goto error
timeout /t 2 /nobreak >nul
goto check
:ready
"%ADB%" -s emulator-5554 emu avd name | findstr /x "Pixel_9_API_37" >nul
if errorlevel 1 goto error
"%ADB%" -s emulator-5554 shell dumpsys package city.debug.demo.preview | findstr /c:"versionName=0.4" >nul
if not errorlevel 1 goto play
call "%~dp0Update-Preview.cmd"
exit /b %errorlevel%
:play
"%ADB%" -s emulator-5554 shell am start -W -n city.debug.demo.preview/city.debug.demo.MainActivity
if errorlevel 1 goto error
exit /b 0
:error
echo Could not open the expected Pixel_9_API_37 emulator on port 5554.
echo Check the Android SDK and emulator, or drag the preview APK onto the running emulator.
pause
exit /b 1
