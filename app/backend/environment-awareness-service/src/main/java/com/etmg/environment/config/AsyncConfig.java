package com.etmg.environment.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.AsyncConfigurer;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;

/**
 * Configuração de execução assíncrona do Spring.
 * 
 * Define o executor padrão usado por métodos @Async e
 * configura tratamento de exceções não capturadas.
 * 
 * Configurações do pool de threads:
 * - Core pool size: 5 threads sempre ativas
 * - Max pool size: 20 threads no máximo
 * - Queue capacity: 100 tarefas em espera
 * - Keep alive: 60s para threads ociosas
 */
@Configuration
public class AsyncConfig implements AsyncConfigurer {

    private static final Logger log = LoggerFactory.getLogger(AsyncConfig.class);

    /**
     * Define o executor padrão para operações assíncronas.
     * 
     * ThreadPoolTaskExecutor é a implementação do Spring que:
     * - Gerencia um pool de threads reutilizáveis
     * - Enfileira tarefas quando pool está cheio
     * - Nomeia threads para facilitar debug
     * 
     * @return executor configurado
     */
    @Override
    public Executor getAsyncExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();

        // Número de threads que ficam sempre ativas
        executor.setCorePoolSize(5);

        // Número máximo de threads
        executor.setMaxPoolSize(20);

        // Capacidade da fila de espera
        executor.setQueueCapacity(100);

        // Prefixo do nome das threads (facilita logs)
        executor.setThreadNamePrefix("async-");

        // Tempo que threads ociosas ficam vivas antes de serem destruídas
        executor.setKeepAliveSeconds(60);

        // Aguarda tarefas em execução terminarem no shutdown
        executor.setWaitForTasksToCompleteOnShutdown(true);

        // Tempo máximo de espera no shutdown (30 segundos)
        executor.setAwaitTerminationSeconds(30);

        executor.initialize();

        log.info("Executor assíncrono configurado: core={}, max={}, queue={}",
                executor.getCorePoolSize(),
                executor.getMaxPoolSize(),
                executor.getQueueCapacity());

        return executor;
    }
}