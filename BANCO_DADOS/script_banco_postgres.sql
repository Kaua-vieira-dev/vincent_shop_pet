-- --------------------------------------------------------
-- Script SQL alternativo para PostgreSQL
-- Sistema: Gestao de Clinica Veterinaria e Pet Shop (VetPet Manager)
-- Disciplina: Mini-Projeto de Software - PUC Goias
--
-- DADOS DE CONEXAO DO BANCO DE DADOS (DESTACADO PARA O PROFESSOR):
--   Banco de Dados    : clinica_veterinaria
--   Servidor/Porta    : localhost / 5432
--   Usuario PostgreSQL: postgres
--   Senha PostgreSQL  : postgres
--
-- USUARIOS DE TESTE DO SISTEMA (LOGIN NA APLICACAO):
--   Login: admin      | Senha: 1234
--   Login: atendente  | Senha: 1234
-- --------------------------------------------------------

-- Caso ainda nao tenha criado o banco, execute primeiro:
-- CREATE DATABASE clinica_veterinaria WITH ENCODING 'UTF8';

CREATE TABLE IF NOT EXISTS usuario (
    id SERIAL PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    login VARCHAR(50) NOT NULL UNIQUE,
    senha VARCHAR(60) NOT NULL
);

INSERT INTO usuario (id, nome, login, senha) VALUES
    (1, 'Administrador', 'admin', '1234'),
    (2, 'Mariana Costa', 'atendente', '1234')
ON CONFLICT (login) DO NOTHING;

CREATE TABLE IF NOT EXISTS tutor (
    id SERIAL PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    cpf VARCHAR(14) NOT NULL UNIQUE,
    telefone VARCHAR(20) NOT NULL
);

INSERT INTO tutor (id, nome, cpf, telefone) VALUES
    (1, 'Carlos Eduardo Mendes', '12345678900', '62991234567'),
    (2, 'Fernanda Oliveira Lima', '23456789011', '62998765432'),
    (3, 'Joao Pedro Ferreira', '34567890122', '62984123390')
ON CONFLICT (cpf) DO NOTHING;

CREATE TABLE IF NOT EXISTS animal (
    id SERIAL PRIMARY KEY,
    nome VARCHAR(80) NOT NULL,
    especie VARCHAR(40) NOT NULL,
    servico VARCHAR(80) NOT NULL,
    peso NUMERIC(6,2) NOT NULL,
    id_tutor INTEGER NOT NULL REFERENCES tutor(id) ON DELETE RESTRICT ON UPDATE CASCADE,
    UNIQUE (nome, id_tutor)
);

INSERT INTO animal (id, nome, especie, servico, peso, id_tutor) VALUES
    (1, 'Thor', 'Canino', 'Banho e Tosa', 28.50, 1),
    (2, 'Luna', 'Felino', 'Consulta Veterinaria', 4.20, 2),
    (3, 'Bob', 'Canino', 'Vacinacao', 7.80, 3),
    (4, 'Rex', 'Canino', 'Consulta Veterinaria', 34.00, 1)
ON CONFLICT (nome, id_tutor) DO NOTHING;

SELECT setval(pg_get_serial_sequence('usuario', 'id'), COALESCE((SELECT MAX(id) FROM usuario), 1));
SELECT setval(pg_get_serial_sequence('tutor', 'id'), COALESCE((SELECT MAX(id) FROM tutor), 1));
SELECT setval(pg_get_serial_sequence('animal', 'id'), COALESCE((SELECT MAX(id) FROM animal), 1));
