@echo off
REM JaCoCo Coverage Report Script
REM Usage: run-jacoco-coverage-reports.bat [all|aggregated|module ^<name^>]

setlocal enabledelayedexpansion

set "SCRIPT_DIR=%~dp0"
set "SCRIPT_DIR=%SCRIPT_DIR:~0,-1%"
set "PROJECT_ROOT=%SCRIPT_DIR%\.."

pushd "%PROJECT_ROOT%"

set "ARG1=%~1"
if "%ARG1%"=="" set "ARG1=all"

if /i "%ARG1%"=="all" goto :all
if /i "%ARG1%"=="aggregated" goto :aggregated
if /i "%ARG1%"=="module" goto :module
goto :usage

:all
echo [BLUE] Running per-module + aggregated coverage reports... [NC]
call gradlew.bat clean jacocoReportAll --rerun-tasks
if errorlevel 1 (
    echo ERROR: Gradle build failed
    popd
    exit /b 1
)
echo.
echo [GREEN] Reports generated: [NC]
echo   Aggregated: build\reports\jacoco\all\html\index.html
echo   Module reports:
for /r %%f in (build\reports\jacoco\jacocoTestReport\html\index.html) do (
    if exist "%%f" echo   Module: %%f
)
goto :end

:aggregated
echo [BLUE] Running aggregated coverage report only... [NC]
call gradlew.bat clean jacocoTestReportAll --rerun-tasks
if errorlevel 1 (
    echo ERROR: Gradle build failed
    popd
    exit /b 1
)
echo.
echo [GREEN] Report: build\reports\jacoco\all\html\index.html [NC]
goto :end

:module
set "MODULE_NAME=%~2"
if "%MODULE_NAME%"=="" (
    echo Usage: %~nx0 module ^<module-name^>
    echo Examples: %~nx0 module core ^| %~nx0 module feature:game
    popd
    exit /b 1
)
echo [BLUE] Running coverage for :%MODULE_NAME%... [NC]
call gradlew.bat clean ":%MODULE_NAME%:jacocoTestReport" --rerun-tasks
if errorlevel 1 (
    echo ERROR: Gradle build failed
    popd
    exit /b 1
)
echo.
echo [GREEN] Report: %MODULE_NAME%\build\reports\jacoco\jacocoTestReport\html\index.html [NC]
goto :end

:usage
echo Usage: %~nx0 [all^|aggregated^|module ^<name^>]
echo   all        - Per-module + aggregated (default)
echo   aggregated - Aggregated only
echo   module X   - Single module (e.g., core, feature:game)
popd
exit /b 1

:end
popd
endlocal
