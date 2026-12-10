public class Simbolo {
      private String nome;      // nome da variável
      private int referencia;   // referência usada na geração do código destino
      private char tipo;        // 'L' (long), 'F' (float), 'D' (double), 'S' (String), 'Z' (boolean)
      private static int marcador = 1; // armazena a última referência incluída na tabela

      public Simbolo(String _nome) {
            this(_nome, 'L');
      }

      public Simbolo(String _nome, char _tipo) {
            this.nome = _nome;
            this.tipo = _tipo;
            this.referencia = Simbolo.marcador;
            Simbolo.marcador += 2;
      }

      public String getNome() {
            return this.nome;
      }

      public int getReferencia() {
            return this.referencia;
      }

      public char getTipo() {
            return this.tipo;
      }

      public void setTipo(char _tipo) {
            this.tipo = _tipo;
      }

      public String toString() {
            return "Nome:" + this.getNome() + " / Tipo:" + this.getTipo() + " / Referência:" + this.getReferencia() + "\n";
      }
}
