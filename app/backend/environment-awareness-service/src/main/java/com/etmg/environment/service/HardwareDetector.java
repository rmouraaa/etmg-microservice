package com.etmg.environment.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import oshi.SystemInfo;
import oshi.hardware.*;
import oshi.software.os.OperatingSystem;

import java.io.BufferedReader;
import java.io.InputStreamReader;

/**
 * Service responsável por detectar informações de hardware do sistema.
 * 
 * Usa a biblioteca OSHI para acessar informações do sistema operacional
 * de forma cross-platform (funciona em Windows, Linux, Mac).
 * 
 * Métodos principais:
 * - getTotalRAMGB(): quantidade total de RAM
 * - getCpuCores(): número de cores da CPU
 * - hasGPU(): detecta se tem GPU NVIDIA/AMD
 * - getCurrentCpuUsage(): uso atual de CPU em porcentagem
 */
@Service
public class HardwareDetector {

    private static final Logger log = LoggerFactory.getLogger(HardwareDetector.class);
    private final SystemInfo systemInfo;

    /**
     * Construtor: inicializa o SystemInfo da biblioteca OSHI.
     * SystemInfo é a classe principal que dá acesso a tudo.
     */
    public HardwareDetector() {
        this.systemInfo = new SystemInfo();
    }

    /**
     * Retorna a quantidade total de RAM em GB.
     * 
     * @return RAM total em GB, ou null se não conseguir detectar
     */
    public Long getTotalRAMGB() {
        try {
            GlobalMemory memory = systemInfo.getHardware().getMemory();
            long totalBytes = memory.getTotal();
            // Converte bytes para GB (divide por 1024^3)
            return totalBytes / (1024L * 1024L * 1024L);
        } catch (Exception e) {
            log.error("Erro ao detectar RAM total", e);
            return null;
        }
    }

    /**
     * Retorna a quantidade de RAM disponível (livre) em GB.
     * 
     * @return RAM disponível em GB, ou null se não conseguir detectar
     */
    public Long getAvailableRAMGB() {
        try {
            GlobalMemory memory = systemInfo.getHardware().getMemory();
            long availableBytes = memory.getAvailable();
            return availableBytes / (1024L * 1024L * 1024L);
        } catch (Exception e) {
            log.error("Erro ao detectar RAM disponível", e);
            return null;
        }
    }

    /**
     * Retorna o número de cores lógicos da CPU.
     * Cores lógicos incluem hyperthreading (ex: 8 cores físicos = 16 lógicos).
     * 
     * @return número de cores lógicos, ou null se não conseguir detectar
     */
    public Integer getCpuCores() {
        try {
            CentralProcessor processor = systemInfo.getHardware().getProcessor();
            return processor.getLogicalProcessorCount();
        } catch (Exception e) {
            log.error("Erro ao detectar CPU cores", e);
            return null;
        }
    }

    /**
     * Retorna o clock máximo da CPU em GHz.
     * 
     * @return clock máximo em GHz, ou null se não conseguir detectar
     */
    public Double getCpuClockGHz() {
        try {
            CentralProcessor processor = systemInfo.getHardware().getProcessor();
            long maxFreqHz = processor.getMaxFreq();
            // Converte Hz para GHz
            return maxFreqHz / 1_000_000_000.0;
        } catch (Exception e) {
            log.error("Erro ao detectar CPU clock", e);
            return null;
        }
    }

    /**
     * Detecta se o sistema tem GPU disponível.
     * Tenta detectar GPUs NVIDIA (nvidia-smi) e AMD (rocm-smi).
     * 
     * @return true se tem GPU, false caso contrário
     */
    public Boolean hasGPU() {
        // Tenta NVIDIA primeiro
        try {
            Process process = Runtime.getRuntime().exec("nvidia-smi");
            int exitCode = process.waitFor();
            if (exitCode == 0) {
                return true;
            }
        } catch (Exception e) {
            log.debug("GPU NVIDIA não detectada: {}", e.getMessage());
        }

        // Tenta AMD
        try {
            Process process = Runtime.getRuntime().exec("rocm-smi");
            int exitCode = process.waitFor();
            if (exitCode == 0) {
                return true;
            }
        } catch (Exception e) {
            log.debug("GPU AMD não detectada: {}", e.getMessage());
        }

        return false;
    }

