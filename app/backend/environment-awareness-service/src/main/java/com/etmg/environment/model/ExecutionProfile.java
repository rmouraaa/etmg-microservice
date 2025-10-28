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
 * 
 * ATUALIZADO: Agora considera GPU como fator de boost.
 * GPU compensa RAM menor, permitindo perfis mais altos.
 */
public enum ExecutionProfile {

    /**
     * Perfil ULTRA: 60GB+ RAM e GPU disponível
     * Todos os recursos habilitados, modelos grandes
     */
    ULTRA(60, true, "Máximo desempenho"),

    /**
     * Perfil HIGH: 28GB+ RAM ou 12GB+ RAM com GPU
     * Múltiplas modalidades, modelos médios
     */
    HIGH(28, false, "Alto desempenho"),

    /**
     * Perfil MEDIUM: 14GB+ RAM ou 8GB+ RAM com GPU
     * Modalidades seletivas, modelos leves
     */
    MEDIUM(14, false, "Desempenho médio"),

    /**
     * Perfil LOW: 7GB+ RAM
     * Apenas texto e gráficos simples
     */
    LOW(7, false, "Desempenho baixo"),

    /**
     * Perfil MINIMAL: menos de 7GB RAM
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
     * Nova lógica (considera GPU como boost):
     * 
     * COM GPU:
     * - 60GB+ RAM → ULTRA
     * - 12GB+ RAM → HIGH (GPU compensa falta de RAM)
     * - 8GB+ RAM → MEDIUM (GPU compensa)
     * - 7GB+ RAM → LOW
     * - Menos → MINIMAL
     * 
     * SEM GPU:
     * - 60GB+ RAM → HIGH (sem GPU, não chega em ULTRA)
     * - 28GB+ RAM → HIGH
     * - 14GB+ RAM → MEDIUM
     * - 7GB+ RAM → LOW
     * - Menos → MINIMAL
     * 
     * Exemplos:
     * - 15GB + GPU → HIGH
     * - 15GB sem GPU → MEDIUM
     * - 64GB + GPU → ULTRA
     * - 64GB sem GPU → HIGH
     * - 8GB + GPU → MEDIUM
     * - 8GB sem GPU → LOW
     * 
     * @param ramGB  quantidade de RAM em gigabytes
     * @param hasGPU se o sistema tem GPU disponível
     * @return o perfil adequado
     */
    public static ExecutionProfile determineProfile(long ramGB, boolean hasGPU) {

        // ==========================================
        // PERFIL ULTRA
        // ==========================================
        // Requer GPU E muita RAM (60GB+)
        if (ramGB >= 60 && hasGPU) {
            return ULTRA;
        }

        // ==========================================
        // PERFIL HIGH
        // ==========================================
        // Opção 1: Muita RAM sem GPU (60GB+)
        if (ramGB >= 60) {
            return HIGH;
        }
        // Opção 2: RAM moderada com GPU (12GB+)
        // GPU compensa a falta de RAM
        if (ramGB >= 12 && hasGPU) {
            return HIGH;
        }
        // Opção 3: Bastante RAM sem GPU (28GB+)
        if (ramGB >= 28) {
            return HIGH;
        }

        // ==========================================
        // PERFIL MEDIUM
        // ==========================================
        // Opção 1: RAM baixa com GPU (8GB+)
        // GPU compensa
        if (ramGB >= 8 && hasGPU) {
            return MEDIUM;
        }
        // Opção 2: RAM moderada sem GPU (14GB+)
        if (ramGB >= 14) {
            return MEDIUM;
        }

        // ==========================================
        // PERFIL LOW
        // ==========================================
        // RAM mínima funcional (7GB+)
        if (ramGB >= 7) {
            return LOW;
        }

        // ==========================================
        // PERFIL MINIMAL
        // ==========================================
        // Menos de 7GB: modo degradado
        return MINIMAL;
    }
}