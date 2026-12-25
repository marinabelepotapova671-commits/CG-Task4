@echo off
setlocal
cd /d "%~dp0"
"runtime\bin\java.exe" --module-path "lib" -m com.cgvsu/com.cgvsu.Main
if errorlevel 1 pause
