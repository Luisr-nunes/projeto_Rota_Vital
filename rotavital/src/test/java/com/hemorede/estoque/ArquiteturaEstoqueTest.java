package com.hemorede.estoque;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertTrue;

/** Regra de dependência da Seção C.2 para o contexto Estoque, conferida pelos imports do código-fonte. */
@DisplayName("Estoque - regra de dependência entre camadas (C.2)")
class ArquiteturaEstoqueTest {

    private static final Path BASE = Path.of("src/main/java/com/hemorede/estoque");

    private static List<String> importsProibidos(String camada, List<String> proibidos) throws IOException {
        try (Stream<Path> arquivos = Files.walk(BASE.resolve(camada))) {
            return arquivos.filter(p -> p.toString().endsWith(".java"))
                    .flatMap(p -> {
                        try {
                            return Files.readAllLines(p).stream()
                                    .filter(l -> l.startsWith("import "))
                                    .filter(l -> proibidos.stream().anyMatch(l::contains))
                                    .map(l -> p.getFileName() + ": " + l);
                        } catch (IOException e) {
                            throw new IllegalStateException(e);
                        }
                    }).collect(Collectors.toList());
        }
    }

    @Test
    @DisplayName("negocio.dominio é Java puro: sem Spring, JPA, dados, apresentação nem DTO")
    void dominioPuro() throws IOException {
        List<String> violacoes = importsProibidos("negocio/dominio", List.of(
                "org.springframework", "jakarta.persistence", "com.fasterxml.jackson",
                "com.hemorede.estoque.dados", "com.hemorede.estoque.apresentacao", "com.hemorede.dto",
                "com.hemorede.estoque.negocio.aplicacao"));
        assertTrue(violacoes.isEmpty(), "Violações: " + violacoes);
    }

    @Test
    @DisplayName("negocio.aplicacao não conhece JPA nem a camada de dados")
    void aplicacaoSemPersistencia() throws IOException {
        List<String> violacoes = importsProibidos("negocio/aplicacao", List.of(
                "jakarta.persistence", "com.hemorede.estoque.dados", "com.hemorede.estoque.apresentacao"));
        assertTrue(violacoes.isEmpty(), "Violações: " + violacoes);
    }

    @Test
    @DisplayName("apresentacao não acessa a camada de dados")
    void apresentacaoSemDados() throws IOException {
        List<String> violacoes = importsProibidos("apresentacao", List.of(
                "com.hemorede.estoque.dados", "jakarta.persistence"));
        assertTrue(violacoes.isEmpty(), "Violações: " + violacoes);
    }
}
