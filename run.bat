@echo off
echo ========================================
echo   Contact Management System
echo ========================================

REM --- Set path to your MySQL connector jar ---
set JAR=mysql-connector-j-9.6.0.jar

REM Check jar exists
if not exist "%JAR%" (
    echo ERROR: %JAR% not found in this folder.
    echo Download from: https://dev.mysql.com/downloads/connector/j/
    pause
    exit /b
)

echo Compiling...
javac -cp ".;%JAR%" ContactApp.java

if %errorlevel% neq 0 (
    echo Compilation failed!
    pause
    exit /b
)

echo Launching...
java -cp ".;%JAR%" ContactApp
pause
