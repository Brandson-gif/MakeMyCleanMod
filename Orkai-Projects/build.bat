@echo off
echo === Building OrkaiClient ===
call mvn clean package -DskipTests
if %errorlevel% neq 0 (
    echo Build FAILED
    exit /b %errorlevel%
)
echo Build OK
dir /b target\OrkaiClient*.jar
exit /b 0