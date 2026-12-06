# DocBot: spec para implementação

> **Para o Claude Code:** este arquivo é o pedido completo. Leia tudo antes de começar. **Primeiro faça a seção 0 (instalação automática) inteira, sem parar e sem me perguntar nada.** Depois implemente **etapa por etapa** (seção 12), na ordem, e pare ao fim de cada etapa para eu testar. Antes de escrever código, releia a seção 2 (regras de estilo): ela vale mais que qualquer outra preferência sua.

---

## Antes de colar (para o Vitor, não para o Claude Code)

O texto deste arquivo **não libera permissões sozinho**. Quem decide se o Claude Code pede confirmação é a configuração da sessão. Para ele instalar e compilar sem parar:

1. Crie a pasta do projeto (ex.: `C:\projetos\docbot`) e, dentro dela, o arquivo `.claude/settings.json` com:

```json
{
  "permissions": {
    "defaultMode": "acceptEdits",
    "allow": [
      "Bash(winget *)",
      "Bash(java *)",
      "Bash(javac *)",
      "Bash(mvn *)",
      "Bash(ollama *)",
      "Bash(where *)",
      "Bash(which *)",
      "Bash(curl *)",
      "Bash(powershell *)",
      "Bash(brew *)",
      "Bash(sudo apt *)",
      "Bash(mkdir *)",
      "Bash(git *)",
      "WebFetch"
    ]
  }
}
```

   Isso libera editar os arquivos do projeto e rodar só esses comandos sem perguntar. Qualquer outro comando continua pedindo confirmação.

2. Abra o terminal nessa pasta e rode `claude`. Cole este arquivo (ou salve como `SPEC.md` na pasta e diga: "leia o SPEC.md e comece").

**Alternativa sem nenhuma pergunta:** `claude --dangerously-skip-permissions`. **Risco:** ele pode rodar qualquer comando e apagar ou alterar qualquer arquivo do PC sem avisar. Use só numa pasta dedicada.

**Uma coisa que nenhuma configuração pula:** no Windows, o instalador do JDK e do Ollama pode abrir a janela do UAC ("Deseja permitir que este app faça alterações?"). Ela é do próprio Windows e precisa do seu clique. Para não travar, abra o terminal **como administrador** ou fique por perto nos primeiros minutos.

---

## 0. Instalação automática (fazer primeiro, sem pausar e sem perguntar)

**Claude Code:** instale e configure tudo que o projeto precisa para rodar neste PC. Não me pergunte nada nesta seção, não peça confirmação entre os passos e não pare até o fim. Se um passo falhar, tente a alternativa listada; se a alternativa também falhar, anote o erro e **siga para o próximo passo**. No fim, mostre um resumo do que ficou instalado e do que falhou.

### 0.1 Descobrir o sistema
- Detecte o sistema operacional (Windows, Linux ou macOS) e use os comandos correspondentes abaixo.
- Antes de instalar qualquer coisa, **verifique se já existe** (`java -version`, `mvn -v`, `ollama --version`). Se já existe e atende a versão, pule.

### 0.2 JDK 17 (ou superior)
| Sistema | Comando |
|---|---|
| Windows | `winget install --id EclipseAdoptium.Temurin.17.JDK -e --accept-source-agreements --accept-package-agreements --silent` |
| Linux (Debian/Ubuntu) | `sudo apt update && sudo apt install -y openjdk-17-jdk` |
| macOS | `brew install openjdk@17` |

- Confirme com `java -version` e `javac -version`. Se o terminal não enxergar o Java logo após instalar, procure a pasta de instalação (ex.: `C:\Program Files\Eclipse Adoptium\jdk-17*`) e use o caminho completo nesta sessão. Ajuste `JAVA_HOME` se o Maven reclamar.

### 0.3 Maven
| Sistema | Comando |
|---|---|
| Windows | `winget install --id Apache.Maven -e --accept-source-agreements --accept-package-agreements --silent`. Se esse id não existir (confira com `winget search maven`), baixe o zip binário mais recente de https://maven.apache.org/download.cgi com PowerShell (`Invoke-WebRequest`), extraia em `C:\tools\maven` e use `C:\tools\maven\bin\mvn.cmd`. |
| Linux | `sudo apt install -y maven` |
| macOS | `brew install maven` |

- Confirme com `mvn -v`.

### 0.4 Ollama
| Sistema | Comando |
|---|---|
| Windows | `winget install --id Ollama.Ollama -e --accept-source-agreements --accept-package-agreements --silent` |
| Linux | `curl -fsSL https://ollama.com/install.sh \| sh` |
| macOS | `brew install ollama` |

- Garanta que o servidor está rodando: teste `curl http://localhost:11434/api/tags`. Se não responder, inicie `ollama serve` **em segundo plano** (sem prender o terminal) e espere alguns segundos antes de testar de novo.

### 0.5 Modelos de IA
Rode um depois do outro (cada um pode levar vários minutos; espere terminar, não interrompa):

