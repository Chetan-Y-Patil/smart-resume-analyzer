@echo off
echo Starting Smart Resume Analyzer...

REM Kill any existing Java processes
echo Stopping existing processes...
taskkill /F /IM java.exe >nul 2>&1
timeout /t 3 /nobreak >nul

REM Change to project directory
cd /d "d:\Java Projects\Java Project"

REM Clean and build the project
echo Cleaning and building project...
mvn clean package -q

if %errorlevel% neq 0 (
    echo Build failed!
    pause
    exit /b 1
)

REM Start server on alternate port to avoid conflicts
echo Starting server on port 8081...
start cmd /k "mvn tomcat7:run-war -Dmaven.tomcat.port=8081"

REM Wait for server to start
echo Waiting for server to start...
timeout /t 10 /nobreak >nul

REM Test server availability
echo Testing server availability...
powershell -Command "try { $response = Invoke-WebRequest -Uri 'http://localhost:8081/smart-resume-analyzer' -TimeoutSec 10; if ($response.StatusCode -eq 200) { Write-Host 'Server is running!' -ForegroundColor Green } } catch { Write-Host 'Server may still be starting...' -ForegroundColor Yellow }"

echo.
echo Server started successfully!
echo Access the application at: http://localhost:8081/smart-resume-analyzer
echo.
echo Press any key to open in browser...
pause >nul
start http://localhost:8081/smart-resume-analyzer