@echo off
title Amoy Cell - Aplikasi Konter Pulsa
cd /d "%~dp0"

:MULAI
cls
echo ========================================
echo        AMOY CELL WEB APP
echo    Aplikasi Penjualan Pulsa
echo ========================================
echo.
echo [1] Memeriksa MySQL server...

:: Hentikan semua proses MySQL dan Java yang mungkin masih berjalan
taskkill /F /FI "IMAGENAME eq mysqld.exe" 2>NUL >NUL
taskkill /F /FI "IMAGENAME eq java.exe" 2>NUL >NUL
timeout /t 2 /nobreak >NUL

:: Hapus file log yang bermasalah agar MySQL bisa start bersih
if exist "C:\xampp\mysql\data\ib_logfile0" (
    echo [INFO] Membersihkan file log MySQL...
    del /f /s /q "C:\xampp\mysql\data\ib_logfile*" 2>NUL >NUL
)

:: Jalankan MySQL dengan skip-grant-tables
echo [INFO] Memulai MySQL server...
start /B /MIN "" "C:\xampp\mysql\bin\mysqld.exe" --console --skip-grant-tables --innodb-log-file-size=50M

:: Tunggu MySQL benar-benar siap
echo [INFO] Menunggu MySQL siap...
:WAIT_MYSQL
timeout /t 2 /nobreak >NUL
tasklist /FI "IMAGENAME eq mysqld.exe" 2>NUL | find /I "mysqld.exe" >NUL
if "%ERRORLEVEL%"=="1" (
    echo [INFO] MySQL masih memulai, harap tunggu...
    goto WAIT_MYSQL
)
echo [OK] MySQL server siap!

:: Tunggu 2 detik agar koneksi stabil
timeout /t 2 /nobreak >NUL

:: Buat database dan seed data jika belum ada
echo.
echo [2] Memeriksa database...
"C:\xampp\mysql\bin\mysql.exe" -u root -e "CREATE DATABASE IF NOT EXISTS konterpulsa CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci" 2>NUL
if "%ERRORLEVEL%"=="0" (
    echo [INFO] Database konterpulsa sudah ada atau berhasil dibuat.
)

:: Cek apakah tabel users sudah ada isinya
"C:\xampp\mysql\bin\mysql.exe" -u root konterpulsa -e "SELECT COUNT(*) FROM users" 2>NUL | find "3" >NUL
if "%ERRORLEVEL%"=="1" (
    echo [INFO] Mengisi data awal ke database...
    "C:\xampp\mysql\bin\mysql.exe" -u root konterpulsa < src\database\konterpulsa.sql 2>NUL
    "C:\xampp\mysql\bin\mysql.exe" -u root konterpulsa < src\database\seed_data.sql 2>NUL
    if "%ERRORLEVEL%"=="0" (
        echo [OK] Data awal berhasil diisi!
    ) else (
        echo [WARNING] Beberapa data mungkin sudah ada, melanjutkan...
    )
) else (
    echo [OK] Database sudah berisi data.
)

:: Kompilasi ulang source code
echo.
echo [3] Mengkompilasi source code...
javac -cp "lib\mysql-connector-java-9.7.0.jar" -d bin @sources_rel.txt 2>&1
if "%ERRORLEVEL%"=="0" (
    echo [OK] Kompilasi berhasil!
) else (
    echo [ERROR] Kompilasi gagal!
    pause
    exit /b 1
)

:: Bersihkan port 8080
echo [INFO] Membersihkan port 8080...
for /f "tokens=5" %%a in ('netstat -ano ^| findstr ":8080"') do (
    taskkill /F /PID %%a 2>NUL >NUL
)
timeout /t 1 /nobreak >NUL

:: Buka browser
echo.
echo [4] Membuka aplikasi...
start "" http://localhost:8080

:: Jalankan aplikasi
echo [INFO] Menjalankan Amoy Cell...
echo.
echo ========================================
echo   Aplikasi berjalan di:
echo   http://localhost:8080
echo.
echo   Login:
echo   Admin   : admin / admin123
echo   Kasir   : kasir1 / kasir123
echo   Pemilik : pemilik / pemilik123
echo ========================================
echo.
java -cp "bin;lib\mysql-connector-java-9.7.0.jar" konterpulsa.web.App

:: Jika aplikasi berhenti (misal ditutup/error), tawarkan restart
echo.
echo ========================================
echo   Aplikasi telah berhenti.
echo ========================================
echo.
echo [1] Restart aplikasi
echo [2] Keluar
echo.
set /p PILIHAN="Pilih menu (1/2): "
if "%PILIHAN%"=="1" goto MULAI
if "%PILIHAN%"=="2" exit /b

pause