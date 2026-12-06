#!/usr/bin/env bash
# Liga o Ollama se precisar, compila e abre o DocBot.
# Uso: ./rodar.sh            abre o DocBot
#      ./rodar.sh console    abre a versão de console
#      ./rodar.sh testes     roda os testes automáticos
set -u
cd "$(dirname "$0")"

URL_DO_OLLAMA="http://localhost:11434"
SEGUNDOS_ESPERANDO_O_OLLAMA=30
modo="${1:-app}"

ollama_responde() {
    curl -sf -o /dev/null -m 2 "$URL_DO_OLLAMA/api/tags"
}

ligar_ollama() {
    if ollama_responde; then
        return 0
    fi
    if ! command -v ollama >/dev/null 2>&1; then
        return 1
    fi
    echo "Ligando o Ollama em segundo plano (log em ollama.log)..."
    nohup ollama serve > ollama.log 2>&1 &
    for segundo in $(seq 1 "$SEGUNDOS_ESPERANDO_O_OLLAMA"); do
        sleep 1
        if ollama_responde; then
            return 0
        fi
    done
    return 1
}

# No macOS, o Java do Homebrew não entra no PATH sozinho.
if command -v brew >/dev/null 2>&1 && [ -d "$(brew --prefix openjdk@17 2>/dev/null)/bin" ]; then
    export PATH="$(brew --prefix openjdk@17)/bin:$PATH"
fi

case "$modo" in
    testes)
        sh ./mvnw test
        ;;
    app|console)
        if ! ligar_ollama; then
            echo "O Ollama não ligou. Rode primeiro: bash instalar.sh"
            exit 1
        fi
        echo "Compilando..."
        if ! sh ./mvnw -q package -DskipTests; then
            echo "A compilação falhou. Veja as mensagens acima."
            exit 1
        fi
        if [ "$modo" = "console" ]; then
            java -cp target/docbot.jar br.edu.ifnmg.docbot.MainConsole
        else
            java -jar target/docbot.jar
        fi
        ;;
    *)
        echo "Modo desconhecido: $modo"
        echo "Use: ./rodar.sh [app | console | testes]"
        exit 1
        ;;
esac
