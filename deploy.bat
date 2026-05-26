@echo off
echo ==============================================
echo   Cafeteria System Custom Deploy Script
echo ==============================================

echo [1] Building project using Ant...
call "C:\Program Files\NetBeans-25\netbeans\extide\ant\bin\ant.bat" clean dist

if %ERRORLEVEL% NEQ 0 (
    echo.
    echo BUILD FAILED! Please check the output above for Java errors.
    pause
    exit /b %ERRORLEVEL%
)

echo.
echo [2] Removing old deployment from Tomcat...
if exist "C:\Program Files\Apache Software Foundation\Tomcat 11.0\webapps\Cafeterial_System_Mobile1" rmdir /s /q "C:\Program Files\Apache Software Foundation\Tomcat 11.0\webapps\Cafeterial_System_Mobile1"
if exist "C:\Program Files\Apache Software Foundation\Tomcat 11.0\webapps\Cafeterial_System_Mobile1.war" del /f /q "C:\Program Files\Apache Software Foundation\Tomcat 11.0\webapps\Cafeterial_System_Mobile1.war"

timeout /t 2 /nobreak > nul

echo.
echo [3] Copying new WAR file to Tomcat...
copy /Y "dist\Cafeterial_System_Mobile1.war" "C:\Program Files\Apache Software Foundation\Tomcat 11.0\webapps\"

echo.
echo ==============================================
echo   DEPLOYMENT SUCCESSFUL!
echo ==============================================
echo.
echo Tomcat is automatically unpacking your application.
echo You can view the app here: http://localhost:7021/Cafeterial_System_Mobile1/
echo.
pause
