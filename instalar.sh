#!/usr/bin/env bash
# Instala tudo que o DocBot precisa no Linux (ou macOS) e compila o projeto.
# Pode rodar de novo quantas vezes quiser: o que já estiver instalado é pulado.
# Uso: bash instalar.sh
set -u
cd "$(dirname "$0")"

URL_DO_OLLAMA="http://localhost:11434"
TENTATIVAS_DE_DOWNLOAD=5
SEGUNDOS_ESPERANDO_O_OLLAMA=30

status_java="falhou"
status_ollama="falhou"
status_servidor="falhou"
status_embedding="falhou"
status_chat="falhou"
status_compilacao="falhou"

# Quem já é root (ex.: container) não tem sudo e nem precisa dele.
if [ "$(id -u)" -eq 0 ]; then SUDO=""; else SUDO="sudo"; fi

detectar_gerenciador() {
    if [ "$(uname -s)" = "Darwin" ]; then echo "brew"
    elif command -v apt-get >/dev/null 2>&1; then echo "apt"
    elif command -v dnf >/dev/null 2>&1; then echo "dnf"
    elif command -v pacman >/dev/null 2>&1; then echo "pacman"
    elif command -v zypper >/dev/null 2>&1; then echo "zypper"
    else echo "desconhecido"
    fi
}

instalar_pacotes() {
    case "$GERENCIADOR" in
        apt)    $SUDO apt-get install -y "$@" ;;
        dnf)    $SUDO dnf install -y "$@" ;;
        pacman) $SUDO pacman -Sy --noconfirm --needed "$@" ;;
        zypper) $SUDO zypper --non-interactive install "$@" ;;
        brew)   brew install "$@" ;;
        *)      return 1 ;;
    esac
}

instalar_ferramentas_basicas() {
    echo "[1/6] Ferramentas básicas (curl e unzip)"
    # O mvnw precisa do unzip: sem ele, baixa o Maven em .tar.gz e a conferência do download falha.
    if command -v curl >/dev/null 2>&1 && command -v unzip >/dev/null 2>&1; then
        echo "      Já instaladas."
        return
    fi
    instalar_pacotes curl unzip
}

versao_do_java() {
    local versao=""
    if command -v java >/dev/null 2>&1; then
        # "java -version" escreve algo como: openjdk version "17.0.12" 2024-07-16
        versao=$(java -version 2>&1 | awk -F'"' '/version/ {print $2; exit}' \
            | awk -F'[.-]' '{ if ($1 == "1") print $2; else print $1 }')
    fi
    echo "${versao:-0}"
}

# No macOS, o Homebrew não coloca o openjdk@17 no PATH sozinho.
adicionar_java_do_brew_no_path() {
    if [ "$GERENCIADOR" = "brew" ] && [ -d "$(brew --prefix openjdk@17 2>/dev/null)/bin" ]; then
        export PATH="$(brew --prefix openjdk@17)/bin:$PATH"
    fi
}

instalar_java() {
    echo "[2/6] Java 17 ou superior"
    adicionar_java_do_brew_no_path
    if [ "$(versao_do_java)" -ge 17 ]; then
        echo "      Já instalado: Java $(versao_do_java)."
        status_java="ok - Java $(versao_do_java)"
        return
    fi
    echo "      Instalando o JDK 17..."
    case "$GERENCIADOR" in
        apt)    instalar_pacotes openjdk-17-jdk || instalar_pacotes openjdk-21-jdk || instalar_pacotes default-jdk ;;
        dnf)    instalar_pacotes java-17-openjdk-devel || instalar_pacotes java-21-openjdk-devel ;;
        pacman) instalar_pacotes jdk17-openjdk ;;
        zypper) instalar_pacotes java-17-openjdk-devel ;;
        brew)   instalar_pacotes openjdk@17 ;;
    esac
    adicionar_java_do_brew_no_path
    if [ "$(versao_do_java)" -ge 17 ]; then
        status_java="ok - Java $(versao_do_java)"
    fi
}

