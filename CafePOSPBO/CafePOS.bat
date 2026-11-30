@echo off
setlocal
chcp 65001 >nul
rem Cukup double-click file ini: compile (jika ada JDK) lalu langsung jalankan aplikasi.
cd /d "%~dp0"

where javac >nul 2>nul
if errorlevel 1 goto tanpajdk

if not exist out mkdir out
echo Menyiapkan CafePOS...
javac -encoding UTF-8 -d out src\cafepos\*.java
if errorlevel 1 goto gagal
start "" javaw -cp out cafepos.PosApp
exit /b 0

:tanpajdk
rem Tidak ada JDK (javac). Pakai CafePOS.jar yang sudah jadi, cukup Java/JRE 17+.
where javaw >nul 2>nul
if errorlevel 1 goto tanpajava
if not exist CafePOS.jar goto tanpajar
start "" javaw -jar CafePOS.jar
exit /b 0

:tanpajava
echo Java belum terpasang. Pasang JDK 17 atau lebih baru, lalu double-click file ini lagi.
echo Unduh: https://adoptium.net
pause
exit /b 1

:tanpajar
echo CafePOS.jar tidak ditemukan dan JDK (javac) tidak terpasang.
echo Pasang JDK 17+ dari https://adoptium.net lalu double-click file ini lagi.
pause
exit /b 1

:gagal
echo.
echo Kompilasi GAGAL. Periksa pesan galat di atas.
pause
exit /b 1