```
ollama pull nomic-embed-text
ollama pull llama3.2
```

- Confirme com `ollama list` que os dois aparecem.
- Teste do embedding: `POST http://localhost:11434/api/embed` com `{"model":"nomic-embed-text","input":"teste"}` deve devolver um vetor de 768 números.
- Teste do chat: `ollama run llama3.2 "Responda só: ok"`.
- `qwen2.5` é **opcional**: não baixe agora. Ele só aparece como opção nas configurações.

### 0.6 Projeto
- Crie o projeto Maven na pasta atual (Etapa 0 da seção 12): `pom.xml`, pacotes, `.gitignore`, `README.md`.
- Rode `mvn -q package` para o Maven já baixar sqlite-jdbc, PDFBox, Gson e JUnit. Isso precisa terminar sem erro.

### 0.7 Resumo da instalação
Mostre uma tabela: item, versão instalada, status (ok / falhou + motivo). Só depois disso comece a Etapa 1.

---

## 1. O que é o projeto

O **DocBot** é um assistente de estudos para desktop, feito como trabalho final de **Programação Orientada a Objetos (POO)** no IFNMG (Ciência da Computação, 4º período, 2/2026).

O usuário importa PDFs e TXTs (apostilas, slides, artigos) e faz perguntas em português. O DocBot responde **usando só o conteúdo desses arquivos** e mostra **de qual documento e de qual página** tirou a resposta.

A técnica usada é **RAG** (Geração Aumentada por Recuperação):

1. **Indexação** (uma vez por documento): ler o texto, dividir em trechos de ~800 caracteres com sobreposição de 100, gerar um embedding (vetor de números) para cada trecho e salvar no banco.
2. **Consulta** (a cada pergunta): gerar o embedding da pergunta, comparar com todos os trechos por **similaridade de cosseno** (implementada à mão), pegar os 4 mais parecidos, montar um prompt com eles e pedir a resposta ao modelo de chat.

**Custo zero:** nada de API paga. A IA roda localmente no **Ollama**.

---

## 2. Regras de estilo do código (OBRIGATÓRIAS)

O código vai ser lido e apresentado por um aluno para o professor. Ele precisa ser **limpo, simples e fácil de entender por alguém que está aprendendo Java**.

### 2.1 Princípios

- **Funções pequenas e separadas.** Cada método faz uma coisa só. Alvo: até ~20 linhas. Se passou disso, quebre em métodos privados com nomes que expliquem o passo.
- **Nada de aninhamento profundo.** No máximo 2 níveis de `if`/`for` dentro de um método. Prefira **retorno antecipado** (`if (x == null) return;`) a `if` dentro de `if`.
- **Nomes humanizados, em português**, que digam o que a coisa é ou faz: `calcularSimilaridade`, `buscarTrechosMaisParecidos`, `montarPromptComTrechos`, `listaDeDocumentos`, `quantidadeDeTrechos`. Nada de `tmp`, `aux`, `x1`, `res`, `obj`, `doIt`. Variável de laço `i` só em laço numérico simples.
- **Uma classe, uma responsabilidade.** Tela não acessa banco nem Ollama. Tela chama serviço; serviço chama DAO e provedor.
- **Comentários curtos explicando o "porquê"**, não o óbvio. Javadoc curto (1 a 3 linhas) em classes e métodos públicos, em português.
- **Constantes com nome** em vez de números mágicos: `TAMANHO_DO_TRECHO = 800`, `SOBREPOSICAO = 100`, `QUANTIDADE_DE_TRECHOS_NA_BUSCA = 4`.
- **Mensagens de erro em português, claras para o usuário** ("O Ollama não está ligado. Abra o Ollama e tente de novo.").

### 2.2 Java do dia a dia (o que PODE usar)

- Java **17** como versão de compilação, mas escrevendo código no estilo clássico.
- Classes, interfaces, classes abstratas, herança, enums simples, genéricos simples (`Dao<T>`, `List<Trecho>`).
- `for` clássico e `for-each`, `if/else`, `switch` tradicional (com `case:` e `break`).
- `ArrayList`, `HashMap`, `List`, `Map`.
- `try/catch/finally` e **try-with-resources** (para conexões, streams e arquivos).
- Lambdas **só** em listeners de botão e `SwingUtilities.invokeLater`, de uma linha que chama um método com nome:
  `botaoImportar.addActionListener(e -> importarDocumento());`
- `java.net.http.HttpClient`, `PreparedStatement`, `SwingWorker`, `Properties`, `MessageDigest`, `ObjectOutputStream`.

### 2.3 O que NÃO usar

