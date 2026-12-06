# Roteiro de testes do DocBot

**Antes de começar:** rode `instalar.bat` (ou `./instalar.sh`) uma vez no PC.

## Documentos de exemplo

| Arquivo | Tipo | Assunto | Para que serve no teste |
| --- | --- | --- | --- |
| `apostila_poo_exemplo.pdf` | PDF, 6 p. | Programação Orientada a Objetos | Fonte com número de página |
| `estruturas_de_dados_java.pdf` | PDF, 4 p. | Listas, pilhas, filas, mapas | Assunto parecido com POO: testa se a busca separa os dois |
| `sistema_solar.pdf` | PDF, 4 p. | Astronomia | Assunto sem relação com programação |
| `manual_cafeteira_aurora.txt` | TXT | Manual **fictício** | Fatos inventados: o modelo só acerta se ler o documento |
| `regulamento_biblioteca.txt` | TXT | Regulamento **fictício** | Números exatos (prazos, multa, limites) |

Os TXTs não têm páginas. Por isso, as fontes de um TXT sempre mostram `p. 1`.

## Parte A — testes automáticos (sem Ollama)

1. Rode `rodar.bat testes`.
2. **Esperado:** 33 testes, 0 falhas, `BUILD SUCCESS`.

| Classe de teste | O que prova |
| --- | --- |
| `SimilaridadeTest` | O cálculo do cosseno está certo (vetores iguais = 1, opostos = -1). |
| `FatiadorTest` | Os trechos têm no máximo 800 caracteres, com sobreposição. |
| `BuscadorTest` | A busca devolve os trechos mais parecidos primeiro. |
| `MontadorDePromptTest` | As regras vêm primeiro, os trechos vêm numerados e a pergunta vem no fim. |
| `ServicoRAGTest` | O fluxo inteiro (pasta → banco → pergunta), com uma IA falsa. |
| `BancoDeDadosTest` | O SQLite grava e lê os embeddings, e o `CASCADE` apaga os trechos. |
| `LeitorPDFTest` / `LeitorTXTTest` | Os leitores separam as páginas e tratam erros e acentos. |
| `ConversorDeVetorTest` | Um vetor vira bytes e volta igual. |
| `TrechoEncontradoTest` | A fonte sai no formato `arquivo, p. 4 (0,77)`. |

O `ServicoRAGTest` usa a classe `ProvedorFalso`, que implementa `ProvedorLLM`. Assim, o teste roda sem o Ollama.

## Parte B — abrir o programa

1. Rode `rodar.bat`.
2. Espere a janela do Ollama abrir minimizada. Não feche essa janela.
3. **Esperado:** a lista da esquerda mostra os 5 documentos, com páginas e trechos.
4. **Esperado:** o status mostra `5 documento(s), N trechos indexados.`

## Parte C — uma pergunta por documento

Faça cada pergunta e confira a resposta e a **primeira fonte**.

| # | Pergunta | Resposta esperada | Primeira fonte esperada |
| --- | --- | --- | --- |
| C1 | O que é polimorfismo? | "Muitas formas"; exemplo do Animal, Cachorro e Gato | `apostila_poo_exemplo.pdf, p. 4` |
| C2 | Qual a diferença entre classe abstrata e interface? | A abstrata compartilha código; a interface é um contrato | `apostila_poo_exemplo.pdf, p. 5` |
| C3 | Quando devo usar LinkedList no lugar de ArrayList? | Quando o programa insere e remove muito nas pontas | `estruturas_de_dados_java.pdf, p. 1` |
| C4 | Qual estrutura segue a regra LIFO? | A pilha; em Java, `ArrayDeque` | `estruturas_de_dados_java.pdf, p. 2` |
| C5 | Qual é o planeta mais quente do Sistema Solar? | Vênus, cerca de 465 °C | `sistema_solar.pdf, p. 2` ou `p. 3` |
| C6 | Por que Plutão deixou de ser planeta? | Em 2006 virou planeta anão; não limpou a órbita | `sistema_solar.pdf, p. 4` |
| C7 | O que significa o erro E3 da cafeteira? | Calcário acumulado; fazer a descalcificação | `manual_cafeteira_aurora.txt` |
| C8 | Como faço a descalcificação da cafeteira? | 500 ml de vinagre + 500 ml de água, espera de 30 min, 2 ciclos com água | `manual_cafeteira_aurora.txt` |
| C9 | Quantos livros um aluno pode pegar e por quanto tempo? | 3 livros, por 14 dias | `regulamento_biblioteca.txt` |
| C10 | Qual é a multa por atraso na biblioteca? | R$ 1,00 por dia e por livro | `regulamento_biblioteca.txt` |

