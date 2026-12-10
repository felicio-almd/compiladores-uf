# compiladores-uf
Disciplina Compiladores UFES - 2026/2

## TRABALHO FINAL DESEJADO
Em conformidade às instruções passadas em aula, a atividade final consiste em um compilador completo (`Fonte --> intermediário --> intermediário total/completo --> destino`), utilizando o Jasmin.
A entrada admitida suporta `if-else` (e `else if`) aninhados, `while`, `do-while`, `for`, `switch-case`, operações matemáticas, relacionais, booleanos e operador ternário, além de tipos `int`/`long` (arábicos e romanos), `float`, `double`, `String` e `boolean`.

## Status Final — Concluído

### O que está implementado em [`trabalho-final/`](./trabalho-final)
- **Pipeline completo:** entrada fonte → JavaCC (`CompiladorExemploIntermediarioTotal.jj`) → representação intermediária (`Comando`, `Expressao`, `Tabela`, `Simbolo`) → `GeradorCodigoDestino.java` (`prog_destino.j`) → `jasmin.jar` (`prog_destino.class`) → execução na JVM.
- **Tipos de dados e declarações:**
  - Inteiros arábicos e numerais romanos maiúsculos (`O` a `XXXIX`), `float` (ex.: `3.5f`), `double` (ex.: `3.14`), `String` (com escapes e concatenação `+`) e `boolean` (`true`/`false`).
  - Declaração tipada opcional (`int`, `long`, `float`, `double`, `string`, `bool`) e inferência automática em atribuições (`:=`), com promoção numérica (`long → float → double`) e checagem semântica de tipos.
- **Expressões:**
  - Aritméticas: `+`, `-`, `*`, `/`, `%`, unários (`-`, `+`), parênteses `(...)` e precedência completa.
  - Relacionais: `==`, `!=`, `<`, `<=`, `>`, `>=` (incluindo comparação de `String` com `equals`).
  - Booleanas: `&&`, `||` (com curto-circuito) e `!`.
  - Operador ternário: `cond ? exprTrue : exprFalse` (inclusive aninhado).
- **Estruturas de controle e sintaxe:**
  - `if` (com `else` opcional e `else if`), `switch-case` (com `default`, `break` e fallthrough), `while`, `do-while`, `for`, `break` e `continue`.
  - Blocos vazios `{}`, comentários de linha (`//`) e de bloco (`/* ... */`), comando `exibe` para qualquer expressão e incremento/decremento (`++`, `--`).
- **Verificações semânticas:** variável não inicializada, incompatibilidade de tipos, condição não booleana, `break` fora de laço/`switch` e `continue` fora de laço.
- **Relatório PDF final:** [`trabalho-final/relatorio_entradas_saidas.pdf`](./trabalho-final/relatorio_entradas_saidas.pdf), gerado automaticamente por [`trabalho-final/gerar_pdf_relatorio.py`](./trabalho-final/gerar_pdf_relatorio.py) com entradas, saídas executadas e código `prog_destino.j`.

## Como compilar e rodar testes

```bash
cd compiladores-uf/trabalho-final

# Compila (javacc + javac) e roda todos os 53 testes:
bash testes/rodar_testes.sh --compila

# Ou, se já estiver compilado:
bash testes/rodar_testes.sh
```

## Como compilar e rodar manual

```bash
cd compiladores-uf/trabalho-final
javacc CompiladorExemploIntermediarioTotal.jj
javac *.java
java CompiladorExemploIntermediarioTotal < Entrada-manual.txt
java -jar jasmin.jar prog_destino.j
java prog_destino
```

## Como regerar o PDF de entradas e saídas

```bash
cd compiladores-uf/trabalho-final
python3 gerar_pdf_relatorio.py
```
