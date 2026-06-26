-- ============================================================
-- SGC Retrato Brecho - Script de Criacao do Banco de Dados
-- Banco: MySQL 8+
-- ============================================================

CREATE DATABASE IF NOT EXISTS sgc_retrato_brecho
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE sgc_retrato_brecho;

-- ============================================================
-- Tabela: usuarios
-- ============================================================
DROP TABLE IF EXISTS itens_venda;
DROP TABLE IF EXISTS vendas;
DROP TABLE IF EXISTS produtos;
DROP TABLE IF EXISTS clientes;
DROP TABLE IF EXISTS usuarios;

CREATE TABLE usuarios (
    id              BIGINT          NOT NULL AUTO_INCREMENT,
    username        VARCHAR(50)     NOT NULL,
    senha           VARCHAR(100)    NOT NULL, -- BCrypt
    perfil          VARCHAR(20)     NOT NULL DEFAULT 'VENDEDOR',
    data_criacao    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    ultimo_acesso   DATETIME        NULL,
    token_sessao    VARCHAR(100)    NULL,
    token_expiracao DATETIME        NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_usuario_username UNIQUE (username)
) ENGINE=InnoDB;

-- ============================================================
-- Tabela: clientes
-- ============================================================
CREATE TABLE clientes (
    id            BIGINT          NOT NULL AUTO_INCREMENT,
    nome          VARCHAR(150)    NOT NULL,
    cpf            VARCHAR(14)     NOT NULL,
    email          VARCHAR(120)    NULL,
    telefone       VARCHAR(20)     NULL,
    endereco       VARCHAR(200)    NULL,
    data_cadastro  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT uk_cliente_cpf UNIQUE (cpf)
) ENGINE=InnoDB;

-- ============================================================
-- Tabela: produtos
-- ============================================================
CREATE TABLE produtos (
    id                  BIGINT          NOT NULL AUTO_INCREMENT,
    nome                VARCHAR(150)    NOT NULL,
    descricao           VARCHAR(500)    NULL,
    preco               DECIMAL(10,2)   NOT NULL,
    quantidade_estoque  INT             NOT NULL,
    estoque_minimo      INT             NOT NULL DEFAULT 5,
    categoria           VARCHAR(50)     NULL,
    tamanho             VARCHAR(50)     NULL,
    data_cadastro       DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id)
) ENGINE=InnoDB;

-- ============================================================
-- Tabela: vendas
-- ============================================================
CREATE TABLE vendas (
    id           BIGINT          NOT NULL AUTO_INCREMENT,
    data_venda   DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    cliente_id   BIGINT          NOT NULL,
    usuario_id   BIGINT          NOT NULL,
    valor_total  DECIMAL(12,2)   NOT NULL,
    status       VARCHAR(30)     NOT NULL DEFAULT 'CONCLUIDA',
    PRIMARY KEY (id),
    CONSTRAINT fk_venda_cliente FOREIGN KEY (cliente_id) REFERENCES clientes (id),
    CONSTRAINT fk_venda_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios (id)
) ENGINE=InnoDB;

-- ============================================================
-- Tabela: itens_venda
-- ============================================================
CREATE TABLE itens_venda (
    id              BIGINT          NOT NULL AUTO_INCREMENT,
    venda_id        BIGINT          NOT NULL,
    produto_id      BIGINT          NOT NULL,
    quantidade      INT             NOT NULL,
    preco_unitario  DECIMAL(10,2)   NOT NULL,
    subtotal        DECIMAL(12,2)   NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_itemvenda_venda   FOREIGN KEY (venda_id)   REFERENCES vendas   (id),
    CONSTRAINT fk_itemvenda_produto FOREIGN KEY (produto_id) REFERENCES produtos (id)
) ENGINE=InnoDB;

-- ============================================================
-- Dados de exemplo (opcional - o sistema ja popula automaticamente)
-- ============================================================
-- Usuario admin (senha: admin123 -> BCrypt abaixo)
-- $2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy
INSERT INTO usuarios (username, senha, perfil) VALUES
    ('admin',    '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'ADMIN'),
    ('vendedor', '$2a$10$3eu8a4uVKj3dn8mBkEQBye6VHLFQAKS9jWZ9b3V8aUKkS9jWZ9b3V', 'VENDEDOR');

INSERT INTO clientes (nome, cpf, email, telefone, endereco) VALUES
    ('Maria Silva',   '123.456.789-00', 'maria@email.com', '(11) 98765-4321', 'Rua das Flores, 100 - SP'),
    ('Joao Santos',   '987.654.321-00', 'joao@email.com',  '(21) 91234-5678', 'Av. Brasil, 200 - RJ'),
    ('Ana Pereira',   '456.789.123-00', 'ana@email.com',   '(31) 99876-5432', 'Rua A, 300 - MG');

INSERT INTO produtos (nome, descricao, preco, quantidade_estoque, estoque_minimo, categoria, tamanho) VALUES
    ('Camisa Floral Anos 80', 'Camisa vintage em otimo estado', 49.90, 12, 3, 'Camisa', 'M'),
    ('Calca Jeans Wide Leg',  'Calca jeans desbotada estilo retro', 89.90, 8, 2, 'Calca', 'G'),
    ('Vestido Boho',          'Vestido longo estilo boho', 119.90, 5, 2, 'Vestido', 'P'),
    ('Jaqueta de Couro',      'Jaqueta de couro sintetico vintage', 149.90, 3, 1, 'Jaqueta', 'M'),
    ('Saia Midi',             'Saia midi floral', 69.90, 10, 3, 'Saia', 'M'),
    ('Blusa de La',           'Blusa de la tricotada', 59.90, 6, 2, 'Blusa', 'G');
