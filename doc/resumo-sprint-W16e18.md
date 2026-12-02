# Resumo da Sprint — Week 16e18 (Fechamento da U2)

**Sprint:** Week 16e18 (ID: 107)
**Período:** 16/11/2026 – 28/11/2026, com fechamento estendido até 04/12/2026
**Meta:** entregar o Trabalho U2 de Infraestrutura de Software (Parte 2 em 17/11 e 24/11, Parte 3 em 01/12), a AV2 de AED do P.I. (04/12), congelar a versão v2.0 na `main` e fechar a documentação final da U2.
**Situação em 02/12:** 22 de 22 itens concluídos (30 de 30 SP), com a P5 (README final da U2) entregue em 02/12.
**Verificação:** a `main` foi conferida no git em 02/12. A tag `v2.0` está no merge do PR #128 (01/12, 19h04), e os workflows "CI/CD - Rota Vital" e "Fumaça em produção" estão verdes nesse commit.

> Regra de "concluído" (Definition of Done da U2): PR mergeado na main, CI verde e link no comentário da subtarefa no Jira.

---

## Entregas por história

| Issue | História | Responsável | Situação | Evidência |
|---|---|---|---|---|
| [PI2-230](https://csprj-adsr-3p-e5.atlassian.net/browse/PI2-230) | Infra U2 Parte 2: pré-entrega 17/11 | Luis Felipe | **Entregue** (3/3) | Seções A e C, controllers sem acesso a repository, testes movidos para `src/test` |
| [PI2-231](https://csprj-adsr-3p-e5.atlassian.net/browse/PI2-231) | Infra U2 Parte 2: entrega final 24/11 | Luis Felipe | **Entregue** (5/5) | [`docs/arquitetura/`](../docs/arquitetura/): seções B (Luis Felipe), D (Mariana) e E (Matheus), ADRs (Luis Lucena), PDF (Mariana) |
| [PI2-232](https://csprj-adsr-3p-e5.atlassian.net/browse/PI2-232) | Infra U2 Parte 3: refatorado com DDD e publicado (01/12) | Matheus | **Entregue** (5/5) | Estoque (João Pedro), Requisição e Expedição (Luis Lucena), Gherkin e testes do domínio (Micaella), regra de dependência e deploy (Matheus, PR #128), telas (Mariana) |
| [PI2-233](https://csprj-adsr-3p-e5.atlassian.net/browse/PI2-233) | AED AV2: C/C++, Java, tradução e complexidade (04/12) | João Pedro | **Entregue** (4/4) | C (João Pedro, PR #127), Java (Micaella), [tradução](aed-y3-traducao-c-java.md) (Matheus, PR #128), [Big-O](aed-y4-complexidade.md) (Lucas) |
| [PI2-38](https://csprj-adsr-3p-e5.atlassian.net/browse/PI2-38) | POO: v2.0 publicada e README da U2 | Luis Felipe | **Entregue** (P1, P3, P4 e P5) | Tag `v2.0` (Matheus); [screencast final](https://www.youtube.com/watch?v=LQljTnBC3_Q) (Mariana); bugs do GitHub fechados (Lucas); README com evidência por disciplina (seção Entrega U2) |
| [PI2-40](https://csprj-adsr-3p-e5.atlassian.net/browse/PI2-40) | EST: painel consolidado com dados finais | Luis Lucena | **Entregue** | Painel atualizado (R1) |
| [PI2-222](https://csprj-adsr-3p-e5.atlassian.net/browse/PI2-222) | SO: arquitetura em 3 cenários com orçamento | Luis Felipe | **Entregue** | [`so-u2-arquitetura-cenarios.md`](so-u2-arquitetura-cenarios.md) |
| [PI2-251](https://csprj-adsr-3p-e5.atlassian.net/browse/PI2-251) | SO: teste de carga concorrente nos 3 cenários | Lucas | **Entregue** | J4 (dívida da 14e15) |

---

## Burndown

![Burndown 16e18](graficos/gestao/burndown-16e18.png)

| Data | Restante (SP) | O que fechou |
|---|---|---|
| 16/11 | 30 | — |
| 17/11 | 26 | Pré-entrega da Parte 2 (PI2-230) |
| 18/11 – 23/11 | 26 | platô (prova parcial de AED em 23/11) |
| 24/11 | 17 | Entrega final da Parte 2 (PI2-231) |
| 27/11 – 28/11 | 15 | J4 e R1 |
| 29/11 – 30/11 | 8 | Parte 3: refatoração por contexto |
| 01/12 | 3 | Parte 3 publicada, tag v2.0, AV2 em C, tradução |
| 02/12 | 0 | Big-O da AV2 e README final da U2 |

---

## Encerramento

A entrega de 04/12 é só documental (repositório, README e Jira), sem apresentação. Por isso, os itens que previam roteiro, ensaio, slides e demonstração ao vivo da apresentação final (PI2-205, PI2-209, PI2-210, PI2-212, PI2-213, PI2-215, PI2-216, PI2-217, PI2-218 e as histórias PI2-39, PI2-41 e PI2-42) foram encerrados no Jira sem execução, com o motivo registrado em comentário. Eles nunca fizeram parte da sprint de desenvolvimento e não entram na velocity.

A falha de planejamento é da gestão: esses itens foram criados no planejamento da U2 (17/10) supondo uma apresentação final que não está no calendário da U2, e deveriam ter sido revistos no planejamento da 16e18.
