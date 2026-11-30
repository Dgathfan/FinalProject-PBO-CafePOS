@echo off
chcp 65001 >nul
if not exist out mkdir out
javac -encoding UTF-8 -d out src\cafepos\*.java
if errorlevel 1 goto gagal
if not exist out_test mkdir out_test
javac -encoding UTF-8 -cp out -d out_test test\cafepos\*.java
if errorlevel 1 goto gagal
java -cp out;out_test cafepos.SmokeTest
goto akhir
:gagal
echo Kompilasi GAGAL.
:akhir
pause
