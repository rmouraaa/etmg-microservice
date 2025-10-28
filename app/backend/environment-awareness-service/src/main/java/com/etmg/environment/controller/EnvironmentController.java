package com.etmg.environment.controller;

import com.etmg.environment.dto.EnvironmentResponse;
import com.etmg.environment.model.EnvironmentInfo;
import com.etmg.environment.service.EnvironmentDetectionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

/**
 * Controller REST para detecção de ambiente.
 * 
 * Endpoints disponíveis:
 * - GET /api/environment/detect - Detecta ambiente (aguarda até 10s)
 * - GET /api/environment/health - Health check
 * 
 * Estados da detecção:
 * 1. PROCESSING (0-7s): detectando normalmente
 * 2. PROCESSING_DELAYED (7-10s): demorando mais que esperado
 * 3. SUCCESS: detecção concluída
 * 4. ERROR: erro durante detecção
 * 5. TIMEOUT: passou de 10s, desistimos
 */
@RestController
@RequestMapping("/api/environment")
public class EnvironmentController {

    private static final Logger log = LoggerFactory.getLogger(EnvironmentController.class);

    // Timeouts definidos conforme requisitos
    private static final long TIMEOUT_SECONDS = 10;
    private static final long DELAY_WARNING_SECONDS = 7;

    private final EnvironmentDetectionService detectionService;

    /**
     * Construtor com injeção de dependências.
     * Spring injeta automaticamente o EnvironmentDetectionService.
     */
    public EnvironmentController(EnvironmentDetectionService detectionService) {
        this.detectionService = detectionService;
    }

    /**
     * Endpoint principal: detecta ambiente de forma síncrona.
     * 
     * Fluxo:
     * 1. Inicia detecção assíncrona
     * 2. Aguarda até 7 segundos (tempo normal)
     * - Se terminou → retorna SUCCESS
     * - Se não terminou → continua
     * 3. Aguarda mais 3 segundos (total 10s)
     * - Se terminou → retorna SUCCESS
     * - Se não terminou → retorna TIMEOUT
     * 
     * Códigos HTTP:
     * - 200 OK: detecção bem-sucedida
     * - 408 REQUEST_TIMEOUT: passou de 10s
     * - 500 INTERNAL_SERVER_ERROR: erro inesperado
     * 
     * @return ResponseEntity com EnvironmentResponse
     */
    @GetMapping("/detect")
    public ResponseEntity<EnvironmentResponse> detect() {
        log.info("Requisição de detecção de ambiente recebida");

        try {
            // Inicia detecção assíncrona
            CompletableFuture<EnvironmentInfo> future = detectionService.detectAsync();

            String detectionId = "unknown";

            // Tenta aguardar até 7 segundos (tempo normal)
            try {
                EnvironmentInfo info = future.get(DELAY_WARNING_SECONDS, TimeUnit.SECONDS);
                detectionId = info.getDetectionId();
                log.info("Detecção concluída no tempo normal: {}", detectionId);

                // Limpa do cache
                detectionService.clearDetection(detectionId);

                return ResponseEntity.ok(EnvironmentResponse.success(info));

            } catch (TimeoutException e) {
                // Passou de 7s, entra em modo "delayed"
                log.warn("Detecção ultrapassou {}s, continuando...", DELAY_WARNING_SECONDS);

                // Aguarda mais 3 segundos (total 10s)
                try {
                    long remainingSeconds = TIMEOUT_SECONDS - DELAY_WARNING_SECONDS;
                    EnvironmentInfo info = future.get(remainingSeconds, TimeUnit.SECONDS);
                    detectionId = info.getDetectionId();
                    log.info("Detecção concluída após delay: {}", detectionId);

                    // Limpa do cache
                    detectionService.clearDetection(detectionId);

                    return ResponseEntity.ok(EnvironmentResponse.success(info));

                } catch (TimeoutException e2) {
                    // Passou de 10s, timeout definitivo
                    log.error("Detecção excedeu {}s: {}", TIMEOUT_SECONDS, detectionId);

                    // Cancela a detecção em background
                    future.cancel(true);
                    detectionService.clearDetection(detectionId);

                    return ResponseEntity
                            .status(HttpStatus.REQUEST_TIMEOUT)
                            .body(EnvironmentResponse.timeout(detectionId));
                }
            }

        } catch (Exception e) {
            log.error("Erro não esperado na detecção", e);
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(EnvironmentResponse.error(
                            "unknown",
                            "Não foi possível identificar o ambiente",
                            e.getMessage()));
        }
    }

    /**
     * Health check simples.
     * 
     * Usado por:
     * - Load balancers para verificar se o serviço está vivo
     * - Eureka para health checks
     * - Monitoramento
     * 
     * @return 200 OK com mensagem simples
     */
    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Environment Awareness Service is running");
    }
}