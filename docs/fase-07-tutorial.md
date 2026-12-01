# Fase 7: escudo que absorve a próxima colisão

Código: [`fases/fase-07-evolucao/`](../fases/fase-07-evolucao/). Escopo e
decisões: [`docs/fase-07-escopo.md`](fase-07-escopo.md).

## O que foi feito

A missão agora gera um item `S`. Ao alcançar sua célula, a nave coleta o
escudo e ganha uma carga. A próxima colisão com asteroide ou inimigo consome
a carga sem reduzir as vidas. A colisão seguinte volta ao comportamento
normal. O HUD informa se a carga está disponível.

O estado foi reunido em `application/Placar`, que mantém pontos, movimentos
e a carga defensiva. A missão e o novo elemento ficam no domínio; a sessão
orquestra a regra e publica os eventos do turno. A camada libGDX só desenha
o item e apresenta mensagens.

## Decisão de arquitetura

A regra ficou em `domain`/`application`, não nas telas. Isso permite testar
coleta, consumo e integração usando uma missão controlada e dublês de
`Random` e `Clock`, sem abrir janela, inicializar OpenGL ou tocar áudio.

O escudo é sorteado depois dos passageiros, asteroides e inimigos. Assim, as
chamadas a `Random` que posicionavam os elementos antigos permanecem na mesma
ordem, e os testes de compatibilidade comparam as posições da Fase 6 para
várias sementes e dificuldades.

## Como verificar

Na pasta `fases/fase-07-evolucao/cliente`:

```bash
./gradlew test
./gradlew clean build
./gradlew :lwjgl3:run
```

O build Android é opcional e depende do Android SDK:

```bash
./gradlew :android:assembleDebug
```

Os testes novos cobrem coleta, colisão absorvida, colisão sem escudo, uso
único, integração na `GameSession`, estado do placar/HUD e compatibilidade
da geração aleatória.

## Limitações

A melhoria oferece uma única carga por missão. Não existe recarga, escolha
manual de ativação, escudo permanente, som ou animação dedicada. O servidor
não participa da regra porque o resultado da partida continua sendo enviado
pelo fluxo existente.