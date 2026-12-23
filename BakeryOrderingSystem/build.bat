@echo off
cd /d "%~dp0"
where mvn >nul 2>nul
if errorlevel 1 (
  echo Maven was not found. Install Apache Maven and add its bin folder to PATH.
  pause
  exit /b 1
)
mvn clean package
if errorlevel 1 pause
