package pedidos;

import java.math.BigDecimal;

/**
 * Resultado imutável do processamento de um pedido.
 *
 * <p>Correção (original L3-L4, L38-L39, L44): o legado guardava o resultado nos
 * atributos mutáveis {@code ultimoTotal} e {@code aprovado}, que nunca eram
 * reiniciados. Uma chamada inválida devolvia o {@code aprovado = true} da chamada
 * anterior. Agora cada chamada devolve o seu próprio resultado, e não há estado
 * compartilhado entre pedidos.</p>
 *
 * @param aprovado {@code true} se o pedido foi aceito
 * @param total    valor final com 2 casas decimais; {@code null} quando rejeitado
 * @param motivo   explicação da rejeição; {@code null} quando aprovado
 */
public record ResultadoPedido(boolean aprovado, BigDecimal total, String motivo) {

    public static ResultadoPedido aprovado(BigDecimal total) {
        return new ResultadoPedido(true, total, null);
    }

    public static ResultadoPedido rejeitado(String motivo) {
        return new ResultadoPedido(false, null, motivo);
    }
}
