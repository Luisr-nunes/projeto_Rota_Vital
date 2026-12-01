package com.hemorede.arquitetura;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.AnnotatedBeanDefinition;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.context.annotation.ClassPathScanningCandidateComponentProvider;
import org.springframework.core.type.filter.AnnotationTypeFilter;
import org.springframework.web.bind.annotation.RestController;

import java.lang.annotation.Annotation;
import java.lang.reflect.AnnotatedElement;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Parameter;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Regra de dependência das três camadas, conferida nas classes compiladas (por reflexão), em todos os contextos:
 * <ul>
 *   <li>a apresentação (controllers) só usa a camada de negócio (casos de uso) e nunca chama a camada de dados
 *       (repositórios) direto;</li>
 *   <li>o domínio ({@code negocio.dominio}) não usa Spring, nem web (Servlet, JAX-RS, Jackson), nem JPA/Hibernate.</li>
 * </ul>
 * O {@link ArquiteturaContextosTest} confere a mesma regra pelos imports do código-fonte; aqui ela é conferida no
 * que a classe realmente usa (anotações, campos, assinaturas, herança), o que pega também nome qualificado sem import.
 */
class ControllerSemRepositorioTest {

    /** Pacotes que o domínio não pode usar: framework de injeção, web e persistência. */
    private static final List<String> PROIBIDOS_NO_DOMINIO = List.of(
            "org.springframework.", "jakarta.servlet.", "javax.servlet.", "jakarta.ws.rs.",
            "com.fasterxml.jackson.", "jakarta.persistence.", "javax.persistence.", "org.hibernate.");

    /**
     * Contextos cujas entidades JPA ainda moram em {@code negocio.dominio} (ADR 0002) e que, por serem devolvidas
     * direto na API, ainda levam anotações do Jackson. Nesses, só JPA e Jackson são tolerados; Spring e Servlet,
     * nunca. O Estoque (ADR 0004), a Telemetria e os Indicadores já têm domínio puro e não podem regredir.
     */
    private static final Set<String> JPA_AINDA_NO_DOMINIO = Set.of("captacao", "requisicao", "expedicao", "identidade");

    private static final List<String> TOLERADOS_NA_DIVIDA = List.of(
            "jakarta.persistence.", "com.fasterxml.jackson.annotation.");

    @Test
    void nenhumControllerDependeDeRepository() throws ClassNotFoundException {
        var scanner = new ClassPathScanningCandidateComponentProvider(false);
        scanner.addIncludeFilter(new AnnotationTypeFilter(RestController.class));
        Set<BeanDefinition> controllers = scanner.findCandidateComponents("com.hemorede");
        assertFalse(controllers.isEmpty(), "nenhum controller encontrado: o pacote mudou?");

        List<String> violacoes = new ArrayList<>();
        for (BeanDefinition bd : controllers) {
            Class<?> controller = Class.forName(bd.getBeanClassName());
            for (Field campo : controller.getDeclaredFields()) {
                String pacote = campo.getType().getPackageName();
                if (pacote.endsWith(".dados") || pacote.startsWith("com.hemorede.repository")) {
                    violacoes.add(controller.getSimpleName() + "." + campo.getName());
                }
            }
        }
        assertTrue(violacoes.isEmpty(), "controllers acessando repository direto: " + violacoes);
    }

    @Test
    void dominioNaoUsaSpringWebNemJpa() throws ClassNotFoundException {
        List<Class<?>> dominio = classesDoDominio();
        assertFalse(dominio.isEmpty(), "nenhuma classe de negocio.dominio encontrada: o pacote mudou?");

        Set<String> violacoes = new TreeSet<>();
        for (Class<?> classe : dominio) {
            String contexto = classe.getPackageName().split("\\.")[2];
            for (String usado : tiposUsados(classe)) {
                boolean proibido = PROIBIDOS_NO_DOMINIO.stream().anyMatch(usado::startsWith);
                boolean tolerado = JPA_AINDA_NO_DOMINIO.contains(contexto)
                        && TOLERADOS_NA_DIVIDA.stream().anyMatch(usado::startsWith);
                if (proibido && !tolerado) {
                    violacoes.add(classe.getName().substring("com.hemorede.".length()) + " -> " + usado);
                }
            }
        }
        assertTrue(violacoes.isEmpty(), "domínio usando Spring, web ou JPA: " + violacoes);
    }

    /** Todas as classes (inclusive interfaces, enums, records e aninhadas) de qualquer {@code negocio.dominio}. */
    private static List<Class<?>> classesDoDominio() throws ClassNotFoundException {
        var scanner = new ClassPathScanningCandidateComponentProvider(false) {
            @Override
            protected boolean isCandidateComponent(AnnotatedBeanDefinition beanDefinition) {
                return true;
            }
        };
        scanner.addIncludeFilter((leitor, fabrica) -> leitor.getClassMetadata().getClassName().contains(".negocio.dominio."));
        List<Class<?>> classes = new ArrayList<>();
        for (BeanDefinition bd : scanner.findCandidateComponents("com.hemorede")) {
            classes.add(Class.forName(bd.getBeanClassName()));
        }
        return classes;
    }

    /** Nomes dos tipos que a classe usa: herança, anotações, campos, construtores e métodos declarados. */
    private static Set<String> tiposUsados(Class<?> classe) {
        Set<String> tipos = new TreeSet<>();
        if (classe.getSuperclass() != null) {
            tipos.add(classe.getSuperclass().getName());
        }
        for (Class<?> interfaceImplementada : classe.getInterfaces()) {
            tipos.add(interfaceImplementada.getName());
        }
        anotacoes(classe, tipos);
        for (Field campo : classe.getDeclaredFields()) {
            tipos.add(campo.getType().getName());
            anotacoes(campo, tipos);
        }
        for (var construtor : classe.getDeclaredConstructors()) {
            anotacoes(construtor, tipos);
            parametros(construtor.getParameters(), tipos);
        }
        for (Method metodo : classe.getDeclaredMethods()) {
            tipos.add(metodo.getReturnType().getName());
            anotacoes(metodo, tipos);
            parametros(metodo.getParameters(), tipos);
        }
        return tipos;
    }

    private static void parametros(Parameter[] parametros, Set<String> tipos) {
        for (Parameter p : parametros) {
            tipos.add(p.getType().getName());
            anotacoes(p, tipos);
        }
    }

    private static void anotacoes(AnnotatedElement elemento, Set<String> tipos) {
        for (Annotation a : elemento.getDeclaredAnnotations()) {
            tipos.add(a.annotationType().getName());
        }
    }
}
