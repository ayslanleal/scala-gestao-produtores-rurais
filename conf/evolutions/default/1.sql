# --- !Ups

CREATE TABLE produtores_rurais (
    id BIGSERIAL PRIMARY KEY,
    documento VARCHAR(18) UNIQUE NOT NULL,
    tipo_documento VARCHAR(4) NOT NULL,
    nome VARCHAR(255) NOT NULL,
    criado_em TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    atualizado_em TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE fazendas (
    id BIGSERIAL PRIMARY KEY,
    produtor_id BIGINT NOT NULL,
    nome VARCHAR(255) NOT NULL,
    cidade VARCHAR(100) NOT NULL,
    estado CHAR(2) NOT NULL,
    area_total DECIMAL(10,2) NOT NULL,
    area_agricultavel DECIMAL(10,2) NOT NULL,
    area_vegetacao DECIMAL(10,2) NOT NULL,
    criado_em TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    atualizado_em TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE safras (
    id BIGSERIAL PRIMARY KEY,
    nome VARCHAR(50) NOT NULL UNIQUE,
    ano_inicio INTEGER NOT NULL,
    ano_fim INTEGER NOT NULL,
    ativa BOOLEAN NOT NULL DEFAULT TRUE,
    criado_em TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE culturas_plantadas (
    id BIGSERIAL PRIMARY KEY,
    fazenda_id BIGINT NOT NULL,
    safra_id BIGINT NOT NULL,
    cultura VARCHAR(100) NOT NULL,
    area_plantada DECIMAL(10,2) NOT NULL,
    criado_em TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

ALTER TABLE fazendas ADD CONSTRAINT fk_fazenda_produtor FOREIGN KEY (produtor_id) REFERENCES produtores_rurais(id);
ALTER TABLE culturas_plantadas ADD CONSTRAINT fk_cultura_fazenda FOREIGN KEY (fazenda_id) REFERENCES fazendas(id);
ALTER TABLE culturas_plantadas ADD CONSTRAINT fk_cultura_safra FOREIGN KEY (safra_id) REFERENCES safras(id);

INSERT INTO produtores_rurais (documento, tipo_documento, nome) VALUES 
('12345678901', 'CPF', 'João Silva Santos'),
('98765432100', 'CPF', 'Maria Oliveira Lima'),
('12345678000195', 'CNPJ', 'Agropecuária Boa Vista Ltda'),
('98765432000123', 'CNPJ', 'Fazenda São José S.A.');

INSERT INTO fazendas (produtor_id, nome, cidade, estado, area_total, area_agricultavel, area_vegetacao) VALUES 
(1, 'Fazenda Santa Clara', 'Ribeirão Preto', 'SP', 500.00, 350.00, 150.00),
(1, 'Sítio Bela Vista', 'Campinas', 'SP', 120.50, 80.00, 40.50),
(2, 'Fazenda Esperança', 'Uberlândia', 'MG', 800.00, 600.00, 200.00),
(3, 'Propriedade Sul', 'Londrina', 'PR', 1200.00, 1000.00, 200.00),
(4, 'Fazenda Norte', 'Sorriso', 'MT', 2500.00, 2200.00, 300.00);

INSERT INTO safras (nome, ano_inicio, ano_fim, ativa) VALUES 
('Safra 2022', 2022, 2022, false),
('Safra 2023', 2023, 2023, false),
('Safra 2024', 2024, 2024, true),
('Safra 2025', 2025, 2025, true);

INSERT INTO culturas_plantadas (fazenda_id, safra_id, cultura, area_plantada) VALUES 
(1, 3, 'Soja', 200.00),
(1, 3, 'Milho', 150.00),
(2, 3, 'Café', 80.00),
(3, 3, 'Soja', 400.00),
(3, 3, 'Milho', 200.00),
(4, 3, 'Soja', 800.00),
(5, 3, 'Soja', 1500.00),
(5, 3, 'Milho', 700.00);

# --- !Downs
DROP TABLE IF EXISTS culturas_plantadas;
DROP TABLE IF EXISTS safras;
DROP TABLE IF EXISTS fazendas;
DROP TABLE IF EXISTS produtores_rurais;
