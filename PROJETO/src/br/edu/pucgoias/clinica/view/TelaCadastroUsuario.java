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
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

/**
 * Janela de cadastro de Usuarios autorizados a acessar o sistema VetPet Manager.
 * Possui aba de cadastro CRUD e aba de pesquisa padrao com JTable.
 */
public class TelaCadastroUsuario extends JFrame {

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();
    private final JTabbedPane abas = new JTabbedPane();

    private final JTextField txtId = new JTextField();
    private final JTextField txtNome = new JTextField();
    private final JTextField txtLogin = new JTextField();
    private final JPasswordField txtSenha = new JPasswordField();

    private final JButton btnIncluir = new JButton(IdiomaUtil.getTexto("btn.incluir"));
    private final JButton btnAlterar = new JButton(IdiomaUtil.getTexto("btn.alterar"));
    private final JButton btnExcluir = new JButton(IdiomaUtil.getTexto("btn.excluir"));
    private final JButton btnLimpar = new JButton(IdiomaUtil.getTexto("btn.limpar"));

    private final JTextField txtPesquisa = new JTextField(18);
    private final JButton btnPesquisar = new JButton(IdiomaUtil.getTexto("btn.pesquisar"));
    private final JButton btnCarregar = new JButton(IdiomaUtil.getTexto("btn.carregar"));
    private final DefaultTableModel modelo = new DefaultTableModel(new Object[] {
        IdiomaUtil.getTexto("usuario.col.id"),
        IdiomaUtil.getTexto("usuario.col.nome"),
        IdiomaUtil.getTexto("usuario.col.login")
    }, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tabela = new JTable(modelo);

    public TelaCadastroUsuario() {
        setTitle(IdiomaUtil.getTexto("usuario.titulo"));
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(620, 390);
        setLocationRelativeTo(null);

        montarTela();
        configurarEventos();
        pesquisar();
    }

    private void montarTela() {
        // Aba 1: Cadastro
        JPanel abaCadastro = new JPanel(new BorderLayout(10, 10));
        JPanel form = new JPanel(new GridLayout(4, 2, 8, 10));
        form.setBorder(BorderFactory.createEmptyBorder(20, 25, 10, 25));
        txtId.setEditable(false);

        form.add(new JLabel(IdiomaUtil.getTexto("usuario.id")));
        form.add(txtId);
        form.add(new JLabel(IdiomaUtil.getTexto("usuario.nome")));
        form.add(txtNome);
        form.add(new JLabel(IdiomaUtil.getTexto("usuario.login")));
        form.add(txtLogin);
        form.add(new JLabel(IdiomaUtil.getTexto("usuario.senha")));
        form.add(txtSenha);

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 12));
        botoes.add(btnIncluir);
        botoes.add(btnAlterar);
        botoes.add(btnExcluir);
        botoes.add(btnLimpar);

        abaCadastro.add(form, BorderLayout.CENTER);
        abaCadastro.add(botoes, BorderLayout.SOUTH);

        // Aba 2: Pesquisa Padrao
        JPanel abaPesquisa = new JPanel(new BorderLayout(8, 8));
        abaPesquisa.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JPanel barraPesquisa = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        barraPesquisa.add(new JLabel(IdiomaUtil.getTexto("pesquisa.nome")));
        barraPesquisa.add(txtPesquisa);
        barraPesquisa.add(btnPesquisar);

        JPanel rodape = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        rodape.add(btnCarregar);

        abaPesquisa.add(barraPesquisa, BorderLayout.NORTH);
        abaPesquisa.add(new JScrollPane(tabela), BorderLayout.CENTER);
        abaPesquisa.add(rodape, BorderLayout.SOUTH);

