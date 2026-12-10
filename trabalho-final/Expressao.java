public class Expressao {
      public static final String LIT_LONG   = "LIT_LONG";
      public static final String LIT_FLOAT  = "LIT_FLOAT";
      public static final String LIT_DOUBLE = "LIT_DOUBLE";
      public static final String LIT_STRING = "LIT_STRING";
      public static final String LIT_BOOL   = "LIT_BOOL";
      public static final String VAR        = "VAR";
      public static final String UNARY      = "UNARY";
      public static final String BINARY     = "BINARY";
      public static final String TERNARY    = "TERNARY";

      private String kind;
      private char tipoDados; // 'L', 'F', 'D', 'S', 'Z'
      private String valor;
      private Expressao cond;
      private Expressao esq;
      private Expressao dir;

      private Expressao(String kind, char tipoDados, String valor, Expressao cond, Expressao esq, Expressao dir) {
            this.kind = kind;
            this.tipoDados = tipoDados;
            this.valor = valor;
            this.cond = cond;
            this.esq = esq;
            this.dir = dir;
      }

      public static boolean isNumerico(char t) {
            return t == 'L' || t == 'F' || t == 'D';
      }

      public static char promoveNumerico(char t1, char t2) {
            if (t1 == 'D' || t2 == 'D') return 'D';
            if (t1 == 'F' || t2 == 'F') return 'F';
            return 'L';
      }

      public static String nomeTipo(char t) {
            switch (t) {
                  case 'L': return "long/int";
                  case 'F': return "float";
                  case 'D': return "double";
                  case 'S': return "String";
                  case 'Z': return "boolean";
                  default:  return "desconhecido";
            }
      }

      public static Expressao litLong(long v) {
            return new Expressao(LIT_LONG, 'L', String.valueOf(v), null, null, null);
      }

      public static Expressao litFloat(float v) {
            return new Expressao(LIT_FLOAT, 'F', String.valueOf(v), null, null, null);
      }

      public static Expressao litDouble(double v) {
            return new Expressao(LIT_DOUBLE, 'D', String.valueOf(v), null, null, null);
      }

      public static Expressao litString(String v) {
            return new Expressao(LIT_STRING, 'S', v, null, null, null);
      }

      public static Expressao litBool(boolean v) {
            return new Expressao(LIT_BOOL, 'Z', v ? "1" : "0", null, null, null);
      }

      public static Expressao var(String nome, char tipo) {
            return new Expressao(VAR, tipo, nome, null, null, null);
      }

      public static Expressao unary(String op, Expressao e) {
            if (op.equals("!")) {
                  if (e.tipoDados != 'Z') {
                        throw new RuntimeException("Erro semântico: Operador '!' exige expressão booleana (recebeu " + nomeTipo(e.tipoDados) + ").");
                  }
                  return new Expressao(UNARY, 'Z', "!", null, e, null);
            }
            if (op.equals("NEG") || op.equals("POS")) {
                  if (!isNumerico(e.tipoDados)) {
                        throw new RuntimeException("Erro semântico: Operador unário exige operando numérico (recebeu " + nomeTipo(e.tipoDados) + ").");
                  }
                  return new Expressao(UNARY, e.tipoDados, op, null, e, null);
            }
            throw new RuntimeException("Erro semântico: Operador unário desconhecido: " + op);
      }

      public static Expressao binary(String op, Expressao a, Expressao b) {
            if (op.equals("&&") || op.equals("||")) {
                  if (a.tipoDados != 'Z' || b.tipoDados != 'Z') {
                        throw new RuntimeException("Erro semântico: Operador '" + op + "' exige operandos booleanos.");
                  }
                  return new Expressao(BINARY, 'Z', op, null, a, b);
            }
            if (op.equals("==") || op.equals("!=")) {
                  if (isNumerico(a.tipoDados) && isNumerico(b.tipoDados)) {
                        return new Expressao(BINARY, 'Z', op, null, a, b);
                  }
                  if (a.tipoDados == b.tipoDados) {
                        return new Expressao(BINARY, 'Z', op, null, a, b);
                  }
                  throw new RuntimeException("Erro semântico: Comparação '" + op + "' incompatível entre " + nomeTipo(a.tipoDados) + " e " + nomeTipo(b.tipoDados) + ".");
            }
            if (op.equals("<") || op.equals("<=") || op.equals(">") || op.equals(">=")) {
                  if (!isNumerico(a.tipoDados) || !isNumerico(b.tipoDados)) {
                        throw new RuntimeException("Erro semântico: Operador relacional '" + op + "' exige operandos numéricos.");
                  }
                  return new Expressao(BINARY, 'Z', op, null, a, b);
            }
            if (op.equals("+")) {
                  if (a.tipoDados == 'S' || b.tipoDados == 'S') {
                        return new Expressao(BINARY, 'S', "+", null, a, b);
                  }
                  if (isNumerico(a.tipoDados) && isNumerico(b.tipoDados)) {
                        return new Expressao(BINARY, promoveNumerico(a.tipoDados, b.tipoDados), "+", null, a, b);
                  }
                  throw new RuntimeException("Erro semântico: Operador '+' incompatível entre " + nomeTipo(a.tipoDados) + " e " + nomeTipo(b.tipoDados) + ".");
            }
            if (op.equals("-") || op.equals("*") || op.equals("/") || op.equals("%")) {
                  if (!isNumerico(a.tipoDados) || !isNumerico(b.tipoDados)) {
                        throw new RuntimeException("Erro semântico: Operador '" + op + "' exige operandos numéricos.");
                  }
                  return new Expressao(BINARY, promoveNumerico(a.tipoDados, b.tipoDados), op, null, a, b);
            }
            throw new RuntimeException("Erro semântico: Operador binário desconhecido: " + op);
      }

      public static Expressao ternary(Expressao cond, Expressao t, Expressao f) {
            if (cond.tipoDados != 'Z') {
                  throw new RuntimeException("Erro semântico: Condição do operador ternário deve ser booleana.");
            }
            char tipoRes;
            if (isNumerico(t.tipoDados) && isNumerico(f.tipoDados)) {
                  tipoRes = promoveNumerico(t.tipoDados, f.tipoDados);
            } else if (t.tipoDados == f.tipoDados) {
                  tipoRes = t.tipoDados;
            } else {
                  throw new RuntimeException("Erro semântico: Ramos do operador ternário têm tipos incompatíveis (" + nomeTipo(t.tipoDados) + " e " + nomeTipo(f.tipoDados) + ").");
            }
            return new Expressao(TERNARY, tipoRes, "?:", cond, t, f);
      }

      public String getKind()      { return this.kind; }
      public char getTipoDados()   { return this.tipoDados; }
      public String getValor()     { return this.valor; }
      public Expressao getCond()   { return this.cond; }
      public Expressao getEsq()    { return this.esq; }
      public Expressao getDir()    { return this.dir; }

      public String toString() {
            if (kind.equals(LIT_LONG) || kind.equals(LIT_FLOAT) || kind.equals(LIT_DOUBLE) || kind.equals(LIT_BOOL)) {
                  return tipoDados + "-" + valor;
            }
            if (kind.equals(LIT_STRING)) {
                  return "S-\"" + valor + "\"";
            }
            if (kind.equals(VAR)) {
                  return "v-" + valor;
            }
            if (kind.equals(UNARY)) {
                  return "(" + valor + " " + esq + ")";
            }
            if (kind.equals(BINARY)) {
                  return "(" + esq + " " + valor + " " + dir + ")";
            }
            if (kind.equals(TERNARY)) {
                  return "(" + cond + " ? " + esq + " : " + dir + ")";
            }
            return kind;
      }
}
