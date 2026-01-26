@echo off
setlocal
set "LOGDIR=%LOCALAPPDATA%\GestorJIT\logs"
if not exist "%LOGDIR%" mkdir "%LOGDIR%"
cd /d "%~dp0"
echo [%date% %time%] Iniciando Gestor JIT... >> "%LOGDIR%\gestorjit.log"
if exist "%~dp0runtime\bin\javaw.exe" (
    "%~dp0runtime\bin\javaw.exe" -cp "%~dp0app\*" com.gestorjit.Main >> "%LOGDIR%\gestorjit.log" 2>&1
) else (
    echo Runtime embutido não encontrado. Tentando launcher... >> "%LOGDIR%\gestorjit.log"
    "%~dp0Gestor JIT.exe" >> "%LOGDIR%\gestorjit.log" 2>&1
)
echo [%date% %time%] Gestor JIT terminou. ExitCode=%ERRORLEVEL% >> "%LOGDIR%\gestorjit.log"
pause
