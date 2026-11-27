/**
 * Testes executados sobre o código-base ORIGINAL (sem alterações).
 *
 * <p>CT-*: cobrem os caminhos básicos dos grafos. O esperado é o comportamento
 * que o próprio código implementa; servem para provar que cada caminho foi exercitado.</p>
 *
 * <p>DF-*: testes de defeito. O esperado é o comportamento CORRETO para a regra
 * de negócio. Devem FALHAR no original; cada falha confirma um problema da
 * análise estática. Os mesmos cenários passam na versão revisada (RC-*).</p>
 */
public class TestesOriginal {

    /** Formata o retorno de processar + getUltimoTotal num texto comparável. */
    private static String proc(ProcessadorPedidos p, double[] precos, String pag, boolean vip, int parc) {
        boolean r = p.processar(precos, pag, vip, parc);
        return r + " | ultimoTotal=" + p.getUltimoTotal();
    }

    public static void main(String[] args) {
        Verificador v = new Verificador("SUÍTE ORIGINAL (original/ProcessadorPedidos.java)");
        String nova = "nova instância";

        // ---------------- calcularAcrescimo: caminhos A1..A4 ----------------
        v.caso("CT-A1", "calcularAcrescimo", "A1 (1-2-3-9)", "(\"PIX\", 100.0, 1)", nova,
                "0.0", () -> new ProcessadorPedidos().calcularAcrescimo("PIX", 100.0, 1));
        v.caso("CT-A2", "calcularAcrescimo", "A2 (1-2-4-5-7-9)", "(\"CREDITO\", 100.0, 3)", nova,
                "8.0", () -> new ProcessadorPedidos().calcularAcrescimo("CREDITO", 100.0, 3));
        v.caso("CT-A2L", "calcularAcrescimo", "A2 - limite parcelas=2", "(\"CREDITO\", 100.0, 2)", nova,
                "8.0", () -> new ProcessadorPedidos().calcularAcrescimo("CREDITO", 100.0, 2));
        v.caso("CT-A3", "calcularAcrescimo", "A3 (1-2-4-6-7-9)", "(\"CREDITO\", 100.0, 1)", nova,
                "3.0", () -> new ProcessadorPedidos().calcularAcrescimo("CREDITO", 100.0, 1));
        v.caso("CT-A4", "calcularAcrescimo", "A4 (1-2-8-9)", "(\"BOLETO\", 100.0, 1)", nova,
                "0.0", () -> new ProcessadorPedidos().calcularAcrescimo("BOLETO", 100.0, 1));
        v.caso("CT-A5", "calcularAcrescimo", "exceção no nó 2 (propaga)", "(null, 100.0, 1)", nova,
                "exceção: NullPointerException", () -> new ProcessadorPedidos().calcularAcrescimo(null, 100.0, 1));

        // ---------------- processar: caminhos B1..B8 ----------------
        v.caso("CT-B1", "processar", "B1 (1-2-3-7-10-11-12-14)", "([], PIX, vip=false, 1)", nova,
                "true | ultimoTotal=0.0", () -> proc(new ProcessadorPedidos(), new double[]{}, "PIX", false, 1));
        v.caso("CT-B2", "processar", "B2 (laço, preço>=0)", "([50, 30], PIX, false, 1)", nova,
                "true | ultimoTotal=80.0", () -> proc(new ProcessadorPedidos(), new double[]{50, 30}, "PIX", false, 1));
        v.caso("CT-B3", "processar", "B3 (laço, preço<0 ignorado)", "([50, -10], PIX, false, 1)", nova,
                "true | ultimoTotal=50.0", () -> proc(new ProcessadorPedidos(), new double[]{50, -10}, "PIX", false, 1));
        v.caso("CT-B4", "processar", "B4 (VIP, subtotal=100 - limite)", "([50, 50], PIX, vip=true, 1)", nova,
                "true | ultimoTotal=100.0", () -> proc(new ProcessadorPedidos(), new double[]{50, 50}, "PIX", true, 1));
        v.caso("CT-B5", "processar", "B5 (VIP, subtotal>100) + A2", "([100, 50], CREDITO, vip=true, 3)", nova,
                "true | ultimoTotal=145.8", () -> proc(new ProcessadorPedidos(), new double[]{100, 50}, "CREDITO", true, 3));
        v.caso("CT-B6", "processar", "B6 (tentativa de total<0 - inviável)", "([NaN, -Infinity], PIX, false, 1)", nova,
                "true | ultimoTotal=0.0",
                () -> proc(new ProcessadorPedidos(), new double[]{Double.NaN, Double.NEGATIVE_INFINITY}, "PIX", false, 1));
        // Test double (stub): calcularAcrescimo é público e não-final, então uma subclasse
        // anônima força condições que entradas reais não produzem.
        v.caso("CT-B6S", "processar (stub)", "B6 (1-2-3-7-10-11-14) via stub",
                "([], PIX, false, 1); stub calcularAcrescimo -> -1000.0", "nova instância com stub",
                "false | ultimoTotal=0.0", () -> proc(new ProcessadorPedidos() {
                    @Override
                    public double calcularAcrescimo(String pagamento, double subtotal, int parcelas) {
                        return -1000.0;
                    }
                }, new double[]{}, "PIX", false, 1));
        v.caso("CT-B8S", "processar (stub)", "B8 via stub (falha inesperada)",
                "([10], PIX, false, 1); stub lança IllegalStateException", "nova instância com stub",
                "false | ultimoTotal=0.0", () -> proc(new ProcessadorPedidos() {
                    @Override
                    public double calcularAcrescimo(String pagamento, double subtotal, int parcelas) {
                        throw new IllegalStateException("serviço de taxas indisponível");
                    }
                }, new double[]{10}, "PIX", false, 1));
        v.caso("CT-B7", "processar", "B7 (1-2-3-13-14: precos null)", "(null, PIX, false, 1)", nova,
                "false | ultimoTotal=0.0", () -> proc(new ProcessadorPedidos(), null, "PIX", false, 1));
        v.caso("CT-B8", "processar", "B8 (1-2-3-7-10-13-14: pagamento null)", "([10], null, false, 1)", nova,
                "false | ultimoTotal=0.0", () -> proc(new ProcessadorPedidos(), new double[]{10}, null, false, 1));

        // ---------------- defeitos (esperado = comportamento correto) ----------------
        v.caso("DF01", "processar (interação)", "B2 seguido de B7",
                "1ª: ([100], PIX, false, 1); 2ª: (null, PIX, false, 1)", "mesma instância já aprovou um pedido",
                "false", () -> {
                    ProcessadorPedidos p = new ProcessadorPedidos();
                    p.processar(new double[]{100}, "PIX", false, 1);
                    return p.processar(null, "PIX", false, 1);
                });
        v.caso("DF02", "processar + calcularAcrescimo", "B2 seguido de B8",
                "1ª: ([100], PIX, false, 1); 2ª: ([10], null, false, 1)", "mesma instância já aprovou um pedido",
                "false | ultimoTotal=100.0", () -> {
                    ProcessadorPedidos p = new ProcessadorPedidos();
                    p.processar(new double[]{100}, "PIX", false, 1);
                    return proc(p, new double[]{10}, null, false, 1);
                });
        v.caso("DF03", "processar + calcularAcrescimo", "B2 + A4", "([100], \"BOLETO\", false, 1)", nova,
                "false", () -> new ProcessadorPedidos().processar(new double[]{100}, "BOLETO", false, 1));
        v.caso("DF04", "processar + calcularAcrescimo", "B2 + A4", "([100], \"credito\" minúsculo, false, 1)", nova,
                "true | ultimoTotal=103.0", () -> proc(new ProcessadorPedidos(), new double[]{100}, "credito", false, 1));
        v.caso("DF05", "processar", "B3", "([50, -10], PIX, false, 1)", nova,
                "false", () -> new ProcessadorPedidos().processar(new double[]{50, -10}, "PIX", false, 1));
        v.caso("DF06", "processar + calcularAcrescimo", "B2 + A3", "([100], CREDITO, false, parcelas=0)", nova,
                "false", () -> new ProcessadorPedidos().processar(new double[]{100}, "CREDITO", false, 0));
        v.caso("DF07", "processar", "B1", "([], PIX, false, 1)", nova,
                "false", () -> new ProcessadorPedidos().processar(new double[]{}, "PIX", false, 1));
        v.caso("DF08", "processar", "B2", "([0.1, 0.2], PIX, false, 1)", nova,
                "true | ultimoTotal=0.3", () -> proc(new ProcessadorPedidos(), new double[]{0.1, 0.2}, "PIX", false, 1));
        v.caso("DF09", "processar + calcularAcrescimo", "B2 + A1", "([100], PIX, false, parcelas=12)", nova,
                "false", () -> new ProcessadorPedidos().processar(new double[]{100}, "PIX", false, 12));

        v.resumo();
        System.out.println("Observação: no original, as falhas DF01..DF09 são ESPERADAS e confirmam os defeitos.");
    }
}
