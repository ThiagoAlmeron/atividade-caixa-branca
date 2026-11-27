package pedidos;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Calcula o total de um pedido: soma os itens, aplica o desconto VIP e
 * acrescenta a taxa da forma de pagamento.
 *
 * <p>Versão revisada do código-base do Cenário 3 (ver {@code original/}).
 * Cada comentário "Correção" aponta a linha do original e o problema tratado.
 * As regras de negócio do original foram mantidas:</p>
 * <ul>
 *   <li>PIX: sem acréscimo;</li>
 *   <li>CRÉDITO à vista (1 parcela): +3%; parcelado (2 ou mais parcelas): +8%;</li>
 *   <li>VIP com subtotal <b>acima</b> de R$ 100,00: 10% de desconto
 *       (exatamente R$ 100,00 não recebe desconto, como no original);</li>
 *   <li>o acréscimo incide sobre o subtotal já com desconto.</li>
 * </ul>
 *
 * <p>A classe não guarda estado entre chamadas, por isso pode ser usada por
 * várias threads ao mesmo tempo.</p>
 */
public class ProcessadorPedidos {

    // Correção (original L14, L16, L33, L34): números mágicos viraram constantes com nome.
    static final BigDecimal TAXA_CREDITO_A_VISTA = new BigDecimal("0.03");
    static final BigDecimal TAXA_CREDITO_PARCELADO = new BigDecimal("0.08");
    static final BigDecimal LIMITE_DESCONTO_VIP = new BigDecimal("100.00");
    static final BigDecimal FATOR_DESCONTO_VIP = new BigDecimal("0.90");
    /** Limite de parcelas no crédito; o original aceitava qualquer valor, inclusive 0 e negativos. */
    static final int MAX_PARCELAS = 12;

    /**
     * Calcula o acréscimo cobrado pela forma de pagamento.
     *
     * @param forma    forma de pagamento (não nula)
     * @param subtotal subtotal já com desconto (não nulo, maior ou igual a zero)
     * @param parcelas número de parcelas (1 a {@value #MAX_PARCELAS}; PIX só aceita 1)
     * @return o valor do acréscimo, sem arredondamento
     * @throws IllegalArgumentException se algum parâmetro for inválido
     */
    public BigDecimal calcularAcrescimo(FormaPagamento forma, BigDecimal subtotal, int parcelas) {
        // Correção (original L8): o switch sobre uma String nula lançava NullPointerException.
        if (forma == null) {
            throw new IllegalArgumentException("Forma de pagamento não informada.");
        }
        if (subtotal == null || subtotal.signum() < 0) {
            throw new IllegalArgumentException("Subtotal inválido: " + subtotal);
        }
        // Correção (original L13): parcelas 0 ou negativas eram tratadas como "à vista".
        validarParcelas(forma, parcelas);

        // Correção (original L19-L20): sem default silencioso; o enum só tem os valores previstos.
        return switch (forma) {
            case PIX -> BigDecimal.ZERO;
            case CREDITO -> subtotal.multiply(parcelas > 1 ? TAXA_CREDITO_PARCELADO : TAXA_CREDITO_A_VISTA);
        };
    }

    /**
     * Processa um pedido e devolve o resultado.
     *
     * <p>Entradas inválidas não lançam exceção: o pedido é <b>rejeitado</b> e o
     * motivo vem no resultado. Falhas inesperadas (bugs) não são capturadas e
     * chegam a quem chamou o método.</p>
     *
     * @param precos    preços dos itens (não nulo, não vazio, cada preço finito e maior ou igual a zero)
     * @param pagamento forma de pagamento em texto ("PIX" ou "CREDITO")
     * @param vip       se o cliente é VIP
     * @param parcelas  número de parcelas
     * @return o resultado do pedido: aprovado com total, ou rejeitado com motivo
     */
    public ResultadoPedido processar(double[] precos, String pagamento, boolean vip, int parcelas) {
        // Correção (original L27, L41-L43): o catch de RuntimeException vazio foi removido.
        // Agora só a falha de validação (IllegalArgumentException) é tratada, e ela vira
        // uma rejeição com motivo. Qualquer outro erro não é escondido.
        try {
            FormaPagamento forma = FormaPagamento.de(pagamento);
            BigDecimal subtotal = somarItens(precos);
            subtotal = aplicarDescontoVip(subtotal, vip);
            BigDecimal total = subtotal.add(calcularAcrescimo(forma, subtotal, parcelas));
            // Correção (original L37): o teste "total >= 0" era inalcançável no ramo falso
            // (o subtotal nunca fica negativo). Ele foi removido; a garantia vem da validação.
            // Correção (dinheiro em double): arredondamento explícito para centavos.
            return ResultadoPedido.aprovado(total.setScale(2, RoundingMode.HALF_UP));
        } catch (IllegalArgumentException e) {
            return ResultadoPedido.rejeitado(e.getMessage());
        }
    }

    /**
     * Soma os preços dos itens usando BigDecimal.
     *
     * <p>Correção (original L28-L31): {@code precos == null} gerava NullPointerException
     * engolida; preços negativos eram descartados em silêncio; NaN e infinito passavam.
     * Pedido vazio era aprovado com total 0.</p>
     */
    private BigDecimal somarItens(double[] precos) {
        if (precos == null || precos.length == 0) {
            throw new IllegalArgumentException("Pedido sem itens.");
        }
        BigDecimal subtotal = BigDecimal.ZERO;
        for (int i = 0; i < precos.length; i++) {
            double preco = precos[i];
            if (!Double.isFinite(preco) || preco < 0) {
                throw new IllegalArgumentException("Preço inválido no item " + i + ": " + preco);
            }
            // BigDecimal.valueOf usa a representação decimal do double (0.1 -> "0.1").
            subtotal = subtotal.add(BigDecimal.valueOf(preco));
        }
        return subtotal;
    }

    /** Aplica 10% de desconto para clientes VIP com subtotal acima de R$ 100,00 (original L33-L35). */
    private BigDecimal aplicarDescontoVip(BigDecimal subtotal, boolean vip) {
        if (vip && subtotal.compareTo(LIMITE_DESCONTO_VIP) > 0) {
            return subtotal.multiply(FATOR_DESCONTO_VIP);
        }
        return subtotal;
    }

    private void validarParcelas(FormaPagamento forma, int parcelas) {
        if (parcelas < 1 || parcelas > MAX_PARCELAS) {
            throw new IllegalArgumentException(
                    "Número de parcelas deve estar entre 1 e " + MAX_PARCELAS + ": " + parcelas);
        }
        if (forma == FormaPagamento.PIX && parcelas != 1) {
            throw new IllegalArgumentException("PIX não aceita parcelamento.");
        }
    }
}