- **`record`, `sealed`, `permits`, `var`**, text blocks (`"""`), `switch` com seta (`case X ->`) ou como expressão, pattern matching (`instanceof Tipo t`), `yield`.
- **Streams encadeados** (`.stream().filter().map().collect()`). Use laço `for` comum. (`Collections.sort` com um `Comparator` em classe ou lambda simples é ok.)
- `Optional` encadeado, `CompletableFuture`, programação reativa, virtual threads.
- Classes anônimas grandes e classes internas aninhadas em vários níveis. Se a classe tem lógica, ela ganha arquivo próprio.
- Frameworks (Spring, Hibernate, JavaFX, Lombok) e bibliotecas além das listadas na seção 3.
- Reflexão, anotações customizadas, padrões "espertos" (builders fluentes gigantes, generics complexos tipo `<T extends Comparable<? super T>>`).
- Método com mais de 4 parâmetros: crie um objeto do modelo para agrupar.

### 2.4 Exemplo do estilo esperado

```java
/** Compara dois vetores e diz o quanto eles apontam para a mesma direção (1 = iguais, 0 = sem relação). */
public static double calcularCosseno(double[] vetorA, double[] vetorB) {
    if (vetorA.length != vetorB.length) {
        throw new IllegalArgumentException("Os vetores precisam ter o mesmo tamanho.");
    }

    double produtoEscalar = 0;
    double somaDosQuadradosDeA = 0;
    double somaDosQuadradosDeB = 0;

    for (int i = 0; i < vetorA.length; i++) {
        produtoEscalar += vetorA[i] * vetorB[i];
        somaDosQuadradosDeA += vetorA[i] * vetorA[i];
        somaDosQuadradosDeB += vetorB[i] * vetorB[i];
    }

    if (somaDosQuadradosDeA == 0 || somaDosQuadradosDeB == 0) {
        return 0;
    }
    return produtoEscalar / (Math.sqrt(somaDosQuadradosDeA) * Math.sqrt(somaDosQuadradosDeB));
}
```

E o que **não** queremos:

```java
// NÃO: stream encadeado, var, lambda complexa
var top = trechos.stream().map(t -> Map.entry(t, cos(q, t.emb()))).sorted(...).limit(k).toList();
```

No lugar disso: um método `calcularPontuacoes(...)` com `for`, um método `ordenarPorPontuacao(...)` e um método `pegarOsPrimeiros(...)`.

---

## 3. Tecnologias

| Item | Escolha |
|---|---|
| Linguagem | Java 17 (sem frameworks) |
| Build | **Maven** (`pom.xml` simples, empacotando um jar executável com dependências via `maven-assembly-plugin` ou `maven-shade-plugin`) |
| Interface | Swing (JFrame, JDialog, JTable, JProgressBar) |
| Banco | SQLite via JDBC (`org.xerial:sqlite-jdbc`) |
| PDF | Apache PDFBox (versão 3.x: `Loader.loadPDF(file)` + `PDFTextStripper` página a página) |
| JSON | Gson (`com.google.code.gson:gson`) |
| HTTP | `java.net.http.HttpClient` (já vem no JDK) |
| IA | Ollama local: `nomic-embed-text` (embeddings, 768 números) e `llama3.2` (chat). `qwen2.5` como alternativa nas configurações. |

Use as versões estáveis mais recentes dessas três dependências. **Nenhuma outra dependência**, exceto **JUnit 5** só para os testes da seção 11 (escopo `test`).

---

## 4. Estrutura de pacotes

Pacote raiz: `br.edu.ifnmg.docbot`

```
src/main/java/br/edu/ifnmg/docbot/
├── Main.java                      # abre a TelaLogin
├── MainConsole.java               # versão de console da Etapa 1 (fica no projeto como demonstração)
├── modelo/
│   ├── Usuario.java
│   ├── Documento.java
│   ├── StatusDocumento.java       # enum: PENDENTE, INDEXANDO, PRONTO, ERRO
│   ├── Trecho.java
│   ├── TrechoEncontrado.java      # trecho + pontuação de similaridade
│   ├── Conversa.java              # Serializable
│   ├── Mensagem.java              # Serializable
│   ├── RespostaDoBot.java         # texto da resposta + lista de TrechoEncontrado
│   └── Configuracao.java
├── leitor/
│   ├── Leitor.java                # abstrata
│   ├── LeitorPDF.java
│   ├── LeitorTXT.java
│   ├── FabricaLeitor.java
│   └── LeituraException.java
├── ia/
│   ├── ProvedorLLM.java           # interface
│   ├── ProvedorOllama.java
│   └── ProvedorIndisponivelException.java
├── rag/
│   ├── Fatiador.java              # divide texto em trechos
│   ├── Similaridade.java          # cosseno
│   ├── Buscador.java              # top-k trechos
│   ├── MontadorDePrompt.java
│   └── ServicoRAG.java            # junta tudo: indexar e perguntar
├── dao/
│   ├── ConexaoSQLite.java
│   ├── CriadorDeTabelas.java
│   ├── Dao.java                   # interface genérica
│   ├── UsuarioDAO.java
│   ├── DocumentoDAO.java
│   ├── TrechoDAO.java
│   ├── ConversaDAO.java
│   └── MensagemDAO.java
├── servico/
│   ├── ServicoUsuario.java        # cadastro e login
│   ├── ServicoDocumento.java      # importar, listar, excluir, reindexar
│   ├── ServicoConversa.java       # salvar, listar, renomear, excluir
│   └── ServicoConfiguracao.java   # ler e gravar docbot.properties
├── ui/
│   ├── TelaLogin.java
│   ├── TelaBiblioteca.java
│   ├── TelaChat.java
│   ├── TelaHistorico.java
│   ├── TelaConfiguracoes.java
│   ├── DialogoCadastro.java
│   ├── DialogoIndexacao.java
│   ├── DialogoFonte.java
│   ├── ModeloTabelaDocumentos.java   # AbstractTableModel
│   ├── ModeloTabelaConversas.java    # AbstractTableModel
│   └── tarefa/
│       ├── IndexarWorker.java
│       └── PerguntarWorker.java
├── util/
│   ├── GeradorDeHash.java         # SHA-256
│   ├── ConversorDeVetor.java      # double[] <-> byte[]
│   └── ExportadorConversa.java    # serialização .docbot
└── mcp/                           # EXTRA (Etapa 6)
    └── ServidorMCP.java
```

