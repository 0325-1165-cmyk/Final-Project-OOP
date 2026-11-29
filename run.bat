@echo off
chcp 65001 >nul
setlocal enabledelayedexpansion

REM 1. Check if java is already in PATH
where java >nul 2>&1
if %ERRORLEVEL% EQU 0 (
    set "JAVA_CMD=java"
    goto :CHECK_BUILD
)

REM 2. Check if JAVA_HOME is set
if defined JAVA_HOME (
    if exist "%JAVA_HOME%\bin\java.exe" (
        set "JAVA_CMD=%JAVA_HOME%\bin\java.exe"
        goto :CHECK_BUILD
    )
)

REM 3. Check known Eclipse Adoptium JDK path
if exist "C:\Program Files\Eclipse Adoptium\jdk-21.0.13.10002-hotspot\bin\java.exe" (
    set "JAVA_HOME=C:\Program Files\Eclipse Adoptium\jdk-21.0.13.10002-hotspot"
    set "PATH=C:\Program Files\Eclipse Adoptium\jdk-21.0.13.10002-hotspot\bin;!PATH!"
    set "JAVA_CMD=C:\Program Files\Eclipse Adoptium\jdk-21.0.13.10002-hotspot\bin\java.exe"
    goto :CHECK_BUILD
)

REM 4. Search common folders under C:\Program Files
if exist "C:\Program Files\Eclipse Adoptium\" (
    for /f "tokens=*" %%A in ('dir /b /ad "C:\Program Files\Eclipse Adoptium" 2^>nul') do (
        if exist "C:\Program Files\Eclipse Adoptium\%%A\bin\java.exe" (
            set "JAVA_HOME=C:\Program Files\Eclipse Adoptium\%%A"
            set "PATH=C:\Program Files\Eclipse Adoptium\%%A\bin;!PATH!"
            set "JAVA_CMD=C:\Program Files\Eclipse Adoptium\%%A\bin\java.exe"
            goto :CHECK_BUILD
        )
    )
)

if exist "C:\Program Files\Java\" (
    for /f "tokens=*" %%A in ('dir /b /ad "C:\Program Files\Java" 2^>nul') do (
        if exist "C:\Program Files\Java\%%A\bin\java.exe" (
            set "JAVA_HOME=C:\Program Files\Java\%%A"
            set "PATH=C:\Program Files\Java\%%A\bin;!PATH!"
            set "JAVA_CMD=C:\Program Files\Java\%%A\bin\java.exe"
            goto :CHECK_BUILD
        )
    )
)

echo.
echo =======================================================================
echo  [!] JAVA RUNTIME NOT FOUND
echo =======================================================================
echo  Please install Java from https://adoptium.net/
echo =======================================================================
pause
exit /b 1

:CHECK_BUILD
REM Check if compiled classes exist
if not exist "bin\com\foodorder\Main.class" (
    echo [INFO] Compiled classes not found. Building project first...
    call build.bat
    if !ERRORLEVEL! NEQ 0 (
        echo [ERROR] Build failed. Cannot run application.
        pause
        exit /b !ERRORLEVEL!
    )
)

echo Starting Food Ordering Management System...
"%JAVA_CMD%" "-Dfile.encoding=UTF-8" -cp bin com.foodorder.Main

if %ERRORLEVEL% NEQ 0 (
    echo.
    echo System exited with code %ERRORLEVEL%.
    pause
)