        abas.addTab(IdiomaUtil.getTexto("aba.cadastro"), abaCadastro);
        abas.addTab(IdiomaUtil.getTexto("aba.pesquisa"), abaPesquisa);
        add(abas);
    }

    private void configurarEventos() {
        btnIncluir.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                incluir();
            }
        });
        btnAlterar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                alterar();
            }
        });
        btnExcluir.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                excluir();
            }
        });
        btnLimpar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                limpar();
            }
        });
        btnPesquisar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                pesquisar();
            }
        });
        btnCarregar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                carregarSelecionado();
            }
        });
    }

    private boolean validarCampos() {
        if (!ValidadorCampos.validarCampoVazio(this, txtNome, IdiomaUtil.getTexto("usuario.nome"))
                || !ValidadorCampos.validarCampoVazio(this, txtLogin, IdiomaUtil.getTexto("usuario.login"))) {
            return false;
        }
        String senha = new String(txtSenha.getPassword()).trim();
        if (senha.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    IdiomaUtil.getTexto("msg.campo.vazio") + " " + IdiomaUtil.getTexto("usuario.senha"),
                    IdiomaUtil.getTexto("msg.erro"), JOptionPane.ERROR_MESSAGE);
            txtSenha.requestFocus();
            return false;
        }
        return true;
    }

    private void incluir() {
        if (!validarCampos()) {
            return;
        }
        Usuario u = new Usuario(0, txtNome.getText().trim(), txtLogin.getText().trim(),
                new String(txtSenha.getPassword()).trim());
        try {
            if (usuarioDAO.existeLoginDuplicado(u.getLogin(), 0)) {
                JOptionPane.showMessageDialog(this, IdiomaUtil.getTexto("msg.duplicidade"),
                        IdiomaUtil.getTexto("msg.atencao"), JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (usuarioDAO.inserir(u)) {
                JOptionPane.showMessageDialog(this, IdiomaUtil.getTexto("msg.incluir.ok"));
                limpar();
                pesquisar();
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, IdiomaUtil.getTexto("msg.erro.banco") + " " + ex.getMessage(),
                    IdiomaUtil.getTexto("msg.erro"), JOptionPane.ERROR_MESSAGE);
        }
    }

    private void alterar() {
        if (txtId.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, IdiomaUtil.getTexto("msg.selecione.registro"));
            return;
        }
        if (!validarCampos()) {
            return;
        }
        int id = Integer.parseInt(txtId.getText().trim());
        Usuario u = new Usuario(id, txtNome.getText().trim(), txtLogin.getText().trim(),
                new String(txtSenha.getPassword()).trim());
        try {
            if (usuarioDAO.existeLoginDuplicado(u.getLogin(), id)) {
                JOptionPane.showMessageDialog(this, IdiomaUtil.getTexto("msg.duplicidade"),
                        IdiomaUtil.getTexto("msg.atencao"), JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (usuarioDAO.alterar(u)) {
                JOptionPane.showMessageDialog(this, IdiomaUtil.getTexto("msg.alterar.ok"));
                pesquisar();
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, IdiomaUtil.getTexto("msg.erro.banco") + " " + ex.getMessage(),
                    IdiomaUtil.getTexto("msg.erro"), JOptionPane.ERROR_MESSAGE);
        }
    }

    private void excluir() {
        if (txtId.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, IdiomaUtil.getTexto("msg.selecione.registro"));
            return;
        }
        int op = JOptionPane.showConfirmDialog(this, IdiomaUtil.getTexto("msg.confirmar.exclusao"),
                IdiomaUtil.getTexto("msg.confirmar"), JOptionPane.YES_NO_OPTION);
        if (op != JOptionPane.YES_OPTION) {
            return;
        }
        int id = Integer.parseInt(txtId.getText().trim());
        try {
            if (usuarioDAO.excluir(id)) {
                JOptionPane.showMessageDialog(this, IdiomaUtil.getTexto("msg.excluir.ok"));
                limpar();
                pesquisar();
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, IdiomaUtil.getTexto("msg.erro.banco") + " " + ex.getMessage(),
                    IdiomaUtil.getTexto("msg.erro"), JOptionPane.ERROR_MESSAGE);
        }
    }

    private void pesquisar() {
        try {
            List<Usuario> lista = usuarioDAO.pesquisarPorNome(txtPesquisa.getText());
            modelo.setRowCount(0);
            for (Usuario u : lista) {
                modelo.addRow(new Object[] {u.getId(), u.getNome(), u.getLogin()});
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, IdiomaUtil.getTexto("msg.erro.banco") + " " + ex.getMessage(),
                    IdiomaUtil.getTexto("msg.erro"), JOptionPane.ERROR_MESSAGE);
        }
    }

    private void carregarSelecionado() {
        int linha = tabela.getSelectedRow();
        if (linha < 0) {
            JOptionPane.showMessageDialog(this, IdiomaUtil.getTexto("msg.selecione.linha"));
            return;
        }
        int id = Integer.parseInt(modelo.getValueAt(linha, 0).toString());
        try {
            Usuario u = usuarioDAO.buscarPorId(id);
            if (u != null) {
                txtId.setText(String.valueOf(u.getId()));
                txtNome.setText(u.getNome());
                txtLogin.setText(u.getLogin());
                txtSenha.setText(u.getSenha());
                abas.setSelectedIndex(0);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, IdiomaUtil.getTexto("msg.erro.banco") + " " + ex.getMessage(),
                    IdiomaUtil.getTexto("msg.erro"), JOptionPane.ERROR_MESSAGE);
        }
    }

    private void limpar() {
        txtId.setText("");
        txtNome.setText("");
        txtLogin.setText("");
        txtSenha.setText("");
        txtNome.requestFocus();
    }
}
