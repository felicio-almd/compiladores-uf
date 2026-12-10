# compiladores-uf
Disciplina Compiladores UFES - 2026/2

## TRABALHO FINAL DESEJADO 
Em conformidade as instruções passadas em aula, a atividade final consistirá em um compilador completo:  (Fonte --> intermediário --> intermediário total/completo --> destino), utilizando o Jasmin.
A entrada admitida deve suportar ifs-else aninhados, while, do-while, for, operações matemáticas, relacionais, booleanos e operador ternário. Isso de modo que, por exemplo, um while possa ter internamente de resolver um if-else e/ou operações matemáticas com números arábicos.
Deve ser capaz de trabalhar com Strings, Floats, Doubles, Switch-cases, e demais elementos comuns em linguagens convencionais como o C/C++.

Gerar um PDF apresentando as entradas e as respectivas saídas do programa_destino.j 

## 06-12

**Status:** Em andamento (base funcional implementada em [`trabalho-final/`](./trabalho-final), ainda incompleta em relação ao objetivo final).

### O que já está implementado
- **Pipeline completo funcionando:** `Entrada.txt` → JavaCC (`CompiladorExemploIntermediarioTotal.jj`) → representação intermediária (`Comando`, `Item`, `Tabela`, `Simbolo`) → `GeradorCodigoDestino.java` (`prog_destino.j`) → `jasmin.jar` (`prog_destino.class`).
- **Estruturas de controle:** `if-else` (com `else` obrigatório), `while`, `do-while`, `for` e `break`, incluindo blocos `{ ... }` recursivos (ex.: `if-else` e `break` dentro de laços).
- **Comandos básicos e verificação semântica:** atribuição (`:=`), `exibe`, incremento/decremento (`++`, `--`), verificação de variável não inicializada e erro para `break` fora de laço.
- **Operadores relacionais:** `==`, `!=`, `<`, `<=`, `>`, `>=`.
- **Expressões e valores atuais:** apenas soma (`+`) com variáveis (`[a-z]+`, limite de 49 variáveis `long`) e numerais romanos maiúsculos de `O` (0) a `XXXIX` (39).
```bash
- **Rodar Testes:** 
cd compiladores-uf/trabalho-final

# Compila (javacc + javac) e roda todos os testes:
bash testes/rodar_testes.sh --compila

# Ou, se já estiver compilado:
bash testes/rodar_testes.sh
```

## Como compilar e rodar manual
```bash
    javacc CompiladorExemploIntermediarioTotal.jj
    javac *.java
    java CompiladorExemploIntermediarioTotal < Entrada-manual.txt
    java -jar jasmin.jar prog_destino.j
    java prog_destino

    java CompiladorExemploIntermediarioTotal < Entrada-manual.txt
```

### O que falta implementar
- Suporte a números arábicos e novos tipos (`float`, `double`, `String`).
- Demais operações matemáticas (`-`, `*`, `/`, parênteses e negativos).
- Operadores booleanos (`&&`, `||`, `!`) e operador ternário (`? :`).
- `if` sem `else`, `switch-case`, `continue`, blocos vazios `{}` e suporte a comentários na linguagem fonte.
- Geração do PDF final com as entradas e saídas do `prog_destino.j`.
- Testes atualizados (adicionar mais testes e adaptar as entradas)