Para cada pergunta, clique na primeira fonte. **Esperado:** o painel do trecho mostra o texto que contém a resposta.

## Parte D — perguntas difíceis

| # | Pergunta | O que conferir |
| --- | --- | --- |
| D1 | Quem ganhou a Copa do Mundo de 2002? | O bot diz que **não encontrou no material**. As notas das fontes ficam baixas (perto de 0,55). |
| D2 | Qual a garantia da cafeteira e em qual tensão ela funciona? | Duas informações do mesmo documento: 12 meses e 127 V. |
| D3 | Um professor pode pegar quantos livros? | O bot responde 5 livros, e não confunde com o limite de 3 livros dos alunos. |
| D4 | O que é herança em Java? | A primeira fonte é `apostila_poo_exemplo.pdf, p. 3`. As outras fontes podem vir da apostila de estruturas, porque o vocabulário de Java é parecido. |
| D5 | Qual o custo de acessar uma posição num ArrayList? | O(1). A fonte é a apostila de estruturas de dados. |
| D6 | O que é o erro E7 da cafeteira? | O manual não tem E7. O bot diz que não encontrou no material, mesmo com a fonte do manual com nota alta (perto de 0,78). |

**Como ler as notas:** nos testes feitos, as perguntas com resposta no material tiveram a primeira fonte entre 0,64 e 0,83. A pergunta D1 ficou perto de 0,55.
A nota mede só a semelhança do assunto. A D6 mostra isso: o trecho fala de erros da cafeteira (nota alta), mas não tem o E7. Quem decide se a resposta está no trecho é o modelo de chat.

## Parte E — persistência e sincronização

| # | Passos | Esperado |
| --- | --- | --- |
| E1 | Feche o programa e rode `rodar.bat` de novo. | A lista carrega em poucos segundos, sem ler os arquivos de novo. |
| E2 | Copie um PDF ou TXT seu para a pasta `documentos` e clique em **Atualizar documentos**. | O arquivo novo aparece na lista. Só ele é lido. |
| E3 | Faça uma pergunta sobre o arquivo novo. | A fonte cita o arquivo novo. |
| E4 | Abra o `regulamento_biblioteca.txt`, troque a multa para R$ 2,00, salve e clique em **Atualizar documentos**. Pergunte a multa de novo. | A resposta mostra R$ 2,00. **Depois, volte o valor para R$ 1,00.** |
| E5 | Apague da pasta o arquivo que você copiou no E2 e clique em **Atualizar documentos**. | O arquivo sai da lista e não aparece mais como fonte. |
| E6 | Copie para a pasta um arquivo `.docx` ou `.xlsx`. | O arquivo não aparece na lista. O DocBot lê só PDF e TXT. |
| E7 | Crie um arquivo `quebrado.pdf` (renomeie um TXT para `.pdf`) e clique em **Atualizar documentos**. | Uma mensagem de erro cita `quebrado.pdf`. Os outros documentos continuam na lista. Depois, apague o arquivo. |

## Parte F — falhas

| # | Passos | Esperado |
| --- | --- | --- |
| F1 | Feche a janela do Ollama e faça uma pergunta. | O status mostra uma mensagem de erro em português. O programa não fecha. |
| F2 | Com o Ollama fechado, clique em **Atualizar documentos**. | O programa avisa o erro e continua aberto. |
| F3 | Rode `rodar.bat` de novo. | O Ollama volta e as perguntas funcionam. |
| F4 | Clique em **Enviar** com a caixa de pergunta vazia. | Nada acontece. O programa não envia pergunta vazia. |

## Ordem sugerida para a apresentação

1. Parte A: mostre os 33 testes passando.
2. C1: mostre a fonte com página no PDF.
3. C7: mostre que o bot acerta um fato inventado. Isso prova que ele lê o documento.
4. D1: mostre que o bot não inventa uma resposta fora do material.
5. E4: mostre que, quando o arquivo muda, a resposta muda.
