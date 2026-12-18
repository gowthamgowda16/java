@echo off
setlocal
set "PROJECT_DIR=%~dp0"
set "PROJECT_DIR=%PROJECT_DIR:~0,-1%"
set "TOMCAT_DIR=C:\Tomcat\apache-tomcat-10.1.59"
set "PATH=C:\Windows\System32;C:\Windows;C:\Windows\System32\Wbem;C:\Windows\System32\WindowsPowerShell\v1.0;C:\Tomcat\apache-tomcat-10.1.59\bin;%PATH%"

echo ========================================================
echo  Building Contact Management System WAR & Deploying
echo ========================================================

cd /d "%PROJECT_DIR%"
call mvn clean package
if %ERRORLEVEL% neq 0 (
    echo [ERROR] Maven build failed.
    exit /b %ERRORLEVEL%
)

echo [1/2] Copying setenv.bat to Tomcat bin...
copy /Y "%PROJECT_DIR%\setenv.bat" "%TOMCAT_DIR%\bin\setenv.bat"

echo [2/2] Copying WAR to Tomcat webapps...
copy /Y "%PROJECT_DIR%\target\ContactManagementSystem.war" "%TOMCAT_DIR%\webapps\ContactManagementSystem.war"

echo ========================================================
echo  Deployment complete!
echo  Access at: http://localhost:8080/ContactManagementSystem/
echo ========================================================
