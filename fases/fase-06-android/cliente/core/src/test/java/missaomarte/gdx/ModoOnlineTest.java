package missaomarte.gdx;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import missaomarte.application.Acao;
import missaomarte.application.Dificuldade;
import missaomarte.application.GameSession;
import missaomarte.application.servidor.LinhaRankingGlobal;
import missaomarte.application.servidor.PartidaConcluida;
import missaomarte.application.servidor.PartidaRegistrada;
import missaomarte.application.servidor.Resposta;
import missaomarte.application.servidor.Sessao;
import missaomarte.domain.Asteroide;
import missaomarte.domain.Mapa;
import missaomarte.domain.Missao;
import missaomarte.domain.Nave;
import missaomarte.domain.Posicao;
import missaomarte.domain.Professor;
import missaomarte.gdx.Dubles.RankingEmMemoria;

/** Menu logado, envio da partida, ranking global e textos, com o servidor falso. */
class ModoOnlineTest {

    private final ServidorFalso servidor = new ServidorFalso();
    private final ContaAtual conta = new ContaAtual();
    private final RankingEmMemoria local = new RankingEmMemoria();

    private void logar() {
        conta.entrar(new Sessao("Ana", "tok"));
    }

    /** Missão com um professor em (1,0): direita, embarcar e esquerda vencem. */
    private static Missao missaoVencivel() {
        Missao missao = new Missao(new Mapa(5), new Nave(4));
        missao.adicionarPassageiro(new Professor("Dr. Silva", new Posicao(1, 0)));
        return missao;
    }

    /** Missão com asteroide em (1,0): bater três vezes destrói a nave. */
    private static Missao missaoPerdivel() {
        Missao missao = new Missao(new Mapa(5), new Nave(4));
        missao.adicionarPassageiro(new Professor("Dr. Silva", new Posicao(4, 4)));
        missao.adicionarAsteroide(new Asteroide(new Posicao(1, 0)));
        return missao;
    }

    private ControlePartida partidaLogada(Missao missao) {
        GameSession sessao = Dubles.sessao(missao, Dificuldade.FACIL);
        return new ControlePartida(sessao, Dubles.servico(local), new EnvioPartida(servidor, conta));
    }

    private static void jogar(ControlePartida c, Acao... acoes) {
        for (Acao a : acoes) {
            c.tecla(Optional.of(a));
        }
    }

    private static void vencer(ControlePartida c) {
        jogar(c, Acao.DIREITA, Acao.EMBARCAR, Acao.ESQUERDA);
    }

    private static void perder(ControlePartida c) {
        jogar(c, Acao.DIREITA, Acao.ESQUERDA, Acao.DIREITA, Acao.ESQUERDA, Acao.DIREITA);
    }

    // ---------- Menu ----------

    @Test
    @DisplayName("menu logado: 1 Jogar, 2 Ranking global, 3 Sair da conta, 4 Sair")
    void menuLogado() {
        logar();
        ControleMenu menu = new ControleMenu(Dubles.servico(local), conta);

        assertEquals(ControleMenu.OPCOES_LOGADO, menu.opcoes());
        assertEquals("Logado como Ana", menu.modo());
        assertEquals(ComandoMenu.NOVA_PARTIDA, menu.caractere('1'));
        assertEquals(ComandoMenu.RANKING_GLOBAL, menu.caractere('2'));
        assertEquals(ComandoMenu.SAIR, menu.caractere('4'));
        assertEquals(ComandoMenu.NADA, menu.caractere('5'));
        assertFalse(menu.confirmando());
    }

    @Test
    @DisplayName("3 no menu logado sai da conta e volta às opções de convidado")
    void sairDaConta() {
        logar();
        ControleMenu menu = new ControleMenu(Dubles.servico(local), conta);

        assertEquals(ComandoMenu.NADA, menu.caractere('3'));

        assertFalse(conta.logado());
        assertEquals(Optional.of(ControleMenu.SAIU_DA_CONTA), menu.mensagem());
        assertEquals(ControleMenu.OPCOES_CONVIDADO, menu.opcoes());
        assertEquals("Modo convidado", menu.modo());
    }

    @Test
    @DisplayName("menu convidado tem 5 opções e a 3 ainda pede confirmação para limpar")
    void menuConvidado() {
        ControleMenu menu = new ControleMenu(Dubles.servico(local), conta);

        assertEquals(5, menu.opcoes().size());
        assertEquals('5', menu.ultimaOpcao());
        menu.caractere('3');
        assertTrue(menu.confirmando());
    }

