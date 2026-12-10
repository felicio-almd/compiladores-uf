import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.LinkedList;

public class GeradorCodigoDestino {
      private static int contRotulo = 0;

      public static void geraCodigoAssembler(LinkedList<Comando> listaComandos) {
            BufferedWriter arqSaida;
            contRotulo = 0;

            String corpoMain = processaListaComandos(listaComandos, null, null);

            try {
                  arqSaida = new BufferedWriter(new FileWriter("prog_destino.j"));
                  arqSaida.write(".source prog_destino.java\r\n");
                  arqSaida.write(".class public prog_destino\r\n");
                  arqSaida.write(".super java/lang/Object\r\n");
                  arqSaida.write(".method public <init>()V\r\n");
                  arqSaida.write(".limit stack 1\r\n");
                  arqSaida.write(".limit locals 1\r\n");
                  arqSaida.write("aload_0\r\n");
                  arqSaida.write("invokespecial java/lang/Object/<init>()V\r\n");
                  arqSaida.write("return\r\n");
                  arqSaida.write(".end method\r\n");
                  arqSaida.write(".method public static main([Ljava/lang/String;)V\r\n");
                  arqSaida.write(".limit stack 50\r\n");   // limite da pilha de operandos
                  arqSaida.write(".limit locals 100\r\n"); // máximo de variáveis locais

                  arqSaida.write(corpoMain);

                  arqSaida.write("return\r\n");
                  arqSaida.write(".end method\r\n");

                  arqSaida.close();
            }
            catch(IOException e) {
                  System.out.println("Problema no arquivo 'prog_destino.j'");
            }
      }

