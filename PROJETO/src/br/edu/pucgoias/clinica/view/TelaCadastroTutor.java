package br.edu.pucgoias.clinica.view;

import br.edu.pucgoias.clinica.dao.TutorDAO;
import br.edu.pucgoias.clinica.model.Tutor;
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
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

/**
 * Janela de cadastro basico de Tutores com suporte a dois idiomas (PT/EN).
 * Contem aba de cadastro CRUD com validacoes e aba de pesquisa padrao em tabela.
 */
public class TelaCadastroTutor extends JFrame {

    private final TutorDAO tutorDAO = new TutorDAO();

    private final JLabel lblIdioma = new JLabel();
    private final JComboBox<String> cmbIdioma = new JComboBox<String>(new String[] {"Portugues", "English"});
    private final JTabbedPane abas = new JTabbedPane();

    private final JLabel lblId = new JLabel();
    private final JLabel lblNome = new JLabel();
    private final JLabel lblCpf = new JLabel();
    private final JLabel lblTelefone = new JLabel();

    private final JTextField txtId = new JTextField();
    private final JTextField txtNome = new JTextField();
    private final JTextField txtCpf = new JTextField();
    private final JTextField txtTelefone = new JTextField();

    private final JButton btnIncluir = new JButton();
    private final JButton btnAlterar = new JButton();
    private final JButton btnExcluir = new JButton();
    private final JButton btnLimpar = new JButton();

    private final JLabel lblPesquisa = new JLabel();
    private final JTextField txtPesquisa = new JTextField(18);
    private final JButton btnPesquisar = new JButton();
    private final JButton btnCarregar = new JButton();
    private final DefaultTableModel modelo = new DefaultTableModel() {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tabela = new JTable(modelo);

    public TelaCadastroTutor() {
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(680, 420);
        setLocationRelativeTo(null);

        montarTela();
        configurarEventos();
        atualizarTextosIdioma();
        pesquisar();
    }

    private void montarTela() {
        setLayout(new BorderLayout(5, 5));

        JPanel topo = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 6));
        cmbIdioma.setSelectedIndex(IdiomaUtil.isIngles() ? 1 : 0);
        topo.add(lblIdioma);
        topo.add(cmbIdioma);
        add(topo, BorderLayout.NORTH);

        // Aba 1: Cadastro
        JPanel abaCadastro = new JPanel(new BorderLayout(10, 10));
        JPanel form = new JPanel(new GridLayout(4, 2, 8, 10));
        form.setBorder(BorderFactory.createEmptyBorder(20, 25, 10, 25));
        txtId.setEditable(false);
        ValidadorCampos.bloquearLetrasCampoInteiro(txtCpf);
        ValidadorCampos.bloquearLetrasCampoInteiro(txtTelefone);

        form.add(lblId);
        form.add(txtId);
        form.add(lblNome);
        form.add(txtNome);
        form.add(lblCpf);
        form.add(txtCpf);
        form.add(lblTelefone);
        form.add(txtTelefone);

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
        barraPesquisa.add(lblPesquisa);
        barraPesquisa.add(txtPesquisa);
        barraPesquisa.add(btnPesquisar);

        JPanel rodapePesquisa = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        rodapePesquisa.add(btnCarregar);

        abaPesquisa.add(barraPesquisa, BorderLayout.NORTH);
        abaPesquisa.add(new JScrollPane(tabela), BorderLayout.CENTER);
        abaPesquisa.add(rodapePesquisa, BorderLayout.SOUTH);

