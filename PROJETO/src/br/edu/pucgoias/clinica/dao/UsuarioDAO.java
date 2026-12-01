package br.edu.pucgoias.clinica.dao;

import br.edu.pucgoias.clinica.model.Usuario;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Classe DAO para autenticacao e operacoes CRUD de Usuario via JDBC.
 * Verifica duplicidade de login e executa pesquisas por nome.
 */
public class UsuarioDAO {

    public Usuario autenticar(String login, String senha) throws SQLException {
        String sql = "SELECT id, nome, login, senha FROM usuario WHERE login = ? AND senha = ?";
        try (Connection conn = ConexaoJDBC.getConexao();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, login);
            ps.setString(2, senha);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Usuario(rs.getInt("id"), rs.getString("nome"),
                            rs.getString("login"), rs.getString("senha"));
                }
            }
        }
        return null;
    }

    public boolean existeLoginDuplicado(String login, int idIgnorar) throws SQLException {
        String sql = "SELECT COUNT(*) FROM usuario WHERE LOWER(login) = LOWER(?) AND id <> ?";
        try (Connection conn = ConexaoJDBC.getConexao();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, login.trim());
            ps.setInt(2, idIgnorar);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    public boolean inserir(Usuario usuario) throws SQLException {
        String sql = "INSERT INTO usuario (nome, login, senha) VALUES (?, ?, ?)";
        try (Connection conn = ConexaoJDBC.getConexao();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, usuario.getNome());
            ps.setString(2, usuario.getLogin());
            ps.setString(3, usuario.getSenha());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean alterar(Usuario usuario) throws SQLException {
        String sql = "UPDATE usuario SET nome = ?, login = ?, senha = ? WHERE id = ?";
        try (Connection conn = ConexaoJDBC.getConexao();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, usuario.getNome());
            ps.setString(2, usuario.getLogin());
            ps.setString(3, usuario.getSenha());
            ps.setInt(4, usuario.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean excluir(int id) throws SQLException {
        String sql = "DELETE FROM usuario WHERE id = ?";
        try (Connection conn = ConexaoJDBC.getConexao();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    public Usuario buscarPorId(int id) throws SQLException {
        String sql = "SELECT id, nome, login, senha FROM usuario WHERE id = ?";
        try (Connection conn = ConexaoJDBC.getConexao();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Usuario(rs.getInt("id"), rs.getString("nome"),
                            rs.getString("login"), rs.getString("senha"));
                }
            }
        }
        return null;
    }

    public List<Usuario> pesquisarPorNome(String termo) throws SQLException {
        String texto = termo == null ? "" : termo.trim();
        String sql = "SELECT id, nome, login, senha FROM usuario "
                + "WHERE LOWER(nome) LIKE LOWER(?) ORDER BY id ASC";
        List<Usuario> lista = new ArrayList<Usuario>();
        try (Connection conn = ConexaoJDBC.getConexao();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "%" + texto + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(new Usuario(rs.getInt("id"), rs.getString("nome"),
                            rs.getString("login"), rs.getString("senha")));
                }
            }
        }
        return lista;
    }
}
