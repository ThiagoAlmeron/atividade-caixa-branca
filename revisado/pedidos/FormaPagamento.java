package pedidos;

import java.util.Locale;

/**
 * Formas de pagamento aceitas pelo processador de pedidos.
 *
 * <p>Correção (original L8-L20): no código legado a forma de pagamento era uma
 * {@code String} livre. Valores desconhecidos ("BOLETO", "pix", "xyz") caíam no
 * {@code default} e eram aprovados sem acréscimo, e {@code null} gerava uma
 * {@link NullPointerException} que era engolida. Com o enum, só os valores
 * previstos existem; uma nova forma de pagamento precisa ser cadastrada aqui,
 * de forma explícita.</p>
 */
public enum FormaPagamento {
    PIX,
    CREDITO;

    /**
     * Converte o texto recebido da camada de entrada para o enum.
     * Espaços nas pontas e diferença de maiúsculas/minúsculas são tolerados.
     *
     * @param valor texto informado (ex.: "PIX", "credito")
     * @return a forma de pagamento correspondente
     * @throws IllegalArgumentException se o valor for nulo, vazio ou desconhecido
     */
    public static FormaPagamento de(String valor) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException("Forma de pagamento não informada.");
        }
        String normalizado = valor.trim().toUpperCase(Locale.ROOT);
        for (FormaPagamento forma : values()) {
            if (forma.name().equals(normalizado)) {
                return forma;
            }
        }
        throw new IllegalArgumentException("Forma de pagamento desconhecida: " + valor);
    }
}
