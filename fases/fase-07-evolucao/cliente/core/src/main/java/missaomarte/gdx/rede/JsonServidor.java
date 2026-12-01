package missaomarte.gdx.rede;

import java.io.IOException;
import java.io.StringWriter;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.StringJoiner;

import com.badlogic.gdx.utils.JsonReader;
import com.badlogic.gdx.utils.JsonValue;
import com.badlogic.gdx.utils.JsonWriter;
import com.badlogic.gdx.utils.SerializationException;

import missaomarte.application.servidor.LinhaRankingGlobal;
import missaomarte.application.servidor.PartidaConcluida;
import missaomarte.application.servidor.PartidaRegistrada;
import missaomarte.application.servidor.Sessao;
import missaomarte.application.servidor.UsuarioCriado;

/**
 * Monta e lê o JSON da API com {@code JsonWriter} e {@code JsonReader} do
 * libGDX. Nunca concatena texto: aspas, barras e acentos no nome ou na senha
 * são escapados pelo próprio escritor. Não precisa de janela nem de rede.
 */
public final class JsonServidor {

    private JsonServidor() {
    }

    // ---------- Escrita (corpo das requisições) ----------

    /** Corpo do cadastro e do login: {@code {"nome":..., "senha":...}}. */
    public static String credenciais(String nome, String senha) {
        return escrever(w -> {
            w.set("nome", nome);
            w.set("senha", senha);
        });
    }

    /** Corpo do {@code POST /api/partidas}. */
    public static String partida(PartidaConcluida partida) {
        return escrever(w -> {
            w.set("dificuldade", partida.dificuldade().name());
            w.set("resultado", partida.resultado());
            w.set("pontuacao", partida.pontuacao());
            w.set("duracaoSegundos", partida.duracaoSegundos());
            w.set("movimentos", partida.movimentos());
        });
    }

    // ---------- Leitura (corpo das respostas) ----------

    /** Resposta do login; o nome da sessão é o nome digitado, que o servidor reconhece sem diferenciar caixa. */
    public static Sessao sessao(String corpo, String nome) {
        JsonValue raiz = ler(corpo);
        return new Sessao(nome, obrigatorio(raiz, "token").asString());
    }

    public static UsuarioCriado usuario(String corpo) {
        JsonValue raiz = ler(corpo);
        return new UsuarioCriado(obrigatorio(raiz, "id").asLong(), obrigatorio(raiz, "nome").asString());
    }

    public static PartidaRegistrada partidaRegistrada(String corpo) {
        JsonValue raiz = ler(corpo);
        JsonValue posicao = raiz.get("posicaoRanking");
        Optional<Integer> pos = posicao == null || posicao.isNull() ? Optional.empty() : Optional.of(posicao.asInt());
        return new PartidaRegistrada(obrigatorio(raiz, "id").asLong(), pos);
    }

    public static List<LinhaRankingGlobal> ranking(String corpo) {
        JsonValue raiz = ler(corpo);
        if (!raiz.isArray()) {
            throw new IllegalArgumentException("o ranking deveria ser uma lista");
        }
        List<LinhaRankingGlobal> linhas = new ArrayList<>();
        for (JsonValue item = raiz.child; item != null; item = item.next) {
            linhas.add(new LinhaRankingGlobal(
                    obrigatorio(item, "posicao").asInt(),
                    obrigatorio(item, "nome").asString(),
                    obrigatorio(item, "pontuacao").asInt(),
                    obrigatorio(item, "dificuldade").asString(),
                    obrigatorio(item, "duracaoSegundos").asInt(),
                    obrigatorio(item, "movimentos").asInt(),
                    obrigatorio(item, "dataHora").asString()));
        }
        return linhas;
    }

    /**
     * Mensagem de um erro em {@code ProblemDetail}: o {@code detail} e, se houver,
     * os itens de {@code erros} ("campo: mensagem"). Vazio se o corpo não for um
     * ProblemDetail legível; nesse caso quem chama usa o texto padrão do código HTTP.
     */
    public static Optional<String> mensagemDeErro(String corpo) {
        if (corpo == null || corpo.trim().isEmpty()) {
            return Optional.empty();
        }
        JsonValue raiz;
        try {
            raiz = new JsonReader().parse(corpo);
        } catch (SerializationException e) {
            return Optional.empty();
        }
        if (raiz == null || !raiz.isObject()) {
            return Optional.empty();
        }
        String detalhe = raiz.getString("detail", "").trim();
        StringJoiner campos = new StringJoiner("; ");
        JsonValue erros = raiz.get("erros");
        if (erros != null && erros.isArray()) {
            for (JsonValue erro = erros.child; erro != null; erro = erro.next) {
                String campo = erro.getString("campo", "");
                String mensagem = erro.getString("mensagem", "");
                if (!mensagem.trim().isEmpty()) {
                    campos.add(campo.trim().isEmpty() ? mensagem : campo + ": " + mensagem);
                }
            }
        }
        String texto = campos.length() == 0 ? detalhe
                : (detalhe.isEmpty() ? campos.toString() : detalhe + " (" + campos + ")");
        return texto.trim().isEmpty() ? Optional.empty() : Optional.of(texto);
    }

    // ---------- Apoio ----------

    @FunctionalInterface
    private interface Campos {
        void escrever(JsonWriter writer) throws IOException;
    }

    private static String escrever(Campos campos) {
        StringWriter texto = new StringWriter();
        JsonWriter writer = new JsonWriter(texto);
        writer.setOutputType(JsonWriter.OutputType.json);
        try {
            writer.object();
            campos.escrever(writer);
            writer.pop();
            writer.close();
        } catch (IOException e) {
            throw new UncheckedIOException(e); // StringWriter não lança; só por contrato
        }
        return texto.toString();
    }

    private static JsonValue ler(String corpo) {
        try {
            JsonValue raiz = new JsonReader().parse(corpo);
            if (raiz == null) {
                throw new IllegalArgumentException("resposta vazia");
            }
            return raiz;
        } catch (SerializationException e) {
            throw new IllegalArgumentException("resposta não é JSON", e);
        }
    }

    private static JsonValue obrigatorio(JsonValue objeto, String campo) {
        JsonValue valor = objeto.get(campo);
        if (valor == null || valor.isNull()) {
            throw new IllegalArgumentException("campo ausente na resposta: " + campo);
        }
        return valor;
    }
}
