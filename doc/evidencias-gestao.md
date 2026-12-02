# Dossiê de evidências de gestão — Rota Vital (PI 2026.2)

**Equipe 05 · Gerente de projetos:** Luis Felipe Farias Nunes
**Fonte:** Jira do projeto PI2 ([board](https://csprj-adsr-3p-e5.atlassian.net/jira/software/projects/PI2/boards/2)), extraído em 02/12/2026, conferido com o histórico do git da `main`.
**Escopo:** 229 itens no Jira (10 épicos, 53 histórias, 166 subtarefas) em 7 sprints, de 03/08 a 02/12/2026.

> **Como os números foram calculados.** A unidade de trabalho é a subtarefa (ou a história, quando ela não tem subtarefas), para não contar o mesmo ponto duas vezes. O item conta na **última** sprint em que esteve. O burndown usa a data em que o item foi marcado como Concluído no Jira. A regra de "concluído" da U2 está em [`definition-of-done-u2.md`](definition-of-done-u2.md): PR na `main`, CI verde e link no comentário da subtarefa.

---

## 1. Velocity

![Velocity por sprint](graficos/gestao/velocity.png)

| Sprint | Período | Itens | Comprometido (SP) | Entregue (SP) | % |
|---|---|---|---|---|---|
| Week 01 — Kick-off | 03/08 – 08/08 | 1 | 1 | 1 | 100% |
| Week 02e03 e 04e05 ¹ | 10/08 – 04/09 | — | — | — | — |
| Week 06e07 | 07/09 – 19/09 | 20 | 61 | 61 | 100% |
| Week 08e09 — Entregas U1 | 21/09 – 02/10 | 7 | 15 | 15 | 100% |
| Week 10e11 — Replanejamento U2 | 05/10 – 16/10 | 26 | 53 | 53 | 100% |
| Week 12e13 — Telemetria U2 | 19/10 – 30/10 | 27 | 49 | 49 | 100% |
| Week 14e15 — Entrega Final U2 | 02/11 – 14/11 | 17 | 31 | 31 | 100% |
| Week 16e18 | 16/11 – 28/11 (fechamento 02/12) | 22 | 30 | 30 | 100% |

¹ As sprints 02e03 e 04e05 foram geridas antes da reorganização do board e os itens delas (PI2-43 a PI2-72, PI2-125, PI2-126, PI2-151 a PI2-155, 36 itens e 97 SP) estão concluídos mas sem o campo Sprint. Os resumos estão em [`resumo-sprint-W02e03.md`](resumo-sprint-W02e03.md) e [`resumo-sprint-W04e05.md`](resumo-sprint-W04e05.md).

**Velocity média da U2** (10e11 a 16e18): **41 SP por sprint** (163 SP em 4 sprints). A queda de 53 para 30 SP ao longo da U2 foi planejada: a 10e11 e a 12e13 concentraram código novo (alocação ABO/Rh + FEFO, telemetria, painéis), e a 14e15 e a 16e18 ficaram para documentação, refatoração com DDD e fechamento.

---

## 2. Burndown por sprint

| | |
|---|---|
| ![Burndown 06e07](graficos/gestao/burndown-06e07.png) | ![Burndown 08e09](graficos/gestao/burndown-08e09.png) |
| ![Burndown 10e11](graficos/gestao/burndown-10e11.png) | ![Burndown 12e13](graficos/gestao/burndown-12e13.png) |
| ![Burndown 14e15](graficos/gestao/burndown-14e15.png) | ![Burndown 16e18](graficos/gestao/burndown-16e18.png) |

**Leitura honesta dos gráficos:**

- **06e07 e 10e11** mostram uma queda única no fim. O trabalho foi entregue ao longo da sprint, mas os status foram atualizados em lote na revisão (18/09 e 17/10). A partir da 12e13 o time passou a mover o card no dia do merge, e o burndown fica mais fiel.
- **12e13, 14e15 e 16e18** repetem o mesmo padrão: um platô no meio da sprint, logo depois de uma entrega com data fixa (Entrega 03, Entrega 04, pré-entrega de 17/11), e a maior parte das entregas nos dois ou três últimos dias.
- **Itens fechados depois da data da sprint:** 4 na 08e09, 14 na 10e11 (todos em 17/10, um dia depois), 4 na 12e13 e 4 na 14e15. Na 16e18 o fechamento foi estendido até 04/12 por causa das entregas de 01/12 (Infra Parte 3) e 04/12 (AED AV2).

---

## 3. Replanejamentos e débitos

| Quando | O que aconteceu | Decisão | Registro |
|---|---|---|---|
| Out/2026 (10e11) | Mariana e Lucas não fecharam itens em duas sprints seguidas | Itens continuam com os responsáveis até serem concluídos, sem repasse; regra de WIP: não iniciam item novo antes de fechar o débito da U1 | [`resumo-sprint-W12e13.md`](resumo-sprint-W12e13.md) |
| 01/11 (12e13) | Telemetria (SO) incompleta | Exceção: o restante passa para a Micaella; o que o Lucas fez fica no nome dele, com a pendência sinalizada no Jira (C4) | [`resumo-sprint-W12e13.md`](resumo-sprint-W12e13.md) |
| 12/11 (14e15) | 7 subtarefas sem entrega na véspera do fechamento | O que não entrasse até 13/11 iria para a 16e18 como dívida; 4 entraram em 15/11 | [`resumo-sprint-W14e15.md`](resumo-sprint-W14e15.md) |
| 17/11 (16e18) | Risco de sobrecarga do Lucas | Parte das tarefas dele foi dividida com o Matheus, com carga equilibrada (gerente 5 SP, demais cerca de 4) | Este dossiê, seção 4 |
| 02/12 (16e18) | Itens de apresentação final criados em 17/10 para uma apresentação que não está no calendário da U2 | Encerrados no Jira sem execução, com motivo em comentário; registrado como falha de planejamento da gestão | [`resumo-sprint-W16e18.md`](resumo-sprint-W16e18.md) |
| 16e18 | Duas entregas externas novas (Infra U2 Partes 2 e 3, AED AV2) | Histórias PI2-230 a PI2-233 criadas dentro da sprint, com subtarefas para todos os 7 integrantes | [`resumo-sprint-W16e18.md`](resumo-sprint-W16e18.md) |

Bugs não entram no Jira: ficam nas Issues do GitHub e são fechados antes da tag (subtarefa P4, PI2-207). Em 02/12 não há issue de bug aberta.

---

## 4. Carga entregue por integrante (semestre)

| Integrante | Itens concluídos | SP concluídos |
|---|---|---|
| Matheus Rodrigues Larré | 30 | 69 |
| João Pedro Cavalcanti de Souza | 21 | 60 |
| Luis Felipe Farias Nunes | 31 | 59 |
| Micaella Maria Barbosa Cabral | 28 | 59 |
| Luis Lucena Wanderley Gallindo | 19 | 44 |
| Lucas Henrique Gomes Medeiros | 12 | 24 |
| Mariana Xavier Bezerra | 16 | 24 |

A diferença entre os integrantes foi tratada com os replanejamentos da seção 3, e não com repasse silencioso: o item continua no nome de quem fez, e a pendência fica registrada.

---

## 5. Situação em 02/12/2026

| Item | Responsável | Situação |
|---|---|---|
| PI2-232 · Infra U2 Parte 3 (DDD, publicado) | Matheus | Concluído; tag `v2.0` criada em 01/12 às 19h04, CI e teste de fumaça em produção verdes |
| PI2-233 · AED AV2 (C/C++, Java, tradução, Big-O) | João Pedro | Concluído (4/4 subtarefas) em 02/12 |
| PI2-38 · v2.0 e README da U2 | Luis Felipe | Concluído: P1 (tag), P4 (bugs) e P5 (README final, entregue em 02/12) |
| PI2-203 · Avaliação de processo e evidências de gestão | Luis Felipe | Concluído: U3 ([retrospectiva](retrospectiva-final.md)) e U4 (este documento); U1 e U2 (roteiro e ensaio) encerrados sem execução, porque a entrega de 04/12 não tem apresentação |
