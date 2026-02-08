@echo off
echo Building Smart Resume Analyzer...

REM Check if Maven is installed
mvn -version >nul 2>&1
if %errorlevel% neq 0 (
    echo Maven is not installed or not in PATH
    echo Please install Maven and try again
    pause
    exit /b 1
)

REM Clean and build the project
echo Cleaning previous build...
mvn clean

echo Building project...
mvn compile

if %errorlevel% equ 0 (
    echo Build successful!
    echo WAR file will be created in target/ directory
    mvn package
) else (
    echo Build failed!
    echo Please check the error messages above
)

pause