-- ============================================================================
-- LogiTrack - Script de Criação, Funções Analíticas e Carga Inicial
-- Compatível com PostgreSQL 15+ / Neon.tech
-- ============================================================================

SET client_encoding = 'UTF8';
SET standard_conforming_strings = on;

DROP TABLE IF EXISTS manutencoes CASCADE;
DROP TABLE IF EXISTS viagens CASCADE;
DROP TABLE IF EXISTS veiculos CASCADE;
DROP TABLE IF EXISTS usuarios CASCADE;

-- ============================================================================
-- 1. TABELAS E RESTRIÇÕES
-- ============================================================================

CREATE TABLE usuarios (
    id SERIAL PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    senha VARCHAR(255) NOT NULL,
    cargo VARCHAR(30) NOT NULL DEFAULT 'OPERADOR' CHECK (cargo IN ('ADMIN', 'OPERADOR')),
    criado_em TIMESTAMP WITHOUT TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE veiculos (
    id SERIAL PRIMARY KEY,
    placa VARCHAR(10) NOT NULL UNIQUE,
    modelo VARCHAR(50) NOT NULL,
    tipo VARCHAR(20) NOT NULL CHECK (tipo IN ('LEVE', 'PESADO')),
    ano INTEGER
);

CREATE TABLE viagens (
    id SERIAL PRIMARY KEY,
    veiculo_id INTEGER NOT NULL REFERENCES veiculos(id) ON DELETE CASCADE,
    data_saida TIMESTAMP WITHOUT TIME ZONE NOT NULL,
    data_chegada TIMESTAMP WITHOUT TIME ZONE,
    origem VARCHAR(100),
    destino VARCHAR(100),
    km_percorrida NUMERIC(10, 2)
);

CREATE TABLE manutencoes (
    id SERIAL PRIMARY KEY,
    veiculo_id INTEGER NOT NULL REFERENCES veiculos(id) ON DELETE CASCADE,
    usuario_id INTEGER REFERENCES usuarios(id) ON DELETE SET NULL,
    data_inicio DATE NOT NULL,
    data_finalizacao DATE,
    tipo_servico VARCHAR(100) NOT NULL,
    custo_estimado NUMERIC(10, 2) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDENTE' CHECK (status IN ('PENDENTE', 'EM_REALIZACAO', 'CONCLUIDA'))
);

-- ============================================================================
-- 2. FUNÇÕES ANALÍTICAS DO DASHBOARD
-- ============================================================================

CREATE OR REPLACE FUNCTION fn_total_km(p_veiculo_id INTEGER DEFAULT NULL)
RETURNS NUMERIC
LANGUAGE sql
AS $$
    SELECT COALESCE(SUM(km_percorrida), 0.00)
    FROM viagens
    WHERE p_veiculo_id IS NULL OR veiculo_id = p_veiculo_id;
$$;

CREATE OR REPLACE FUNCTION fn_volume_por_categoria()
RETURNS TABLE(tipo VARCHAR, total_viagens BIGINT)
LANGUAGE sql
AS $$
    SELECT v.tipo, COUNT(vg.id) AS total_viagens
    FROM veiculos v
    LEFT JOIN viagens vg ON v.id = vg.veiculo_id
    GROUP BY v.tipo
    ORDER BY v.tipo ASC;
$$;

CREATE OR REPLACE FUNCTION fn_cronograma_manutencao()
RETURNS TABLE(
    id INTEGER,
    veiculo_id INTEGER,
    placa VARCHAR,
    modelo VARCHAR,
    data_inicio DATE,
    data_finalizacao DATE,
    tipo_servico VARCHAR,
    custo_estimado NUMERIC,
    status VARCHAR
)
LANGUAGE sql
AS $$
    SELECT m.id, v.id, v.placa, v.modelo, m.data_inicio, m.data_finalizacao,
           m.tipo_servico, m.custo_estimado, m.status
    FROM manutencoes m
    INNER JOIN veiculos v ON m.veiculo_id = v.id
    WHERE m.status <> 'CONCLUIDA'
    ORDER BY m.data_inicio ASC
    LIMIT 5;
$$;

CREATE OR REPLACE FUNCTION fn_ranking_utilizacao()
RETURNS TABLE(
    veiculo_id INTEGER,
    placa VARCHAR,
    modelo VARCHAR,
    tipo VARCHAR,
    km_acumulada NUMERIC
)
LANGUAGE sql
AS $$
    SELECT v.id, v.placa, v.modelo, v.tipo, COALESCE(SUM(vg.km_percorrida), 0.00) AS km_acumulada
    FROM veiculos v
    LEFT JOIN viagens vg ON v.id = vg.veiculo_id
    GROUP BY v.id, v.placa, v.modelo, v.tipo
    ORDER BY km_acumulada DESC, v.placa ASC;
$$;

CREATE OR REPLACE FUNCTION fn_projecao_financeira_mes_atual()
RETURNS NUMERIC
LANGUAGE sql
AS $$
    SELECT COALESCE(SUM(custo_estimado), 0.00)
    FROM manutencoes
    WHERE EXTRACT(MONTH FROM data_inicio) = EXTRACT(MONTH FROM CURRENT_DATE)
      AND EXTRACT(YEAR FROM data_inicio) = EXTRACT(YEAR FROM CURRENT_DATE);
$$;

-- ============================================================================
-- 3. DADOS INICIAIS (SEED)
-- ============================================================================

-- Conta Admin padrão (Senha: Admin@123)
INSERT INTO usuarios (id, nome, email, senha, cargo, criado_em) VALUES
(1, 'Administrador', 'admin@logitrack.com', '$argon2id$v=19$m=16384,t=2,p=1$BZo/X/zHQ0vkd8+dWuwAhQ$NLUjzEEDBsZMYvM49AwzKGyx+G9fURXoSqyAb24VCTU', 'ADMIN', '2026-12-15 22:23:52.427597');

INSERT INTO veiculos (id, placa, modelo, tipo, ano) VALUES
(1, 'ABC-1234', 'Fiorino', 'LEVE', 2022),
(2, 'XYZ-9876', 'Volvo FH', 'PESADO', 2021),
(3, 'KJG-1122', 'Mercedes Sprinter', 'LEVE', 2020),
(4, 'LMN-4455', 'Scania R500', 'PESADO', 2023);

INSERT INTO viagens (id, veiculo_id, data_saida, data_chegada, origem, destino, km_percorrida) VALUES
(1, 1, '2024-05-01 08:00:00', '2024-05-01 18:00:00', 'São Paulo', 'Rio de Janeiro', 435.00),
(2, 1, '2024-05-05 09:00:00', '2024-05-05 12:00:00', 'Rio de Janeiro', 'Niterói', 20.50),
(3, 2, '2024-05-02 05:00:00', '2024-05-03 20:00:00', 'Curitiba', 'Belo Horizonte', 1000.00);

INSERT INTO manutencoes (id, veiculo_id, usuario_id, data_inicio, data_finalizacao, tipo_servico, custo_estimado, status) VALUES
(1, 1, NULL, '2024-06-10', '2024-06-11', 'Troca de Óleo', 350.00, 'PENDENTE'),
(2, 2, NULL, '2024-06-15', '2024-06-17', 'Revisão de Freios', 1500.00, 'PENDENTE'),
(3, 3, NULL, '2024-05-20', '2024-05-20', 'Troca de Pneus', 2200.00, 'CONCLUIDA'),
(4, 4, NULL, '2026-12-13', '2026-12-15', 'Revisão do Motor', 3200.00, 'PENDENTE'),
(5, 1, NULL, '2026-12-11', '2026-12-12', 'Alinhamento e Balanceamento', 280.00, 'EM_REALIZACAO');

-- Sincronização das sequences após inserção explícita de IDs
SELECT setval('usuarios_id_seq', (SELECT COALESCE(MAX(id), 1) FROM usuarios));
SELECT setval('veiculos_id_seq', (SELECT COALESCE(MAX(id), 1) FROM veiculos));
SELECT setval('viagens_id_seq', (SELECT COALESCE(MAX(id), 1) FROM viagens));
SELECT setval('manutencoes_id_seq', (SELECT COALESCE(MAX(id), 1) FROM manutencoes));