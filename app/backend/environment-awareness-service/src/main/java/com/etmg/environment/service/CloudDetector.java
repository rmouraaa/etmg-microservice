package com.etmg.environment.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Paths;

/**
 * Service responsável por detectar o tipo de ambiente de execução.
 * 
 * Identifica se o serviço está rodando em:
 * - AWS (Amazon Web Services)
 * - GCP (Google Cloud Platform)
 * - Azure (Microsoft Azure)
 * - Container (Docker)
 * - Kubernetes
 * - Local (máquina física)
 * 
 * Usa endpoints de metadata específicos de cada provedor e
 * arquivos/variáveis de ambiente para fazer a detecção.
 */
@Service
public class CloudDetector {

    private static final Logger log = LoggerFactory.getLogger(CloudDetector.class);

    /**
     * Detecta o tipo de ambiente de execução.
     * 
     * Ordem de verificação:
     * 1. AWS (mais comum)
     * 2. GCP
     * 3. Azure
     * 4. Container Docker
     * 5. Local (padrão)
     * 
     * @return tipo de ambiente: "AWS", "GCP", "AZURE", "LOCAL_CONTAINER",
     *         "LOCAL_BARE_METAL"
     */
    public String detectEnvironmentType() {
        if (isAWS()) {
            log.info("Ambiente detectado: AWS");
            return "AWS";
        }
        if (isGCP()) {
            log.info("Ambiente detectado: GCP");
            return "GCP";
        }
        if (isAzure()) {
            log.info("Ambiente detectado: Azure");
            return "AZURE";
        }
        if (isContainer()) {
            log.info("Ambiente detectado: Container local");
            return "LOCAL_CONTAINER";
        }

        log.info("Ambiente detectado: Bare metal local");
        return "LOCAL_BARE_METAL";
    }

    /**
     * Verifica se está rodando na AWS.
     * 
     * Tenta acessar o endpoint de metadata da AWS:
     * http://169.254.169.254/latest/meta-data/
     * 
     * Este IP só funciona dentro de instâncias EC2 da AWS.
     * Usa timeout curto (1 segundo) para não travar se não estiver na AWS.
     * 
     * @return true se está na AWS, false caso contrário
     */
    private boolean isAWS() {
        try {
            URL url = new URL("http://169.254.169.254/latest/meta-data/");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setConnectTimeout(1000); // 1 segundo timeout
            conn.setReadTimeout(1000);
            int responseCode = conn.getResponseCode();
            conn.disconnect();
            return responseCode == 200;
        } catch (IOException e) {
            log.debug("Não está na AWS: {}", e.getMessage());
            return false;
        }
    }

    /**
     * Verifica se está rodando no GCP.
     * 
     * Tenta acessar o endpoint de metadata do GCP:
     * http://metadata.google.internal/computeMetadata/v1/
     * 
     * GCP requer o header "Metadata-Flavor: Google" para segurança.
     * 
     * @return true se está no GCP, false caso contrário
     */
    private boolean isGCP() {
        try {
            URL url = new URL("http://metadata.google.internal/computeMetadata/v1/");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestProperty("Metadata-Flavor", "Google"); // Header obrigatório
            conn.setConnectTimeout(1000);
            conn.setReadTimeout(1000);
            int responseCode = conn.getResponseCode();
            conn.disconnect();
            return responseCode == 200;
        } catch (IOException e) {
            log.debug("Não está no GCP: {}", e.getMessage());
            return false;
        }
    }

    /**
     * Verifica se está rodando no Azure.
     * 
     * Tenta acessar o endpoint de metadata do Azure:
     * http://169.254.169.254/metadata/instance?api-version=2021-02-01
     * 
     * Azure requer o header "Metadata: true" para segurança.
     * 
     * @return true se está no Azure, false caso contrário
     */
    private boolean isAzure() {
        try {
            URL url = new URL("http://169.254.169.254/metadata/instance?api-version=2021-02-01");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestProperty("Metadata", "true"); // Header obrigatório
            conn.setConnectTimeout(1000);
            conn.setReadTimeout(1000);
            int responseCode = conn.getResponseCode();
            conn.disconnect();
            return responseCode == 200;
        } catch (IOException e) {
            log.debug("Não está no Azure: {}", e.getMessage());
            return false;
        }
    }

    /**
     * Verifica se está rodando em um container Docker.
     * 
     * Duas formas de detectar:
     * 1. Existência do arquivo /.dockerenv (Docker cria automaticamente)
     * 2. Verificar /proc/1/cgroup (em containers, contém "docker")
     * 
     * @return true se está em container, false caso contrário
     */
    public boolean isContainer() {
        // Método 1: arquivo .dockerenv
        if (Files.exists(Paths.get("/.dockerenv"))) {
            log.debug("Container detectado via /.dockerenv");
            return true;
        }

        // Método 2: verificar cgroup
        try {
            if (Files.exists(Paths.get("/proc/1/cgroup"))) {
                String content = Files.readString(Paths.get("/proc/1/cgroup"));
                if (content.contains("docker")) {
                    log.debug("Container detectado via /proc/1/cgroup");
                    return true;
                }
            }
        } catch (IOException e) {
            log.debug("Erro ao ler /proc/1/cgroup: {}", e.getMessage());
        }

        return false;
    }

    /**
     * Verifica se está rodando em Kubernetes.
     * 
     * Kubernetes injeta automaticamente variáveis de ambiente específicas:
     * - KUBERNETES_SERVICE_HOST
     * - KUBERNETES_SERVICE_PORT
     * 
     * Se essas variáveis existem, está no Kubernetes.
     * 
     * @return true se está no Kubernetes, false caso contrário
     */
    public boolean isKubernetes() {
        String k8sHost = System.getenv("KUBERNETES_SERVICE_HOST");
        if (k8sHost != null) {
            log.debug("Kubernetes detectado via variável KUBERNETES_SERVICE_HOST");
            return true;
        }
        return false;
    }
}