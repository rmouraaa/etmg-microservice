package com.etmg.environment.model;

/**
 * Status possíveis de uma detecção de ambiente.
 * 
 * Estados no ciclo de vida de uma detecção:
 * 1. PROCESSING (0-7s): detectando normalmente
 * 2. PROCESSING_DELAYED (7-10s): demorando mais que o esperado
 * 3. SUCCESS: detecção concluída com sucesso
 * 4. ERROR: erro durante a detecção
 * 5. TIMEOUT: passou de 10s, por questões internas não conseguimos retornar
 */
public enum DetectionStatus {

    /**
     * Detecção em andamento (tempo normal: 0-7 segundos)
     */
    PROCESSING,

    /**
     * Detecção demorando mais que o esperado (7-10 segundos)
     */
    PROCESSING_DELAYED,

    /**
     * Detecção concluída com sucesso
     */
    SUCCESS,

    /**
     * Erro durante a detecção (não conseguimos identificar)
     */
    ERROR,

    /**
     * Tempo excedido (mais de 10 segundos)
     * Por questões internas, não conseguimos retornar as informações
     */
    TIMEOUT
}