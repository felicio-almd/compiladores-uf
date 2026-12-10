import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.LinkedList;

public class GeradorCodigoDestino {
      private static int contRotulo = 0;

      public static void geraCodigoAssembler(LinkedList<Comando> listaComandos) {
            BufferedWriter arqSaida;
            contRotulo = 0;

            String corpoMain = processaListaComandos(listaComandos, null);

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
                  arqSaida.write(".limit stack 20\r\n");   // limite da pilha de operandos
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

      static String processaListaComandos(LinkedList<Comando> listaComandos) {
            return processaListaComandos(listaComandos, null);
      }

      static String processaListaComandos(LinkedList<Comando> listaComandos, String rotuloBreak) {
            String saida = "";
            for(int i = 0; i < listaComandos.size(); i++) {
                  saida += processaComando(listaComandos.get(i), rotuloBreak);
            }
            return saida;
      }

      @SuppressWarnings("unchecked")
      static String processaComando(Comando com, String rotuloBreak) {
            String saida = "";

            // Comando de atribuição (A)
            if(com.getTipo() == 'A') {
                  String nomeDaVariavel = (String)com.getRef1();
                  int referenciaDaVariavel = CompiladorExemploIntermediarioTotal.tabela.consultaReferencia(nomeDaVariavel);
                  saida += geraCodigoExpressao((LinkedList<Item>)(com.getRef2()));
                  saida += "lstore " + referenciaDaVariavel + "\r\n";
            }

            // Comando de exibição (E)
            else if(com.getTipo() == 'E') {
                  String nomeDaVariavel = (String)com.getRef1();
                  int referenciaDaVariavel = CompiladorExemploIntermediarioTotal.tabela.consultaReferencia(nomeDaVariavel);
                  saida += "getstatic java/lang/System/out Ljava/io/PrintStream;\r\n";
                  saida += "lload " + referenciaDaVariavel + "\r\n";
                  saida += "l2i\r\n";
                  saida += "invokevirtual java/io/PrintStream/println(I)V\r\n";
            }

            // Comando de incremento/decremento (P): var++ ou var--
            else if(com.getTipo() == 'P') {
                  String nomeDaVariavel = (String)com.getRef1();
                  String op = (String)com.getRef2();
                  int referenciaDaVariavel = CompiladorExemploIntermediarioTotal.tabela.consultaReferencia(nomeDaVariavel);
                  saida += "lload " + referenciaDaVariavel + "\r\n";
                  saida += "lconst_1\r\n";
                  if(op.equals("--"))
                        saida += "lsub\r\n";
                  else
                        saida += "ladd\r\n";
                  saida += "lstore " + referenciaDaVariavel + "\r\n";
            }

            // Comando de interrupção de laço (B): break;
            else if(com.getTipo() == 'B') {
                  if(rotuloBreak == null) {
                        throw new RuntimeException("Erro semântico: Comando 'break' utilizado fora de um laço.");
                  }
                  saida += "goto " + rotuloBreak + "\r\n";
            }

            // Comando condicional IF / IF-ELSE (I)
            else if(com.getTipo() == 'I') {
                  int id = ++contRotulo;
                  LinkedList<Item> cond = (LinkedList<Item>)com.getRef1();
                  Object[] blocos = (Object[])com.getRef2();
                  LinkedList<Comando> blocoIf = (LinkedList<Comando>)blocos[0];
                  LinkedList<Comando> blocoElse = (LinkedList<Comando>)blocos[1];

                  String rotuloElse = "ramificacao_else_" + id;
                  String rotuloFim = "ramificacao_fim_" + id;

                  if(blocoElse != null) {
                        saida += geraCondicaoDesvioSeFalso(cond, rotuloElse);
                        saida += processaListaComandos(blocoIf, rotuloBreak);
                        saida += "goto " + rotuloFim + "\r\n";
                        saida += rotuloElse + ":\r\n";
                        saida += processaListaComandos(blocoElse, rotuloBreak);
                        saida += rotuloFim + ":\r\n";
                        saida += "nop\r\n";
                  } else {
                        saida += geraCondicaoDesvioSeFalso(cond, rotuloFim);
                        saida += processaListaComandos(blocoIf, rotuloBreak);
                        saida += rotuloFim + ":\r\n";
                        saida += "nop\r\n";
                  }
            }

            // Comando iterativo WHILE (W)
            else if(com.getTipo() == 'W') {
                  int id = ++contRotulo;
                  LinkedList<Item> cond = (LinkedList<Item>)com.getRef1();
                  LinkedList<Comando> corpo = (LinkedList<Comando>)com.getRef2();

                  String rotuloInicio = "inicio_while_" + id;
                  String rotuloFim = "fim_while_" + id;

                  saida += rotuloInicio + ":\r\n";
                  saida += geraCondicaoDesvioSeFalso(cond, rotuloFim);
                  saida += processaListaComandos(corpo, rotuloFim);
                  saida += "goto " + rotuloInicio + "\r\n";
                  saida += rotuloFim + ":\r\n";
                  saida += "nop\r\n";
            }

            // Comando iterativo DO-WHILE (D)
            else if(com.getTipo() == 'D') {
                  int id = ++contRotulo;
                  LinkedList<Item> cond = (LinkedList<Item>)com.getRef1();
                  LinkedList<Comando> corpo = (LinkedList<Comando>)com.getRef2();

                  String rotuloInicio = "inicio_dowhile_" + id;
                  String rotuloFim = "fim_dowhile_" + id;

                  saida += rotuloInicio + ":\r\n";
                  saida += processaListaComandos(corpo, rotuloFim);
                  saida += geraCondicaoDesvioSeVerdadeiro(cond, rotuloInicio);
                  saida += rotuloFim + ":\r\n";
                  saida += "nop\r\n";
            }

            // Comando iterativo FOR (F)
            else if(com.getTipo() == 'F') {
                  int id = ++contRotulo;
                  Object[] cabecalho = (Object[])com.getRef1();
                  Comando init = (Comando)cabecalho[0];
                  LinkedList<Item> cond = (LinkedList<Item>)cabecalho[1];
                  Comando passo = (Comando)cabecalho[2];
                  LinkedList<Comando> corpo = (LinkedList<Comando>)com.getRef2();

                  String rotuloInicio = "inicio_for_" + id;
                  String rotuloFim = "fim_for_" + id;

                  saida += processaComando(init, rotuloBreak);
                  saida += rotuloInicio + ":\r\n";
                  saida += geraCondicaoDesvioSeFalso(cond, rotuloFim);
                  saida += processaListaComandos(corpo, rotuloFim);
                  saida += processaComando(passo, rotuloFim);
                  saida += "goto " + rotuloInicio + "\r\n";
                  saida += rotuloFim + ":\r\n";
                  saida += "nop\r\n";
            }

            return saida;
      }

      static String geraCondicaoDesvioSeVerdadeiro(LinkedList<Item> cond, String rotulo) {
            String saida = "";
            String op = "";
            for(int i = 0; i < cond.size(); i++) {
                  Item item = cond.get(i);
                  if(item.getTipo() == 'n') {
                        saida += "ldc2_w " + item.getvalor() + "\r\n";
                  } else if(item.getTipo() == 'v') {
                        int ref = CompiladorExemploIntermediarioTotal.tabela.consultaReferencia(item.getvalor());
                        saida += "lload " + ref + "\r\n";
                  } else if(item.getTipo() == 'c') {
                        op = item.getvalor();
                  }
            }
            saida += "lcmp\r\n";
            if(op.equals("=="))
                  saida += "ifeq " + rotulo + "\r\n";
            else if(op.equals("!="))
                  saida += "ifne " + rotulo + "\r\n";
            else if(op.equals(">"))
                  saida += "ifgt " + rotulo + "\r\n";
            else if(op.equals(">="))
                  saida += "ifge " + rotulo + "\r\n";
            else if(op.equals("<"))
                  saida += "iflt " + rotulo + "\r\n";
            else if(op.equals("<="))
                  saida += "ifle " + rotulo + "\r\n";
            return saida;
      }

      static String geraCondicaoDesvioSeFalso(LinkedList<Item> cond, String rotulo) {
            String saida = "";
            String op = "";
            for(int i = 0; i < cond.size(); i++) {
                  Item item = cond.get(i);
                  if(item.getTipo() == 'n') {
                        saida += "ldc2_w " + item.getvalor() + "\r\n";
                  } else if(item.getTipo() == 'v') {
                        int ref = CompiladorExemploIntermediarioTotal.tabela.consultaReferencia(item.getvalor());
                        saida += "lload " + ref + "\r\n";
                  } else if(item.getTipo() == 'c') {
                        op = item.getvalor();
                  }
            }
            saida += "lcmp\r\n";
            if(op.equals("=="))
                  saida += "ifne " + rotulo + "\r\n";
            else if(op.equals("!="))
                  saida += "ifeq " + rotulo + "\r\n";
            else if(op.equals(">"))
                  saida += "ifle " + rotulo + "\r\n";
            else if(op.equals(">="))
                  saida += "iflt " + rotulo + "\r\n";
            else if(op.equals("<"))
                  saida += "ifge " + rotulo + "\r\n";
            else if(op.equals("<="))
                  saida += "ifgt " + rotulo + "\r\n";
            return saida;
      }

      static String geraCodigoExpressao(LinkedList<Item> listaExp) {
            String saida = "";
            for(int i = 0; i < listaExp.size(); i++) {
                  Item item = listaExp.get(i);
                  if(item.getTipo() == 'n') {
                        saida += "ldc2_w " + item.getvalor() + "\r\n";
                  } else if(item.getTipo() == 'v') {
                        int referenciaDaVariavel = CompiladorExemploIntermediarioTotal.tabela.consultaReferencia(item.getvalor());
                        saida += "lload " + referenciaDaVariavel + "\r\n";
                  } else if(item.getTipo() == 'o') {
                        String o = item.getvalor();
                        saida += o.equals("-") ? "lsub\r\n" : o.equals("*") ? "lmul\r\n" : "ladd\r\n";
                  }
            }
            return saida;
      }
}

/*
Referências de opcodes / mnemonics JVM (Jasmin):
https://javaalmanac.io/bytecode/
https://en.wikipedia.org/wiki/List_of_Java_bytecode_instructions

Execução:
javacc CompiladorExemploIntermediarioTotal.jj
javac *.java
java CompiladorExemploIntermediarioTotal < Entrada.txt
java -jar jasmin.jar prog_destino.j
java prog_destino
*/
