-- =================================================================
-- Script de inicialização dos bancos de dados
-- =================================================================
-- Este script é executado automaticamente pelo PostgreSQL quando
-- o container sobe pela primeira vez.
--
-- Cria um banco de dados para cada microserviço do ETMG.
-- Cada serviço tem seu próprio banco isolado (padrão de microserviços).
-- =================================================================

-- Usuário e senha padrão para desenvolvimento
-- Em produção, usar credenciais diferentes para cada banco
-- Usuário: postgres
-- Senha: postgres

-- =================================================================
-- BANCOS DE DADOS DOS MICROSERVIÇOS
-- =================================================================

-- Environment Awareness Service
CREATE DATABASE environment_db
    WITH 
    OWNER = postgres
    ENCODING = 'UTF8'
    LC_COLLATE = 'en_US.utf8'
    LC_CTYPE = 'en_US.utf8'
    TABLESPACE = pg_default
    CONNECTION LIMIT = -1;

COMMENT ON DATABASE environment_db IS 'Banco do Environment Awareness Service - detecta capacidades do sistema';

-- Brain Service
CREATE DATABASE brain_db
    WITH 
    OWNER = postgres
    ENCODING = 'UTF8'
    LC_COLLATE = 'en_US.utf8'
    LC_CTYPE = 'en_US.utf8'
    TABLESPACE = pg_default
    CONNECTION LIMIT = -1;

COMMENT ON DATABASE brain_db IS 'Banco do Brain Service - orquestração e decisões';

-- User Service
CREATE DATABASE users_db
    WITH 
    OWNER = postgres
    ENCODING = 'UTF8'
    LC_COLLATE = 'en_US.utf8'
    LC_CTYPE = 'en_US.utf8'
    TABLESPACE = pg_default
    CONNECTION LIMIT = -1;

COMMENT ON DATABASE users_db IS 'Banco do User Service - usuários e autenticação';

-- Search Service
CREATE DATABASE search_db
    WITH 
    OWNER = postgres
    ENCODING = 'UTF8'
    LC_COLLATE = 'en_US.utf8'
    LC_CTYPE = 'en_US.utf8'
    TABLESPACE = pg_default
    CONNECTION LIMIT = -1;

COMMENT ON DATABASE search_db IS 'Banco do Search Service - metadados de busca';

-- Content Service
CREATE DATABASE content_db
    WITH 
    OWNER = postgres
    ENCODING = 'UTF8'
    LC_COLLATE = 'en_US.utf8'
    LC_CTYPE = 'en_US.utf8'
    TABLESPACE = pg_default
    CONNECTION LIMIT = -1;

COMMENT ON DATABASE content_db IS 'Banco do Content Service - geração de conteúdo';

-- Audio Service
CREATE DATABASE audio_db
    WITH 
    OWNER = postgres
    ENCODING = 'UTF8'
    LC_COLLATE = 'en_US.utf8'
    LC_CTYPE = 'en_US.utf8'
    TABLESPACE = pg_default
    CONNECTION LIMIT = -1;

COMMENT ON DATABASE audio_db IS 'Banco do Audio Service - metadados de áudio';

-- Feedback Service
CREATE DATABASE feedback_db
    WITH 
    OWNER = postgres
    ENCODING = 'UTF8'
    LC_COLLATE = 'en_US.utf8'
    LC_CTYPE = 'en_US.utf8'
    TABLESPACE = pg_default
    CONNECTION LIMIT = -1;

COMMENT ON DATABASE feedback_db IS 'Banco do Feedback Service - avaliações dos usuários';

-- =================================================================
-- INFORMAÇÕES
-- =================================================================

-- Verificar bancos criados:
-- \l

-- Conectar em um banco:
-- \c environment_db

-- Ver tabelas de um banco:
-- \dt