# Fase 7 — Escopo da melhoria

## Objetivo

Implementar a melhoria definida na [issue #26](https://github.com/matheusperestrelo/missao-marte-final/issues/26):
um escudo coletável que absorve a próxima colisão. A Fase 7 é criada a partir
da Fase 6 em `fases/fase-07-evolucao/`; a pasta da Fase 6 permanece intacta.

## Regra observável

1. Cada missão gerada contém um escudo em uma célula livre, representado por `S`.
2. Quando a nave chega à célula, o escudo é removido do mapa e o placar recebe
   uma carga de proteção.
3. A primeira colisão posterior com asteroide ou inimigo consome essa carga.
   A nave não perde vida e não existe penalidade adicional de pontos pela
   colisão. O custo normal de um movimento continua valendo quando a ação
   executada é um movimento.
4. Sem carga disponível, a colisão segue a regra da Fase 6.
5. A carga é única; depois de consumida, uma colisão futura volta a ser perigosa.

## Decisões de arquitetura

- `domain/Escudo` é um elemento do mapa; `Missao` controla sua presença e coleta.
- `application/Placar` guarda pontos, movimentos e carga defensiva. `GameSession`
  coordena coleta, consumo e os eventos `ESCUDO_COLETADO` e
  `COLISAO_ABSORBIDA`.
- `Clock` e `Random` continuam recebidos por parâmetro na sessão/fábrica,
  permitindo testes determinísticos sem janela, áudio ou rede.
- O escudo é sorteado somente depois de passageiros, asteroides e inimigos.
  Assim, a sequência aleatória que posiciona os elementos da Fase 6 não muda
  para uma mesma semente.

## Fora do escopo

Não foram adicionados áudio, animação especial, controles novos, regras no
servidor ou mudanças de autenticação/ranking. O servidor foi copiado para a
pasta da Fase 7 para preservar a estrutura independente da fase, sem mudança
funcional.