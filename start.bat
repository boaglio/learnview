@echo off
rem Starts LearnView (MongoDB + API + web app) with Docker and opens it in the
rem browser as soon as it answers. Docker Compose runs in this window, showing
rem the logs: press Ctrl+C to stop everything (questions and tests are kept).

setlocal
cd /d "%~dp0"

set "APP_URL=http://localhost:8080"
set "HEALTH_URL=http://localhost:9000/actuator/health"

rem started again by itself, minimized, to open the browser once the app answers
if "%~1"=="__open_when_ready" goto open_when_ready

where docker >nul 2>nul
if errorlevel 1 (
    echo ERROR: Docker is not installed: https://docs.docker.com/desktop/setup/install/windows-install/
    goto fail
)
docker info >nul 2>nul
if errorlevel 1 (
    echo ERROR: Docker is not running. Start Docker Desktop and try again.
    goto fail
)

start "LearnView - waiting to open the browser" /min cmd /c ""%~f0" __open_when_ready"

echo Starting LearnView (the first run builds the images and takes a few minutes)...
echo The browser opens at %APP_URL% when it is ready. Press Ctrl+C to stop.
docker compose up --build
if errorlevel 1 goto fail
exit /b 0

:open_when_ready
rem gives up after 20 minutes (600 tries of 2 seconds), e.g. when the build failed
set /a tries=0
:wait
curl.exe -fs -o nul --max-time 3 "%HEALTH_URL%" >nul 2>nul
if not errorlevel 1 (
    curl.exe -fs -o nul --max-time 3 "%APP_URL%" >nul 2>nul
    if not errorlevel 1 goto ready
)
set /a tries+=1
if %tries% geq 600 exit /b 1
timeout /t 2 /nobreak >nul
goto wait
:ready
start "" "%APP_URL%"
exit /b 0

:fail
pause
exit /b 1
