# DocBot

Assistente de estudos para desktop. Você importa PDFs e TXTs (apostilas, slides, artigos) e faz perguntas em português.
O DocBot responde só com o conteúdo desses arquivos e mostra o documento e a página de onde tirou cada resposta.

A IA roda no próprio computador, com o [Ollama](https://ollama.com). Não há API paga e, depois de baixar os modelos, tudo funciona offline.

Trabalho final de Programação Orientada a Objetos: IFNMG, Ciência da Computação, 4º período, 2/2026.

---

## Começo rápido

### Windows

1. Baixe o projeto: `git clone https://github.com/VitorTavares2/docbot.git` (ou **Code > Download ZIP** no GitHub).
2. Abra a pasta e dê dois cliques em **`instalar.bat`**.
3. Se o Windows perguntar "Deseja permitir que este app faça alterações?", clique em **Sim**.
4. Espere o resumo no fim. Os modelos de IA têm cerca de 2,3 GB.
5. Dê dois cliques em **`rodar.bat`**.

### Linux (Ubuntu, Debian, Fedora, Arch, openSUSE) e macOS

```bash
git clone https://github.com/VitorTavares2/docbot.git
cd docbot
bash instalar.sh      # pede a senha do sudo para instalar o Java e o Ollama
./rodar.sh
```

O instalador pode rodar de novo sem problema. Ele pula o que já está instalado, e um download interrompido continua de onde parou.

> O repositório é privado. Num PC novo, entre na sua conta do GitHub antes de clonar (`gh auth login`), ou baixe o ZIP com a conta aberta no navegador.

---

## Comandos do dia a dia

| Windows | Linux / macOS | O que faz |
|---|---|---|
| `rodar.bat` | `./rodar.sh` | Liga o Ollama, compila e abre o DocBot. |
| `rodar.bat console` | `./rodar.sh console` | Abre a versão de console. |
| `rodar.bat testes` | `./rodar.sh testes` | Roda os testes automáticos (JUnit 5). |
| `mvnw.cmd package` | `./mvnw package` | Só compila. O jar fica em `target/docbot.jar`. |

O Maven não precisa estar instalado: o `mvnw` (Maven Wrapper) baixa a versão certa na primeira compilação.

## Teste rápido com a apostila de exemplo

1. Rode `rodar.bat console` (Windows) ou `./rodar.sh console` (Linux).
2. No caminho do PDF, digite `exemplos/apostila_poo_exemplo.pdf`.
3. Pergunte: `o que é polimorfismo?`
4. Confira se a resposta cita a página 4. Essa é a página sobre polimorfismo.
5. Digite `sair` para fechar.

---

## O que o instalador instala

| Item | Para que serve | Como |
|---|---|---|
| JDK 17 ou superior | Compila e roda o Java | Windows: Eclipse Temurin pelo `winget`. Linux: OpenJDK pelo gerenciador de pacotes. macOS: `brew`. |
| curl e unzip (só Linux) | Downloads do Ollama e do Maven | Gerenciador de pacotes. |
| Ollama | Roda a IA no computador | Windows: `winget`. Linux: script oficial. macOS: `brew`. |
| `nomic-embed-text` | Transforma texto em vetor de 768 números | `ollama pull`, cerca de 270 MB. |
| `llama3.2` | Escreve as respostas | `ollama pull`, cerca de 2 GB. |

## Instalação manual (sem os scripts)

1. Instale o JDK 17 ou superior: <https://adoptium.net>.
2. Instale o Ollama: <https://ollama.com/download>.
3. Baixe os modelos:
   ```
   ollama pull nomic-embed-text
   ollama pull llama3.2
   ```
4. Compile com `./mvnw package` (Windows: `mvnw.cmd package`). Com o Maven instalado, `mvn package` também funciona.
5. Rode com `java -jar target/docbot.jar`.

## Problemas comuns

| Mensagem ou sintoma | O que fazer |
|---|---|
| "O Ollama não está ligado" | Rode `rodar.bat` ou `./rodar.sh`: ele liga o servidor. No Windows, não feche a janela minimizada "Ollama". |
| "O modelo llama3.2 não está instalado" | Rode `ollama pull llama3.2`. |
| O download dos modelos parou | Rode o instalador de novo. O download continua de onde parou. |
| `permission denied` no `./rodar.sh` | Rode `chmod +x rodar.sh instalar.sh mvnw` ou use `bash rodar.sh`. |
| A resposta demora | Sem placa de vídeo, o `llama3.2` leva de 10 a 60 segundos por resposta. |

---

## Como funciona (RAG)

O DocBot usa **RAG** (Geração Aumentada por Recuperação):

1. **Indexação** (uma vez por documento): o DocBot lê o texto, divide em trechos de cerca de 800 caracteres com 100 de sobreposição e gera um embedding (vetor de números) para cada trecho.
2. **Consulta** (a cada pergunta): o DocBot gera o embedding da pergunta e compara com todos os trechos pela **similaridade de cosseno**. Depois, ele envia os 4 trechos mais parecidos para o modelo de chat, junto com a pergunta.

O cálculo do cosseno está em [`Similaridade.java`](src/main/java/br/edu/ifnmg/docbot/rag/Similaridade.java), escrito à mão.

## Estrutura do código

```
src/main/java/br/edu/ifnmg/docbot/
├── Main.java / MainConsole.java   pontos de entrada
├── modelo/    dados: Trecho, Mensagem, Configuracao...
├── leitor/    leitura de PDF e TXT (herança: Leitor -> LeitorPDF)
├── ia/        conversa com o Ollama (interface ProvedorLLM)
├── rag/       fatiar, comparar, buscar e montar o prompt
├── dao/       banco SQLite
├── servico/   regras usadas pelas telas
├── ui/        telas Swing
├── util/      hash de senha, conversão de vetor, exportação
└── mcp/       extra: integração com o Claude Desktop
```

Tecnologias: Java 17, Maven, Swing, SQLite (`sqlite-jdbc`), Apache PDFBox 3, Gson e JUnit 5. Não há outras dependências.

## Andamento

- [x] Etapa 0: ambiente, `pom.xml`, pacotes e scripts de instalação
- [x] Etapa 1: fluxo mínimo no console
- [ ] Etapa 2: persistência (SQLite) e leitores
- [ ] Etapa 3: telas principais
- [ ] Etapa 4: login, histórico e configurações
- [ ] Etapa 5: acabamento
- [ ] Etapa 6 (extra): MCP para o Claude Desktop

A especificação completa está em [`SPEC.md`](SPEC.md).
