package com.etmg.environment.dto;

import com.etmg.environment.model.DetectionStatus;
import com.etmg.environment.model.EnvironmentInfo;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * DTO (Data Transfer Object) para resposta da API.
 * 
 * Este objeto é retornado pelos endpoints e convertido para JSON.
 * Inclui campos adicionais além do EnvironmentInfo:
 * - message: mensagem amigável para o usuário
 * - timestamp: quando a resposta foi gerada
 * - progressPercent: progresso da detecção (opcional)
 */
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class EnvironmentResponse {

    /**
     * ID único da detecção
     */
    private String detectionId;

    /**
     * Status atual da detecção
     */
    private DetectionStatus status;

    /**
     * Mensagem descritiva para o usuário
     */
    private String message;

    /**
     * Timestamp de quando a resposta foi gerada
     */
    private LocalDateTime timestamp;

    /**
     * Dados completos da detecção (null se ainda processando ou erro)
     */
    private EnvironmentInfo data;

    /**
     * Progresso da detecção em porcentagem (0-100)
     * Usado apenas em estados PROCESSING e PROCESSING_DELAYED
     */
    private Integer progressPercent;

    // ========================================
    // MÉTODOS FACTORY (padrão de criação)
    // ========================================

    /**
     * Cria resposta para estado PROCESSING (0-7s).
     */
    public static EnvironmentResponse processing(String detectionId) {
        EnvironmentResponse response = new EnvironmentResponse();
        response.setDetectionId(detectionId);
        response.setStatus(DetectionStatus.PROCESSING);
        response.setMessage("Detectando ambiente de execução...");
        response.setTimestamp(LocalDateTime.now());
        response.setProgressPercent(0);
        return response;
    }

    /**
     * Cria resposta para estado PROCESSING_DELAYED (7-10s).
     */
    public static EnvironmentResponse processingDelayed(String detectionId, int percent) {
        EnvironmentResponse response = new EnvironmentResponse();
        response.setDetectionId(detectionId);
        response.setStatus(DetectionStatus.PROCESSING_DELAYED);
        response.setMessage("A detecção está demorando mais que o esperado, mas continua processando...");
        response.setTimestamp(LocalDateTime.now());
        response.setProgressPercent(percent);
        return response;
    }

    /**
     * Cria resposta para estado SUCCESS.
     */
    public static EnvironmentResponse success(EnvironmentInfo info) {
        EnvironmentResponse response = new EnvironmentResponse();
        response.setDetectionId(info.getDetectionId());
        response.setStatus(DetectionStatus.SUCCESS);
        response.setMessage("Ambiente detectado com sucesso");
        response.setTimestamp(LocalDateTime.now());
        response.setData(info);
        response.setProgressPercent(100);
        return response;
    }

    /**
     * Cria resposta para estado ERROR.
     */
    public static EnvironmentResponse error(String detectionId, String message, String details) {
        EnvironmentResponse response = new EnvironmentResponse();
        response.setDetectionId(detectionId);
        response.setStatus(DetectionStatus.ERROR);
        response.setMessage(message);
        response.setTimestamp(LocalDateTime.now());

        // Cria um EnvironmentInfo só com informações de erro
        EnvironmentInfo errorInfo = new EnvironmentInfo();
        errorInfo.setErrorMessage(message);
        errorInfo.setErrorDetails(details);
        response.setData(errorInfo);

        return response;
    }

    /**
     * Cria resposta para estado TIMEOUT.
     */
    public static EnvironmentResponse timeout(String detectionId) {
        EnvironmentResponse response = new EnvironmentResponse();
        response.setDetectionId(detectionId);
        response.setStatus(DetectionStatus.TIMEOUT);
        response.setMessage("Tempo excedido. Por questões internas não conseguimos retornar as informações.");
        response.setTimestamp(LocalDateTime.now());
        return response;
    }
}