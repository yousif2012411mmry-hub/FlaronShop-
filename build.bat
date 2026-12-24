@echo off
mvn clean package
if errorlevel 1 exit /b 1
