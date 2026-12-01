package br.edu.pucgoias.clinica.view;

import br.edu.pucgoias.clinica.dao.UsuarioDAO;
import br.edu.pucgoias.clinica.model.Usuario;
import br.edu.pucgoias.clinica.util.IdiomaUtil;
import br.edu.pucgoias.clinica.util.ValidadorCampos;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.SQLException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

/**
 * Janela inicial de Login do sistema VetPet Manager.
 * Valida usuario e senha no banco via UsuarioDAO e abre a janela de Menu Principal.
 */
public class TelaLogin extends JFrame {

    private final JTextField txtLogin = new JTextField("admin", 16);
    private final JPasswordField txtSenha = new JPasswordField("1234", 16);
    private final JButton btnEntrar = new JButton(IdiomaUtil.getTexto("login.entrar"));
    private final JButton btnSair = new JButton(IdiomaUtil.getTexto("login.sair"));
    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    public TelaLogin() {
        setTitle(IdiomaUtil.getTexto("login.titulo"));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(380, 220);
        setLocationRelativeTo(null);
        setResizable(false);

        montarTela();
        configurarAcoes();
    }

    private void montarTela() {
        setLayout(new BorderLayout(10, 10));

        JPanel painelCampos = new JPanel(new GridLayout(3, 2, 8, 8));
        painelCampos.setBorder(BorderFactory.createEmptyBorder(18, 22, 5, 22));
        painelCampos.add(new JLabel(IdiomaUtil.getTexto("login.usuario")));
        painelCampos.add(txtLogin);
        painelCampos.add(new JLabel(IdiomaUtil.getTexto("login.senha")));
        painelCampos.add(txtSenha);
        painelCampos.add(new JLabel(""));
        painelCampos.add(new JLabel(IdiomaUtil.getTexto("login.dica")));

        JPanel painelBotoes = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 10));
        painelBotoes.add(btnEntrar);
        painelBotoes.add(btnSair);

        add(painelCampos, BorderLayout.CENTER);
        add(painelBotoes, BorderLayout.SOUTH);
        getRootPane().setDefaultButton(btnEntrar);
    }

    private void configurarAcoes() {
        btnEntrar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                fazerLogin();
            }
        });
        btnSair.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                System.exit(0);
            }
        });
    }

    private void fazerLogin() {
        if (!ValidadorCampos.validarCampoVazio(this, txtLogin, IdiomaUtil.getTexto("login.usuario"))) {
            return;
        }
        String senha = new String(txtSenha.getPassword()).trim();
        if (senha.isEmpty()) {
            JOptionPane.showMessageDialog(this, IdiomaUtil.getTexto("login.erro"),
                    IdiomaUtil.getTexto("msg.erro"), JOptionPane.ERROR_MESSAGE);
            return;
        }
        try {
            Usuario usuario = usuarioDAO.autenticar(txtLogin.getText().trim(), senha);
            if (usuario == null) {
                JOptionPane.showMessageDialog(this, IdiomaUtil.getTexto("login.erro"),
                        IdiomaUtil.getTexto("msg.erro"), JOptionPane.ERROR_MESSAGE);
                txtSenha.setText("");
                return;
            }
            new TelaMenuPrincipal(usuario).setVisible(true);
            dispose();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, IdiomaUtil.getTexto("msg.erro.banco") + " " + ex.getMessage(),
                    IdiomaUtil.getTexto("msg.erro"), JOptionPane.ERROR_MESSAGE);
        }
    }
}
