@echo off
rem Instala tudo que o DocBot precisa no Windows: Java, Ollama e modelos de IA. Depois compila o projeto.
rem Pode rodar de novo quantas vezes quiser: o que ja estiver instalado e pulado.
setlocal EnableDelayedExpansion
cd /d "%~dp0"

set "STATUS_JAVA=falhou"
set "STATUS_OLLAMA=falhou"
set "STATUS_SERVIDOR=falhou"
set "STATUS_EMBEDDING=falhou"
set "STATUS_CHAT=falhou"
set "STATUS_COMPILACAO=falhou"

echo.
echo ===============================================
echo   DocBot - instalacao no Windows
echo ===============================================
echo Se o Windows perguntar "Deseja permitir que este app faca alteracoes?", clique em Sim.
echo.

call :verificar_winget
call :instalar_java
call :instalar_ollama
call :ligar_ollama
call :baixar_modelos
call :compilar
call :mostrar_resumo
echo.
pause
exit /b 0


:verificar_winget
where winget >nul 2>&1
if errorlevel 1 (
    echo [aviso] O winget nao foi encontrado. Instale o "Instalador de Aplicativo" pela Microsoft Store,
    echo         ou instale o Java 17 e o Ollama manualmente. Os links estao no README.md.
    echo.
)
exit /b 0


:instalar_java
echo [1/5] Java 17 ou superior
call :versao_do_java
if !JAVA_MAIOR! GEQ 17 (
    echo       Ja instalado: Java !JAVA_VERSAO!
    set "STATUS_JAVA=ok - Java !JAVA_VERSAO!"
    exit /b 0
)
echo       Instalando o JDK 17 - Eclipse Temurin...
winget install --id EclipseAdoptium.Temurin.17.JDK -e --accept-source-agreements --accept-package-agreements --silent
call :achar_java_instalado
call :versao_do_java
if !JAVA_MAIOR! GEQ 17 (
    set "STATUS_JAVA=ok - Java !JAVA_VERSAO!"
) else (
    set "STATUS_JAVA=falhou - instale o JDK 17 em https://adoptium.net"
)
exit /b 0


:versao_do_java
rem "java -version" escreve algo como: openjdk version "21.0.13" 2026-10-20 LTS
set "JAVA_VERSAO="
set "JAVA_MAIOR=0"
for /f "tokens=3" %%v in ('java -version 2^>^&1 ^| findstr /i "version"') do set "JAVA_VERSAO=%%~v"
if not defined JAVA_VERSAO exit /b 0
for /f "delims=." %%m in ("!JAVA_VERSAO!") do set "JAVA_MAIOR=%%m"
exit /b 0


:achar_java_instalado
rem O winget atualiza o PATH do Windows, mas esta janela continua com o PATH antigo.
set "PASTA_DO_JDK="
for /d %%d in ("%ProgramFiles%\Eclipse Adoptium\jdk-*") do set "PASTA_DO_JDK=%%d"
if defined PASTA_DO_JDK set "PATH=!PASTA_DO_JDK!\bin;!PATH!"
exit /b 0


:instalar_ollama
echo [2/5] Ollama
call :achar_ollama
where ollama >nul 2>&1
if not errorlevel 1 (
    echo       Ja instalado.
    set "STATUS_OLLAMA=ok"
    exit /b 0
)
echo       Instalando o Ollama...
winget install --id Ollama.Ollama -e --accept-source-agreements --accept-package-agreements --silent
call :achar_ollama
where ollama >nul 2>&1
if errorlevel 1 (
    set "STATUS_OLLAMA=falhou - baixe em https://ollama.com/download"
) else (
    set "STATUS_OLLAMA=ok"
)
exit /b 0


:achar_ollama
if exist "%LOCALAPPDATA%\Programs\Ollama\ollama.exe" set "PATH=%LOCALAPPDATA%\Programs\Ollama;!PATH!"
exit /b 0


:ligar_ollama
echo [3/5] Servidor do Ollama
call :ollama_responde
if not errorlevel 1 (
    echo       Ja esta ligado.
    set "STATUS_SERVIDOR=ok"
    exit /b 0
)
where ollama >nul 2>&1
if errorlevel 1 exit /b 0
echo       Ligando o Ollama numa janela minimizada. Nao feche essa janela.
start "Ollama - nao feche esta janela" /min ollama serve
for /l %%s in (1,1,30) do (
    timeout /t 1 /nobreak >nul
    call :ollama_responde
    if not errorlevel 1 (
        set "STATUS_SERVIDOR=ok"
        exit /b 0
    )
)
exit /b 0


:ollama_responde
curl.exe -sf -o nul -m 2 http://localhost:11434/api/tags
exit /b %errorlevel%


:baixar_modelos
echo [4/5] Modelos de IA - cerca de 2,3 GB no total
if not "!STATUS_SERVIDOR!"=="ok" (
    echo       Pulado: o servidor do Ollama nao esta ligado.
    exit /b 0
)
call :baixar_modelo nomic-embed-text STATUS_EMBEDDING
call :baixar_modelo llama3.2 STATUS_CHAT
exit /b 0


:baixar_modelo
rem Uso: call :baixar_modelo NOME_DO_MODELO VARIAVEL_DE_STATUS
set "MODELO=%~1"
ollama show %MODELO% >nul 2>&1
if not errorlevel 1 (
    echo       %MODELO%: ja baixado.
    set "%~2=ok"
    exit /b 0
)
rem A rede pode cair no meio. O Ollama continua o download de onde parou.
for /l %%t in (1,1,5) do (
    echo       Baixando %MODELO% - tentativa %%t de 5. Pode levar varios minutos...
    ollama pull %MODELO%
    if not errorlevel 1 (
        set "%~2=ok"
        exit /b 0
    )
    timeout /t 5 /nobreak >nul
)
set "%~2=falhou - rode de novo: ollama pull %MODELO%"
exit /b 0


:compilar
echo [5/5] Compilando o DocBot. Na primeira vez o Maven e as bibliotecas sao baixados.
call "%~dp0mvnw.cmd" -q package
if errorlevel 1 (
    set "STATUS_COMPILACAO=falhou - veja as mensagens acima"
) else (
    set "STATUS_COMPILACAO=ok - target\docbot.jar"
)
exit /b 0


:mostrar_resumo
echo.
echo ===============================================
echo   Resumo da instalacao
echo ===============================================
echo   Java ............... !STATUS_JAVA!
echo   Ollama ............. !STATUS_OLLAMA!
echo   Servidor Ollama .... !STATUS_SERVIDOR!
echo   nomic-embed-text ... !STATUS_EMBEDDING!
echo   llama3.2 ........... !STATUS_CHAT!
echo   Compilacao ......... !STATUS_COMPILACAO!
echo.
echo Para abrir o DocBot, rode: rodar.bat
echo Para a versao de console:  rodar.bat console
exit /b 0
