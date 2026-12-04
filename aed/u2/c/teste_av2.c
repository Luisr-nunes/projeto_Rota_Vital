/*
 * teste_av2.c — casos de teste da AV2 de AED em C (Y1).
 *
 * Repete um a um os casos de EstruturasAV2Test.java (Y2), com os mesmos dados de entrada e as
 * mesmas saidas esperadas: FEFO por insercao ordenada, indice por hash, vizinho mais proximo e o
 * atendimento integrado que junta os quatro algoritmos.
 * Datas sao numeros de dia relativos a HOJE = 0.
 * Saida 0 = tudo passou; diferente de 0 = alguma verificacao falhou.
 */
#include <math.h>
#include <stdio.h>

#include "atendimento.h"
#include "lista_fefo.h"
#include "matriz_compatibilidade.h"
#include "tabela_hash.h"
#include "vizinho_mais_proximo.h"

#define HOJE 0

static int falhas = 0;
static int verificacoes = 0;

#define CHECK(cond, ...)                                  \
    do {                                                  \
        verificacoes++;                                   \
        if (!(cond)) {                                    \
            falhas++;                                     \
            printf("  FALHOU (linha %d): ", __LINE__);    \
            printf(__VA_ARGS__);                          \
            printf("\n");                                 \
        }                                                 \
    } while (0)

/* Mesmo helper do teste Java: bolsa(id, tipo, diasParaVencer, diasDesdeColeta). */
static Bolsa bolsa(long id, TipoSanguineo tipo, int dias_para_vencer, int dias_desde_coleta) {
    Bolsa b = { id, tipo, HOJE + dias_para_vencer, HOJE - dias_desde_coleta };
    return b;
}

/* Tira a primeira e devolve o id; SEM_ID se a lista estava vazia. */
static long remover_id(ListaFEFO *l) {
    Bolsa b;
    return lista_remover_primeira(l, &b) ? b.id : SEM_ID;
}

/* Aloca e devolve o id; SEM_ID se nada foi alocado. */
static long alocar_id(TabelaHashEstoque *t, TipoSanguineo receptor, const MatrizCompatibilidade *m) {
    Bolsa b;
    return tabela_alocar(t, receptor, m, HOJE, &b) ? b.id : SEM_ID;
}

/* ---------- FEFO por insercao ordenada ---------- */

static void fefo_insercao_fora_de_ordem_sai_por_validade(void) {
    printf("[1] FEFO: insercao fora de ordem sai por validade\n");
    ListaFEFO l;
    lista_inicializar(&l);
    lista_inserir(&l, bolsa(1, A_POS, 10, 1));
    lista_inserir(&l, bolsa(2, A_POS, 2, 1));
    lista_inserir(&l, bolsa(3, A_POS, 5, 1));

    CHECK(lista_tamanho(&l) == 3, "tamanho esperado 3, obtido %d", lista_tamanho(&l));
    CHECK(remover_id(&l) == 2, "primeira deveria ser a 2");
    CHECK(remover_id(&l) == 3, "segunda deveria ser a 3");
    CHECK(remover_id(&l) == 1, "terceira deveria ser a 1");
    CHECK(remover_id(&l) == SEM_ID, "lista vazia deveria devolver nada");
    CHECK(lista_tamanho(&l) == 0, "tamanho esperado 0, obtido %d", lista_tamanho(&l));
    lista_liberar(&l);
}

static void fefo_mesma_validade_desempata_pela_coleta_e_depois_pelo_id(void) {
    printf("[2] FEFO: mesma validade desempata pela coleta mais antiga e depois pelo id\n");
    ListaFEFO l;
    lista_inicializar(&l);
    lista_inserir(&l, bolsa(7, A_POS, 5, 1));
    lista_inserir(&l, bolsa(9, A_POS, 5, 3));
    lista_inserir(&l, bolsa(4, A_POS, 5, 1));

    CHECK(remover_id(&l) == 9, "primeira deveria ser a 9 (coleta mais antiga)");
    CHECK(remover_id(&l) == 4, "segunda deveria ser a 4 (menor id)");
    CHECK(remover_id(&l) == 7, "terceira deveria ser a 7");
    lista_liberar(&l);
}