---

## 5. Modelo (entidades)

Todas com **atributos privados**, construtor vazio, construtor com os campos principais, getters e setters. `toString()` útil para depuração. Datas como `LocalDateTime` no Java e texto ISO (`2026-12-06T15:30:00`) no banco.

| Classe | Atributos |
|---|---|
| `Usuario` | `int id`, `String nome`, `String login`, `String senhaHash`, `LocalDateTime criadoEm` |
| `Documento` | `int id`, `int usuarioId`, `String nome`, `String caminho`, `String tipo` ("PDF"/"TXT"), `int paginas`, `int quantidadeDeTrechos`, `StatusDocumento status`, `LocalDateTime criadoEm` |
| `Trecho` | `int id`, `int documentoId`, `String nomeDoDocumento` (só leitura, vem do JOIN), `int pagina`, `int ordem`, `String texto`, `double[] embedding` |
| `TrechoEncontrado` | `Trecho trecho`, `double pontuacao` |
| `Conversa` | `int id`, `int usuarioId`, `String titulo`, `LocalDateTime criadaEm`, `List<Mensagem> mensagens` |
| `Mensagem` | `int id`, `int conversaId`, `String papel` ("user"/"assistant"/"system"), `String conteudo`, `String fontes`, `LocalDateTime criadaEm` |
| `RespostaDoBot` | `String texto`, `List<TrechoEncontrado> fontes` |
| `Configuracao` | `String enderecoOllama` (padrão `http://localhost:11434`), `String modeloEmbedding` (`nomic-embed-text`), `String modeloChat` (`llama3.2`), `int tamanhoDoTrecho` (800), `int sobreposicao` (100), `int quantidadeDeTrechosNaBusca` (4) |

`Conversa` e `Mensagem` implementam `Serializable` (com `serialVersionUID`).

---

## 6. Banco de dados (SQLite)

Arquivo único `docbot.db` na pasta onde o programa roda. `ConexaoSQLite` abre a conexão, executa `PRAGMA foreign_keys = ON` e entrega a `Connection`. `CriadorDeTabelas` roda os `CREATE TABLE IF NOT EXISTS` na primeira execução.

```sql
CREATE TABLE IF NOT EXISTS usuario (
  id          INTEGER PRIMARY KEY AUTOINCREMENT,
  nome        TEXT NOT NULL,
  login       TEXT NOT NULL UNIQUE,
  senha_hash  TEXT NOT NULL,
  criado_em   TEXT NOT NULL
);

CREATE TABLE IF NOT EXISTS documento (
  id          INTEGER PRIMARY KEY AUTOINCREMENT,
  usuario_id  INTEGER NOT NULL REFERENCES usuario(id),
  nome        TEXT NOT NULL,
  caminho     TEXT NOT NULL,
  tipo        TEXT NOT NULL,          -- PDF ou TXT
  paginas     INTEGER,
  status      TEXT NOT NULL,          -- PENDENTE, INDEXANDO, PRONTO, ERRO
  criado_em   TEXT NOT NULL
);

CREATE TABLE IF NOT EXISTS trecho (
  id            INTEGER PRIMARY KEY AUTOINCREMENT,
  documento_id  INTEGER NOT NULL REFERENCES documento(id) ON DELETE CASCADE,
  pagina        INTEGER NOT NULL,
  ordem         INTEGER NOT NULL,
  texto         TEXT NOT NULL,
  embedding     BLOB NOT NULL         -- 768 doubles = 6.144 bytes
);

CREATE TABLE IF NOT EXISTS conversa (
  id          INTEGER PRIMARY KEY AUTOINCREMENT,
  usuario_id  INTEGER NOT NULL REFERENCES usuario(id),
  titulo      TEXT NOT NULL,
  criada_em   TEXT NOT NULL
);

CREATE TABLE IF NOT EXISTS mensagem (
  id           INTEGER PRIMARY KEY AUTOINCREMENT,
  conversa_id  INTEGER NOT NULL REFERENCES conversa(id) ON DELETE CASCADE,
  papel        TEXT NOT NULL,         -- user ou assistant
  conteudo     TEXT NOT NULL,
  fontes       TEXT,                  -- ids dos trechos usados, separados por vírgula
  criada_em    TEXT NOT NULL
);
```

