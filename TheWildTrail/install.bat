@echo off
:: Запускаем PowerShell-скрипт из той же папки
powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0create_shortcut.ps1"
exit /b %errorlevel%