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

## Extensão: três inimigos novos

Depois do escudo, a fase ganhou três perigos com comportamentos distintos, para
que desviar seja uma decisão de rota e não só sorte:

| Inimigo | Símbolo | Como age | Efeito ao encontrar a nave | Como despistar |
|---|---|---|---|---|
| Patrulheiro | `R` | Anda uma casa por turno em linha reta e dá meia-volta na borda; o desenho aponta para o sentido da ronda | Tira uma vida | É previsível: espere ele passar para cruzar a linha |
| Caçador | `H` | A cada 2 turnos dá um passo em direção à nave, pelo eixo mais distante (empate: horizontal) | Tira uma vida | Anda na metade do seu ritmo; o radar do HUD (`Caçador: a N casas`) mostra a distância |
| Pirata espacial | `$` | Anda ao acaso, como o inimigo `X` | Com gente a bordo, leva o último passageiro de volta a uma casa livre do mapa (com os pontos do embarque) e foge; não tira vida. Com a nave vazia, só passa | Entregue antes de encher a nave; o escudo o repele |

Distribuição: Fácil tem 1 patrulheiro; Médio, 1 patrulheiro e 1 caçador; Difícil, os três. O escudo absorve a colisão com qualquer um deles.

Decisões:

- `domain/Perigo` ganhou `agir(ContextoTurno)` e `efeito()`. Cada subtipo
  (`Asteroide`, `Inimigo`, `Patrulheiro`, `Cacador`, `Pirata`) decide como se move
  e o que a colisão provoca; a `Missao` guarda uma única lista de perigos e chama
  `agir` em todos, na ordem em que entraram.
- Só quem anda ao acaso consome o sorteio (`ContextoTurno.sorteio`), então
  asteroides, patrulheiros e caçadores não alteram a sequência do `Random`.
- O roubo é regra do domínio (`Missao.sofrerRoubo`); a `GameSession` decide a
  prioridade (dano antes de roubo), gasta o escudo e desconta os pontos do
  passageiro roubado, para que reembarcar não renda pontos de novo.
- Os perigos novos são sorteados depois do escudo: o `CompatibilidadeSementeTest`
  continua provando que os elementos antigos não mudam para a mesma semente.
- Na apresentação: imagens novas geradas pelo `tools`, o patrulheiro desenhado
  no sentido da ronda (`Orientado`), o radar do caçador no HUD e o teletransporte
  visual da fuga do pirata (`MovimentoSuave`).

## Extensão: cenários

| Cenário | Clima | Regra |
|---|---|---|
| Marte (padrão) | Terreno vermelho e céu estrelado | A de sempre, sem mudança |
| Deserto de Sóis Gêmeos | Crepúsculo com dois sóis e dunas | A cada 4 turnos uma ventania empurra a nave uma casa para leste; o HUD conta os turnos (`Ventania em N turnos`). Ser soprado para a base entrega os passageiros |
| Planeta Gelado | Noite polar com aurora e piso de gelo | Gelo escorregadio: cada movimento leva a nave duas casas (uma se a segunda estiver bloqueada), pelo custo de um ponto. Só a casa final conta para embarque, escudo e colisão |
| Fortaleza Orbital | Casco de estação com placas de metal | Pilares de aço nas casas com x e y pares e diferentes de zero; nave e inimigos não atravessam. O patrulheiro dá meia-volta no pilar e o caçador contorna pelo outro eixo |

A escolha fica na tela Nova partida: setas para cima e para baixo trocam a dificuldade, setas para a esquerda e para a direita trocam o cenário (no toque, basta tocar no cenário). O fundo da tela já mostra o cenário escolhido.

Decisões:

- `domain/Cenario` guarda a regra de cada cenário (intervalo da ventania, gelo,
  pilares). `Mapa` ganhou células bloqueadas e `transitavel`; nave e perigos só
  entram em células transitáveis.
- `Missao.moverNave` aplica o gelo; `Missao.empurrarNave` aplica o vento; a
  `GameSession` conta os turnos e decide quando a ventania sopra.
- Marte é o padrão e não muda nada: a mesma semente gera o mesmo mapa, e
  `MissaoFactory.criar(dificuldade, tamanho)` continua existindo. Na Fortaleza, o
  sorteio pula os pilares.
- A aparência (fundo e terreno) fica em `gdx/visual/VisualCenario`; o domínio
  não conhece imagens.

## Fora do escopo

Não foram adicionados áudio, animação especial, controles novos, regras no
servidor ou mudanças de autenticação/ranking. O servidor foi copiado para a
pasta da Fase 7 para preservar a estrutura independente da fase, sem mudança
funcional.