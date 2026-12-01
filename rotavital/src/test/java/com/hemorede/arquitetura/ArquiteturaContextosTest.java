package com.hemorede.arquitetura;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Regra de dependência da Seção C.2 da Parte 2, conferida pelos imports do código-fonte, para todos os
 * bounded contexts. Roda no {@code mvn test} da esteira: um import que fura uma fronteira deixa o build
 * vermelho e bloqueia o deploy.
 * <p>
 * Estrutura esperada: {@code com.hemorede.<contexto>.{apresentacao, negocio.aplicacao, negocio.dominio, dados}}.
 * </p>
 */
@DisplayName("Arquitetura - contextos e camadas (Seção C.2)")
class ArquiteturaContextosTest {

    private static final Path RAIZ = Path.of("src/main/java/com/hemorede");

    private static final List<String> CONTEXTOS = List.of(
            "captacao", "estoque", "requisicao", "expedicao", "telemetria", "indicadores", "identidade");

    /**
     * Contextos cujas entidades JPA ainda moram em {@code negocio.dominio} (ADR 0002). O Estoque, que é o
     * core e tem o agregado da Seção B, já separou domínio e persistência (ADR 0004) e não pode voltar.
     */
    private static final Set<String> JPA_AINDA_NO_DOMINIO = Set.of("captacao", "requisicao", "expedicao", "identidade");

    /**
     * Dependências entre contextos que ainda não passam por caso de uso público nem por evento. São dívida
     * conhecida e documentada no README (seção Arquitetura); qualquer dependência nova fora desta lista falha.
     */
    private static final Map<String, String> DIVIDA_ENTRE_CONTEXTOS = Map.of(
            "expedicao->requisicao", "Rota e Requisicao ainda são ligadas por JPA; o alvo é o evento RequisicaoAprovada (A.4)",
            "requisicao->expedicao", "Requisicao.rota (JPA) e o rastreamento devolvido pelo portal do hospital",
            "telemetria->expedicao", "a telemetria lê os veículos da Expedição pelo repositório",
            "identidade->captacao", "Usuario do perfil DOADOR aponta para o Doador (contexto genérico, conformista)",
            "identidade->requisicao", "Usuario do perfil HOSPITAL aponta para o Hospital (contexto genérico, conformista)",
            "indicadores->requisicao", "Indicadores é conformista e só lê (A.4)",
            "indicadores->estoque", "Indicadores é conformista e só lê (A.4)");

    private static final Pattern IMPORT = Pattern.compile("^import (?:static )?(com\\.hemorede\\.[\\w.]+?)(?:\\.\\*)?;", Pattern.MULTILINE);

    private record Arquivo(String contexto, String camada, Path caminho, List<String> imports) {
    }

