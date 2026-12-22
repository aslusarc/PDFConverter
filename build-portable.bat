```bat
@echo off
setlocal
cd /d "%~dp0"

where mvn >nul 2>nul || (
    echo Maven not found in PATH.
    pause
    exit /b 1
)

where jpackage >nul 2>nul || (
    echo No jpackage. Install JDK 21 and add bin to PATH.
    pause
    exit /b 1
)

echo.
echo === Building project ===
call mvn clean package
if errorlevel 1 goto error

if not exist target\PDFConverter.jar (
    echo could not find target\PDFConverter.jar
    goto error
)

if not exist dist mkdir dist

if exist dist\PDFConverter rmdir /S /Q dist\PDFConverter

echo.
echo === Building .EXE ===

jpackage ^
    --type app-image ^
    --name PDFConverter ^
    --input target ^
    --main-jar PDFConverter.jar ^
    --main-class com.pdfconverter.PDFConverter ^
    --dest dist ^
    --app-version 1.0.0 ^
    --vendor "PDF Converter"

if errorlevel 1 goto error

echo.
echo Success!
echo .exe app can be found in:
echo dist\PDFConverter
pause
exit /b 0

:error
echo.
echo Build failed. Check messages above.
pause
exit /b 1
```