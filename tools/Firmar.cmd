@echo off
powershell.exe -NoProfile -Sta -File "%~dp0sign-release.ps1" -CandidateDir "%~dp0."
if errorlevel 1 echo La firma no se completo. Revisa el mensaje anterior.
pause
