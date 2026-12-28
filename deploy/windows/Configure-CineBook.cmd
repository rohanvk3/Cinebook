@echo off
setlocal
cd /d "%~dp0"
where java >nul 2>&1 || (echo Install JDK 17 first. & pause & exit /b 1)
java ConfigureCineBook.java
pause