    // ---------- Fim de partida logado ----------

    @Test
    @DisplayName("vitória logada é enviada ao servidor e não grava no ranking local")
    void vitoriaEnviada() {
        logar();
        ControlePartida c = partidaLogada(missaoVencivel());

        vencer(c);

        assertEquals(List.of("enviar"), servidor.chamadas);
        PartidaConcluida enviada = servidor.partidasEnviadas.get(0);
        assertTrue(enviada.vitoria());
        assertEquals(c.resumo().pontos(), enviada.pontuacao());
        assertEquals("Ana", servidor.sessoesUsadas.get(0).nome());
        assertEquals(0, local.salvamentos, "logado não usa o ranking local");
    }

    @Test
    @DisplayName("derrota logada também é enviada")
    void derrotaEnviada() {
        logar();
        ControlePartida c = partidaLogada(missaoPerdivel());

        perder(c);

        assertTrue(c.terminada());
        assertFalse(servidor.partidasEnviadas.get(0).vitoria());
        assertEquals("DERROTA", servidor.partidasEnviadas.get(0).resultado());
    }

    @Test
    @DisplayName("abortar não é enviado")
    void abortarNaoEnvia() {
        logar();
        ControlePartida c = partidaLogada(missaoVencivel());

        jogar(c, Acao.DIREITA, Acao.SAIR);

        assertTrue(c.abandonada());
        assertTrue(servidor.chamadas.isEmpty());
    }

    @Test
    @DisplayName("Enter é ignorado enquanto envia; depois leva ao ranking com a posição")
    void enterDuranteEnvio() {
        logar();
        ControlePartida c = partidaLogada(missaoVencivel());
        vencer(c);

        assertTrue(c.enviando());
        assertEquals(DestinoFim.NENHUM, c.enter());
        assertEquals(List.of(EnvioPartida.ENVIANDO), c.linhasEnvio());

        servidor.responderEnvio(Resposta.sucesso(new PartidaRegistrada(7, Optional.of(2))));

        assertFalse(c.enviando());
        assertEquals(DestinoFim.RANKING, c.enter());
        assertEquals(Optional.of(2), c.posicaoGlobal());
        assertTrue(c.entrouNoRanking());
        assertEquals(List.of(EnvioPartida.ENVIADA, "Posição no Top 10 global: 2º"), c.linhasEnvio());
    }

    @Test
    @DisplayName("vitória que não entra no Top 10 avisa e não marca entrada")
    void vitoriaForaDoTop10() {
        logar();
        ControlePartida c = partidaLogada(missaoVencivel());
        vencer(c);

        servidor.responderEnvio(Resposta.sucesso(new PartidaRegistrada(7, Optional.empty())));

        assertFalse(c.entrouNoRanking());
        assertEquals(List.of(EnvioPartida.ENVIADA, "Não entrou no Top 10 global."), c.linhasEnvio());
    }

    @Test
    @DisplayName("falha no envio mostra o motivo e R tenta de novo")
    void falhaETentarDeNovo() {
        logar();
        ControlePartida c = partidaLogada(missaoVencivel());
        vencer(c);

        servidor.responderEnvio(Resposta.falha("Não foi possível conectar ao servidor."));

        assertEquals(List.of("Falha ao enviar: Não foi possível conectar ao servidor.", EnvioPartida.TENTAR_DE_NOVO),
                c.linhasEnvio());
        assertEquals(DestinoFim.RANKING, c.enter(), "depois da falha o Enter continua sem enviar");

        c.tentarEnviarDeNovo();

        assertEquals(List.of("enviar", "enviar"), servidor.chamadas);
        assertTrue(c.enviando());
    }

    @Test
    @DisplayName("401 no envio descarta a sessão (volta a convidado) e R não reenvia")
    void sessaoExpiradaNoEnvio() {
        logar();
        ControlePartida c = partidaLogada(missaoVencivel());
        vencer(c);

        servidor.responderEnvio(Resposta.naoAutorizada("Sessão expirada. Entre novamente."));
        c.tentarEnviarDeNovo();

        assertFalse(conta.logado());
        assertEquals(List.of(EnvioPartida.SESSAO_EXPIRADA), c.linhasEnvio());
        assertEquals(1, servidor.chamadas.size());
    }

