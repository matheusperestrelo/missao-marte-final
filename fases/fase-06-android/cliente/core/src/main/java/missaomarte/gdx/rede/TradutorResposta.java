package missaomarte.gdx.rede;

import java.util.function.Function;

import missaomarte.application.servidor.Resposta;

/**
 * Converte o código e o corpo de uma resposta HTTP em {@link Resposta}.
 * Fica separado do adaptador para ser testado sem rede.
 */
public final class TradutorResposta {

    private TradutorResposta() {
    }

    /**
     * @param esperado código de sucesso da rota (200 ou 201)
     * @param leitor converte o corpo de sucesso no valor
     * @param rotaProtegida se verdadeiro, 401 marca a resposta como "não autorizado"
     *                      (sessão expirada); no login, 401 é só senha errada
     */
    public static <T> Resposta<T> traduzir(int status, String corpo, int esperado,
                                           Function<String, T> leitor, boolean rotaProtegida) {
        if (status == esperado) {
            try {
                return Resposta.sucesso(leitor.apply(corpo));
            } catch (RuntimeException e) {
                return Resposta.falha(MensagensErro.RESPOSTA_INVALIDA);
            }
        }
        String mensagem = JsonServidor.mensagemDeErro(corpo).orElse(MensagensErro.paraCodigo(status));
        if (status == 401 && rotaProtegida) {
            return Resposta.naoAutorizada(MensagensErro.SESSAO_EXPIRADA);
        }
        return Resposta.falha(mensagem);
    }

    /** Falha antes de qualquer resposta (servidor desligado, rede fora, tempo esgotado). */
    public static <T> Resposta<T> semResposta(Throwable causa) {
        String nome = causa == null ? "" : causa.getClass().getSimpleName().toLowerCase();
        if (nome.contains("timeout")) {
            return Resposta.falha(MensagensErro.TEMPO_ESGOTADO);
        }
        return Resposta.falha(MensagensErro.SEM_CONEXAO);
    }
}
