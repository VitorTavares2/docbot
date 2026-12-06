@echo off
rem Liga o Ollama se precisar, compila e abre o DocBot.
rem Uso: rodar.bat            abre o DocBot
rem      rodar.bat console    abre a versao de console
rem      rodar.bat testes     roda os testes automaticos
setlocal EnableDelayedExpansion
cd /d "%~dp0"

set "MODO=%~1"
if "%MODO%"=="" set "MODO=app"

call :preparar_caminhos

if /i "%MODO%"=="testes" goto rodar_testes
if /i "%MODO%"=="console" goto rodar_programa
if /i "%MODO%"=="app" goto rodar_programa
echo Modo desconhecido: %MODO%
echo Use: rodar.bat [app ^| console ^| testes]
exit /b 1


:rodar_testes
call "%~dp0mvnw.cmd" test
goto fim


:rodar_programa
call :ligar_ollama
if errorlevel 1 (
    echo O Ollama nao ligou. Rode instalar.bat primeiro.
    goto fim
)
echo Compilando...
call "%~dp0mvnw.cmd" -q package -DskipTests
if errorlevel 1 (
    echo A compilacao falhou. Veja as mensagens acima.
    goto fim
)
if /i "%MODO%"=="console" (
    java -cp target\docbot.jar br.edu.ifnmg.docbot.MainConsole
) else (
    java -jar target\docbot.jar
)
goto fim


:preparar_caminhos
rem Um terminal aberto antes da instalacao nao enxerga o Java e o Ollama novos.
where ollama >nul 2>&1
if errorlevel 1 if exist "%LOCALAPPDATA%\Programs\Ollama\ollama.exe" set "PATH=%LOCALAPPDATA%\Programs\Ollama;!PATH!"
where java >nul 2>&1
if errorlevel 1 for /d %%d in ("%ProgramFiles%\Eclipse Adoptium\jdk-*") do set "PATH=%%d\bin;!PATH!"
exit /b 0


:ligar_ollama
call :ollama_responde
if not errorlevel 1 exit /b 0
where ollama >nul 2>&1
if errorlevel 1 exit /b 1
echo Ligando o Ollama numa janela minimizada. Nao feche essa janela.
start "Ollama - nao feche esta janela" /min ollama serve
for /l %%s in (1,1,30) do (
    timeout /t 1 /nobreak >nul
    call :ollama_responde
    if not errorlevel 1 exit /b 0
)
exit /b 1


:ollama_responde
curl.exe -sf -o nul -m 2 http://localhost:11434/api/tags
exit /b %errorlevel%


:fim
echo.
pause
exit /b 0
