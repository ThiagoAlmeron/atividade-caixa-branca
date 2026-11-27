import java.util.function.Supplier;

/**
 * Mini-framework de testes sem dependências externas (roda só com o JDK).
 * Cada caso registra: ID, método, caminho coberto, entrada, pré-condição,
 * resultado esperado, resultado observado e situação (PASSOU/FALHOU).
 */
public final class Verificador {

    private int passou;
    private int falhou;
    private final String titulo;

    public Verificador(String titulo) {
        this.titulo = titulo;
        System.out.println("==================================================================");
        System.out.println(titulo);
        System.out.println("Java " + System.getProperty("java.version") + " | " + System.getProperty("os.name"));
        System.out.println("==================================================================");
    }

    /** Executa um caso; se o código lançar exceção, o observado vira "exceção: Tipo". */
    public void caso(String id, String metodo, String caminho, String entrada,
                     String preCondicao, String esperado, Supplier<Object> execucao) {
        String observado;
        try {
            observado = String.valueOf(execucao.get());
        } catch (RuntimeException e) {
            observado = "exceção: " + e.getClass().getSimpleName();
        }
        boolean ok = esperado.equals(observado);
        if (ok) {
            passou++;
        } else {
            falhou++;
        }
        System.out.println();
        System.out.println("[" + (ok ? "PASSOU" : "FALHOU") + "] " + id + " - " + metodo + " - caminho " + caminho);
        System.out.println("    pré-condição : " + preCondicao);
        System.out.println("    entrada      : " + entrada);
        System.out.println("    esperado     : " + esperado);
        System.out.println("    observado    : " + observado);
    }

    /** Imprime o resumo e devolve a quantidade de falhas. */
    public int resumo() {
        System.out.println();
        System.out.println("------------------------------------------------------------------");
        System.out.println(titulo + ": " + (passou + falhou) + " casos | "
                + passou + " passaram | " + falhou + " falharam");
        System.out.println("------------------------------------------------------------------");
        return falhou;
    }
}
