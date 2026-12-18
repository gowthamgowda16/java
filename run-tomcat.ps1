# Run Tomcat for Contact Management System
$env:CATALINA_HOME = "C:\Tomcat\apache-tomcat-10.1.59"
$env:CATALINA_BASE = "C:\Tomcat\apache-tomcat-10.1.59"
$env:JAVA_HOME = "C:\Program Files\Eclipse Adoptium\jdk-21.0.12.101-hotspot"
$env:JRE_HOME = "C:\Program Files\Eclipse Adoptium\jdk-21.0.12.101-hotspot"
$env:PATH = "C:\Windows\System32;C:\Windows;C:\Windows\System32\Wbem;C:\Windows\System32\WindowsPowerShell\v1.0;C:\Tomcat\apache-tomcat-10.1.59\bin;" + $env:PATH

Write-Host "========================================================" -ForegroundColor Cyan
Write-Host " Starting Tomcat on http://localhost:8080/ContactManagementSystem/" -ForegroundColor Green
Write-Host " Press Ctrl+C to stop Tomcat" -ForegroundColor Yellow
Write-Host "========================================================" -ForegroundColor Cyan

& "C:\Tomcat\apache-tomcat-10.1.59\bin\catalina.bat" run
