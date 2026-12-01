-- --------------------------------------------------------
-- Script SQL gerado no padrao HeidiSQL para MySQL / MariaDB
-- Sistema: Gestao de Clinica Veterinaria e Pet Shop (VetPet Manager)
-- Disciplina: Mini-Projeto de Software - PUC Goias
--
-- DADOS DE CONEXAO DO BANCO DE DADOS (DESTACADO PARA O PROFESSOR):
--   Banco de Dados : clinica_veterinaria
--   Servidor/Porta : localhost / 3306
--   Usuario MySQL  : root
--   Senha MySQL    : (vazia / "")
--
-- USUARIOS DE TESTE DO SISTEMA (LOGIN NA APLICACAO):
--   Login: admin      | Senha: 1234
--   Login: atendente  | Senha: 1234
-- --------------------------------------------------------

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET NAMES utf8mb4 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;

CREATE DATABASE IF NOT EXISTS `clinica_veterinaria`
  /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci */;
USE `clinica_veterinaria`;

-- --------------------------------------------------------
-- Estrutura da tabela: usuario
-- --------------------------------------------------------
CREATE TABLE IF NOT EXISTS `usuario` (
  `id` INT NOT NULL AUTO_INCREMENT,
  `nome` VARCHAR(100) NOT NULL,
  `login` VARCHAR(50) NOT NULL,
  `senha` VARCHAR(60) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_usuario_login` (`login`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO `usuario` (`id`, `nome`, `login`, `senha`) VALUES
  (1, 'Administrador', 'admin', '1234'),
  (2, 'Mariana Costa', 'atendente', '1234');

-- --------------------------------------------------------
-- Estrutura da tabela: tutor
-- --------------------------------------------------------
CREATE TABLE IF NOT EXISTS `tutor` (
  `id` INT NOT NULL AUTO_INCREMENT,
  `nome` VARCHAR(100) NOT NULL,
  `cpf` VARCHAR(14) NOT NULL,
  `telefone` VARCHAR(20) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_tutor_cpf` (`cpf`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO `tutor` (`id`, `nome`, `cpf`, `telefone`) VALUES
  (1, 'Carlos Eduardo Mendes', '12345678900', '62991234567'),
  (2, 'Fernanda Oliveira Lima', '23456789011', '62998765432'),
  (3, 'Joao Pedro Ferreira', '34567890122', '62984123390');

-- --------------------------------------------------------
-- Estrutura da tabela: animal
-- --------------------------------------------------------
CREATE TABLE IF NOT EXISTS `animal` (
  `id` INT NOT NULL AUTO_INCREMENT,
  `nome` VARCHAR(80) NOT NULL,
  `especie` VARCHAR(40) NOT NULL,
  `servico` VARCHAR(80) NOT NULL,
  `peso` DECIMAL(6,2) NOT NULL,
  `id_tutor` INT NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_animal_nome_tutor` (`nome`, `id_tutor`),
  KEY `fk_animal_tutor_idx` (`id_tutor`),
  CONSTRAINT `fk_animal_tutor` FOREIGN KEY (`id_tutor`) REFERENCES `tutor` (`id`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO `animal` (`id`, `nome`, `especie`, `servico`, `peso`, `id_tutor`) VALUES
  (1, 'Thor', 'Canino', 'Banho e Tosa', 28.50, 1),
  (2, 'Luna', 'Felino', 'Consulta Veterinaria', 4.20, 2),
  (3, 'Bob', 'Canino', 'Vacinacao', 7.80, 3),
  (4, 'Rex', 'Canino', 'Consulta Veterinaria', 34.00, 1);

/*!40101 SET SQL_MODE=IFNULL(@OLD_SQL_MODE, '') */;
/*!40014 SET FOREIGN_KEY_CHECKS=IFNULL(@OLD_FOREIGN_KEY_CHECKS, 1) */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
