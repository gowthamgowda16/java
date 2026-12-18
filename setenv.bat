@echo off
REM ============================================================
REM  Tomcat setenv.bat for Contact Management System
REM  Place this file in: <tomcat-root>\bin\setenv.bat
REM
REM  This tells the running Tomcat where to find/write the
REM  project's data files (users.json, contacts.json) so they
REM  stay inside the VS Code project folder and not in a random
REM  system directory.
REM
REM  IMPORTANT: Replace the path below with the ACTUAL absolute
REM  path to the "data" folder inside your project on this machine.
REM ============================================================

set "CMS_DATA_DIR=D:\ContactManagementSystem\ContactManagementSystem\data"
set "CATALINA_OPTS=-Dcms.data.dir=%CMS_DATA_DIR%"

echo [Tomcat] cms.data.dir set to: %CMS_DATA_DIR%
