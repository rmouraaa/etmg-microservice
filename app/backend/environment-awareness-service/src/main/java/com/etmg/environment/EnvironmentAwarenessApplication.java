package com.etmg.environment;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * Classe principal do Environment Awareness Service.
 * 
 * Este microserviço detecta o ambiente de execução (local/cloud)
 * e as capacidades do sistema (RAM, CPU, GPU) para que o Brain Service
 * possa tomar decisões otimizadas.
 */
@SpringBootApplication
@EnableAsync
public class EnvironmentAwarenessApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(EnvironmentAwarenessApplication.class, args);
    }
}