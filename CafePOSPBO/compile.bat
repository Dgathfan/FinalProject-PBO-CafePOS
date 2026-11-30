@echo off
chcp 65001 >nul
if not exist out mkdir out
javac -encoding UTF-8 -d out src\cafepos\*.java
if %errorlevel%==0 echo Kompilasi BERHASIL. Jalankan dengan run.bat
pause
