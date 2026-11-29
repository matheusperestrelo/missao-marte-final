# Briefing: Fase 7 — Melhoria: escudo

> **Briefing, não spec.** Ele guarda o que já foi decidido para a Fase 7 até
> o planejamento desta fase. Na hora de planejá-la: grill das perguntas em
> aberto (`design.md`), criação da spec abaixo em `active/` e remoção deste
> briefing do backlog.

## Contexto

Uma melhoria pequena e testada: um **escudo que absorve a próxima
colisão**. Pasta: `fases/fase-07-evolucao/` (`cliente/` e `servidor/`,
copiados da Fase 6).

## Spec prevista (fila aprovada)

> **2026-11-29:** a Fase 6 foi reduzida à spec 17 (`fase6-android-build`),
> sem `fase6-toque` nem `fase6-config-servidor`. A Fase 7 copia a Fase 6
> depois da spec 17 e será planejada por outro integrante. O Android da
> Fase 6 tem toque mínimo (botões na partida); se o escudo precisar de algo
> no toque, avaliar no grill.

| Ordem prevista | Spec | Issue | Trilha | Depende de |
|---|---|---|---|---|
| próxima livre | `fase7-escudo` | a criar | C | 17 (`fase6-android-build`) |

**Issues a criar:** "[Fase 7] Implementar o escudo" e a de documentação, que
fica sem spec.

## Base dos requisitos (ESCOPO-PROJETO.md, seção 10, "Fase 7")

- Regra nova em `domain`/`application`, nunca na tela.
- Tempo como parâmetro e aleatoriedade pelo `Random` injetado.
- Reaproveitar `Acao`, `EventoJogo` e pontos de extensão existentes.
- Novos assets gerados por programa em `tools/`, sem alterar os existentes.
- Comportamento anterior preservado, ou mudança explícita e justificada.
- Servidor só muda se necessário (o escudo não exige mudança).
- Testes: regra nova (normais e bordas), integração com a sessão
  (eventos, pontuação, estado), **compatibilidade** (mesma semente gera o
  mesmo cenário antigo) e lógica de apresentação sem libGDX.
- Documentar o que foi feito, qual decisão de arquitetura facilitou e as
  limitações.

## Fora de escopo (já decidido)

- Modo tempo real, tiro, inimigo perseguidor e layout responsivo: já feitos
  na referência do professor; evitar para não parecer cópia.
