import java.math.BigDecimal;

import pedidos.FormaPagamento;
import pedidos.ProcessadorPedidos;
import pedidos.ResultadoPedido;

/**
 * Testes executados sobre a versão REVISADA (revisado/pedidos).
 *
 * <p>CR-*: caminhos e regras de negócio preservadas.
 * RC-*: regressão das correções; repetem os cenários DF-* da suíte original
 * e devem PASSAR. Todos os casos desta suíte devem passar.</p>
 */
public class TestesRevisado {

    private static final ProcessadorPedidos P = new ProcessadorPedidos();

    private static String fmt(ResultadoPedido r) {
        return r.aprovado() ? "aprovado total=" + r.total().toPlainString() : "rejeitado: " + r.motivo();
    }

    private static String proc(double[] precos, String pag, boolean vip, int parc) {
        return fmt(P.processar(precos, pag, vip, parc));
    }

    private static String acr(FormaPagamento f, String subtotal, int parc) {
        BigDecimal s = subtotal == null ? null : new BigDecimal(subtotal);
        return P.calcularAcrescimo(f, s, parc).stripTrailingZeros().toPlainString();
    }

    public static void main(String[] args) {
        Verificador v = new Verificador("SUÍTE REVISADA (revisado/pedidos/ProcessadorPedidos.java)");
        String sem = "sem estado (classe sem atributos mutáveis)";

        // ---------------- calcularAcrescimo ----------------
        v.caso("CR-A1", "calcularAcrescimo", "PIX", "(PIX, 100, 1)", sem, "0", () -> acr(FormaPagamento.PIX, "100", 1));
        v.caso("CR-A2", "calcularAcrescimo", "CREDITO parcelado", "(CREDITO, 100, 3)", sem, "8", () -> acr(FormaPagamento.CREDITO, "100", 3));
        v.caso("CR-A2L", "calcularAcrescimo", "limite parcelas=2", "(CREDITO, 100, 2)", sem, "8", () -> acr(FormaPagamento.CREDITO, "100", 2));
        v.caso("CR-A3", "calcularAcrescimo", "CREDITO à vista", "(CREDITO, 100, 1)", sem, "3", () -> acr(FormaPagamento.CREDITO, "100", 1));
        v.caso("CR-A5", "calcularAcrescimo", "forma nula", "(null, 100, 1)", sem,
                "exceção: IllegalArgumentException", () -> acr(null, "100", 1));
        v.caso("CR-A6", "calcularAcrescimo", "subtotal negativo", "(PIX, -1, 1)", sem,
                "exceção: IllegalArgumentException", () -> acr(FormaPagamento.PIX, "-1", 1));
        v.caso("CR-A7", "FormaPagamento.de", "forma desconhecida", "(\"BOLETO\")", sem,
                "exceção: IllegalArgumentException", () -> FormaPagamento.de("BOLETO"));

        // ---------------- processar: regras preservadas e limites ----------------
        v.caso("CR-B2", "processar", "soma simples", "([50, 30], PIX, false, 1)", sem,
                "aprovado total=80.00", () -> proc(new double[]{50, 30}, "PIX", false, 1));
        v.caso("CR-B4", "processar", "VIP, subtotal=100 (limite, sem desconto)", "([50, 50], PIX, true, 1)", sem,
                "aprovado total=100.00", () -> proc(new double[]{50, 50}, "PIX", true, 1));
        v.caso("CR-B4L", "processar", "VIP, subtotal=100.01 (limite, com desconto)", "([100.01], PIX, true, 1)", sem,
                "aprovado total=90.01", () -> proc(new double[]{100.01}, "PIX", true, 1));
        v.caso("CR-B5", "processar", "VIP>100 + CREDITO 3x", "([100, 50], CREDITO, true, 3)", sem,
                "aprovado total=145.80", () -> proc(new double[]{100, 50}, "CREDITO", true, 3));
        v.caso("CR-B9", "processar", "CREDITO à vista", "([200], CREDITO, false, 1)", sem,
                "aprovado total=206.00", () -> proc(new double[]{200}, "CREDITO", false, 1));
        v.caso("CR-P12", "processar", "limite máximo de parcelas", "([100], CREDITO, false, 12)", sem,
                "aprovado total=108.00", () -> proc(new double[]{100}, "CREDITO", false, 12));
        v.caso("CR-P13", "processar", "acima do máximo de parcelas", "([100], CREDITO, false, 13)", sem,
                "rejeitado: Número de parcelas deve estar entre 1 e 12: 13", () -> proc(new double[]{100}, "CREDITO", false, 13));
        v.caso("CR-NAN", "processar", "preço NaN", "([NaN], PIX, false, 1)", sem,
                "rejeitado: Preço inválido no item 0: NaN", () -> proc(new double[]{Double.NaN}, "PIX", false, 1));
        v.caso("CR-INF", "processar", "preço infinito", "([Infinity], PIX, false, 1)", sem,
                "rejeitado: Preço inválido no item 0: Infinity", () -> proc(new double[]{Double.POSITIVE_INFINITY}, "PIX", false, 1));
        v.caso("CR-MIN", "processar", "forma em minúsculas é aceita", "([100], \"pix\", false, 1)", sem,
                "aprovado total=100.00", () -> proc(new double[]{100}, "pix", false, 1));

        // ---------------- regressão das correções (mesmos cenários DF01..DF09) ----------------
        v.caso("RC01", "processar", "aprovado e depois precos null", "1ª: ([100], PIX); 2ª: (null, PIX)",
                "mesma instância já aprovou um pedido", "rejeitado: Pedido sem itens.", () -> {
                    P.processar(new double[]{100}, "PIX", false, 1);
                    return proc(null, "PIX", false, 1);
                });
        v.caso("RC02", "processar", "aprovado e depois pagamento null", "1ª: ([100], PIX); 2ª: ([10], null)",
                "mesma instância já aprovou um pedido", "rejeitado: Forma de pagamento não informada.", () -> {
                    P.processar(new double[]{100}, "PIX", false, 1);
                    return proc(new double[]{10}, null, false, 1);
                });
        v.caso("RC03", "processar", "forma desconhecida", "([100], \"BOLETO\", false, 1)", sem,
                "rejeitado: Forma de pagamento desconhecida: BOLETO", () -> proc(new double[]{100}, "BOLETO", false, 1));
        v.caso("RC04", "processar", "\"credito\" minúsculo cobra 3%", "([100], \"credito\", false, 1)", sem,
                "aprovado total=103.00", () -> proc(new double[]{100}, "credito", false, 1));
        v.caso("RC05", "processar", "preço negativo", "([50, -10], PIX, false, 1)", sem,
                "rejeitado: Preço inválido no item 1: -10.0", () -> proc(new double[]{50, -10}, "PIX", false, 1));
        v.caso("RC06", "processar", "parcelas = 0", "([100], CREDITO, false, 0)", sem,
                "rejeitado: Número de parcelas deve estar entre 1 e 12: 0", () -> proc(new double[]{100}, "CREDITO", false, 0));
        v.caso("RC07", "processar", "pedido vazio", "([], PIX, false, 1)", sem,
                "rejeitado: Pedido sem itens.", () -> proc(new double[]{}, "PIX", false, 1));
        v.caso("RC08", "processar", "precisão decimal", "([0.1, 0.2], PIX, false, 1)", sem,
                "aprovado total=0.30", () -> proc(new double[]{0.1, 0.2}, "PIX", false, 1));
        v.caso("RC09", "processar", "PIX parcelado", "([100], PIX, false, 12)", sem,
                "rejeitado: PIX não aceita parcelamento.", () -> proc(new double[]{100}, "PIX", false, 12));

        v.caso("RC10", "processar (stub)", "falha inesperada não é escondida",
                "([10], PIX, false, 1); stub lança IllegalStateException", "instância com stub",
                "exceção: IllegalStateException", () -> fmt(new ProcessadorPedidos() {
                    @Override
                    public BigDecimal calcularAcrescimo(FormaPagamento forma, BigDecimal subtotal, int parcelas) {
                        throw new IllegalStateException("serviço de taxas indisponível");
                    }
                }.processar(new double[]{10}, "PIX", false, 1)));

        int falhas = v.resumo();
        System.exit(falhas == 0 ? 0 : 1);
    }
}
