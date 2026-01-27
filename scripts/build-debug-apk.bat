@echo off
REM Build debug APK with dynamic feature modules included
REM Uses bundletool to create universal APK from AAB
REM Output: apks\app-debug-universal.apk

setlocal enabledelayedexpansion

set "SCRIPT_DIR=%~dp0"
set "SCRIPT_DIR=%SCRIPT_DIR:~0,-1%"
set "PROJECT_ROOT=%SCRIPT_DIR%\.."
set "OUTPUT_DIR=%SCRIPT_DIR%\apks"
set "BUNDLETOOL_VERSION=1.17.2"
set "BUNDLETOOL_JAR=%SCRIPT_DIR%\bundletool.jar"

echo === Building Debug APK (with Dynamic Features) ===

REM Create output directory
if not exist "%OUTPUT_DIR%" mkdir "%OUTPUT_DIR%"

REM Download bundletool if not present
if not exist "%BUNDLETOOL_JAR%" (
    echo Downloading bundletool...
    curl -L -o "%BUNDLETOOL_JAR%" "https://github.com/google/bundletool/releases/download/%BUNDLETOOL_VERSION%/bundletool-all-%BUNDLETOOL_VERSION%.jar"
    if errorlevel 1 (
        echo ERROR: Failed to download bundletool
        exit /b 1
    )
)

REM Clean and build debug bundle (AAB)
echo Building debug AAB...
pushd "%PROJECT_ROOT%"
call gradlew.bat clean bundleDebug
if errorlevel 1 (
    echo ERROR: Gradle build failed
    popd
    exit /b 1
)
popd

REM Convert AAB to universal APK
set "AAB_SOURCE=%PROJECT_ROOT%\app\build\outputs\bundle\debug\app-debug.aab"
set "APKS_OUTPUT=%OUTPUT_DIR%\app-debug.apks"
set "APK_OUTPUT=%OUTPUT_DIR%\app-debug-universal.apk"

if exist "%AAB_SOURCE%" (
    echo Converting AAB to universal APK...

    REM Create universal APKS (includes all dynamic features)
    java -jar "%BUNDLETOOL_JAR%" build-apks --bundle="%AAB_SOURCE%" --output="%APKS_OUTPUT%" --mode=universal --overwrite
    if errorlevel 1 (
        echo ERROR: bundletool failed to create APKS
        exit /b 1
    )

    REM Extract the universal APK from the APKS archive
    tar -xf "%APKS_OUTPUT%" -C "%OUTPUT_DIR%" universal.apk
    if errorlevel 1 (
        echo ERROR: Failed to extract universal.apk
        exit /b 1
    )

    REM Rename and cleanup
    if exist "%APK_OUTPUT%" del "%APK_OUTPUT%"
    move "%OUTPUT_DIR%\universal.apk" "%APK_OUTPUT%"
    del "%APKS_OUTPUT%"

    echo === Build Complete ===
    echo Output: %APK_OUTPUT%
    dir "%APK_OUTPUT%"
) else (
    echo ERROR: AAB not found at %AAB_SOURCE%
    exit /b 1
)

endlocal