instalar_ollama() {
    echo "[3/6] Ollama"
    if command -v ollama >/dev/null 2>&1; then
        echo "      Já instalado."
        status_ollama="ok"
        return
    fi
    echo "      Instalando o Ollama (pode pedir a sua senha)..."
    if [ "$GERENCIADOR" = "brew" ]; then
        brew install ollama
    else
        curl -fsSL https://ollama.com/install.sh | sh
    fi
    if command -v ollama >/dev/null 2>&1; then
        status_ollama="ok"
    fi
}

ollama_responde() {
    curl -sf -o /dev/null -m 2 "$URL_DO_OLLAMA/api/tags"
}

ligar_ollama() {
    echo "[4/6] Servidor do Ollama"
    if ollama_responde; then
        echo "      Já está ligado."
        status_servidor="ok"
        return
    fi
    if ! command -v ollama >/dev/null 2>&1; then
        return
    fi
    # Sem systemd (ex.: WSL), o servidor não sobe sozinho; o nohup o mantém vivo depois do script.
    echo "      Ligando o Ollama em segundo plano (log em ollama.log)..."
    nohup ollama serve > ollama.log 2>&1 &
    for segundo in $(seq 1 "$SEGUNDOS_ESPERANDO_O_OLLAMA"); do
        sleep 1
        if ollama_responde; then
            status_servidor="ok"
            return
        fi
    done
}

baixar_modelo() {
    local modelo="$1"
    if ollama show "$modelo" >/dev/null 2>&1; then
        echo "      $modelo: já baixado."
        return 0
    fi
    # A rede pode cair no meio. O Ollama continua o download de onde parou.
    for tentativa in $(seq 1 "$TENTATIVAS_DE_DOWNLOAD"); do
        echo "      Baixando $modelo - tentativa $tentativa de $TENTATIVAS_DE_DOWNLOAD (pode levar vários minutos)..."
        if ollama pull "$modelo"; then
            return 0
        fi
        sleep 5
    done
    return 1
}

baixar_modelos() {
    echo "[5/6] Modelos de IA (cerca de 2,3 GB no total)"
    if [ "$status_servidor" != "ok" ]; then
        echo "      Pulado: o servidor do Ollama não está ligado."
        return
    fi
    if baixar_modelo nomic-embed-text; then status_embedding="ok"; fi
    if baixar_modelo llama3.2; then status_chat="ok"; fi
}

compilar() {
    echo "[6/6] Compilando o DocBot. Na primeira vez o Maven e as bibliotecas são baixados."
    chmod +x mvnw rodar.sh instalar.sh 2>/dev/null
    if sh ./mvnw -q package; then
        status_compilacao="ok - target/docbot.jar"
    fi
}

mostrar_resumo() {
    echo
    echo "==============================================="
    echo "  Resumo da instalação"
    echo "==============================================="
    printf "  %-18s %s\n" "Java" "$status_java"
    printf "  %-18s %s\n" "Ollama" "$status_ollama"
    printf "  %-18s %s\n" "Servidor Ollama" "$status_servidor"
    printf "  %-18s %s\n" "nomic-embed-text" "$status_embedding"
    printf "  %-18s %s\n" "llama3.2" "$status_chat"
    printf "  %-18s %s\n" "Compilação" "$status_compilacao"
    echo
    echo "Para abrir o DocBot, rode: ./rodar.sh"
    echo "Para a versão de console:  ./rodar.sh console"
}

GERENCIADOR="$(detectar_gerenciador)"
echo "==============================================="
echo "  DocBot - instalação ($(uname -s), gerenciador: $GERENCIADOR)"
echo "==============================================="
if [ "$GERENCIADOR" = "desconhecido" ]; then
    echo "Não reconheci o gerenciador de pacotes. Instale o JDK 17, o curl e o unzip manualmente."
fi
if [ "$GERENCIADOR" = "apt" ]; then
    $SUDO apt-get update -y
fi

instalar_ferramentas_basicas
instalar_java
instalar_ollama
ligar_ollama
baixar_modelos
compilar
mostrar_resumo
