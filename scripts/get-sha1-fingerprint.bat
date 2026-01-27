@echo off
setlocal EnableDelayedExpansion

:: ============================================================================
:: Get SHA-1 Fingerprint for Google OAuth (Windows)
:: ============================================================================
:: Extracts SHA-1 and SHA-256 fingerprints from a keystore for use with
:: Google Cloud Platform (GCP) OAuth credentials.
::
:: Usage:
::   scripts\get-sha1-fingerprint.bat [keystore_type]
::
:: Arguments:
::   keystore_type - Optional: 'debug' (default) or 'release'
::
:: Examples:
::   scripts\get-sha1-fingerprint.bat          - Uses debug keystore
::   scripts\get-sha1-fingerprint.bat debug    - Uses debug keystore
::   scripts\get-sha1-fingerprint.bat release  - Uses release keystore
::
:: For Google Cloud Console:
::   1. Go to APIs & Services ^> Credentials
::   2. Create OAuth 2.0 Client ID (Android type)
::   3. Enter the SHA-1 fingerprint shown by this script
::   4. Enter your package name: com.creative.aiquiz
:: ============================================================================

:: Configuration
set "PACKAGE_NAME=com.creative.aiquiz"
set "KEYSTORE_TYPE=%~1"
if "%KEYSTORE_TYPE%"=="" set "KEYSTORE_TYPE=debug"

echo ============================================
echo    SHA-1 Fingerprint Generator
echo    For Google OAuth / Firebase
echo ============================================
echo.

:: Check if keytool is available
where keytool >nul 2>&1
if %ERRORLEVEL% neq 0 (
    echo ERROR: keytool command not found
    echo Please ensure Java JDK is installed and keytool is in your PATH
    echo.
    echo You may need to add Java to your PATH:
    echo   set PATH=%%PATH%%;C:\Program Files\Java\jdk-XX\bin
    exit /b 1
)

:: Set keystore parameters based on type
if /i "%KEYSTORE_TYPE%"=="debug" (
    :: Use the default Android SDK debug keystore location
    set "KEYSTORE_FILE=%USERPROFILE%\.android\debug.keystore"
    set "KEY_ALIAS=androiddebugkey"
    set "STORE_PASSWORD=android"
    echo Using DEBUG keystore
) else if /i "%KEYSTORE_TYPE%"=="release" (
    if defined KEYSTORE_PATH (
        set "KEYSTORE_FILE=%KEYSTORE_PATH%"
    ) else (
        set "KEYSTORE_FILE=keystore\release.keystore"
    )
    if defined KEY_ALIAS_ENV (
        set "KEY_ALIAS=%KEY_ALIAS_ENV%"
    ) else (
        set "KEY_ALIAS=release-key"
    )
    echo Using RELEASE keystore

    if defined KEYSTORE_PASSWORD (
        set "STORE_PASSWORD=%KEYSTORE_PASSWORD%"
    ) else (
        set /p "STORE_PASSWORD=Enter keystore password: "
    )
) else (
    echo ERROR: Unknown keystore type '%KEYSTORE_TYPE%'
    echo Usage: %~nx0 [debug^|release]
    exit /b 1
)

:: Check if keystore exists
if not exist "%KEYSTORE_FILE%" (
    echo ERROR: Keystore not found at: %KEYSTORE_FILE%
    echo.

    if /i "%KEYSTORE_TYPE%"=="debug" (
        echo The default Android debug keystore was not found.
        echo It is usually created automatically when you first build an app with Android Studio.
        echo.
        echo To create it manually, run:
        echo   keytool -genkey -v -keystore "%USERPROFILE%\.android\debug.keystore" -storepass android -alias androiddebugkey -keypass android -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=Android Debug,O=Android,C=US"
    ) else (
        echo For release keystore:
        echo   1. Set KEYSTORE_PATH environment variable, or
        echo   2. Place the keystore at keystore\release.keystore
    )
    exit /b 1
)

echo Keystore: %KEYSTORE_FILE%
echo Alias:    %KEY_ALIAS%
echo.

:: Extract fingerprints
echo Extracting certificate fingerprints...
echo.

:: Create a temporary file to store keytool output
set "TEMP_FILE=%TEMP%\keytool_output_%RANDOM%.txt"
keytool -list -v -keystore "%KEYSTORE_FILE%" -alias "%KEY_ALIAS%" -storepass "%STORE_PASSWORD%" 2>nul > "%TEMP_FILE%"

:: Extract SHA-1
set "SHA1="
for /f "tokens=2 delims=:" %%a in ('findstr /i "SHA1:" "%TEMP_FILE%"') do (
    set "SHA1=%%a"
    :: Remove leading space
    set "SHA1=!SHA1:~1!"
)

:: Extract SHA-256
set "SHA256="
for /f "tokens=2 delims=:" %%a in ('findstr /i "SHA256:" "%TEMP_FILE%"') do (
    set "SHA256=%%a"
    :: Remove leading space
    set "SHA256=!SHA256:~1!"
)

:: Clean up temp file
del "%TEMP_FILE%" 2>nul

:: Display results
echo ============================================
echo    Certificate Fingerprints
echo ============================================
echo.
echo SHA-1 Fingerprint (for Google OAuth):
echo %SHA1%
echo.
echo SHA-256 Fingerprint (for App Signing):
echo %SHA256%
echo.

:: Google Cloud Console instructions
echo ============================================
echo    Google Cloud Console Setup
echo ============================================
echo.
echo To configure Google OAuth in GCP:
echo.
echo 1. Go to Google Cloud Console:
echo    https://console.cloud.google.com/apis/credentials
echo.
echo 2. Create or select your project
echo.
echo 3. Click '+ CREATE CREDENTIALS' ^> 'OAuth client ID'
echo.
echo 4. Select Application type: 'Android'
echo.
echo 5. Enter the following details:
echo    Package name: %PACKAGE_NAME%
echo    SHA-1 certificate fingerprint:
echo    %SHA1%
echo.
echo 6. Click 'CREATE'
echo.

:: Firebase instructions
echo ============================================
echo    Firebase Setup (Optional)
echo ============================================
echo.
echo If using Firebase Authentication:
echo.
echo 1. Go to Firebase Console:
echo    https://console.firebase.google.com/
echo.
echo 2. Select your project ^> Project Settings ^> Your apps
echo.
echo 3. Under 'SHA certificate fingerprints', add:
echo    %SHA1%
echo.

:: Copy to clipboard (Windows)
echo %SHA1%| clip
echo [OK] SHA-1 fingerprint copied to clipboard!
echo.

:: Additional formats
echo ============================================
echo    Additional Formats
echo ============================================
echo.
echo For local.properties (optional):
echo DEBUG_SHA1=%SHA1%
echo.

endlocal
