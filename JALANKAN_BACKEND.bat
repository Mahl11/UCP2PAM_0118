@echo off
title TernakKU Server Launcher (MySQL 3306 + API 3000)
cd /d "%~dp0"

echo ============================================================
echo        TERNAKKU SERVER LAUNCHER (MYSQL + REST API)
echo ============================================================
echo.

:CEK_MYSQL
netstat -ano | findstr ":3306 " | findstr "LISTENING" >nul
if not errorlevel 1 (
    echo [OK] MySQL sudah aktif di port 3306.
    goto CEK_DB
)

echo [..] MySQL belum aktif. Menyalakan MySQL XAMPP...
if not exist "C:\xampp\mysql\bin\mysqld.exe" (
    echo [!] C:\xampp\mysql\bin\mysqld.exe tidak ditemukan.
    echo     Silakan jalankan MySQL secara manual lewat XAMPP Control Panel.
    pause
    exit /b 1
)

start "" /min "C:\xampp\mysql\bin\mysqld.exe" --defaults-file="C:\xampp\mysql\bin\my.ini" --standalone

set /a WAIT_COUNT=0
:TUNGGU_MYSQL
timeout /t 1 /nobreak >nul
netstat -ano | findstr ":3306 " | findstr "LISTENING" >nul
if not errorlevel 1 goto MYSQL_READY
set /a WAIT_COUNT+=1
if %WAIT_COUNT% LSS 15 goto TUNGGU_MYSQL

echo [!] MySQL gagal menyala dalam 15 detik. Silakan cek lewat XAMPP Control Panel.
pause
exit /b 1

:MYSQL_READY
echo [OK] MySQL berhasil dinyalakan di port 3306.

:CEK_DB
if exist "C:\xampp\mysql\bin\mysql.exe" (
    "C:\xampp\mysql\bin\mysql.exe" -u root -e "CREATE DATABASE IF NOT EXISTS ternak;" >nul 2>&1
)

if not exist ".env" (
    if exist ".env.example" (
        copy /Y ".env.example" ".env" >nul
        echo [OK] File .env dibuat dari .env.example.
    )
)

:CEK_API
netstat -ano | findstr ":3000 " | findstr "LISTENING" >nul
if not errorlevel 1 (
    echo.
    echo [OK] Backend API TernakKU sudah aktif di port 3000.
    echo     Tidak perlu membuka server ganda.
    echo     Jika ingin restart paksa, jalankan: taskkill /F /IM node.exe
    echo.
    pause
    exit /b 0
)

echo [..] Menyalakan Backend REST API TernakKU di port 3000...
echo      JANGAN TUTUP jendela ini selama aplikasi TernakKU dipakai.
echo.
node src/index.js
echo.
echo [!] Server berhenti.
pause