### Regras dos DAOs

- Interface `Dao<T>` com: `void inserir(T objeto)`, `T buscarPorId(int id)`, `List<T> listarTodos()`, `void atualizar(T objeto)`, `void excluir(int id)`.
- Cada DAO implementa `Dao<T>` e pode ter métodos extras com nome claro: `UsuarioDAO.buscarPorLogin(String login)`, `DocumentoDAO.listarPorUsuario(int usuarioId)`, `TrechoDAO.listarPorDocumentos(List<Integer> idsDosDocumentos)`, `TrechoDAO.inserirVarios(List<Trecho> trechos)` (em transação, com `addBatch`), `MensagemDAO.listarPorConversa(int conversaId)`.
- **Sempre `PreparedStatement`** e **sempre try-with-resources**.
- Cada DAO tem um método privado `montarXxxAPartirDaLinha(ResultSet linha)` para converter a linha do banco em objeto. Nada de montar objeto no meio do laço.
- `SQLException` vira uma `RuntimeException` com mensagem em português, num lugar só (método privado `tratarErroDeBanco`).
- `TrechoDAO` usa `ConversorDeVetor.paraBytes(double[])` e `ConversorDeVetor.paraVetor(byte[])` (com `ByteBuffer`) para o embedding.

---

## 7. Leitores (herança e polimorfismo)

```java
public abstract class Leitor {
    /** Devolve o texto de cada página do arquivo, na ordem. */
    public abstract List<String> extrairPaginas(File arquivo) throws LeituraException;

    /** Junta todas as páginas em um texto só. */
    public String extrairTexto(File arquivo) throws LeituraException {
        return String.join("\n", extrairPaginas(arquivo));
    }
}
```

- `LeitorPDF`: abre com PDFBox, usa `PDFTextStripper` com `setStartPage(n)` / `setEndPage(n)` para pegar cada página. Se **todas** as páginas vierem vazias, lança `LeituraException("Este PDF não tem texto. Ele pode ser escaneado (só imagem).")`.
- `LeitorTXT`: lê o arquivo em UTF-8 e trata como **uma página só** (ou divide a cada 3.000 caracteres como "página", o que for mais simples).
- `FabricaLeitor.criarLeitorPara(File arquivo)`: olha a extensão e devolve `LeitorPDF` ou `LeitorTXT`. Extensão desconhecida: `LeituraException("Tipo de arquivo não suportado. Use PDF ou TXT.")`.
- `LeituraException` e `ProvedorIndisponivelException` são exceções **checadas** (estendem `Exception`).

---

## 8. Provedor de IA (interface)

```java
public interface ProvedorLLM {
    double[] gerarEmbedding(String texto) throws ProvedorIndisponivelException;
    String conversar(List<Mensagem> mensagens) throws ProvedorIndisponivelException;
    boolean estaDisponivel();
    List<String> listarModelosInstalados() throws ProvedorIndisponivelException;
    String getNome();
}
```

`ProvedorOllama` implementa usando `HttpClient` + Gson. Recebe a `Configuracao` no construtor. Endpoints:

| Ação | Requisição | Resposta (o que ler) |
|---|---|---|
| Embedding | `POST {endereco}/api/embed` corpo `{"model": "nomic-embed-text", "input": "texto"}` | `embeddings[0]` (array de números) |
| Chat | `POST {endereco}/api/chat` corpo `{"model": "llama3.2", "messages": [{"role": "...", "content": "..."}], "stream": false}` | `message.content` |
| Testar / listar modelos | `GET {endereco}/api/tags` | `models[].name` |

Regras:

- Um método privado para cada parte: `montarCorpoDoEmbedding`, `montarCorpoDoChat`, `enviarPost(String caminho, String corpoJson)`, `lerEmbeddingDaResposta`, `lerTextoDaResposta`.
- Para montar e ler JSON, use `JsonObject`/`JsonArray` do Gson de forma explícita (nada de classes de mapeamento cheias de anotações).
- Se a conexão falhar (`ConnectException`, `IOException`) ou o status HTTP não for 200, lança `ProvedorIndisponivelException` com mensagem amigável ("Não consegui falar com o Ollama em http://localhost:11434. Ele está aberto?"). Se o modelo não estiver instalado (erro 404 com "not found"), avisar: "O modelo llama3.2 não está instalado. Rode: ollama pull llama3.2".
- Timeout do chat: 120 segundos (modelos locais podem ser lentos sem GPU).

---

## 9. RAG

