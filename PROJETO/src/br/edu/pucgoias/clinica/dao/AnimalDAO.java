package br.edu.pucgoias.clinica.dao;

import br.edu.pucgoias.clinica.model.Animal;
import br.edu.pucgoias.clinica.model.Tutor;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Classe DAO responsavel pelo CRUD JDBC da entidade intermediaria Animal.
 * Realiza INNER JOIN com Tutor, pesquisa complexa por filtro e listagem ordenada.
 */
public class AnimalDAO {

    private static final String SELECT_BASE =
            "SELECT a.id, a.nome, a.especie, a.servico, a.peso, "
            + "t.id AS tutor_id, t.nome AS tutor_nome, t.cpf AS tutor_cpf, t.telefone AS tutor_tel "
            + "FROM animal a INNER JOIN tutor t ON a.id_tutor = t.id ";

    public boolean existeAnimalDuplicado(String nome, int idTutor, int idIgnorar) throws SQLException {
        String sql = "SELECT COUNT(*) FROM animal WHERE LOWER(nome) = LOWER(?) AND id_tutor = ? AND id <> ?";
        try (Connection conn = ConexaoJDBC.getConexao();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nome.trim());
            ps.setInt(2, idTutor);
            ps.setInt(3, idIgnorar);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    public boolean inserir(Animal animal) throws SQLException {
        String sql = "INSERT INTO animal (nome, especie, servico, peso, id_tutor) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = ConexaoJDBC.getConexao();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, animal.getNome());
            ps.setString(2, animal.getEspecie());
            ps.setString(3, animal.getServico());
            ps.setDouble(4, animal.getPeso());
            ps.setInt(5, animal.getTutor().getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean alterar(Animal animal) throws SQLException {
        String sql = "UPDATE animal SET nome = ?, especie = ?, servico = ?, peso = ?, id_tutor = ? WHERE id = ?";
        try (Connection conn = ConexaoJDBC.getConexao();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, animal.getNome());
            ps.setString(2, animal.getEspecie());
            ps.setString(3, animal.getServico());
            ps.setDouble(4, animal.getPeso());
            ps.setInt(5, animal.getTutor().getId());
            ps.setInt(6, animal.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean excluir(int id) throws SQLException {
        String sql = "DELETE FROM animal WHERE id = ?";
        try (Connection conn = ConexaoJDBC.getConexao();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    public Animal buscarPorId(int id) throws SQLException {
        try (Connection conn = ConexaoJDBC.getConexao();
             PreparedStatement ps = conn.prepareStatement(SELECT_BASE + "WHERE a.id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearAnimal(rs);
                }
            }
        }
        return null;
    }

    public List<Animal> listarOrdenado(int opcaoOrdenacao) throws SQLException {
        String ordem = (opcaoOrdenacao == 1) ? "a.nome ASC" : "a.id ASC";
        List<Animal> lista = new ArrayList<Animal>();
        try (Connection conn = ConexaoJDBC.getConexao();
             PreparedStatement ps = conn.prepareStatement(SELECT_BASE + "ORDER BY " + ordem);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapearAnimal(rs));
            }
        }
        return lista;
    }

    public List<Animal> pesquisarComplexo(int opcaoFiltro, String termo) throws SQLException {
        List<Animal> lista = new ArrayList<Animal>();
        String texto = termo == null ? "" : termo.trim();

        if (opcaoFiltro == 0) {
            int codigo = Integer.parseInt(texto);
            try (Connection conn = ConexaoJDBC.getConexao();
                 PreparedStatement ps = conn.prepareStatement(SELECT_BASE + "WHERE a.id = ? ORDER BY a.id ASC")) {
                ps.setInt(1, codigo);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        lista.add(mapearAnimal(rs));
                    }
                }
            }
            return lista;
        }

        if (opcaoFiltro == 3 || texto.isEmpty()) {
            return listarOrdenado(0);
        }

        String coluna = (opcaoFiltro == 2) ? "a.servico" : "a.nome";
        try (Connection conn = ConexaoJDBC.getConexao();
             PreparedStatement ps = conn.prepareStatement(
                     SELECT_BASE + "WHERE LOWER(" + coluna + ") LIKE LOWER(?) ORDER BY a.id ASC")) {
            ps.setString(1, "%" + texto + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearAnimal(rs));
                }
            }
        }
        return lista;
    }

    private Animal mapearAnimal(ResultSet rs) throws SQLException {
        Tutor tutor = new Tutor(
                rs.getInt("tutor_id"),
                rs.getString("tutor_nome"),
                rs.getString("tutor_cpf"),
                rs.getString("tutor_tel")
        );
        return new Animal(
                rs.getInt("id"),
                rs.getString("nome"),
                rs.getString("especie"),
                rs.getString("servico"),
                rs.getDouble("peso"),
                tutor
        );
    }
}
