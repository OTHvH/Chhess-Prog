@echo off
setlocal
cd /d "%~dp0"
if not exist out mkdir out
javac -encoding UTF-8 -d out src\ChessGame.java src\ChessWindow.java
if errorlevel 1 (
    echo Compilation failed. Install JDK 17 or newer and check your PATH.
    pause
    exit /b 1
)
java -cp out ChessWindow
