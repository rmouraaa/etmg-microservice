package com.etmg.eureka;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.server.EnableEurekaServer;

/**
 * Eureka Server - Service Discovery para microserviços ETMG.
 * 
 * Este servidor permite que os microserviços:
 * - Se registrem automaticamente (via Eureka Client)
 * - Descubram outros serviços pelo nome (sem hardcoded IPs)
 * - Monitorem saúde dos serviços (heartbeat)
 * 
 * Dashboard disponível em: http://localhost:8761
 * 
 * Como funciona:
 * 1. Microserviços se registram ao iniciar
 * 2. Enviam heartbeat a cada 30 segundos
 * 3. Eureka marca como DOWN se não receber heartbeat por 90s
 * 4. Outros serviços consultam Eureka para encontrar dependências
 */
@EnableEurekaServer
@SpringBootApplication
public class EurekaServerApplication {

    /**
     * Método principal que inicia o Eureka Server.
     * 
     * @param args argumentos da linha de comando (não usado)
     */
    public static void main(String[] args) {
        SpringApplication.run(EurekaServerApplication.class, args);
    }
}