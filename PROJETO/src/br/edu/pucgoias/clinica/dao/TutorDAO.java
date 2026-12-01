package br.edu.pucgoias.clinica.dao;

import br.edu.pucgoias.clinica.model.Tutor;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Classe DAO responsavel pelas operacoes CRUD e consultas JDBC de Tutor.
 * Controla duplicidade de CPF, vinculos com animais e ordenacao da listagem.
 */
public class TutorDAO {

    public boolean existeCpfDuplicado(String cpf, int idIgnorar) throws SQLException {
        String sql = "SELECT COUNT(*) FROM tutor WHERE cpf = ? AND id <> ?";
        try (Connection conn = ConexaoJDBC.getConexao();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, cpf.trim());
            ps.setInt(2, idIgnorar);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    public boolean possuiAnimaisVinculados(int idTutor) throws SQLException {
        String sql = "SELECT COUNT(*) FROM animal WHERE id_tutor = ?";
        try (Connection conn = ConexaoJDBC.getConexao();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idTutor);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    public boolean inserir(Tutor tutor) throws SQLException {
        String sql = "INSERT INTO tutor (nome, cpf, telefone) VALUES (?, ?, ?)";
        try (Connection conn = ConexaoJDBC.getConexao();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tutor.getNome());
            ps.setString(2, tutor.getCpf());
            ps.setString(3, tutor.getTelefone());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean alterar(Tutor tutor) throws SQLException {
        String sql = "UPDATE tutor SET nome = ?, cpf = ?, telefone = ? WHERE id = ?";
        try (Connection conn = ConexaoJDBC.getConexao();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tutor.getNome());
            ps.setString(2, tutor.getCpf());
            ps.setString(3, tutor.getTelefone());
            ps.setInt(4, tutor.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean excluir(int id) throws SQLException {
        String sql = "DELETE FROM tutor WHERE id = ?";
        try (Connection conn = ConexaoJDBC.getConexao();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    public Tutor buscarPorId(int id) throws SQLException {
        String sql = "SELECT id, nome, cpf, telefone FROM tutor WHERE id = ?";
        try (Connection conn = ConexaoJDBC.getConexao();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Tutor(rs.getInt("id"), rs.getString("nome"),
                            rs.getString("cpf"), rs.getString("telefone"));
                }
            }
        }
        return null;
    }

    public List<Tutor> listarTodos() throws SQLException {
        return listarOrdenado(0);
    }

    public List<Tutor> listarOrdenado(int opcaoOrdenacao) throws SQLException {
        String ordem = (opcaoOrdenacao == 1) ? "nome ASC" : "id ASC";
        String sql = "SELECT id, nome, cpf, telefone FROM tutor ORDER BY " + ordem;
        List<Tutor> lista = new ArrayList<Tutor>();
        try (Connection conn = ConexaoJDBC.getConexao();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new Tutor(rs.getInt("id"), rs.getString("nome"),
                        rs.getString("cpf"), rs.getString("telefone")));
            }
        }
        return lista;
    }

    public List<Tutor> pesquisarPorNome(String termo) throws SQLException {
        String texto = termo == null ? "" : termo.trim();
        String sql = "SELECT id, nome, cpf, telefone FROM tutor "
                + "WHERE LOWER(nome) LIKE LOWER(?) ORDER BY id ASC";
        List<Tutor> lista = new ArrayList<Tutor>();
        try (Connection conn = ConexaoJDBC.getConexao();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "%" + texto + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(new Tutor(rs.getInt("id"), rs.getString("nome"),
                            rs.getString("cpf"), rs.getString("telefone")));
                }
            }
        }
        return lista;
    }
}