static void fefo_descarta_so_as_vencidas_da_frente(void) {
    printf("[3] FEFO: descarta so as vencidas da frente\n");
    ListaFEFO l;
    lista_inicializar(&l);
    lista_inserir(&l, bolsa(1, A_POS, -2, 40));
    lista_inserir(&l, bolsa(2, A_POS, 0, 40));
    lista_inserir(&l, bolsa(3, A_POS, -1, 40));

    int descartadas = lista_descartar_vencidas(&l, HOJE);
    CHECK(descartadas == 2, "esperado descartar 2, descartou %d", descartadas);
    CHECK(lista_primeira(&l) != NULL && lista_primeira(&l)->id == 2, "a que vence hoje (2) deveria ficar");
    CHECK(lista_tamanho(&l) == 1, "tamanho esperado 1, obtido %d", lista_tamanho(&l));
    lista_liberar(&l);
}

static void fefo_rejeita_bolsa_sem_validade(void) {
    printf("[4] FEFO: rejeita bolsa sem validade\n");
    ListaFEFO l;
    lista_inicializar(&l);
    Bolsa sem_validade = { 1, A_POS, SEM_DATA, SEM_DATA };

    CHECK(lista_inserir(&l, sem_validade) == -1, "deveria recusar bolsa sem validade");
    CHECK(lista_tamanho(&l) == 0, "nada deveria entrar na lista");
    lista_liberar(&l);
}

/* ---------- Indice por hash ---------- */

static void hash_colisao_de_a_pos_e_o_neg_fica_em_listas_separadas(void) {
    printf("[5] Hash: colisao de A+ e O- fica em listas separadas\n");
    CHECK(tabela_hash(A_POS) == tabela_hash(O_NEG), "A+ e O- deveriam cair no mesmo balde");

    TabelaHashEstoque t;
    tabela_inicializar(&t);
    tabela_adicionar(&t, bolsa(1, A_POS, 5, 1));
    tabela_adicionar(&t, bolsa(2, O_NEG, 5, 1));
    tabela_adicionar(&t, bolsa(3, O_NEG, 9, 1));

    ListaFEFO *a_pos = tabela_buscar(&t, A_POS);
    ListaFEFO *o_neg = tabela_buscar(&t, O_NEG);
    CHECK(a_pos != NULL && lista_tamanho(a_pos) == 1, "A+ deveria ter 1 bolsa");
    CHECK(o_neg != NULL && lista_tamanho(o_neg) == 2, "O- deveria ter 2 bolsas");
    CHECK(tabela_buscar(&t, B_POS) == NULL, "B+ nao deveria existir no indice");
    tabela_liberar(&t);
}

static void alocar_escolhe_a_compativel_que_vence_primeiro(const MatrizCompatibilidade *m) {
    printf("[6] Alocar: escolhe a compativel que vence primeiro\n");
    TabelaHashEstoque t;
    tabela_inicializar(&t);
    tabela_adicionar(&t, bolsa(1, A_POS, 10, 1));
    tabela_adicionar(&t, bolsa(2, O_NEG, 2, 1));

    CHECK(alocar_id(&t, A_POS, m) == 2, "deveria alocar a O- (2), que vence antes");
    CHECK(lista_tamanho(tabela_buscar(&t, A_POS)) == 1, "a A+ deveria continuar no indice");
    CHECK(lista_tamanho(tabela_buscar(&t, O_NEG)) == 0, "a O- deveria ter saido");
    tabela_liberar(&t);
}

static void alocar_mesma_validade_preserva_o_tipo_universal(const MatrizCompatibilidade *m) {
    printf("[7] Alocar: mesma validade preserva o tipo universal\n");
    TabelaHashEstoque t;
    tabela_inicializar(&t);
    tabela_adicionar(&t, bolsa(1, O_NEG, 5, 1));
    tabela_adicionar(&t, bolsa(2, A_POS, 5, 1));

    CHECK(alocar_id(&t, A_POS, m) == 2, "no empate deveria sair a A+ (2) e preservar a O-");
    tabela_liberar(&t);
}

