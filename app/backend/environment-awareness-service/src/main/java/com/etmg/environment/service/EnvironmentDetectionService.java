package com.etmg.environment.service;

import com.etmg.environment.model.EnvironmentInfo;
import com.etmg.environment.model.ExecutionProfile;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.*;

/**
 * Service orquestrador da detecção de ambiente.
 * 
 * Coordena HardwareDetector e CloudDetector para criar
 * uma visão completa do ambiente de execução.
 * 
 * Processo de detecção:
 * 1. Detecta hardware (RAM, CPU, GPU)
 * 2. Detecta ambiente (local, cloud, container)
 * 3. Determina perfil de execução (ULTRA, HIGH, etc)
 * 4. Define capacidades (áudio, diagramas, etc)
 * 5. Coleta métricas em tempo real
 * 6. Retorna EnvironmentInfo completo
 * 
 * A detecção é assíncrona porque pode demorar 3-7 segundos.
 */
@Service
public class EnvironmentDetectionService {

    private static final Logger log = LoggerFactory.getLogger(EnvironmentDetectionService.class);

    private final HardwareDetector hardwareDetector;
    private final CloudDetector cloudDetector;
    private final ExecutorService executor;

    /**
     * Cache de detecções em andamento.
     * Chave: detectionId
     * Valor: Future da detecção
     */
    private final Map<String, CompletableFuture<EnvironmentInfo>> detectionCache;

    /**
     * Construtor com injeção de dependências.
     * Spring injeta automaticamente HardwareDetector e CloudDetector.
     */
    public EnvironmentDetectionService(
            HardwareDetector hardwareDetector,
            CloudDetector cloudDetector) {
        this.hardwareDetector = hardwareDetector;
        this.cloudDetector = cloudDetector;
        this.executor = Executors.newCachedThreadPool();
        this.detectionCache = new ConcurrentHashMap<>();
    }

    /**
     * Inicia uma detecção assíncrona do ambiente.
     * 
     * Retorna um CompletableFuture que será resolvido quando
     * a detecção terminar (ou falhar).
     * 
     * @return Future com o EnvironmentInfo
     */
    public CompletableFuture<EnvironmentInfo> detectAsync() {
        String detectionId = java.util.UUID.randomUUID().toString();

        CompletableFuture<EnvironmentInfo> future = CompletableFuture.supplyAsync(
                () -> detect(detectionId),
                executor);

        // Guarda no cache
        detectionCache.put(detectionId, future);

        // Remove do cache quando completar
        future.whenComplete((result, error) -> {
            // Não remove imediatamente, Controller pode precisar consultar
        });

        return future;
    }

    /**
     * Executa a detecção completa do ambiente.
     * 
     * Este método roda em uma thread separada (via CompletableFuture).
     * 
     * @param detectionId ID único desta detecção
     * @return EnvironmentInfo com todos os dados
     */
    private EnvironmentInfo detect(String detectionId) {
        LocalDateTime startTime = LocalDateTime.now();
        EnvironmentInfo info = new EnvironmentInfo();
        info.setDetectionId(detectionId);

        try {
            log.info("Iniciando detecção de ambiente: {}", detectionId);

            // ==================================
            // 1. DETECÇÃO DE HARDWARE
            // ==================================
            log.debug("[{}] Detectando hardware...", detectionId);

            info.setTotalRAMGB(hardwareDetector.getTotalRAMGB());
            info.setAvailableRAMGB(hardwareDetector.getAvailableRAMGB());
            info.setCpuCores(hardwareDetector.getCpuCores());
            info.setCpuClockGHz(hardwareDetector.getCpuClockGHz());
            info.setGpuAvailable(hardwareDetector.hasGPU());

            if (Boolean.TRUE.equals(info.getGpuAvailable())) {
                info.setGpuName(hardwareDetector.getGPUName());
            }

            // ==================================
            // 2. DETECÇÃO DE AMBIENTE
            // ==================================
            log.debug("[{}] Detectando tipo de ambiente...", detectionId);

            info.setEnvironmentType(cloudDetector.detectEnvironmentType());
            info.setOperatingSystem(hardwareDetector.getOperatingSystem());
            info.setArchitecture(hardwareDetector.getArchitecture());
            info.setIsContainer(cloudDetector.isContainer());
            info.setIsKubernetes(cloudDetector.isKubernetes());

            // ==================================
            // 3. MÉTRICAS EM TEMPO REAL
            // ==================================
            log.debug("[{}] Coletando métricas em tempo real...", detectionId);

            info.setCurrentCpuUsagePercent(hardwareDetector.getCurrentCpuUsage());
            info.setCurrentRamUsagePercent(hardwareDetector.getCurrentRamUsage());
            info.setDiskSpaceGB(hardwareDetector.getDiskSpaceGB());

            // ==================================
            // 4. DETERMINAÇÃO DE PERFIL
            // ==================================
            log.debug("[{}] Determinando perfil de execução...", detectionId);

            ExecutionProfile profile = ExecutionProfile.determineProfile(
                    info.getTotalRAMGB() != null ? info.getTotalRAMGB() : 0,
                    Boolean.TRUE.equals(info.getGpuAvailable()));
            info.setProfile(profile);

            // ==================================
            // 5. DEFINIÇÃO DE CAPACIDADES
            // ==================================
            log.debug("[{}] Definindo capacidades baseado no perfil {}...",
                    detectionId, profile);

            setCapabilities(info, profile);

            // ==================================
            // 6. FINALIZAÇÃO
            // ==================================
            Duration duration = Duration.between(startTime, LocalDateTime.now());
            info.setProcessingTimeMs(duration.toMillis());

            log.info("Detecção concluída: {} - Profile: {} - Tempo: {}ms",
                    detectionId, profile, info.getProcessingTimeMs());

            return info;

        } catch (Exception e) {
            log.error("Erro na detecção de ambiente: {}", detectionId, e);
            info.setErrorMessage("Erro ao detectar ambiente");
            info.setErrorDetails(e.getMessage());
            throw new RuntimeException("Falha na detecção", e);
        }
    }