### 9.1 `Fatiador`
- `List<Trecho> fatiar(List<String> paginas, int tamanho, int sobreposicao)`.
- Fatia **página por página**, para cada trecho saber sua página. Anda de `tamanho - sobreposicao` em `tamanho - sobreposicao` caracteres.
- Ignora trechos vazios ou só com espaços. Tenta não cortar palavra no meio (recuar até o último espaço, se houver um perto). Isso fica num método separado: `acharUltimoEspacoAntesDe(String texto, int posicao)`.

### 9.2 `Similaridade`
- Classe utilitária (`final`, construtor privado) com `calcularCosseno(double[] a, double[] b)`, exatamente no estilo da seção 2.4.

### 9.3 `Buscador`
- `List<TrechoEncontrado> buscarTrechosMaisParecidos(double[] embeddingDaPergunta, List<Trecho> trechos, int quantidade)`.
- Passos em métodos separados: `calcularPontuacoes` (laço `for`), `ordenarDoMaiorParaOMenor` (`Collections.sort` com `Comparator`), `pegarOsPrimeiros`.

### 9.4 `MontadorDePrompt`
Monta a mensagem de sistema e a mensagem do usuário. Modelo de prompt:

```
Você é um assistente de estudos. Responda em português, usando SOMENTE
os trechos abaixo. Se a resposta não estiver nos trechos, diga que não
encontrou no material. Cite a página entre colchetes, por exemplo [p. 12].

Trechos:
[1] (Apostila_POO.pdf, p. 12) ...texto do trecho...
[2] (Apostila_POO.pdf, p. 13) ...texto do trecho...

Pergunta: o que é polimorfismo?
```

Use `StringBuilder` com `append` linha a linha (nada de text block).

### 9.5 `ServicoRAG`
Junta tudo. Dois métodos públicos principais:

- `void indexarDocumento(Documento documento, OuvinteDeProgresso ouvinte)`: lê o arquivo (FabricaLeitor) → fatia → gera embedding de cada trecho → salva com `TrechoDAO.inserirVarios` → atualiza status do documento para `PRONTO` (ou `ERRO` se der exceção). `OuvinteDeProgresso` é uma interface simples com `void avisarProgresso(int feitos, int total)`, usada pelo `IndexarWorker` para mover a barra.
- `RespostaDoBot perguntar(String pergunta, List<Integer> idsDosDocumentos, List<Mensagem> historicoRecente)`: gera embedding da pergunta → carrega trechos dos documentos escolhidos → busca os top-k → monta prompt → chama o chat → devolve `RespostaDoBot`. Se nenhum documento estiver `PRONTO`, devolve uma resposta avisando para importar e indexar algo primeiro.

---

## 10. Telas (Swing)

Regras gerais:

- Cada tela é uma classe que **estende `JFrame`** (ou `JDialog`), com o construtor chamando métodos privados: `configurarJanela()`, `criarComponentes()`, `montarLayout()`, `configurarEventos()`. Nada de construtor com 200 linhas.
- Layouts simples: `BorderLayout`, `FlowLayout`, `GridBagLayout` só onde precisar alinhar formulário (crie um método auxiliar `adicionarCampo(painel, rotulo, campo, linha)`).
- Nada de editor visual / código gerado (sem `initComponents` do NetBeans).
- **Toda operação demorada (indexar, perguntar, testar conexão) roda em `SwingWorker`.** A tela nunca trava.
- Erros mostrados com `JOptionPane.showMessageDialog` em português.
- Usuário logado guardado numa classe simples `SessaoDoUsuario` (atributo estático com getter/setter), no pacote `servico`.

### 10.1 `TelaLogin`
Janela pequena e centralizada. Campos login e senha (`JPasswordField`), botões **Entrar** e **Criar conta** (abre `DialogoCadastro`). Embaixo, um rótulo com o status do Ollama ("● Ollama conectado" verde / "● Ollama desligado" vermelho), verificado em segundo plano ao abrir. Ao entrar, abre `TelaBiblioteca` e fecha o login.

### 10.2 `TelaBiblioteca` (janela principal)
- Barra de menu: **Arquivo** (Importar, Sair), **Ir para** (Chat, Histórico, Configurações).
- Barra de ferramentas: **Importar**, **Reindexar**, **Excluir**, **Abrir chat**.
- `JTable` com `ModeloTabelaDocumentos` (colunas: Nome, Tipo, Páginas, Trechos, Status, Importado em).
- Importar: `JFileChooser` filtrando PDF/TXT → salva documento como `PENDENTE` → abre `DialogoIndexacao`.
- Excluir pede confirmação (`JOptionPane.showConfirmDialog`).
- Rodapé: "3 documentos • 412 trechos indexados".