static void alocar_ignora_vencida_e_incompativel(const MatrizCompatibilidade *m) {
    printf("[8] Alocar: ignora vencida e incompativel\n");
    TabelaHashEstoque t;
    tabela_inicializar(&t);
    tabela_adicionar(&t, bolsa(1, O_NEG, -1, 40));
    tabela_adicionar(&t, bolsa(2, AB_POS, 10, 1));
    tabela_adicionar(&t, bolsa(3, A_POS, 5, 1));

    CHECK(alocar_id(&t, A_POS, m) == 3, "deveria alocar a A+ (3)");
    CHECK(alocar_id(&t, O_NEG, m) == SEM_ID, "receptor O- nao tem bolsa compativel valida");
    CHECK(lista_tamanho(tabela_buscar(&t, AB_POS)) == 1, "a AB+ (incompativel) deveria ficar");
    tabela_liberar(&t);
}

/* ---------- Vizinho mais proximo ---------- */

static const double DIST[4 * 4] = {
    0, 4, 1, 7,
    4, 0, 2, 3,
    1, 2, 0, 6,
    7, 3, 6, 0,
};

static void vizinho_vai_sempre_ao_destino_mais_perto(void) {
    printf("[9] Vizinho: vai sempre ao destino mais perto\n");
    const int destinos[] = { 1, 2, 3 };
    int ordem[3] = { -1, -1, -1 };
    double custo = vizinho_calcular(DIST, 4, 0, destinos, 3, ordem);

    CHECK(ordem[0] == 2 && ordem[1] == 1 && ordem[2] == 3,
          "ordem esperada {2, 1, 3}, obtida {%d, %d, %d}", ordem[0], ordem[1], ordem[2]);
    CHECK(fabs(custo - 6.0) < 1e-9, "custo esperado 6.0, obtido %.2f", custo);
}

static void vizinho_empate_fica_com_o_destino_que_vem_antes(void) {
    printf("[10] Vizinho: empate fica com o destino que vem antes\n");
    const double dist[3 * 3] = {
        0, 5, 5,
        5, 0, 1,
        5, 1, 0,
    };
    const int destinos[] = { 2, 1 };
    int ordem[2] = { -1, -1 };
    vizinho_calcular(dist, 3, 0, destinos, 2, ordem);

    CHECK(ordem[0] == 2 && ordem[1] == 1, "ordem esperada {2, 1}, obtida {%d, %d}", ordem[0], ordem[1]);
}

static void vizinho_sem_destinos_custo_zero(void) {
    printf("[11] Vizinho: sem destinos, custo zero\n");
    double custo = vizinho_calcular(DIST, 4, 0, NULL, 0, NULL);

    CHECK(custo == 0.0, "custo esperado 0.0, obtido %.2f", custo);
}

/* ---------- Atendimento integrado: hash + matriz ABO/Rh + FEFO + vizinho mais proximo ---------- */

/* Menores distancias do grafo da aplicacao (N0 hemocentro, N1..N5 hospitais). No Java o teste
 * atendimento_matrizVemDoGrafoDaAplicacao confere que o Dijkstra do GrafoRotas gera esta matriz. */
static const double DIST_GRAFO[6 * 6] = {
     0, 18, 15, 20, 17, 10,
    18,  0, 28, 25, 22, 20,
    15, 28,  0, 22, 12,  8,
    20, 25, 22,  0, 33, 14,
    17, 22, 12, 33,  0, 19,
    10, 20,  8, 14, 19,  0,
};

static void atendimento_aloca_compativel_por_validade_e_roteia_so_os_atendidos(const MatrizCompatibilidade *m) {
    printf("[12] Atendimento: aloca compativel por validade e roteia so os atendidos\n");
    TabelaHashEstoque t;
    tabela_inicializar(&t);
    tabela_adicionar(&t, bolsa(1, A_POS, 10, 1));
    tabela_adicionar(&t, bolsa(2, O_NEG, 2, 1));
    tabela_adicionar(&t, bolsa(3, B_POS, 4, 1));
    const Pedido pedidos[] = { { A_POS, 1 }, { O_NEG, 3 }, { AB_POS, 2 } };
    Bolsa bolsas[3];
    int atendido[3], ordem[3], paradas = -1;

    double custo = atendimento_atender(&t, m, HOJE, DIST_GRAFO, 6, 0, pedidos, 3,
                                       bolsas, atendido, ordem, &paradas);

    CHECK(atendido[0] && bolsas[0].id == 2, "A+ deveria levar a O- (2), que vence em 2 dias");
    CHECK(!atendido[1], "O- so recebe O-, que ja saiu");
    CHECK(atendido[2] && bolsas[2].id == 3, "AB+ deveria levar a B+ (3) antes da A+");
    CHECK(paradas == 2 && ordem[0] == 2 && ordem[1] == 1,
          "rota esperada {2, 1}, obtida %d paradas {%d, %d}", paradas, ordem[0], ordem[1]);
    CHECK(fabs(custo - 43.0) < 1e-9, "custo esperado 43.0, obtido %.2f", custo);
    CHECK(lista_tamanho(tabela_buscar(&t, A_POS)) == 1, "a A+ deveria continuar no indice");
    tabela_liberar(&t);
}