    /**
     * Define as capacidades do sistema baseado no perfil de execução.
     * 
     * Cada perfil tem limites diferentes:
     * - ULTRA: sem limites, tudo habilitado
     * - HIGH: limites moderados
     * - MEDIUM: limites mais restritivos
     * - LOW: muito limitado
     * - MINIMAL: modo degradado
     * 
     * @param info    objeto EnvironmentInfo a ser preenchido
     * @param profile perfil determinado
     */
    private void setCapabilities(EnvironmentInfo info, ExecutionProfile profile) {
        switch (profile) {
            case ULTRA:
                info.setMaxConcurrentRequests(20);
                info.setMaxAudioSegments(5);
                info.setEnableDiagrams(true);
                info.setEnableGraphs(true);
                info.setParagraphMaxLength(200);
                info.setRecommendedModelSize("large");
                info.setEstimatedResponseTimeSeconds(15);
                break;

            case HIGH:
                info.setMaxConcurrentRequests(10);
                info.setMaxAudioSegments(3);
                info.setEnableDiagrams(false);
                info.setEnableGraphs(true);
                info.setParagraphMaxLength(150);
                info.setRecommendedModelSize("medium");
                info.setEstimatedResponseTimeSeconds(25);
                break;

            case MEDIUM:
                info.setMaxConcurrentRequests(5);
                info.setMaxAudioSegments(2);
                info.setEnableDiagrams(false);
                info.setEnableGraphs(true);
                info.setParagraphMaxLength(120);
                info.setRecommendedModelSize("small");
                info.setEstimatedResponseTimeSeconds(35);
                break;

            case LOW:
                info.setMaxConcurrentRequests(3);
                info.setMaxAudioSegments(1);
                info.setEnableDiagrams(false);
                info.setEnableGraphs(false);
                info.setParagraphMaxLength(100);
                info.setRecommendedModelSize("tiny");
                info.setEstimatedResponseTimeSeconds(45);
                break;

            case MINIMAL:
                info.setMaxConcurrentRequests(1);
                info.setMaxAudioSegments(0);
                info.setEnableDiagrams(false);
                info.setEnableGraphs(false);
                info.setParagraphMaxLength(80);
                info.setRecommendedModelSize("minimal");
                info.setEstimatedResponseTimeSeconds(60);
                break;
        }
    }

    /**
     * Recupera uma detecção em andamento do cache.
     * 
     * @param detectionId ID da detecção
     * @return Future da detecção, ou null se não existe
     */
    public CompletableFuture<EnvironmentInfo> getDetection(String detectionId) {
        return detectionCache.get(detectionId);
    }

    /**
     * Remove uma detecção do cache.
     * Deve ser chamado após o Controller processar o resultado.
     * 
     * @param detectionId ID da detecção
     */
    public void clearDetection(String detectionId) {
        detectionCache.remove(detectionId);
    }
}