      static String processaListaComandos(LinkedList<Comando> listaComandos, String rotuloBreak, String rotuloContinue) {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < listaComandos.size(); i++) {
                  sb.append(processaComando(listaComandos.get(i), rotuloBreak, rotuloContinue));
            }
            return sb.toString();
      }

      static String descTipo(char t) {
            switch (t) {
                  case 'L': return "J";
                  case 'F': return "F";
                  case 'D': return "D";
                  case 'S': return "Ljava/lang/String;";
                  case 'Z': return "Z";
                  default:  return "J";
            }
      }

      static String loadVar(char t, int ref) {
            switch (t) {
                  case 'L': return "lload " + ref + "\r\n";
                  case 'F': return "fload " + ref + "\r\n";
                  case 'D': return "dload " + ref + "\r\n";
                  case 'S': return "aload " + ref + "\r\n";
                  case 'Z': return "iload " + ref + "\r\n";
                  default:  return "lload " + ref + "\r\n";
            }
      }

      static String storeVar(char t, int ref) {
            switch (t) {
                  case 'L': return "lstore " + ref + "\r\n";
                  case 'F': return "fstore " + ref + "\r\n";
                  case 'D': return "dstore " + ref + "\r\n";
                  case 'S': return "astore " + ref + "\r\n";
                  case 'Z': return "istore " + ref + "\r\n";
                  default:  return "lstore " + ref + "\r\n";
            }
      }

      static String converteNumerico(char de, char para) {
            if (de == para) return "";
            if (de == 'L' && para == 'F') return "l2f\r\n";
            if (de == 'L' && para == 'D') return "l2d\r\n";
            if (de == 'F' && para == 'L') return "f2l\r\n";
            if (de == 'F' && para == 'D') return "f2d\r\n";
            if (de == 'D' && para == 'L') return "d2l\r\n";
            if (de == 'D' && para == 'F') return "d2f\r\n";
            return "";
      }

      static String escapeJasminString(String s) {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < s.length(); i++) {
                  char c = s.charAt(i);
                  if (c == '\\') sb.append("\\\\");
                  else if (c == '"') sb.append("\\\"");
                  else if (c == '\n') sb.append("\\n");
                  else if (c == '\r') sb.append("\\r");
                  else if (c == '\t') sb.append("\\t");
                  else sb.append(c);
            }
            return sb.toString();
      }

      static boolean isWide(char t) {
            return t == 'L' || t == 'D';
      }

      @SuppressWarnings("unchecked")
      static String processaComando(Comando com, String rotuloBreak, String rotuloContinue) {
            StringBuilder saida = new StringBuilder();

            // Comando de atribuição (A)
            if (com.getTipo() == 'A') {
                  String nomeDaVariavel = (String) com.getRef1();
                  int ref = CompiladorExemploIntermediarioTotal.tabela.consultaReferencia(nomeDaVariavel);
                  char tipoVar = CompiladorExemploIntermediarioTotal.tabela.consultaTipo(nomeDaVariavel);
                  Expressao exp = (Expressao) com.getRef2();
                  saida.append(geraCodigoExpressao(exp));
                  saida.append(converteNumerico(exp.getTipoDados(), tipoVar));
                  saida.append(storeVar(tipoVar, ref));
            }

            // Comando de exibição (E)
            else if (com.getTipo() == 'E') {
                  Expressao exp = (Expressao) com.getRef1();
                  saida.append("getstatic java/lang/System/out Ljava/io/PrintStream;\r\n");
                  saida.append(geraCodigoExpressao(exp));
                  saida.append("invokevirtual java/io/PrintStream/println(").append(descTipo(exp.getTipoDados())).append(")V\r\n");
            }

            // Comando de incremento/decremento (P): var++ ou var--
            else if (com.getTipo() == 'P') {
                  String nomeDaVariavel = (String) com.getRef1();
                  String op = (String) com.getRef2();
                  int ref = CompiladorExemploIntermediarioTotal.tabela.consultaReferencia(nomeDaVariavel);
                  char tipoVar = CompiladorExemploIntermediarioTotal.tabela.consultaTipo(nomeDaVariavel);
                  saida.append(loadVar(tipoVar, ref));
                  if (tipoVar == 'F') {
                        saida.append("fconst_1\r\n");
                        saida.append(op.equals("--") ? "fsub\r\n" : "fadd\r\n");
                  } else if (tipoVar == 'D') {
                        saida.append("dconst_1\r\n");
                        saida.append(op.equals("--") ? "dsub\r\n" : "dadd\r\n");
                  } else {
                        saida.append("lconst_1\r\n");
                        saida.append(op.equals("--") ? "lsub\r\n" : "ladd\r\n");
                  }
                  saida.append(storeVar(tipoVar, ref));
            }

            // Comando de interrupção (B): break;
            else if (com.getTipo() == 'B') {
                  if (rotuloBreak == null) {
                        throw new RuntimeException("Erro semântico: Comando 'break' utilizado fora de um laço ou switch.");
                  }
                  saida.append("goto ").append(rotuloBreak).append("\r\n");
            }

            // Comando de continuação (C): continue;
            else if (com.getTipo() == 'C') {
                  if (rotuloContinue == null) {
                        throw new RuntimeException("Erro semântico: Comando 'continue' utilizado fora de um laço.");
                  }
                  saida.append("goto ").append(rotuloContinue).append("\r\n");
            }

            // Comando condicional IF / IF-ELSE (I)
            else if (com.getTipo() == 'I') {
                  int id = ++contRotulo;
                  Expressao cond = (Expressao) com.getRef1();
                  Object[] blocos = (Object[]) com.getRef2();
                  LinkedList<Comando> blocoIf = (LinkedList<Comando>) blocos[0];
                  LinkedList<Comando> blocoElse = (LinkedList<Comando>) blocos[1];

                  String rotuloElse = "ramificacao_else_" + id;
                  String rotuloFim = "ramificacao_fim_" + id;

                  if (blocoElse != null) {
                        saida.append(geraCondicaoDesvioSeFalso(cond, rotuloElse));
                        saida.append(processaListaComandos(blocoIf, rotuloBreak, rotuloContinue));
                        saida.append("goto ").append(rotuloFim).append("\r\n");
                        saida.append(rotuloElse).append(":\r\n");
                        saida.append(processaListaComandos(blocoElse, rotuloBreak, rotuloContinue));
                        saida.append(rotuloFim).append(":\r\n");
                        saida.append("nop\r\n");
                  } else {
                        saida.append(geraCondicaoDesvioSeFalso(cond, rotuloFim));
                        saida.append(processaListaComandos(blocoIf, rotuloBreak, rotuloContinue));
                        saida.append(rotuloFim).append(":\r\n");
                        saida.append("nop\r\n");
                  }
            }

            // Comando SWITCH-CASE (S)
            else if (com.getTipo() == 'S') {
                  int id = ++contRotulo;
                  Expressao alvo = (Expressao) com.getRef1();
                  Object[] dados = (Object[]) com.getRef2();
                  LinkedList<Object[]> casos = (LinkedList<Object[]>) dados[0];
                  LinkedList<Comando> cmdsDefault = (LinkedList<Comando>) dados[1];

                  String rotuloFim = "fim_switch_" + id;
                  String rotuloDefault = "default_switch_" + id;
                  char tipoAlvo = alvo.getTipoDados();

                  saida.append(geraCodigoExpressao(alvo));

                  for (int i = 0; i < casos.size(); i++) {
                        Expressao valCaso = (Expressao) casos.get(i)[0];
                        String rotuloProxCheck = "check_case_" + id + "_" + (i + 1);
                        String rotuloCorpoCaso = "corpo_case_" + id + "_" + i;

                        saida.append(isWide(tipoAlvo) ? "dup2\r\n" : "dup\r\n");
                        if (Expressao.isNumerico(tipoAlvo)) {
                              char tipoCmp = Expressao.promoveNumerico(tipoAlvo, valCaso.getTipoDados());
                              saida.append(converteNumerico(tipoAlvo, tipoCmp));
                              saida.append(geraCodigoExpressao(valCaso));
                              saida.append(converteNumerico(valCaso.getTipoDados(), tipoCmp));
                              if (tipoCmp == 'D') saida.append("dcmpg\r\n");
                              else if (tipoCmp == 'F') saida.append("fcmpg\r\n");
                              else saida.append("lcmp\r\n");
                              saida.append("ifne ").append(rotuloProxCheck).append("\r\n");
                        } else if (tipoAlvo == 'S') {
                              saida.append(geraCodigoExpressao(valCaso));
                              saida.append("invokevirtual java/lang/String/equals(Ljava/lang/Object;)Z\r\n");
                              saida.append("ifeq ").append(rotuloProxCheck).append("\r\n");
                        } else {
                              saida.append(geraCodigoExpressao(valCaso));
                              saida.append("if_icmpne ").append(rotuloProxCheck).append("\r\n");
                        }
                        saida.append(isWide(tipoAlvo) ? "pop2\r\n" : "pop\r\n");
                        saida.append("goto ").append(rotuloCorpoCaso).append("\r\n");
                        saida.append(rotuloProxCheck).append(":\r\n");
                  }

                  saida.append(isWide(tipoAlvo) ? "pop2\r\n" : "pop\r\n");
                  if (cmdsDefault != null) {
                        saida.append("goto ").append(rotuloDefault).append("\r\n");
                  } else {
                        saida.append("goto ").append(rotuloFim).append("\r\n");
                  }

                  for (int i = 0; i < casos.size(); i++) {
                        LinkedList<Comando> cmdsCaso = (LinkedList<Comando>) casos.get(i)[1];
                        saida.append("corpo_case_").append(id).append("_").append(i).append(":\r\n");
                        saida.append(processaListaComandos(cmdsCaso, rotuloFim, rotuloContinue));
                  }

                  if (cmdsDefault != null) {
                        saida.append(rotuloDefault).append(":\r\n");
                        saida.append(processaListaComandos(cmdsDefault, rotuloFim, rotuloContinue));
                  }

                  saida.append(rotuloFim).append(":\r\n");
                  saida.append("nop\r\n");
            }

            // Comando iterativo WHILE (W)
            else if (com.getTipo() == 'W') {
                  int id = ++contRotulo;
                  Expressao cond = (Expressao) com.getRef1();
                  LinkedList<Comando> corpo = (LinkedList<Comando>) com.getRef2();

                  String rotuloInicio = "inicio_while_" + id;
                  String rotuloFim = "fim_while_" + id;

                  saida.append(rotuloInicio).append(":\r\n");
                  saida.append(geraCondicaoDesvioSeFalso(cond, rotuloFim));
                  saida.append(processaListaComandos(corpo, rotuloFim, rotuloInicio));
                  saida.append("goto ").append(rotuloInicio).append("\r\n");
                  saida.append(rotuloFim).append(":\r\n");
                  saida.append("nop\r\n");
            }

            // Comando iterativo DO-WHILE (D)
            else if (com.getTipo() == 'D') {
                  int id = ++contRotulo;
                  Expressao cond = (Expressao) com.getRef1();
                  LinkedList<Comando> corpo = (LinkedList<Comando>) com.getRef2();

                  String rotuloInicio = "inicio_dowhile_" + id;
                  String rotuloCond = "cond_dowhile_" + id;
                  String rotuloFim = "fim_dowhile_" + id;

                  saida.append(rotuloInicio).append(":\r\n");
                  saida.append(processaListaComandos(corpo, rotuloFim, rotuloCond));
                  saida.append(rotuloCond).append(":\r\n");
                  saida.append(geraCondicaoDesvioSeVerdadeiro(cond, rotuloInicio));
                  saida.append(rotuloFim).append(":\r\n");
                  saida.append("nop\r\n");
            }

            // Comando iterativo FOR (F)
            else if (com.getTipo() == 'F') {
                  int id = ++contRotulo;
                  Object[] cabecalho = (Object[]) com.getRef1();
                  Comando init = (Comando) cabecalho[0];
                  Expressao cond = (Expressao) cabecalho[1];
                  Comando passo = (Comando) cabecalho[2];
                  LinkedList<Comando> corpo = (LinkedList<Comando>) com.getRef2();

                  String rotuloInicio = "inicio_for_" + id;
                  String rotuloPasso = "passo_for_" + id;
                  String rotuloFim = "fim_for_" + id;

                  saida.append(processaComando(init, rotuloBreak, rotuloContinue));
                  saida.append(rotuloInicio).append(":\r\n");
                  saida.append(geraCondicaoDesvioSeFalso(cond, rotuloFim));
                  saida.append(processaListaComandos(corpo, rotuloFim, rotuloPasso));
                  saida.append(rotuloPasso).append(":\r\n");
                  saida.append(processaComando(passo, rotuloFim, rotuloPasso));
                  saida.append("goto ").append(rotuloInicio).append("\r\n");
                  saida.append(rotuloFim).append(":\r\n");
                  saida.append("nop\r\n");
            }

            return saida.toString();
      }

      static String geraCondicaoDesvioSeVerdadeiro(Expressao cond, String rotulo) {
            return geraCodigoExpressao(cond) + "ifne " + rotulo + "\r\n";
      }

      static String geraCondicaoDesvioSeFalso(Expressao cond, String rotulo) {
            return geraCodigoExpressao(cond) + "ifeq " + rotulo + "\r\n";
      }

      static String geraCodigoExpressao(Expressao exp) {
            String kind = exp.getKind();
            char tipo = exp.getTipoDados();

            if (kind.equals(Expressao.LIT_LONG)) {
                  return "ldc2_w " + exp.getValor() + "\r\n";
            }
            if (kind.equals(Expressao.LIT_FLOAT)) {
                  return "ldc " + exp.getValor() + "\r\n";
            }
            if (kind.equals(Expressao.LIT_DOUBLE)) {
                  return "ldc2_w " + exp.getValor() + "\r\n";
            }
            if (kind.equals(Expressao.LIT_STRING)) {
                  return "ldc \"" + escapeJasminString(exp.getValor()) + "\"\r\n";
            }
            if (kind.equals(Expressao.LIT_BOOL)) {
                  return exp.getValor().equals("1") ? "iconst_1\r\n" : "iconst_0\r\n";
            }
            if (kind.equals(Expressao.VAR)) {
                  int ref = CompiladorExemploIntermediarioTotal.tabela.consultaReferencia(exp.getValor());
                  return loadVar(tipo, ref);
            }
            if (kind.equals(Expressao.UNARY)) {
                  String op = exp.getValor();
                  String sub = geraCodigoExpressao(exp.getEsq());
                  if (op.equals("POS")) return sub;
                  if (op.equals("!")) return sub + "iconst_1\r\nixor\r\n";
                  if (op.equals("NEG")) {
                        if (tipo == 'F') return sub + "fneg\r\n";
                        if (tipo == 'D') return sub + "dneg\r\n";
                        return sub + "lneg\r\n";
                  }
            }
            if (kind.equals(Expressao.TERNARY)) {
                  int id = ++contRotulo;
                  String rotuloFalso = "tern_falso_" + id;
                  String rotuloFim = "tern_fim_" + id;
                  StringBuilder sb = new StringBuilder();
                  sb.append(geraCodigoExpressao(exp.getCond()));
                  sb.append("ifeq ").append(rotuloFalso).append("\r\n");
                  sb.append(geraCodigoExpressao(exp.getEsq()));
                  sb.append(converteNumerico(exp.getEsq().getTipoDados(), tipo));
                  sb.append("goto ").append(rotuloFim).append("\r\n");
                  sb.append(rotuloFalso).append(":\r\n");
                  sb.append(geraCodigoExpressao(exp.getDir()));
                  sb.append(converteNumerico(exp.getDir().getTipoDados(), tipo));
                  sb.append(rotuloFim).append(":\r\n");
                  return sb.toString();
            }
            if (kind.equals(Expressao.BINARY)) {
                  String op = exp.getValor();
                  Expressao a = exp.getEsq();
                  Expressao b = exp.getDir();

                  // Curto-circuito &&
                  if (op.equals("&&")) {
                        int id = ++contRotulo;
                        String rFalso = "and_falso_" + id;
                        String rFim = "and_fim_" + id;
                        return geraCodigoExpressao(a) +
                               "ifeq " + rFalso + "\r\n" +
                               geraCodigoExpressao(b) +
                               "ifeq " + rFalso + "\r\n" +
                               "iconst_1\r\n" +
                               "goto " + rFim + "\r\n" +
                               rFalso + ":\r\n" +
                               "iconst_0\r\n" +
                               rFim + ":\r\n";
                  }

                  // Curto-circuito ||
                  if (op.equals("||")) {
                        int id = ++contRotulo;
                        String rVerd = "or_verd_" + id;
                        String rFim = "or_fim_" + id;
                        return geraCodigoExpressao(a) +
                               "ifne " + rVerd + "\r\n" +
                               geraCodigoExpressao(b) +
                               "ifne " + rVerd + "\r\n" +
                               "iconst_0\r\n" +
                               "goto " + rFim + "\r\n" +
                               rVerd + ":\r\n" +
                               "iconst_1\r\n" +
                               rFim + ":\r\n";
                  }

                  // Concatenação de String com +
                  if (op.equals("+") && tipo == 'S') {
                        return "new java/lang/StringBuilder\r\n" +
                               "dup\r\n" +
                               "invokespecial java/lang/StringBuilder/<init>()V\r\n" +
                               geraCodigoExpressao(a) +
                               "invokevirtual java/lang/StringBuilder/append(" + descTipo(a.getTipoDados()) + ")Ljava/lang/StringBuilder;\r\n" +
                               geraCodigoExpressao(b) +
                               "invokevirtual java/lang/StringBuilder/append(" + descTipo(b.getTipoDados()) + ")Ljava/lang/StringBuilder;\r\n" +
                               "invokevirtual java/lang/StringBuilder/toString()Ljava/lang/String;\r\n";
                  }

                  // Operadores relacionais
                  if (op.equals("==") || op.equals("!=") || op.equals("<") || op.equals("<=") || op.equals(">") || op.equals(">=")) {
                        if (a.getTipoDados() == 'S') {
                              String eq = geraCodigoExpressao(a) + geraCodigoExpressao(b) +
                                          "invokevirtual java/lang/String/equals(Ljava/lang/Object;)Z\r\n";
                              return op.equals("!=") ? eq + "iconst_1\r\nixor\r\n" : eq;
                        }
                        int id = ++contRotulo;
                        String rVerd = "rel_verd_" + id;
                        String rFim = "rel_fim_" + id;
                        StringBuilder sb = new StringBuilder();
                        if (a.getTipoDados() == 'Z') {
                              sb.append(geraCodigoExpressao(a));
                              sb.append(geraCodigoExpressao(b));
                              sb.append(op.equals("==") ? "if_icmpeq " : "if_icmpne ").append(rVerd).append("\r\n");
                        } else {
                              char tCmp = Expressao.promoveNumerico(a.getTipoDados(), b.getTipoDados());
                              sb.append(geraCodigoExpressao(a)).append(converteNumerico(a.getTipoDados(), tCmp));
                              sb.append(geraCodigoExpressao(b)).append(converteNumerico(b.getTipoDados(), tCmp));
                              if (tCmp == 'D') sb.append("dcmpg\r\n");
                              else if (tCmp == 'F') sb.append("fcmpg\r\n");
                              else sb.append("lcmp\r\n");

                              if (op.equals("=="))      sb.append("ifeq ").append(rVerd).append("\r\n");
                              else if (op.equals("!=")) sb.append("ifne ").append(rVerd).append("\r\n");
                              else if (op.equals(">"))  sb.append("ifgt ").append(rVerd).append("\r\n");
                              else if (op.equals(">=")) sb.append("ifge ").append(rVerd).append("\r\n");
                              else if (op.equals("<"))  sb.append("iflt ").append(rVerd).append("\r\n");
                              else if (op.equals("<=")) sb.append("ifle ").append(rVerd).append("\r\n");
                        }
                        sb.append("iconst_0\r\n");
                        sb.append("goto ").append(rFim).append("\r\n");
                        sb.append(rVerd).append(":\r\n");
                        sb.append("iconst_1\r\n");
                        sb.append(rFim).append(":\r\n");
                        return sb.toString();
                  }

                  // Operadores aritméticos (+, -, *, /, %)
                  StringBuilder sb = new StringBuilder();
                  sb.append(geraCodigoExpressao(a)).append(converteNumerico(a.getTipoDados(), tipo));
                  sb.append(geraCodigoExpressao(b)).append(converteNumerico(b.getTipoDados(), tipo));
                  String pref = (tipo == 'D') ? "d" : (tipo == 'F') ? "f" : "l";
                  if (op.equals("+"))      sb.append(pref).append("add\r\n");
                  else if (op.equals("-")) sb.append(pref).append("sub\r\n");
                  else if (op.equals("*")) sb.append(pref).append("mul\r\n");
                  else if (op.equals("/")) sb.append(pref).append("div\r\n");
                  else if (op.equals("%")) sb.append(pref).append("rem\r\n");
                  return sb.toString();
            }

            return "";
      }
}
