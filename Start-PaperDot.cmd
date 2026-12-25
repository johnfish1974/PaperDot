@echo off
setlocal
chcp 65001 >nul
cd /d "%~dp0"
python -X utf8 -c "from cryptography.hazmat.primitives.ciphers.aead import AESGCM;import tkinter"
if errorlevel 1 (
 echo Install Python 3.10+ with Tk and run: python -m pip install cryptography
 pause
 exit /b 1
)
python -X utf8 receiver.py %*
if errorlevel 1 pause