static void atendimento_dois_pedidos_no_mesmo_hospital_uma_parada(const MatrizCompatibilidade *m) {
    printf("[13] Atendimento: dois pedidos no mesmo hospital, uma parada\n");
    TabelaHashEstoque t;
    tabela_inicializar(&t);
    tabela_adicionar(&t, bolsa(1, O_NEG, 3, 1));
    tabela_adicionar(&t, bolsa(2, A_POS, 5, 1));
    const Pedido pedidos[] = { { O_NEG, 4 }, { A_POS, 4 } };
    Bolsa bolsas[2];
    int atendido[2], ordem[2], paradas = -1;

    double custo = atendimento_atender(&t, m, HOJE, DIST_GRAFO, 6, 0, pedidos, 2,
                                       bolsas, atendido, ordem, &paradas);

    CHECK(atendido[0] && bolsas[0].id == 1, "O- deveria levar a bolsa 1");
    CHECK(atendido[1] && bolsas[1].id == 2, "A+ deveria levar a bolsa 2");
    CHECK(paradas == 1 && ordem[0] == 4, "rota esperada {4}, obtida %d paradas", paradas);
    CHECK(fabs(custo - 17.0) < 1e-9, "custo esperado 17.0, obtido %.2f", custo);
    tabela_liberar(&t);
}

static void atendimento_sem_compativel_nao_sai_rota(const MatrizCompatibilidade *m) {
    printf("[14] Atendimento: sem compativel nao sai rota\n");
    TabelaHashEstoque t;
    tabela_inicializar(&t);
    tabela_adicionar(&t, bolsa(1, AB_POS, 10, 1));
    const Pedido pedidos[] = { { O_NEG, 1 }, { A_NEG, 2 } };
    Bolsa bolsas[2];
    int atendido[2], ordem[2], paradas = -1;

    double custo = atendimento_atender(&t, m, HOJE, DIST_GRAFO, 6, 0, pedidos, 2,
                                       bolsas, atendido, ordem, &paradas);

    CHECK(!atendido[0] && !atendido[1], "nenhum pedido deveria ser atendido");
    CHECK(paradas == 0 && custo == 0.0, "rota vazia, custo 0; obtido %d paradas, %.2f", paradas, custo);
    CHECK(lista_tamanho(tabela_buscar(&t, AB_POS)) == 1, "AB+ nao serve O- nem A-");
    tabela_liberar(&t);
}

int main(void) {
    MatrizCompatibilidade m;
    matriz_inicializar(&m);

    fefo_insercao_fora_de_ordem_sai_por_validade();
    fefo_mesma_validade_desempata_pela_coleta_e_depois_pelo_id();
    fefo_descarta_so_as_vencidas_da_frente();
    fefo_rejeita_bolsa_sem_validade();
    hash_colisao_de_a_pos_e_o_neg_fica_em_listas_separadas();
    alocar_escolhe_a_compativel_que_vence_primeiro(&m);
    alocar_mesma_validade_preserva_o_tipo_universal(&m);
    alocar_ignora_vencida_e_incompativel(&m);
    vizinho_vai_sempre_ao_destino_mais_perto();
    vizinho_empate_fica_com_o_destino_que_vem_antes();
    vizinho_sem_destinos_custo_zero();
    atendimento_aloca_compativel_por_validade_e_roteia_so_os_atendidos(&m);
    atendimento_dois_pedidos_no_mesmo_hospital_uma_parada(&m);
    atendimento_sem_compativel_nao_sai_rota(&m);

    printf("\n%d verificacoes, %d falhas\n", verificacoes, falhas);
    if (falhas == 0) {
        printf("AV2: todos os casos passaram.\n");
    }
    return falhas == 0 ? 0 : 1;
}
