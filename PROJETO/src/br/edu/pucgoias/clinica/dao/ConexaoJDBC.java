package br.edu.pucgoias.clinica.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Classe responsavel pela conexao JDBC com o banco de dados clinica_veterinaria.
 * Conecta no MySQL (padrao), PostgreSQL ou banco local H2 caso nao haja servidor ativo.
 */
public class ConexaoJDBC {

    public static final String BANCO = "clinica_veterinaria";
    public static final String USUARIO_MYSQL = "root";
    public static final String SENHA_MYSQL = "";

    private static boolean inicializado = false;
    private static boolean usandoPostgres = false;

    private ConexaoJDBC() {
    }

    public static Connection getConexao() throws SQLException {
        Connection conn = abrirConexao();
        if (!inicializado) {
            criarTabelasEPopular(conn);
            inicializado = true;
        }
        return conn;
    }

    public static void inicializarBanco() throws SQLException {
        try (Connection conn = getConexao()) {
            // Garante criacao das 3 tabelas e carga inicial de testes
        }
    }

    private static Connection abrirConexao() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            String url = "jdbc:mysql://localhost:3306/" + BANCO + "?useSSL=false&allowPublicKeyRetrieval=true&connectTimeout=1500";
            usandoPostgres = false;
            return DriverManager.getConnection(url, USUARIO_MYSQL, SENHA_MYSQL);
        } catch (Exception eMySql) {
            try {
                Class.forName("org.postgresql.Driver");
                String urlPg = "jdbc:postgresql://localhost:5432/" + BANCO + "?connectTimeout=2";
                usandoPostgres = true;
                return DriverManager.getConnection(urlPg, "postgres", "postgres");
            } catch (Exception ePg) {
                try {
                    Class.forName("org.h2.Driver");
                    usandoPostgres = false;
                    return DriverManager.getConnection(
                            "jdbc:h2:./banco_local_" + BANCO + ";MODE=MySQL;DATABASE_TO_LOWER=TRUE", "sa", "");
                } catch (ClassNotFoundException e) {
                    throw new SQLException("Nenhum driver JDBC disponivel.", e);
                }
            }
        }
    }

    private static void criarTabelasEPopular(Connection conn) throws SQLException {
        String idCol = usandoPostgres ? "id SERIAL PRIMARY KEY" : "id INT NOT NULL AUTO_INCREMENT PRIMARY KEY";
        try (Statement st = conn.createStatement()) {
            st.executeUpdate("CREATE TABLE IF NOT EXISTS usuario ("
                    + idCol + ", nome VARCHAR(100) NOT NULL, login VARCHAR(50) NOT NULL UNIQUE, senha VARCHAR(60) NOT NULL)");
            st.executeUpdate("CREATE TABLE IF NOT EXISTS tutor ("
                    + idCol + ", nome VARCHAR(100) NOT NULL, cpf VARCHAR(14) NOT NULL UNIQUE, telefone VARCHAR(20) NOT NULL)");
            st.executeUpdate("CREATE TABLE IF NOT EXISTS animal ("
                    + idCol + ", nome VARCHAR(80) NOT NULL, especie VARCHAR(40) NOT NULL, servico VARCHAR(80) NOT NULL, "
                    + "peso DECIMAL(6,2) NOT NULL, id_tutor INT NOT NULL, "
                    + "UNIQUE (nome, id_tutor), FOREIGN KEY (id_tutor) REFERENCES tutor(id))");

            if (estaVazia(st, "usuario")) {
                st.executeUpdate("INSERT INTO usuario (nome, login, senha) VALUES ('Administrador', 'admin', '1234')");
                st.executeUpdate("INSERT INTO usuario (nome, login, senha) VALUES ('Mariana Costa', 'atendente', '1234')");
            }
            if (estaVazia(st, "tutor")) {
                st.executeUpdate("INSERT INTO tutor (nome, cpf, telefone) VALUES ('Carlos Eduardo Mendes', '12345678900', '62991234567')");
                st.executeUpdate("INSERT INTO tutor (nome, cpf, telefone) VALUES ('Fernanda Oliveira Lima', '23456789011', '62998765432')");
                st.executeUpdate("INSERT INTO tutor (nome, cpf, telefone) VALUES ('Joao Pedro Ferreira', '34567890122', '62984123390')");
            }
            if (estaVazia(st, "animal")) {
                st.executeUpdate("INSERT INTO animal (nome, especie, servico, peso, id_tutor) VALUES ('Thor', 'Canino', 'Banho e Tosa', 28.50, 1)");
                st.executeUpdate("INSERT INTO animal (nome, especie, servico, peso, id_tutor) VALUES ('Luna', 'Felino', 'Consulta Veterinaria', 4.20, 2)");
                st.executeUpdate("INSERT INTO animal (nome, especie, servico, peso, id_tutor) VALUES ('Bob', 'Canino', 'Vacinacao', 7.80, 3)");
                st.executeUpdate("INSERT INTO animal (nome, especie, servico, peso, id_tutor) VALUES ('Rex', 'Canino', 'Consulta Veterinaria', 34.00, 1)");
            }
        }
    }

    private static boolean estaVazia(Statement st, String tabela) throws SQLException {
        try (ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM " + tabela)) {
            return rs.next() && rs.getInt(1) == 0;
        }
    }
}
