@echo off
chcp 65001 >nul
setlocal enabledelayedexpansion

echo =======================================================================
echo     Food Ordering Management System (LSPU OOP) - Project Builder
echo =======================================================================

REM 1. Check if javac is directly available in PATH
where javac >nul 2>&1
if %ERRORLEVEL% EQU 0 (
    set "JAVAC_CMD=javac"
    goto :COMPILE
)

REM 2. Check if JAVA_HOME is set
if defined JAVA_HOME (
    if exist "%JAVA_HOME%\bin\javac.exe" (
        set "JAVAC_CMD=%JAVA_HOME%\bin\javac.exe"
        goto :COMPILE
    )
)

REM 3. Check known Eclipse Adoptium JDK path
if exist "C:\Program Files\Eclipse Adoptium\jdk-21.0.13.10002-hotspot\bin\javac.exe" (
    echo [AUTO-DETECT] Found Eclipse Adoptium JDK 21!
    set "JAVA_HOME=C:\Program Files\Eclipse Adoptium\jdk-21.0.13.10002-hotspot"
    set "PATH=C:\Program Files\Eclipse Adoptium\jdk-21.0.13.10002-hotspot\bin;!PATH!"
    set "JAVAC_CMD=C:\Program Files\Eclipse Adoptium\jdk-21.0.13.10002-hotspot\bin\javac.exe"
    goto :COMPILE
)

REM 4. Search common folders under C:\Program Files
if exist "C:\Program Files\Eclipse Adoptium\" (
    for /f "tokens=*" %%A in ('dir /b /ad "C:\Program Files\Eclipse Adoptium" 2^>nul') do (
        if exist "C:\Program Files\Eclipse Adoptium\%%A\bin\javac.exe" (
            echo [AUTO-DETECT] Found JDK at: C:\Program Files\Eclipse Adoptium\%%A
            set "JAVA_HOME=C:\Program Files\Eclipse Adoptium\%%A"
            set "PATH=C:\Program Files\Eclipse Adoptium\%%A\bin;!PATH!"
            set "JAVAC_CMD=C:\Program Files\Eclipse Adoptium\%%A\bin\javac.exe"
            goto :COMPILE
        )
    )
)

if exist "C:\Program Files\Java\" (
    for /f "tokens=*" %%A in ('dir /b /ad "C:\Program Files\Java" 2^>nul') do (
        if exist "C:\Program Files\Java\%%A\bin\javac.exe" (
            echo [AUTO-DETECT] Found JDK at: C:\Program Files\Java\%%A
            set "JAVA_HOME=C:\Program Files\Java\%%A"
            set "PATH=C:\Program Files\Java\%%A\bin;!PATH!"
            set "JAVAC_CMD=C:\Program Files\Java\%%A\bin\javac.exe"
            goto :COMPILE
        )
    )
)

echo.
echo [!] Java Development Kit (JDK) was NOT found.
echo Please install JDK from https://adoptium.net/
pause
exit /b 1

:COMPILE
if not exist "bin" mkdir bin

echo Generating source manifest with relative paths...
if exist sources.txt del sources.txt

powershell -NoProfile -Command "(Get-ChildItem -Path src -Recurse -Filter *.java | Resolve-Path -Relative).Replace('\', '/') | Set-Content sources.txt"

if not exist sources.txt (
    echo [ERROR] Failed to generate sources.txt manifest.
    pause
    exit /b 1
)

echo Compiling Java source files...
"%JAVAC_CMD%" -encoding UTF-8 -d bin @sources.txt

if %ERRORLEVEL% EQU 0 (
    echo.
    echo =======================================================================
    echo  [SUCCESS] Compilation succeeded! Classes output to bin\
    echo =======================================================================
    if exist sources.txt del sources.txt >nul 2>&1
) else (
    echo.
    echo =======================================================================
    echo  [FAILED] Compilation encountered errors.
    echo =======================================================================
    pause
    exit /b %ERRORLEVEL%
)