    @Test
    @DisplayName("convidado: vitória vai para o ranking local, sem servidor")
    void convidadoUsaRankingLocal() {
        GameSession sessao = Dubles.sessao(missaoVencivel(), Dificuldade.FACIL);
        ControlePartida c = new ControlePartida(sessao, Dubles.servico(local));

        vencer(c);

        assertFalse(c.online());
        assertEquals(1, local.salvamentos);
        assertTrue(c.linhasEnvio().isEmpty());
        assertTrue(servidor.chamadas.isEmpty());
    }

    // ---------- Ranking global ----------

    @Test
    @DisplayName("ranking global: carregando, depois pronto com as linhas")
    void rankingCarregandoEPronto() {
        logar();
        ControleRankingGlobal r = new ControleRankingGlobal(servidor, conta);

        r.carregar();
        assertEquals(ControleRankingGlobal.Estado.CARREGANDO, r.estado());

        LinhaRankingGlobal linha = new LinhaRankingGlobal(1, "Ana", 50, "MEDIO", 30, 20, "2026-11-29T17:00:00Z");
        servidor.responderRanking(Resposta.sucesso(List.of(linha)));

        assertEquals(ControleRankingGlobal.Estado.PRONTO, r.estado());
        assertEquals(List.of(linha), r.linhas());
    }

    @Test
    @DisplayName("ranking global: erro mostra o motivo e R recarrega")
    void rankingErro() {
        logar();
        ControleRankingGlobal r = new ControleRankingGlobal(servidor, conta);
        r.carregar();

        servidor.responderRanking(Resposta.falha("Não foi possível conectar ao servidor."));

        assertEquals(ControleRankingGlobal.Estado.ERRO, r.estado());
        assertEquals(Optional.of("Não foi possível conectar ao servidor."), r.erro());
        assertTrue(conta.logado(), "erro de rede não tira a sessão");

        r.tentarDeNovo();
        assertEquals(ControleRankingGlobal.Estado.CARREGANDO, r.estado());
        assertEquals(List.of("ranking", "ranking"), servidor.chamadas);
    }

    @Test
    @DisplayName("ranking global: 401 descarta a sessão")
    void rankingSessaoExpirada() {
        logar();
        ControleRankingGlobal r = new ControleRankingGlobal(servidor, conta);
        r.carregar();

        servidor.responderRanking(Resposta.naoAutorizada("Sessão expirada. Entre novamente."));

        assertEquals(ControleRankingGlobal.Estado.SESSAO_EXPIRADA, r.estado());
        assertFalse(conta.logado());
    }

    @Test
    @DisplayName("textos do ranking global: dificuldade em português e data no fuso local")
    void textosRankingGlobal() {
        LinhaRankingGlobal linha = new LinhaRankingGlobal(1, "Ana", 50, "DIFICIL", 30, 20, "2026-11-29T17:03:12.5Z");

        List<String> linhas = TextosRankingGlobal.linhas(List.of(linha), ZoneId.of("America/Fortaleza"));

        assertEquals(List.of("1. Ana - 50 pts | Difícil | Tempo: 30s | Movimentos: 20 | 29/11/2026 14:03"), linhas);
        assertEquals(List.of(TextosRankingGlobal.VAZIO), TextosRankingGlobal.linhas(List.of(), ZoneId.of("UTC")));
    }

    @Test
    @DisplayName("formatação de data: virada de dia pelo fuso e texto ilegível aparece como veio")
    void formatacaoDeData() {
        assertEquals("28/11/2026 22:30", TextosRankingGlobal.data("2026-11-29T01:30:00Z", ZoneId.of("America/Fortaleza")));
        assertEquals("29/11/2026 01:30", TextosRankingGlobal.data("2026-11-29T01:30:00Z", ZoneId.of("UTC")));
        assertEquals("ontem", TextosRankingGlobal.data("ontem", ZoneId.of("UTC")));
        assertEquals("XPTO", TextosRankingGlobal.dificuldade("XPTO"));
    }

    // ---------- Nova partida logado ----------

    @Test
    @DisplayName("nova partida logado usa o nome da conta e começa na dificuldade")
    void novaPartidaLogado() {
        FormularioNovaPartida f = new FormularioNovaPartida(Optional.of("Ana"));

        f.caractere('x');
        f.apagar();

        assertEquals("Ana", f.nome());
        assertEquals(FormularioNovaPartida.Etapa.DIFICULDADE, f.etapa());
        assertEquals(ResultadoFormulario.VOLTAR_MENU, f.esc(), "Esc volta ao Menu, não ao nome");
        assertEquals(ResultadoFormulario.INICIAR, f.enter());
    }
}