### 10.3 `TelaChat`
- Esquerda: lista de documentos `PRONTO` com `JCheckBox` (todos marcados por padrão) para escolher onde buscar.
- Centro: área de mensagens (um `JPanel` com `BoxLayout` vertical dentro de `JScrollPane`, cada mensagem um painelzinho; ou `JTextPane` simples, o que ficar mais legível no código).
- Cada resposta mostra abaixo as fontes como links/botões: "Apostila_POO.pdf, p. 12 (0,87)". Clicar abre `DialogoFonte`.
- Embaixo: `JTextField` da pergunta + botão **Enviar** (Enter também envia). Enquanto o `PerguntarWorker` roda: botão desabilitado e mensagem "Pensando...".
- Cada pergunta e resposta são salvas automaticamente (`ServicoConversa`). A primeira pergunta vira o título da conversa (cortado em 50 caracteres).
- Botão **Nova conversa**.

### 10.4 `TelaHistorico`
`JTable` com `ModeloTabelaConversas` (Título, Data, Qtde. de mensagens, Prévia da última mensagem). Botões: **Abrir** (abre no `TelaChat`), **Renomear** (`JOptionPane.showInputDialog`), **Excluir**, **Exportar** (.docbot), **Importar** (.docbot).

### 10.5 `TelaConfiguracoes`
Formulário: endereço do Ollama, modelo de embedding, modelo de chat (`JComboBox` preenchido com `listarModelosInstalados()`, editável), tamanho do trecho, sobreposição, quantidade de trechos (`JSpinner`). Botões **Testar conexão** (mostra se está ok e se os dois modelos estão instalados) e **Salvar** (grava em `docbot.properties` com `java.util.Properties`).

### 10.6 Diálogos (`JDialog` modais)
- `DialogoCadastro`: nome, login, senha, confirmar senha. Valida campos vazios, senhas diferentes e login repetido.
- `DialogoIndexacao`: nome do documento, `JProgressBar` ("Trecho 37 de 120"), botão **Cancelar**. Alimentado pelo `IndexarWorker` via `publish()`/`process()`.
- `DialogoFonte`: documento, página, pontuação de similaridade e o texto completo do trecho (`JTextArea` só leitura, com quebra de linha).

### 10.7 Workers
- `IndexarWorker extends SwingWorker<Void, Integer>`: chama `ServicoRAG.indexarDocumento`, publica o progresso, no `done()` atualiza a tabela e fecha o diálogo. Respeita `isCancelled()`.
- `PerguntarWorker extends SwingWorker<RespostaDoBot, Void>`: chama `ServicoRAG.perguntar`, no `done()` mostra a resposta ou o erro.

---

## 11. Outras regras

- **Senha:** `GeradorDeHash.gerarSha256(String senha)` com `MessageDigest`, guardando em hexadecimal. Nunca gravar senha em texto puro.
- **Exportar conversa:** `ExportadorConversa.exportar(Conversa conversa, File destino)` e `importar(File origem)` com `ObjectOutputStream`/`ObjectInputStream`. Extensão `.docbot`.
- **Documento duplicado:** se o mesmo caminho já existe para o usuário, perguntar se quer reindexar.
- **Testes (JUnit 5, poucos e simples):**
  - `SimilaridadeTest`: `calcularCosseno({1,2,0}, {2,3,1})` ≈ 0,956 e `calcularCosseno({1,2,0}, {0,1,4})` ≈ 0,217 (tolerância 0,001); vetores iguais = 1; vetor zerado = 0.
  - `FatiadorTest`: texto de 2.000 caracteres com tamanho 800 e sobreposição 100 gera 3 trechos, todos com a página certa.
  - `ConversorDeVetorTest`: `paraVetor(paraBytes(v))` devolve o mesmo vetor.
  - `BuscadorTest`: com 3 trechos fake, devolve o mais parecido primeiro.
- **README.md** no projeto com: pré-requisitos (JDK 17, Maven, Ollama), comandos `ollama pull nomic-embed-text` e `ollama pull llama3.2`, como compilar (`mvn package`) e rodar (`java -jar target/docbot.jar`).

---

## 12. Plano de implementação (fazer nesta ordem, parando ao fim de cada etapa)

### Etapa 0: Ambiente
- Já feita na seção 0 (instalação automática). Só conferir que está tudo ok.
- Criar o `pom.xml`, a estrutura de pacotes, `.gitignore` (target/, docbot.db, docbot.properties) e o README.
- **Pronto quando:** `mvn package` compila um projeto vazio.

### Etapa 1: Fluxo mínimo no console
- `LeitorPDF`, `Fatiador`, `Similaridade`, `Buscador`, `ProvedorOllama` (embedding e chat), `MontadorDePrompt`.
- `MainConsole`: pede o caminho de um PDF, indexa **em memória**, pede perguntas em laço e imprime a resposta e as páginas usadas.
- Testes `SimilaridadeTest`, `FatiadorTest`, `BuscadorTest`.
- **Pronto quando:** com uma apostila de POO, "o que é polimorfismo?" volta com resposta coerente e a página certa.

