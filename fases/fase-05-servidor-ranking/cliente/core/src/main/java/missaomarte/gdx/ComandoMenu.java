package missaomarte.gdx;

/** O que o Menu pede ao jogo depois de uma tecla. */
public enum ComandoMenu {
    NADA,
    NOVA_PARTIDA,
    /** Ranking local (modo convidado). */
    RANKING,
    /** Ranking global do servidor (modo logado). */
    RANKING_GLOBAL,
    /** Tela Entrar/Criar conta (modo convidado). */
    ENTRAR_CONTA,
    SAIR
}
