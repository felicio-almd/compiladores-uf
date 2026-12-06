# Atividade 01/12 — Geração de Bytecode Jasmin para `IF-ELSE`, `WHILE`, `DO-WHILE`, `FOR` e `BREAK`

## Atividade

ESSA ATIVIDADE É INICIO DO TRABALHO FINAL

Produzir em bytecodes/mnemônicos da JVM utilizando **Jasmin** os comandos **`IF-ELSE`**, **`WHILE`**, **`DO-WHILE`** e **`FOR`**, suportando condicionais `IF-ELSE` e `BREAK` dentro dos laços, seguindo a estrutura das aulas e materiais de `jasmin/21-11` e `jasmin/24-11`.

---

## Origem dos arquivos

- **De `jasmin/21-11` (base do compilador + ferramenta Jasmin):**
  - `Simbolo.java` — representa cada variável e seu índice na tabela de variáveis locais da JVM (incrementa de 2 em 2 por usar `long`).
  - `Tabela.java` — tabela de símbolos (`HashMap`) mapeando nome da variável → `Simbolo`.
  - `Item.java` — elemento da representação intermediária (`'n'` número, `'v'` variável, `'o'` operador `+`, `'c'` operador relacional).
  - `Comando.java` — representa um comando (`'A'` atribuição, `'E'` exibe, `'P'` incremento/decremento, `'B'` `break`, `'I'` `if-else`, `'W'` `while`, `'D'` `do-while`, `'F'` `for`).
  - `jasmin.jar` — montador (*assembler*) que converte `.j` em `.class`.
- **De `jasmin/24-11` + implementações concluídas:**
  - `CompiladorExemploIntermediarioTotal.jj` — gramática JavaCC com `IF-ELSE` obrigatório, `WHILE`, `DO-WHILE`, `FOR`, `BREAK`, blocos `{ ... }` recursivos (aceitando `if-else` e `break` dentro dos laços) e verificação semântica `verificaVariavel` (interrompendo a compilação ao usar variável não inicializada).
  - `GeradorCodigoDestino.java` — gerador de `prog_destino.j` com todos os 6 operadores relacionais (`==`, `!=`, `<`, `<=`, `>`, `>=`), rótulos numerados (`contRotulo`) e propagação do rótulo de saída do laço para `break`.
  - `Entrada.txt` — código-fonte de teste cobrindo `if-else` (ramo `if` e ramo `else`), `while`, `do-while` e `for` (com e sem `if-else` + `break`).

---

## Como compilar e rodar

Dentro desta pasta (`atividade-01-12`):

```zsh
# 1. Gerar o parser com JavaCC
javacc CompiladorExemploIntermediarioTotal.jj

# 2. Compilar o compilador Java
javac *.java

# 3. Executar o compilador sobre Entrada.txt (gera prog_destino.j)
java CompiladorExemploIntermediarioTotal < Entrada.txt

# 4. Montar o bytecode com Jasmin (gera prog_destino.class)
java -jar jasmin.jar prog_destino.j

# 5. Executar o programa gerado na JVM
java prog_destino
```

Saída esperada para o `Entrada.txt` incluído: `1`, `6`, `5`, `5`, `4`, `3`, `10`, `15`.

---

## Guia Jasmin (resumo)

O compilador funciona em 4 etapas:

```text
Entrada.txt ─► Parser (.jj) ─► Lista<Comando> ─► GeradorCodigoDestino ─► prog_destino.j ─► jasmin.jar ─► prog_destino.class ─► java prog_destino
```

A JVM opera como uma **máquina de pilha** + **variáveis locais** (`locals`). Principais mnemônicos usados no `.j`:

| Instrução | Função |
| :--- | :--- |
| `ldc2_w <num>` | Empilha constante `long`. |
| `lload <idx>` / `lstore <idx>` | Carrega / armazena `long` na variável local `<idx>`. |
| `lconst_1`, `ladd`, `lsub` | Empilha `1L`, soma ou subtrai os 2 `long` do topo da pilha. |
| `lcmp` | Compara 2 `long` (`v1`, `v2`) e empilha `1` (`>`), `0` (`==`) ou `-1` (`<`). |
| `ifeq`, `ifne`, `ifgt`, `ifge`, `iflt`, `ifle <rotulo>` | Salta para `<rotulo>:` conforme a comparação do topo da pilha com `0`. |
| `goto <rotulo>` | Salto incondicional (pula ramo do `if-else`, retorna ao início do laço ou sai via `break`). |

- **`IF-ELSE`**: testa condição com desvio negado para `ramificacao_else_<id>` → executa `blocoIf` → `goto ramificacao_fim_<id>` → `ramificacao_else_<id>:` → executa `blocoElse` → `ramificacao_fim_<id>:`.
- **`WHILE`**: `inicio_while_<id>:` → desvio negado para `fim_while_<id>` → corpo → `goto inicio_while_<id>` → `fim_while_<id>:`.
- **`DO-WHILE`**: `inicio_dowhile_<id>:` → corpo → desvio verdadeiro para `inicio_dowhile_<id>` → `fim_dowhile_<id>:`.
- **`FOR`**: `init` → `inicio_for_<id>:` → desvio negado para `fim_for_<id>` → corpo → `passo` → `goto inicio_for_<id>` → `fim_for_<id>:`.
- **`BREAK`**: `goto <rotuloFimDoLacoAtual>` (funciona direto no laço ou dentro de `if-else` aninhado no laço).

---

## Limitações / casos não cobertos

- **`if` sem `else`**: não é aceito (gera `Syntactic Error`, pois o `else` é obrigatório na gramática).
- **Operações matemáticas**: apenas adição (`+`) e incremento/decremento (`++`, `--`). Não suporta `-`, `*`, `/`, parênteses em expressões aritméticas nem números negativos literais.
- **Sistema numérico**: aceita apenas numerais romanos maiúsculos de `O` (0) a `XXXIX` (39). Não aceita números arábicos nem romanos ≥ 40 (`XL`, `L`, etc.).
- **Expressões lógicas e ternário**: não suporta operadores booleanos (`&&`, `||`, `!`) nem operador ternário (`? :`).
- **Controle de fluxo**: `break` fora de laço gera erro semântico; `continue` não está implementado; blocos vazios `{}` não são aceitos (exigem ao menos 1 comando).
- **Comentários**: não são aceitos na linguagem fonte.
- **Variáveis**: nomes devem conter apenas letras minúsculas (`[a-z]+`), sem usar palavras reservadas (`if`, `then`, `else`, `while`, `do`, `for`, `break`, `exibe`). O limite é de **49 variáveis distintas** (`.limit locals 100`, com slot `0` reservado para `args` e cada `long` ocupando 2 slots).
