@echo off
chcp 65001 >nul
echo ================================================
echo   CONVERT MARKDOWN SANG WORD (.DOCX)
echo ================================================
echo.

REM Kiểm tra Python
python --version >nul 2>&1
if errorlevel 1 (
    echo [LOI] Khong tim thay Python. Vui long cai Python tu https://www.python.org/
    pause
    exit /b 1
)

REM Cài python-docx nếu chưa có
echo [INFO] Dang kiem tra python-docx...
python -c "import docx" >nul 2>&1
if errorlevel 1 (
    echo [INFO] Dang cai dat python-docx...
    python -m pip install python-docx --quiet --disable-pip-version-check
    if errorlevel 1 (
        echo [INFO] Thu lai voi break-system-packages...
        python -m pip install python-docx --quiet --disable-pip-version-check --break-system-packages
    )
)

REM Chạy script chuyển đổi
echo [INFO] Dang chuyen doi Markdown sang Word...
cd /d "%~dp0"
python convert_to_docx.py

if errorlevel 1 (
    echo.
    echo [LOI] Co loi khi chuyen doi!
    pause
    exit /b 1
)

echo.
echo ================================================
echo   HOAN THANH!
echo   File: TieuLuan_ThietKeAppAndroid_BanHangDienTu.docx
echo ================================================
echo.
pause
