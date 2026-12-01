@echo off
rem Double-click friendly wrapper.
rem This machine blocks .ps1 execution, so allow it for this one process only.
setlocal
powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0share-public.ps1" %*
if errorlevel 1 pause
endlocal