    private static List<Arquivo> arquivos() {
        List<Arquivo> todos = new ArrayList<>();
        for (String contexto : CONTEXTOS) {
            Path base = RAIZ.resolve(contexto);
            try (Stream<Path> stream = Files.walk(base)) {
                stream.filter(p -> p.toString().endsWith(".java")).forEach(p -> {
                    String relativo = base.relativize(p).toString().replace('\\', '/');
                    String camada = relativo.startsWith("negocio/") ? relativo.substring(0, relativo.indexOf('/', 8))
                            : relativo.substring(0, relativo.indexOf('/'));
                    todos.add(new Arquivo(contexto, camada, p, imports(p)));
                });
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        }
        return todos;
    }

    private static List<String> imports(Path arquivo) {
        try {
            String fonte = Files.readString(arquivo);
            List<String> lista = new ArrayList<>();
            Matcher m = IMPORT.matcher(fonte);
            while (m.find()) {
                lista.add(m.group(1));
            }
            Matcher externos = Pattern.compile("^import (?:static )?([\\w.]+)", Pattern.MULTILINE).matcher(fonte);
            while (externos.find()) {
                if (!externos.group(1).startsWith("com.hemorede")) {
                    lista.add(externos.group(1));
                }
            }
            return lista;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /** Contexto e camada de um import do projeto, ou null se não for de um contexto. */
    private static String[] alvo(String imp) {
        String[] partes = imp.split("\\.");
        if (partes.length < 4 || !CONTEXTOS.contains(partes[2])) {
            return null;
        }
        String camada = partes[3].equals("negocio") && partes.length > 4 ? "negocio/" + partes[4] : partes[3];
        return new String[]{partes[2], camada};
    }

    @Test
    @DisplayName("Todo contexto tem as três camadas")
    void todoContextoTemAsCamadas() {
        List<String> faltando = new ArrayList<>();
        for (String contexto : CONTEXTOS) {
            for (String camada : List.of("apresentacao", "negocio/aplicacao", "negocio/dominio", "dados")) {
                if (!Files.isDirectory(RAIZ.resolve(contexto).resolve(camada))) {
                    faltando.add(contexto + "/" + camada);
                }
            }
        }
        // Telemetria e Indicadores ainda não têm modelo de domínio próprio além do que já existe.
        faltando.remove("telemetria/negocio/dominio");
        assertTrue(faltando.isEmpty(), "Camadas ausentes: " + faltando);
    }

    @Test
    @DisplayName("negocio.dominio não usa Spring nem as outras camadas do próprio contexto")
    void dominioSemFrameworkWeb() {
        List<String> violacoes = new ArrayList<>();
        for (Arquivo a : arquivos()) {
            if (!a.camada().equals("negocio/dominio")) {
                continue;
            }
            for (String imp : a.imports()) {
                String[] alvo = alvo(imp);
                boolean outraCamada = alvo != null && alvo[0].equals(a.contexto()) && !alvo[1].equals("negocio/dominio");
                boolean jpaProibido = imp.startsWith("jakarta.persistence") && !JPA_AINDA_NO_DOMINIO.contains(a.contexto());
                if (imp.startsWith("org.springframework") || outraCamada || jpaProibido) {
                    violacoes.add(a.caminho().getFileName() + " -> " + imp);
                }
            }
        }
        assertTrue(violacoes.isEmpty(), "Domínio dependendo de framework ou de outra camada: " + violacoes);
    }

    @Test
    @DisplayName("A dependência só desce: apresentação -> aplicação -> domínio; dados implementa o domínio")
    void dependenciaSoDesce() {
        Map<String, Set<String>> proibidas = Map.of(
                "apresentacao", Set.of("dados"),
                "negocio/aplicacao", Set.of("apresentacao"),
                "negocio/dominio", Set.of("apresentacao", "negocio/aplicacao", "dados"),
                "dados", Set.of("apresentacao"));
        List<String> violacoes = new ArrayList<>();
        for (Arquivo a : arquivos()) {
            for (String imp : a.imports()) {
                String[] alvo = alvo(imp);
                if (alvo != null && alvo[0].equals(a.contexto())
                        && proibidas.getOrDefault(a.camada(), Set.of()).contains(alvo[1])) {
                    violacoes.add(a.contexto() + "/" + a.camada() + "/" + a.caminho().getFileName() + " -> " + imp);
                }
            }
        }
        assertTrue(violacoes.isEmpty(), "Dependência subindo de camada: " + violacoes);
    }

    @Test
    @DisplayName("Ninguém fora do Estoque acessa o domínio ou as tabelas do Estoque (só os casos de uso públicos)")
    void estoqueSoPelaAplicacao() {
        List<String> violacoes = new ArrayList<>();
        for (Arquivo a : arquivos()) {
            if (a.contexto().equals("estoque") || a.contexto().equals("indicadores")) {
                continue;
            }
            for (String imp : a.imports()) {
                String[] alvo = alvo(imp);
                if (alvo != null && alvo[0].equals("estoque") && !alvo[1].equals("negocio/aplicacao")) {
                    violacoes.add(a.contexto() + "/" + a.caminho().getFileName() + " -> " + imp);
                }
            }
        }
        // Fora dos contextos (bootstrap e estruturas de AED) também não se usa a camada de dados do Estoque.
        try (Stream<Path> stream = Files.walk(RAIZ)) {
            stream.filter(p -> p.toString().endsWith(".java"))
                    .filter(p -> CONTEXTOS.stream().noneMatch(c -> p.startsWith(RAIZ.resolve(c))))
                    .forEach(p -> imports(p).stream()
                            .filter(imp -> imp.startsWith("com.hemorede.estoque.dados"))
                            .forEach(imp -> violacoes.add(p.getFileName() + " -> " + imp)));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        assertTrue(violacoes.isEmpty(), "Acesso ao Estoque fora do caso de uso público: " + violacoes);
    }

    @Test
    @DisplayName("Entre contextos, só caso de uso público (negocio.aplicacao), fora a dívida documentada")
    void entreContextosSoPelaAplicacao() {
        List<String> violacoes = new ArrayList<>();
        for (Arquivo a : arquivos()) {
            for (String imp : a.imports()) {
                String[] alvo = alvo(imp);
                if (alvo == null || alvo[0].equals(a.contexto()) || alvo[1].equals("negocio/aplicacao")) {
                    continue;
                }
                if (!DIVIDA_ENTRE_CONTEXTOS.containsKey(a.contexto() + "->" + alvo[0])) {
                    violacoes.add(a.contexto() + "/" + a.caminho().getFileName() + " -> " + imp);
                }
            }
        }
        assertTrue(violacoes.isEmpty(), "Dependência nova entre contextos (use o caso de uso público ou um evento): "
                + violacoes);
    }
}
