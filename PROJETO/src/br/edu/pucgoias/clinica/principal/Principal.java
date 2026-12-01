package br.edu.pucgoias.clinica.principal;

import br.edu.pucgoias.clinica.dao.ConexaoJDBC;
import br.edu.pucgoias.clinica.view.TelaLogin;
import java.sql.SQLException;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Classe principal responsavel por iniciar o sistema VetPet Manager.
 * Configura o visual Swing, prepara a conexao JDBC e abre a janela de Login.
 */
public class Principal {

    public static void main(String[] args) {
        configurarVisual();
        inicializarBanco();
        abrirLogin();
    }

    private static void configurarVisual() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }
    }

    private static void inicializarBanco() {
        try {
            ConexaoJDBC.inicializarBanco();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null,
                    "Erro ao inicializar banco: " + e.getMessage(),
                    "VetPet Manager", JOptionPane.ERROR_MESSAGE);
        }
    }

    private static void abrirLogin() {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new TelaLogin().setVisible(true);
            }
        });
    }
}
