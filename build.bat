echo Program starting...

@echo off
javac -cp "lib/*" -d bin src/client/*.java src/main/*.java src/server/*.java

:main
cls
echo   Welcome to the Builder 
echo ===== Create Instance =====
echo [1] Server 
echo [2] Client
echo [3] exit
echo ===========================
set /p opt=Select: 

if "%opt%"=="1" goto server
if "%opt%"=="2" goto client
if "%opt%"=="3" goto exit    
goto main

:server
echo Launching a new server...
start "Server" java -cp "lib/*;bin" main.RunServer
goto main

:client
echo Launching a new client...
start "Client" java -cp "lib/*;bin" main.RunClient
goto main

:exit
echo.
echo Builder terminated
cls
exit