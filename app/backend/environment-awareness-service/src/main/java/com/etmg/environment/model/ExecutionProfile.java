package com.etmg.environment.model;

/**
 * Perfis de execução baseados nas capacidades do sistema.
 * 
 * Cada perfil define:
 * - RAM mínima necessária
 * - Se requer GPU
 * - Descrição do perfil
 * 
 * O Brain Service usa esses perfis para decidir quais recursos usar
 * (áudio, diagramas, modelos de LLM, etc).
 */
public enum ExecutionProfile {

    /**
     * Perfil ULTRA: 64GB+ RAM e GPU disponível
     * Todos os recursos habilitados, modelos grandes
     */
    ULTRA(64, true, "Máximo desempenho"),

    /**
     * Perfil HIGH: 32-64GB RAM
     * Múltiplas modalidades, modelos médios
     */
    HIGH(32, false, "Alto desempenho"),

    /**
     * Perfil MEDIUM: 16-32GB RAM
     * Modalidades seletivas, modelos leves
     */
    MEDIUM(16, false, "Desempenho médio"),

    /**
     * Perfil LOW: 8-16GB RAM
     * Apenas texto e gráficos simples
     */
    LOW(8, false, "Desempenho baixo"),

    /**
     * Perfil MINIMAL: menos de 8GB RAM
     * Modo degradado, apenas essencial
     */
    MINIMAL(4, false, "Mínimo funcional");

    // Campos que cada valor do enum possui
    private final int minRAMGB;
    private final boolean requiresGPU;
    private final String description;

    /**
     * Construtor do enum.
     * Cada valor chama este construtor com seus parâmetros.
     */
    ExecutionProfile(int minRAMGB, boolean requiresGPU, String description) {
        this.minRAMGB = minRAMGB;
        this.requiresGPU = requiresGPU;
        this.description = description;
    }

    /**
     * Retorna a RAM mínima necessária para este perfil.
     */
    public int getMinRAMGB() {
        return minRAMGB;
    }

    /**
     * Retorna se este perfil requer GPU.
     */
    public boolean requiresGPU() {
        return requiresGPU;
    }

    /**
     * Retorna a descrição deste perfil.
     */
    public String getDescription() {
        return description;
    }

    /**
     * Determina o perfil adequado baseado na RAM disponível e presença de GPU.
     * 
     * Lógica:
     * - Se tem 64GB+ RAM E GPU → ULTRA
     * - Se tem 32GB+ RAM → HIGH
     * - Se tem 16GB+ RAM → MEDIUM
     * - Se tem 8GB+ RAM → LOW
     * - Caso contrário → MINIMAL
     * 
     * @param ramGB  quantidade de RAM em gigabytes
     * @param hasGPU se o sistema tem GPU disponível
     * @return o perfil adequado
     */
    public static ExecutionProfile determineProfile(long ramGB, boolean hasGPU) {
        if (ramGB >= 64 && hasGPU) {
            return ULTRA;
        } else if (ramGB >= 32) {
            return HIGH;
        } else if (ramGB >= 16) {
            return MEDIUM;
        } else if (ramGB >= 8) {
            return LOW;
        } else {
            return MINIMAL;
        }
    }
}