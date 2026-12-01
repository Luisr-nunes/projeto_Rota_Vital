package com.hemorede.telemetria.dados;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(SimuladorProperties.class)
public class SimuladorConfig {
}