    /**
     * Retorna o nome/modelo da GPU NVIDIA (se disponível).
     * Executa 'nvidia-smi --query-gpu=name --format=csv,noheader'
     * 
     * @return nome da GPU, ou null se não conseguir detectar
     */
    public String getGPUName() {
        try {
            Process process = Runtime.getRuntime().exec(
                    "nvidia-smi --query-gpu=name --format=csv,noheader");
            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getInputStream()));
            String gpuName = reader.readLine();
            reader.close();
            return gpuName != null ? gpuName.trim() : null;
        } catch (Exception e) {
            log.debug("Não foi possível obter nome da GPU: {}", e.getMessage());
            return null;
        }
    }

    /**
     * Retorna o nome do sistema operacional.
     * 
     * @return nome do OS (ex: "Linux 6.5.0", "Windows 11")
     */
    public String getOperatingSystem() {
        try {
            OperatingSystem os = systemInfo.getOperatingSystem();
            return os.getFamily() + " " + os.getVersionInfo().getVersion();
        } catch (Exception e) {
            log.error("Erro ao detectar OS", e);
            // Fallback para propriedade do Java
            return System.getProperty("os.name");
        }
    }

    /**
     * Retorna a arquitetura do sistema.
     * 
     * @return arquitetura (ex: "amd64", "arm64")
     */
    public String getArchitecture() {
        return System.getProperty("os.arch");
    }

    /**
     * Calcula o uso atual de CPU em porcentagem.
     * Faz duas medições com 1 segundo de intervalo para calcular a diferença.
     * 
     * @return uso de CPU em porcentagem (0-100), ou null se erro
     */
    public Double getCurrentCpuUsage() {
        try {
            CentralProcessor processor = systemInfo.getHardware().getProcessor();

            // Primeira medição
            long[] prevTicks = processor.getSystemCpuLoadTicks();

            // Aguarda 1 segundo
            Thread.sleep(1000);

            // Segunda medição
            long[] ticks = processor.getSystemCpuLoadTicks();

            // Calcula diferença de cada tipo de tick
            long user = ticks[CentralProcessor.TickType.USER.getIndex()] -
                    prevTicks[CentralProcessor.TickType.USER.getIndex()];
            long nice = ticks[CentralProcessor.TickType.NICE.getIndex()] -
                    prevTicks[CentralProcessor.TickType.NICE.getIndex()];
            long sys = ticks[CentralProcessor.TickType.SYSTEM.getIndex()] -
                    prevTicks[CentralProcessor.TickType.SYSTEM.getIndex()];
            long idle = ticks[CentralProcessor.TickType.IDLE.getIndex()] -
                    prevTicks[CentralProcessor.TickType.IDLE.getIndex()];
            long iowait = ticks[CentralProcessor.TickType.IOWAIT.getIndex()] -
                    prevTicks[CentralProcessor.TickType.IOWAIT.getIndex()];
            long irq = ticks[CentralProcessor.TickType.IRQ.getIndex()] -
                    prevTicks[CentralProcessor.TickType.IRQ.getIndex()];
            long softirq = ticks[CentralProcessor.TickType.SOFTIRQ.getIndex()] -
                    prevTicks[CentralProcessor.TickType.SOFTIRQ.getIndex()];

            long totalCpu = user + nice + sys + idle + iowait + irq + softirq;

            // Calcula porcentagem (tempo não-idle)
            return totalCpu > 0 ? (100.0 * (totalCpu - idle) / totalCpu) : 0.0;

        } catch (Exception e) {
            log.error("Erro ao calcular uso de CPU", e);
            return null;
        }
    }

    /**
     * Calcula o uso atual de RAM em porcentagem.
     * 
     * @return uso de RAM em porcentagem (0-100), ou null se erro
     */
    public Double getCurrentRamUsage() {
        try {
            GlobalMemory memory = systemInfo.getHardware().getMemory();
            long total = memory.getTotal();
            long available = memory.getAvailable();
            long used = total - available;
            return (100.0 * used) / total;
        } catch (Exception e) {
            log.error("Erro ao calcular uso de RAM", e);
            return null;
        }
    }

    /**
     * Retorna o espaço total em disco em GB.
     * Soma todos os filesystems montados.
     * 
     * @return espaço total em GB, ou null se erro
     */
    public Long getDiskSpaceGB() {
        try {
            var fileStores = systemInfo.getOperatingSystem().getFileSystem().getFileStores();
            long totalSpace = 0;
            for (var fs : fileStores) {
                totalSpace += fs.getTotalSpace();
            }
            return totalSpace / (1024L * 1024L * 1024L);
        } catch (Exception e) {
            log.error("Erro ao detectar espaço em disco", e);
            return null;
        }
    }
}