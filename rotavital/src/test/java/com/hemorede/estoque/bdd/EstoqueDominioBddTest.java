package com.hemorede.estoque.bdd;

import org.junit.platform.suite.api.*;

/** Roda a história âncora (Seção B.3) direto no agregado, sem subir o Spring. */
@Suite
@IncludeEngines("cucumber")
@SelectClasspathResource("features-dominio")
@ConfigurationParameter(key = "cucumber.glue", value = "com.hemorede.estoque.bdd")
@ConfigurationParameter(key = "cucumber.object-factory", value = "io.cucumber.core.backend.DefaultObjectFactory")
@ConfigurationParameter(key = "cucumber.plugin", value = "pretty")
public class EstoqueDominioBddTest {
}
