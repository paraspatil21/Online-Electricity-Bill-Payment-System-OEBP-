@echo off
SET CLASSPATH=.;bin;lib/*
echo ======================================================
echo    Online Electricity Bill Payment System (OEBP)
echo          Compiling Project... Please wait.
echo ======================================================

if not exist bin mkdir bin

REM Compile all Java files from backend and frontend
javac -d bin -cp "lib/*" ^
    backend/src/com/oebp/model/*.java ^
    backend/src/com/oebp/util/*.java ^
    backend/src/com/oebp/dao/*.java ^
    backend/src/com/oebp/service/*.java ^
    frontend/src/com/oebp/view/*.java ^
    frontend/src/com/oebp/*.java

if %errorlevel% neq 0 (
    echo [ERROR] Compilation failed! Please check the code.
    pause
    exit /b %errorlevel%
)

echo ======================================================
echo    Compilation Successful! Starting Application...
echo ======================================================

REM Run the Main entry point
java -cp "bin;lib/*" com.oebp.Main

pause
