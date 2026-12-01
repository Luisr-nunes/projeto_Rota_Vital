/*
 * bolsa.h — Bolsa de sangue usada pelas estruturas da AV2 (AED).
 *
 * Espelha os campos de com.hemorede.estoque.negocio.dominio.Bolsa que a ListaFEFO e a
 * TabelaHashEstoque usam. Datas sao numeros de dia (ex.: dias desde uma data de referencia), o que
 * basta para comparar validade e coleta. Onde o Java usa null, o C usa as sentinelas abaixo, que
 * ficam por ultimo na comparacao (mesma regra "nulos por ultimo" do Java).
 */
#ifndef BOLSA_H
#define BOLSA_H

#include <limits.h>

#include "matriz_compatibilidade.h"

#define SEM_DATA INT_MAX   /* equivale a data null no Java */
#define SEM_ID   LONG_MAX  /* equivale a id null no Java */

typedef struct {
    long id;
    TipoSanguineo tipo;
    int validade;   /* dia limite de uso; SEM_DATA = sem validade */
    int coleta;     /* dia da coleta; SEM_DATA = desconhecida */
} Bolsa;

#endif
