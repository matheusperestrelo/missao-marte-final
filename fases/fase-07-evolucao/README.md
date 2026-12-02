# Fase 7 — Evolução: escudo de proteção

A Fase 7 parte da Fase 6 e mantém o jogo multiplataforma (desktop e Android)
e o servidor de ranking. A melhoria escolhida pela equipe é um **escudo
coletável que absorve a próxima colisão**.

A pasta é independente: cliente e servidor foram copiados da Fase 6 para esta
fase. Nenhum arquivo da Fase 6 foi alterado.

| Pasta | Conteúdo | Build |
|---|---|---|
| `cliente/` | Jogo libGDX com `core`, `lwjgl3`, `android` e `tools`; regra do escudo, HUD, asset e testes | Gradle 8.7 |
| `servidor/` | API REST e ranking global da Fase 6, sem mudança funcional nesta melhoria | Gradle 9.8.2 |

## Requisitos

- JDK 17.
- Para executar o desktop: OpenGL e saída de áudio.
- Para gerar o APK: Android SDK (plataforma 35 e build-tools 34.0.0).
- Sem Android SDK, o módulo `android` é ignorado e os demais módulos compilam normalmente.

## Escudo

- O escudo aparece no mapa com o símbolo `S`.
- Ao mover a nave para a célula do escudo, a missão o coleta e o placar passa a
  indicar uma carga disponível.
- A próxima colisão com asteroide ou inimigo consome a carga e preserva as vidas.
  Não há penalidade adicional pela colisão; se a ação foi um movimento, o
  custo normal de um ponto por movimento continua valendo.
- Depois do uso, outra colisão volta ao comportamento normal da Fase 6.
- O escudo é sorteado depois de passageiros, asteroides e inimigos, preservando
  o cenário produzido anteriormente para a mesma semente.

A regra fica em `domain`/`application`; libGDX apenas desenha o elemento,
mostra o estado do placar e traduz os eventos.

## Inimigos novos

Cada um tem um comportamento que o jogador pode aprender e contornar:

| Inimigo | Símbolo | Como age | Efeito ao encontrar a nave | Como despistar |
|---|---|---|---|---|
| Patrulheiro | `R` | Anda uma casa por turno em linha reta e dá meia-volta na borda; o desenho aponta para o sentido da ronda | Tira uma vida | É previsível: espere ele passar para cruzar a linha |
| Caçador | `H` | A cada 2 turnos dá um passo em direção à nave, pelo eixo mais distante (empate: horizontal) | Tira uma vida | Anda na metade do seu ritmo; o radar do HUD (`Caçador: a N casas`) mostra a distância |
| Pirata espacial | `$` | Anda ao acaso, como o inimigo `X` | Com gente a bordo, leva o último passageiro de volta a uma casa livre do mapa (com os pontos do embarque) e foge; não tira vida. Com a nave vazia, só passa | Entregue antes de encher a nave; o escudo o repele |

Distribuição: Fácil tem 1 patrulheiro; Médio, 1 patrulheiro e 1 caçador; Difícil, os três. O escudo absorve a colisão com qualquer um deles.

Eles são sorteados depois do escudo, então as posições dos elementos das Fases 6
e 7 continuam iguais para a mesma semente.

## Cenários

Os cenários têm nomes e arte próprios, inspirados no clima das sagas espaciais:

| Cenário | Clima | Regra |
|---|---|---|
| Marte (padrão) | Terreno vermelho e céu estrelado | A de sempre, sem mudança |
| Deserto de Sóis Gêmeos | Crepúsculo com dois sóis e dunas | A cada 4 turnos uma ventania empurra a nave uma casa para leste; o HUD conta os turnos (`Ventania em N turnos`). Ser soprado para a base entrega os passageiros |
| Planeta Gelado | Noite polar com aurora e piso de gelo | Gelo escorregadio: cada movimento leva a nave duas casas (uma se a segunda estiver bloqueada), pelo custo de um ponto. Só a casa final conta para embarque, escudo e colisão |
| Fortaleza Orbital | Casco de estação com placas de metal | Pilares de aço nas casas com x e y pares e diferentes de zero; nave e inimigos não atravessam. O patrulheiro dá meia-volta no pilar e o caçador contorna pelo outro eixo |

A escolha fica na tela Nova partida: setas para cima e para baixo trocam a dificuldade, setas para a esquerda e para a direita trocam o cenário (no toque, basta tocar no cenário). O fundo da tela já mostra o cenário escolhido.

O cenário não muda o ranking nem o servidor: a partida é registrada como antes.

## Comandos

No Windows, use `gradlew.bat`; no macOS/Linux, `./gradlew`.

Cliente:

```bash
cd cliente
./gradlew clean build
./gradlew :lwjgl3:run
./gradlew :android:assembleDebug
```

Servidor:

```bash
cd servidor
./gradlew clean build
./gradlew bootRun
```

Detalhes: [tutorial da Fase 7](../../docs/fase-07-tutorial.md) e
[escopo da melhoria](../../docs/fase-07-escopo.md).