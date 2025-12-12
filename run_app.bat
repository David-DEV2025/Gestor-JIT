@echo off
chcp 65001 > nul
echo ==========================================
echo      INICIANDO GESTOR JIT
echo ==========================================

REM Configurando Gradle informado pelo usuário (Binario) e JAVA_HOME
set "JAVA_HOME=C:\Program Files\Java\jdk-25"
set "PATH=%JAVA_HOME%\bin;C:\gradle-9.2.1\bin;%PATH%"

echo.
echo [1/3] Verificando Gradle...
echo Procurando em C:\gradle-9.2.1\bin...
call gradle --version > nul 2>&1
if %errorlevel% neq 0 goto ERROR_GRADLE
echo Gradle OK!

echo.
echo [2/3] Verificando Java...
call java -version > nul 2>&1
if %errorlevel% neq 0 goto ERROR_JAVA
echo Java OK!

echo.
echo [3/3] Compilando e Executando a Aplicacao...
echo Aguarde, isso pode demorar um pouco na primeira vez...
echo.
call gradle run
if %errorlevel% neq 0 goto ERROR_EXEC

goto SUCCESS

:ERROR_GRADLE
echo [ERRO] O Gradle nao foi encontrado.
echo Certifique-se de que a pasta C:\gradle-9.2.1\bin existe e contem o arquivo gradle.bat.
pause
exit /b

:ERROR_JAVA
echo [ERRO] JAVA NAO ENCONTRADO!
echo ========================================================
echo Para rodar este programa, voce PRECISA instalar o Java (JDK).
echo.
echo 1. Baixe o instalador neste link:
echo    https://download.oracle.com/java/17/latest/jdk-17_windows-x64_bin.exe
echo.
echo 2. Instale.
echo 3. Volte aqui e tente novamente.
echo ========================================================
pause
exit /b

:ERROR_EXEC
echo.
echo [ERRO] Ocorreu um erro na execucao.
pause
exit /b

:SUCCESS
echo.
echo Aplicacao encerrada.
pause
