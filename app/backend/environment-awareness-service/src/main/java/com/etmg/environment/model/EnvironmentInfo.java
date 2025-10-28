package com.etmg.environment.model;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Informações completas sobre o ambiente de execução.
 * 
 * Esta classe contém todos os dados detectados sobre o sistema:
 * - Hardware (RAM, CPU, GPU)
 * - Ambiente (local/cloud, OS, containerização)
 * - Perfil de execução determinado
 * - Capacidades disponíveis
 * - Métricas em tempo real
 * - Informações de erro (se houver)
 */
@Data
public class EnvironmentInfo {

    // ========================================
    // 1. METADADOS DA DETECÇÃO
    // ========================================

    /**
     * ID único desta detecção (UUID)
     */
    private String detectionId;

    /**
     * Status da detecção (PROCESSING, SUCCESS, ERROR, etc)
     */
    private DetectionStatus status;

    /**
     * Quando a detecção foi iniciada
     */
    private LocalDateTime detectedAt;

    /**
     * Tempo total de processamento em milissegundos
     */
    private Long processingTimeMs;

    // ========================================
    // 2. INFORMAÇÕES DE HARDWARE
    // ========================================

    /**
     * RAM total do sistema em GB
     */
    private Long totalRAMGB;

    /**
     * RAM disponível (livre) em GB
     */
    private Long availableRAMGB;

    /**
     * Número de cores lógicos da CPU
     */
    private Integer cpuCores;

    /**
     * Clock máximo da CPU em GHz
     */
    private Double cpuClockGHz;

    /**
     * Se o sistema tem GPU disponível
     */
    private Boolean gpuAvailable;

    /**
     * Nome/modelo da GPU (se disponível)
     */
    private String gpuName;

    // ========================================
    // 3. INFORMAÇÕES DE AMBIENTE
    // ========================================

    /**
     * Tipo de ambiente: LOCAL, AWS, GCP, AZURE, UNKNOWN
     */
    private String environmentType;

    /**
     * Sistema operacional (ex: "Linux 6.5.0", "Windows 11")
     */
    private String operatingSystem;

    /**
     * Arquitetura (ex: "amd64", "arm64")
     */
    private String architecture;

    /**
     * Se está rodando dentro de um container (Docker)
     */
    private Boolean isContainer;

    /**
     * Se está rodando em Kubernetes
     */
    private Boolean isKubernetes;

    // ========================================
    // 4. PERFIL E CAPACIDADES
    // ========================================

    /**
     * Perfil de execução determinado (ULTRA, HIGH, MEDIUM, LOW, MINIMAL)
     */
    private ExecutionProfile profile;

    /**
     * Número máximo de requisições concorrentes recomendado
     */
    private Integer maxConcurrentRequests;

    /**
     * Número máximo de segmentos de áudio recomendado
     */
    private Integer maxAudioSegments;

    /**
     * Se pode gerar diagramas SVG
     */
    private Boolean enableDiagrams;

    /**
     * Se pode gerar gráficos interativos
     */
    private Boolean enableGraphs;

    /**
     * Tamanho máximo recomendado de parágrafos
     */
    private Integer paragraphMaxLength;

    /**
     * Tamanho de modelo LLM recomendado ("large", "medium", "small", "tiny")
     */
    private String recommendedModelSize;

    /**
     * Tempo estimado de resposta em segundos
     */
    private Integer estimatedResponseTimeSeconds;

    // ========================================
    // 5. MÉTRICAS EM TEMPO REAL
    // ========================================

    /**
     * Uso atual de CPU em porcentagem (0-100)
     */
    private Double currentCpuUsagePercent;

    /**
     * Uso atual de RAM em porcentagem (0-100)
     */
    private Double currentRamUsagePercent;

    /**
     * Espaço total em disco em GB
     */
    private Long diskSpaceGB;

    // ========================================
    // 6. INFORMAÇÕES DE ERRO
    // ========================================

    /**
     * Mensagem de erro (se status = ERROR)
     */
    private String errorMessage;

    /**
     * Detalhes do erro (stack trace, causa raiz)
     */
    private String errorDetails;

    // ========================================
    // CONSTRUTOR
    // ========================================

    /**
     * Construtor que inicializa campos básicos.
     * Chamado automaticamente ao criar uma nova instância.
     */
    public EnvironmentInfo() {
        this.detectionId = UUID.randomUUID().toString();
        this.detectedAt = LocalDateTime.now();
        this.status = DetectionStatus.PROCESSING;
    }
}