### Etapa 2: Persistência e leitores
- `ConexaoSQLite`, `CriadorDeTabelas`, `Dao<T>`, `DocumentoDAO`, `TrechoDAO`, `ConversorDeVetor` (+ teste).
- `LeitorTXT`, `FabricaLeitor`, exceções próprias, `ServicoRAG` usando o banco.
- `MainConsole` passa a indexar uma vez e reaproveitar os trechos salvos.
- **Pronto quando:** fechar e abrir o programa não exige reindexar.

### Etapa 3: Telas principais
- `TelaBiblioteca` + `ModeloTabelaDocumentos`, `DialogoIndexacao` + `IndexarWorker`.
- `TelaChat` + `PerguntarWorker` + `DialogoFonte`.
- `ConversaDAO`, `MensagemDAO`, `ServicoConversa` (salvar cada pergunta e resposta).
- Nesta etapa, pode entrar com um usuário fixo (id 1) para testar sem login.
- **Pronto quando:** importar um PDF pela tela, ver a barra andar e conversar sem a janela travar.

### Etapa 4: Login, histórico e configurações
- `UsuarioDAO`, `ServicoUsuario`, `GeradorDeHash`, `TelaLogin`, `DialogoCadastro`, `SessaoDoUsuario`.
- `TelaHistorico` + `ModeloTabelaConversas` + `ExportadorConversa`.
- `TelaConfiguracoes` + `ServicoConfiguracao`.
- **Pronto quando:** dois usuários diferentes só veem seus próprios documentos e conversas.

### Etapa 5: Acabamento
- Tratar erros: Ollama desligado, modelo não instalado, PDF sem texto, arquivo duplicado, arquivo apagado do disco.
- Revisar todo o código contra a seção 2 (procurar `var`, streams, métodos longos, nomes ruins, aninhamento) e corrigir.
- **Pronto quando:** todos os RF01–RF14 funcionam e os testes passam.

### Etapa 6 (EXTRA, só se sobrar tempo): MCP para o Claude Desktop
- `ServidorMCP` com `main` próprio: lê JSON-RPC 2.0 pela entrada padrão (uma mensagem JSON por linha), responde em `System.out` (logs só em `System.err`).
- Métodos: `initialize`, `tools/list` e `tools/call`, com uma ferramenta `buscar_documentos` (parâmetro `pergunta`, devolve os 4 trechos mais parecidos com documento e página).
- Um método privado para cada resposta (`responderInitialize`, `responderListaDeFerramentas`, `responderChamadaDeFerramenta`) e um `switch` tradicional no nome do método.
- Documentar no README como registrar o jar no `claude_desktop_config.json`.

---

## 13. Requisitos (referência)

| Código | Requisito | Prioridade |
|---|---|---|
| RF01 | Cadastrar usuário (nome, login, senha em hash) | Essencial |
| RF02 | Entrar com login e senha | Essencial |
| RF03 | Importar PDF ou TXT | Essencial |
| RF04 | Indexar com barra de progresso | Essencial |
| RF05 | Listar documentos em JTable | Essencial |
| RF06 | Perguntar e receber resposta baseada nos trechos | Essencial |
| RF07 | Mostrar fontes (documento, página, similaridade) | Essencial |
| RF08 | Salvar conversas automaticamente | Essencial |
| RF09 | Escolher em quais documentos buscar | Desejável |
| RF10 | Listar, abrir, renomear e excluir conversas | Desejável |
| RF11 | Exportar e importar conversas (.docbot) | Desejável |
| RF12 | Excluir e reindexar documentos | Desejável |
| RF13 | Configurar Ollama, modelos e parâmetros | Desejável |
| RF14 | Testar conexão com o Ollama | Desejável |
| RF15 | Ferramenta MCP para o Claude Desktop | Extra |

| Código | Requisito não funcional |
|---|---|
| RNF01 | Custo zero: só ferramentas gratuitas e IA local |
| RNF02 | Funciona offline depois de baixar os modelos |
| RNF03 | A interface nunca trava (SwingWorker) |
| RNF04 | Senha nunca em texto puro |
| RNF05 | Mensagens de erro claras em português |
| RNF06 | Dados em um único arquivo `docbot.db` |
| RNF07 | Só sqlite-jdbc, PDFBox e Gson como dependências (JUnit só em teste) |
| RNF08 | Código segue as regras de estilo da seção 2 |

---

## 14. Checklist final de revisão (rodar antes de dizer que terminou)

- [ ] Nenhum `var`, `record`, text block, switch com seta, pattern matching ou stream encadeado no código (`grep` para conferir).
- [ ] Nenhum método com mais de ~25 linhas ou mais de 2 níveis de aninhamento.
- [ ] Todos os nomes em português e autoexplicativos.
- [ ] Nenhuma tela importa nada de `dao` ou `ia` diretamente.
- [ ] Todo acesso a banco usa `PreparedStatement` e try-with-resources.
- [ ] Toda operação demorada está em `SwingWorker`.
- [ ] `mvn test` passa.
- [ ] README explica como instalar e rodar do zero.
