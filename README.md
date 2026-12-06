# DocBot

Assistente de estudos para desktop. Você coloca PDFs e TXTs (apostilas, slides, artigos) na pasta `documentos/` e faz perguntas em português numa janela.
O DocBot responde só com o conteúdo desses arquivos e mostra o documento e a página de onde tirou cada resposta.

A IA roda no próprio computador, com o [Ollama](https://ollama.com). Não há API paga e, depois de baixar os modelos, tudo funciona offline.

Trabalho final de Programação Orientada a Objetos: IFNMG, Ciência da Computação, 4º período, 2/2026.

---

## Começo rápido

### Windows

1. Baixe o projeto: `git clone https://github.com/VitorTavares2/docbot.git` (ou **Code > Download ZIP** no GitHub).
2. Dê dois cliques em **`instalar.bat`**. Se o Windows pedir permissão, clique em **Sim**.
3. Espere o resumo no fim. Os modelos de IA têm cerca de 2,3 GB.
4. Dê dois cliques em **`rodar.bat`**. Ele liga o Ollama e abre o DocBot.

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

## Como usar

1. Coloque os seus PDFs e TXTs na pasta `documentos/`. O botão **Abrir pasta** abre essa pasta.
2. Clique em **Atualizar documentos**. A barra embaixo mostra o progresso da leitura.
3. Digite a pergunta e aperte **Enter** ou **Enviar**.
4. Veja as fontes no painel da direita. Clique numa fonte para ler o trecho usado na resposta.

Os trechos ficam guardados no arquivo `docbot.db` (SQLite). Ao abrir o programa de novo, só os arquivos novos ou alterados são lidos.
Um arquivo apagado da pasta sai da lista na próxima atualização.

A pasta já vem com 5 documentos de exemplo: 3 PDFs (POO, estruturas de dados e sistema solar) e 2 TXTs fictícios (manual de cafeteira e regulamento de biblioteca).
Pergunte `o que é polimorfismo?`: a resposta deve citar a página 4 da apostila de POO.
O roteiro completo de testes está em [ROTEIRO_DE_TESTES.md](ROTEIRO_DE_TESTES.md).

## Comandos do dia a dia

| Windows | Linux / macOS | O que faz |
|---|---|---|
| `rodar.bat` | `./rodar.sh` | Liga o Ollama, compila e abre a janela do DocBot. |
| `rodar.bat console` | `./rodar.sh console` | Abre a versão de console (um PDF por vez, sem banco). |
| `rodar.bat testes` | `./rodar.sh testes` | Roda os testes automáticos (JUnit 5). |
| `mvnw.cmd package` | `./mvnw package` | Só compila. O jar fica em `target/docbot.jar`. |

O Maven não precisa estar instalado: o `mvnw` (Maven Wrapper) baixa a versão certa na primeira compilação.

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
4. Ligue o Ollama: `ollama serve` (ou abra o aplicativo do Ollama).
5. Compile com `./mvnw package` (Windows: `mvnw.cmd package`).
6. Rode com `java -jar target/docbot.jar`, a partir da pasta do projeto.

## Problemas comuns

| Mensagem ou sintoma | O que fazer |
|---|---|
| "O Ollama não está ligado" | Feche o DocBot e abra pelo `rodar.bat` ou `./rodar.sh`: ele liga o servidor. No Windows, não feche a janela "Ollama". |
| "O modelo llama3.2 não está instalado" | Rode `ollama pull llama3.2`. |
| "Este PDF não tem texto" | O PDF é escaneado (só imagem). Use um PDF com texto selecionável. |
| O download dos modelos parou | Rode o instalador de novo. O download continua de onde parou. |
| `permission denied` no `./rodar.sh` | Rode `chmod +x rodar.sh instalar.sh mvnw` ou use `bash rodar.sh`. |
| A resposta demora | Sem placa de vídeo, o `llama3.2` leva de 10 a 60 segundos por resposta. |

---

## Como funciona (RAG)

O DocBot usa **RAG** (Geração Aumentada por Recuperação):

1. **Indexação** (uma vez por documento): o DocBot lê o texto, divide em trechos de cerca de 800 caracteres com 100 de sobreposição e gera um embedding (vetor de números) para cada trecho. Os trechos e os embeddings ficam no SQLite.
2. **Consulta** (a cada pergunta): o DocBot gera o embedding da pergunta e compara com todos os trechos pela **similaridade de cosseno**. Depois, ele envia os 4 trechos mais parecidos para o modelo de chat, junto com a pergunta.

O cálculo do cosseno está em [`Similaridade.java`](src/main/java/br/edu/ifnmg/docbot/rag/Similaridade.java), escrito à mão.

## Estrutura do código

```
src/main/java/br/edu/ifnmg/docbot/
├── Main.java          abre a TelaPrincipal
├── MainConsole.java   versão de console (demonstração)
├── modelo/    dados: Documento, Trecho, TrechoEncontrado, Mensagem, RespostaDoBot, Configuracao
├── leitor/    leitura de arquivos (herança: Leitor -> LeitorPDF, LeitorTXT; FabricaLeitor escolhe)
├── ia/        conversa com o Ollama (interface ProvedorLLM -> ProvedorOllama)
├── rag/       Fatiador, Similaridade, Buscador, MontadorDePrompt e ServicoRAG (junta tudo)
├── dao/       SQLite: ConexaoSQLite, CriadorDeTabelas, DocumentoDAO, TrechoDAO
├── ui/        TelaPrincipal (JFrame)
│   └── tarefa/  SwingWorkers: AtualizarDocumentosWorker, PerguntarWorker
└── util/      ConversorDeVetor (double[] <-> bytes do banco)
```

Regras: a tela só fala com o `ServicoRAG`; o `ServicoRAG` fala com os DAOs e com o Ollama.
Toda tarefa demorada roda num `SwingWorker`, então a janela nunca trava.

Tecnologias: Java 17, Maven, Swing, SQLite (`sqlite-jdbc`), Apache PDFBox 3, Gson e JUnit 5. Não há outras dependências.

## Escopo

O escopo foi simplificado em relação ao [`SPEC.md`](SPEC.md) original: não há cadastro, login, histórico de conversas nem tela de configurações.
O DocBot usa uma lista fixa de documentos (a pasta `documentos/`), responde perguntas numa janela (JFrame), mostra as fontes e guarda os trechos no SQLite.