        abas.addTab("", abaCadastro);
        abas.addTab("", abaPesquisa);
        add(abas, BorderLayout.CENTER);
    }

    private void configurarEventos() {
        cmbIdioma.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                IdiomaUtil.definirIdioma(cmbIdioma.getSelectedIndex() == 1);
                atualizarTextosIdioma();
            }
        });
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
        return ValidadorCampos.validarCampoVazio(this, txtNome, lblNome.getText())
                && ValidadorCampos.validarCampoVazio(this, txtCpf, lblCpf.getText())
                && ValidadorCampos.validarCpf(this, txtCpf)
                && ValidadorCampos.validarCampoVazio(this, txtTelefone, lblTelefone.getText());
    }

    private void incluir() {
        if (!validarCampos()) {
            return;
        }
        Tutor t = new Tutor(0, txtNome.getText().trim(), txtCpf.getText().trim(), txtTelefone.getText().trim());
        try {
            if (tutorDAO.existeCpfDuplicado(t.getCpf(), 0)) {
                JOptionPane.showMessageDialog(this, IdiomaUtil.getTexto("msg.duplicidade"),
                        IdiomaUtil.getTexto("msg.atencao"), JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (tutorDAO.inserir(t)) {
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
        Tutor t = new Tutor(id, txtNome.getText().trim(), txtCpf.getText().trim(), txtTelefone.getText().trim());
        try {
            if (tutorDAO.existeCpfDuplicado(t.getCpf(), id)) {
                JOptionPane.showMessageDialog(this, IdiomaUtil.getTexto("msg.duplicidade"),
                        IdiomaUtil.getTexto("msg.atencao"), JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (tutorDAO.alterar(t)) {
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
        int id = Integer.parseInt(txtId.getText().trim());
        try {
            if (tutorDAO.possuiAnimaisVinculados(id)) {
                JOptionPane.showMessageDialog(this, IdiomaUtil.getTexto("msg.erro.fk"),
                        IdiomaUtil.getTexto("msg.erro"), JOptionPane.ERROR_MESSAGE);
                return;
            }
            int op = JOptionPane.showConfirmDialog(this, IdiomaUtil.getTexto("msg.confirmar.exclusao"),
                    IdiomaUtil.getTexto("msg.confirmar"), JOptionPane.YES_NO_OPTION);
            if (op == JOptionPane.YES_OPTION && tutorDAO.excluir(id)) {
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
            List<Tutor> lista = tutorDAO.pesquisarPorNome(txtPesquisa.getText());
            modelo.setRowCount(0);
            for (Tutor t : lista) {
                modelo.addRow(new Object[] {t.getId(), t.getNome(), t.getCpf(), t.getTelefone()});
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
            Tutor t = tutorDAO.buscarPorId(id);
            if (t != null) {
                txtId.setText(String.valueOf(t.getId()));
                txtNome.setText(t.getNome());
                txtCpf.setText(t.getCpf());
                txtTelefone.setText(t.getTelefone());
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
        txtCpf.setText("");
        txtTelefone.setText("");
        txtNome.requestFocus();
    }

    public void atualizarTextosIdioma() {
        setTitle(IdiomaUtil.getTexto("tutor.titulo"));
        lblIdioma.setText(IdiomaUtil.getTexto("app.idioma"));
        abas.setTitleAt(0, IdiomaUtil.getTexto("aba.cadastro"));
        abas.setTitleAt(1, IdiomaUtil.getTexto("aba.pesquisa"));

        lblId.setText(IdiomaUtil.getTexto("tutor.id"));
        lblNome.setText(IdiomaUtil.getTexto("tutor.nome"));
        lblCpf.setText(IdiomaUtil.getTexto("tutor.cpf"));
        lblTelefone.setText(IdiomaUtil.getTexto("tutor.telefone"));

        btnIncluir.setText(IdiomaUtil.getTexto("btn.incluir"));
        btnAlterar.setText(IdiomaUtil.getTexto("btn.alterar"));
        btnExcluir.setText(IdiomaUtil.getTexto("btn.excluir"));
        btnLimpar.setText(IdiomaUtil.getTexto("btn.limpar"));

        lblPesquisa.setText(IdiomaUtil.getTexto("pesquisa.nome"));
        btnPesquisar.setText(IdiomaUtil.getTexto("btn.pesquisar"));
        btnCarregar.setText(IdiomaUtil.getTexto("btn.carregar"));

        modelo.setColumnIdentifiers(new Object[] {
            IdiomaUtil.getTexto("tutor.col.id"),
            IdiomaUtil.getTexto("tutor.col.nome"),
            IdiomaUtil.getTexto("tutor.col.cpf"),
            IdiomaUtil.getTexto("tutor.col.telefone")
        });
    }
}
