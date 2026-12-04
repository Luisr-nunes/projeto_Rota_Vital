# AED — Rota Vital
#   U2:  matriz de compatibilidade ABO/Rh 8x8 (main.c)
#   AV2: FEFO por insercao ordenada, indice por hash, vizinho mais proximo e atendimento integrado (teste_av2.c)
#
#   make              compila os dois executaveis de teste (main e teste_av2)
#   make test         compila com AddressSanitizer/UBSan e roda U2 e AV2 (sai com codigo != 0 se algo falhar)
#   make test-av2     so os testes da AV2, com AddressSanitizer/UBSan
#   make run          roda o main da U2
#   make run-av2      roda os testes da AV2 sem sanitizers
#   make valgrind     roda U2 e AV2 no valgrind (falha se houver vazamento)
#   make clean

CC      = gcc
CFLAGS  = -std=c99 -Wall -Wextra -pedantic -g
SAN     = -fsanitize=address,undefined -fno-omit-frame-pointer
LDLIBS  = -lm

LIB = matriz_compatibilidade.c
HDR = matriz_compatibilidade.h

LIB_AV2 = $(LIB) lista_fefo.c tabela_hash.c vizinho_mais_proximo.c atendimento.c
HDR_AV2 = $(HDR) bolsa.h lista_fefo.h tabela_hash.h vizinho_mais_proximo.h atendimento.h

all: main teste_av2

main: main.c $(LIB) $(HDR)
	$(CC) $(CFLAGS) -o $@ main.c $(LIB)

main_asan: main.c $(LIB) $(HDR)
	$(CC) $(CFLAGS) $(SAN) -o $@ main.c $(LIB)

teste_av2: teste_av2.c $(LIB_AV2) $(HDR_AV2)
	$(CC) $(CFLAGS) -o $@ teste_av2.c $(LIB_AV2) $(LDLIBS)

teste_av2_asan: teste_av2.c $(LIB_AV2) $(HDR_AV2)
	$(CC) $(CFLAGS) $(SAN) -o $@ teste_av2.c $(LIB_AV2) $(LDLIBS)

test: main_asan teste_av2_asan
	./main_asan
	./teste_av2_asan

test-av2: teste_av2_asan
	./teste_av2_asan

run: main
	./main

run-av2: teste_av2
	./teste_av2

valgrind: main teste_av2
	valgrind --leak-check=full --error-exitcode=1 ./main
	valgrind --leak-check=full --error-exitcode=1 ./teste_av2

clean:
	rm -f main main_asan teste_av2 teste_av2_asan *.exe *.o

.PHONY: all test test-av2 run run-av2 valgrind clean
