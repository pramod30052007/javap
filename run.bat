@echo off
setlocal
set BASE_DIR=%~dp0
if not exist "%BASE_DIR%out" mkdir "%BASE_DIR%out"

echo Compiling Hospital Inpatient Management System...
javac --module-path "%BASE_DIR%javafx-lib" --add-modules javafx.controls -d "%BASE_DIR%out" ^
  "%BASE_DIR%src\hospital\model\*.java" ^
  "%BASE_DIR%src\hospital\service\*.java" ^
  "%BASE_DIR%src\hospital\ui\*.java"

if errorlevel 1 (
    echo Compilation failed.
    pause
    exit /b 1
)

echo Launching CarePlus Hospital Inpatient Management System...
java --enable-native-access=javafx.graphics --module-path "%BASE_DIR%javafx-lib" --add-modules javafx.controls -cp "%BASE_DIR%out" hospital.ui.HospitalApp
endlocal
