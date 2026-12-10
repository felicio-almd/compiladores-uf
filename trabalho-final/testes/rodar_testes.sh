#!/bin/bash
# Uso (na pasta do projeto, onde estão o .jj e o jasmin.jar):
#   bash testes/rodar_testes.sh            -> usa as classes já compiladas
#   bash testes/rodar_testes.sh --compila  -> roda javacc + javac antes
cd "$(dirname "$0")/.." || exit 1

if [ "$1" = "--compila" ]; then
  javacc CompiladorExemploIntermediarioTotal.jj > /dev/null && javac *.java 2>&1 | grep -v -e "^Note" -e "warning" || true
fi

PASSOU=0
FALHOU=0
TMP=$(mktemp)

limpa() { rm -f prog_destino.j prog_destino.class; }

resultado() {  # $1 = 0 (passou) ou 1 (falhou), $2 = nome, $3 = detalhe
  if [ "$1" = "0" ]; then
    echo "OK     $2"; PASSOU=$((PASSOU+1))
  else
    echo "FALHOU $2  ->  $3"; FALHOU=$((FALHOU+1))
  fi
}

# Programa que deve compilar e imprimir exatamente a saída esperada
roda_ok() {  # $1 = arquivo, $2 = saída esperada (valores separados por espaço)
  limpa
  java CompiladorExemploIntermediarioTotal < "$1" > "$TMP" 2>&1
  if [ ! -f prog_destino.j ]; then resultado 1 "$1" "prog_destino.j não foi gerado: $(grep -m1 -i -e erro -e error "$TMP")"; return; fi
  java -jar jasmin.jar prog_destino.j > /dev/null 2>&1
  obtido=$(java prog_destino 2>&1 | grep -v JAVA_TOOL | tr -d '\r' | tr '\n' ' ' | sed 's/ $//')
  if [ "$obtido" = "$2" ]; then resultado 0 "$1"; else resultado 1 "$1" "esperado [$2] obtido [$obtido]"; fi
}

# Programa que deve ser rejeitado pelo compilador com a mensagem indicada
roda_erro() {  # $1 = arquivo, $2 = trecho esperado na mensagem
  limpa
  java CompiladorExemploIntermediarioTotal < "$1" > "$TMP" 2>&1
  if ! grep -q -e "$2" "$TMP"; then resultado 1 "$1" "mensagem esperada [$2] não apareceu"; return; fi
  if grep -q "Compilado\.\.\.\." "$TMP" || [ -f prog_destino.j ]; then resultado 1 "$1" "gerou código mesmo com erro"; return; fi
  resultado 0 "$1"
}

# Compila, mas a JVM deve rejeitar o programa gerado (acima do limite de variáveis locais)
roda_limite() {  # $1 = arquivo
  limpa
  java CompiladorExemploIntermediarioTotal < "$1" > "$TMP" 2>&1
  java -jar jasmin.jar prog_destino.j > /dev/null 2>&1
  if java prog_destino 2>&1 | grep -q "VerifyError"; then resultado 0 "$1"; else resultado 1 "$1" "esperava VerifyError"; fi
}

echo "=== Programas válidos ==="
roda_ok Entrada.txt                                  "1 6 5 3 15"
roda_ok testes/ok_02_constantes_reatribuicao.txt     "7 9 4"
roda_ok testes/ok_03_dowhile_for.txt                 "5 1 10 10"
roda_ok testes/ok_04_operadores.txt                  "6 6 5 3"
roda_ok testes/ok_05_limites.txt                     "0 39 78 -1 6"
roda_ok testes/ok_06_49_variaveis.txt                "1"
roda_ok testes/ok_07_while_if_break.txt              "5 10"
roda_ok testes/ok_08_dowhile_if_break.txt            "1 11"
roda_ok testes/ok_09_for_variacoes.txt               "25 15 6"
roda_ok testes/ok_10_lacos_aninhados_break.txt       "9"
roda_ok testes/ok_11_if_aninhado_e_exibe_no_laco.txt "15 1 2 3"
roda_ok testes/ok_12_zero_iteracoes.txt              "5 10"
roda_ok testes/ok_13_relacionais_dowhile_for.txt     "3 3 3 3 3 3 3 3"
roda_ok testes/ok_14_arabicos.txt                    "8 45 55"
roda_ok testes/ok_15_digito.txt                      ""
roda_ok testes/ok_16_subtracao_multiplicacao.txt     "7 14 0 9 -14 -7"
roda_ok testes/ok_17_fatorial_laco.txt               "120 92"
roda_ok testes/ok_18_subtracao_romano.txt            ""
roda_ok testes/ok_19_comentarios.txt                 "11"
roda_ok testes/ok_20_booleanos_ternario.txt          "6 11 11 100 menor"
roda_ok testes/ok_21_if_sem_else_e_elseif.txt        "6 B"
roda_ok testes/ok_22_bloco_vazio.txt                 "1"
roda_ok testes/ok_23_divisao_parenteses_negativos.txt "9 2 -14 16 24"
roda_ok testes/ok_24_float_double.txt                "6.0 6.25 12.25"
roda_ok testes/ok_25_strings.txt                     "Compiladores UFES 2026 igual"
roda_ok testes/ok_26_switch_case.txt                 "20 3 V padrao"
roda_ok testes/ok_27_continue_lacos.txt              "25 12 8"
roda_ok testes/ok_28_completo_integrado.txt          "Resultado: 21.0 ok"

echo "=== Erros semânticos ==="
for f in testes/sem_*.txt; do roda_erro "$f" "Erro semântico"; done

echo "=== Erros sintáticos ==="
for f in testes/sint_*.txt; do roda_erro "$f" "Syntactic Error"; done

echo "=== Erros léxicos ==="
for f in testes/lex_*.txt; do roda_erro "$f" "Lexical Error"; done

echo "=== Limite de variáveis locais ==="
roda_limite testes/limite_07_50_variaveis.txt

limpa
rm -f "$TMP"
echo
echo "Passou: $PASSOU   Falhou: $FALHOU"
[ "$FALHOU" = "0" ]
