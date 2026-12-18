@echo off
setlocal
echo ========================================================
echo  Starting Apache Tomcat 10.1.59 for ContactManagementSystem
echo ========================================================
set "CATALINA_HOME=C:\Tomcat\apache-tomcat-10.1.59"
set "CATALINA_BASE=C:\Tomcat\apache-tomcat-10.1.59"
set "JAVA_HOME=C:\Program Files\Eclipse Adoptium\jdk-21.0.12.101-hotspot"
set "JRE_HOME=C:\Program Files\Eclipse Adoptium\jdk-21.0.12.101-hotspot"
set "PATH=C:\Windows\System32;C:\Windows;C:\Windows\System32\Wbem;C:\Windows\System32\WindowsPowerShell\v1.0;C:\Tomcat\apache-tomcat-10.1.59\bin;%PATH%"

echo URL: http://localhost:8080/ContactManagementSystem/
echo Press Ctrl+C to stop Tomcat.
echo.
call "%CATALINA_HOME%\bin\catalina.bat" run
