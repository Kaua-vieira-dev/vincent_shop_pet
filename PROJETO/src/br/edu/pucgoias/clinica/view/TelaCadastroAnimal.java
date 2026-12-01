package br.edu.pucgoias.clinica.view;

import br.edu.pucgoias.clinica.dao.AnimalDAO;
import br.edu.pucgoias.clinica.dao.TutorDAO;
import br.edu.pucgoias.clinica.model.Animal;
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
 * Janela de cadastro intermediario de Animais e Servicos (Banho/Tosa, Consulta e Vacina).
 * Relaciona o Pet ao Tutor via JComboBox e possui pesquisa complexa com validacao de filtro.
 */
public class TelaCadastroAnimal extends JFrame {

    private final AnimalDAO animalDAO = new AnimalDAO();
    private final TutorDAO tutorDAO = new TutorDAO();

    private final JLabel lblIdioma = new JLabel();
    private final JComboBox<String> cmbIdioma = new JComboBox<String>(new String[] {"Portugues", "English"});
    private final JTabbedPane abas = new JTabbedPane();

    private final JLabel lblId = new JLabel();
    private final JLabel lblNome = new JLabel();
    private final JLabel lblEspecie = new JLabel();
    private final JLabel lblServico = new JLabel();
    private final JLabel lblPeso = new JLabel();
    private final JLabel lblTutor = new JLabel();

    private final JTextField txtId = new JTextField();
    private final JTextField txtNome = new JTextField();
    private final JComboBox<String> cmbEspecie = new JComboBox<String>(new String[] {"Canino", "Felino", "Outro"});
    private final JComboBox<String> cmbServico = new JComboBox<String>(
            new String[] {"Banho e Tosa", "Consulta Veterinaria", "Vacinacao"});
    private final JTextField txtPeso = new JTextField();
    private final JComboBox<Tutor> cmbTutor = new JComboBox<Tutor>();

    private final JButton btnIncluir = new JButton();
    private final JButton btnAlterar = new JButton();
    private final JButton btnExcluir = new JButton();
    private final JButton btnLimpar = new JButton();

    private final JLabel lblFiltro = new JLabel();
    private final JComboBox<String> cmbFiltro = new JComboBox<String>();
    private final JTextField txtPesquisa = new JTextField(15);
    private final JButton btnPesquisar = new JButton();
    private final JButton btnCarregar = new JButton();
    private final DefaultTableModel modelo = new DefaultTableModel() {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tabela = new JTable(modelo);

    public TelaCadastroAnimal() {
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(760, 470);
        setLocationRelativeTo(null);

        montarTela();
        configurarEventos();
        carregarTutores();
        atualizarTextosIdioma();
        cmbFiltro.setSelectedIndex(3); // Inicia exibindo Todos
        pesquisar(false);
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
        JPanel form = new JPanel(new GridLayout(6, 2, 8, 8));
        form.setBorder(BorderFactory.createEmptyBorder(15, 25, 10, 25));
        txtId.setEditable(false);
        ValidadorCampos.bloquearLetrasCampoDecimal(txtPeso);

        form.add(lblId);
        form.add(txtId);
        form.add(lblNome);
        form.add(txtNome);
        form.add(lblEspecie);
        form.add(cmbEspecie);
        form.add(lblServico);
        form.add(cmbServico);
        form.add(lblPeso);
        form.add(txtPeso);
        form.add(lblTutor);
        form.add(cmbTutor);

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 12));
        botoes.add(btnIncluir);
        botoes.add(btnAlterar);
        botoes.add(btnExcluir);
        botoes.add(btnLimpar);

        abaCadastro.add(form, BorderLayout.CENTER);
        abaCadastro.add(botoes, BorderLayout.SOUTH);

        // Aba 2: Pesquisa Complexa
        JPanel abaPesquisa = new JPanel(new BorderLayout(8, 8));
        abaPesquisa.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JPanel barraPesquisa = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        barraPesquisa.add(lblFiltro);
        barraPesquisa.add(cmbFiltro);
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
                pesquisar(true);
            }
        });
        btnCarregar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                carregarSelecionado();
            }
        });
    }

    private void carregarTutores() {
        try {
            List<Tutor> tutores = tutorDAO.listarTodos();
            cmbTutor.removeAllItems();
            for (Tutor t : tutores) {
                cmbTutor.addItem(t);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, IdiomaUtil.getTexto("msg.erro.banco") + " " + ex.getMessage(),
                    IdiomaUtil.getTexto("msg.erro"), JOptionPane.ERROR_MESSAGE);
        }
    }

    private boolean validarCampos() {
        return ValidadorCampos.validarCampoVazio(this, txtNome, lblNome.getText())
                && ValidadorCampos.validarCampoVazio(this, txtPeso, lblPeso.getText())
                && ValidadorCampos.validarNumeroDecimal(this, txtPeso.getText(), lblPeso.getText()) != null
                && cmbTutor.getSelectedItem() != null;
    }

    private Animal montarObjeto(int id) {
        double peso = Double.parseDouble(txtPeso.getText().trim().replace(',', '.'));
        return new Animal(id,
                txtNome.getText().trim(),
                (String) cmbEspecie.getSelectedItem(),
                (String) cmbServico.getSelectedItem(),
                peso,
                (Tutor) cmbTutor.getSelectedItem());
    }

    private void incluir() {
        if (!validarCampos()) {
            return;
        }
        Animal a = montarObjeto(0);
        try {
            if (animalDAO.existeAnimalDuplicado(a.getNome(), a.getTutor().getId(), 0)) {
                JOptionPane.showMessageDialog(this, IdiomaUtil.getTexto("msg.duplicidade"),
                        IdiomaUtil.getTexto("msg.atencao"), JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (animalDAO.inserir(a)) {
                JOptionPane.showMessageDialog(this, IdiomaUtil.getTexto("msg.incluir.ok"));
                limpar();
                pesquisar(false);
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
        Animal a = montarObjeto(id);
        try {
            if (animalDAO.existeAnimalDuplicado(a.getNome(), a.getTutor().getId(), id)) {
                JOptionPane.showMessageDialog(this, IdiomaUtil.getTexto("msg.duplicidade"),
                        IdiomaUtil.getTexto("msg.atencao"), JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (animalDAO.alterar(a)) {
                JOptionPane.showMessageDialog(this, IdiomaUtil.getTexto("msg.alterar.ok"));
                pesquisar(false);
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
        int op = JOptionPane.showConfirmDialog(this, IdiomaUtil.getTexto("msg.confirmar.exclusao"),
                IdiomaUtil.getTexto("msg.confirmar"), JOptionPane.YES_NO_OPTION);
        if (op != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            if (animalDAO.excluir(id)) {
                JOptionPane.showMessageDialog(this, IdiomaUtil.getTexto("msg.excluir.ok"));
                limpar();
                pesquisar(false);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, IdiomaUtil.getTexto("msg.erro.banco") + " " + ex.getMessage(),
                    IdiomaUtil.getTexto("msg.erro"), JOptionPane.ERROR_MESSAGE);
        }
    }

    private void pesquisar(boolean validarCodigo) {
        int filtro = Math.max(0, cmbFiltro.getSelectedIndex());
        String termo = txtPesquisa.getText().trim();

        if (filtro == 0 && validarCodigo) {
            if (ValidadorCampos.validarNumeroInteiro(this, termo, IdiomaUtil.getTexto("animal.col.id")) == null) {
                return;
            }
        } else if (filtro == 0) {
            filtro = 3;
        }

        try {
            List<Animal> lista = animalDAO.pesquisarComplexo(filtro, termo);
            modelo.setRowCount(0);
            for (Animal a : lista) {
                modelo.addRow(new Object[] {
                    a.getId(), a.getNome(), a.getEspecie(), a.getServico(),
                    a.getPeso(), a.getTutor() != null ? a.getTutor().getNome() : ""
                });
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
            Animal a = animalDAO.buscarPorId(id);
            if (a != null) {
                carregarTutores();
                txtId.setText(String.valueOf(a.getId()));
                txtNome.setText(a.getNome());
                cmbEspecie.setSelectedItem(a.getEspecie());
                cmbServico.setSelectedItem(a.getServico());
                txtPeso.setText(String.valueOf(a.getPeso()));
                cmbTutor.setSelectedItem(a.getTutor());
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
        cmbEspecie.setSelectedIndex(0);
        cmbServico.setSelectedIndex(0);
        txtPeso.setText("");
        if (cmbTutor.getItemCount() > 0) {
            cmbTutor.setSelectedIndex(0);
        }
        txtNome.requestFocus();
    }

    public void atualizarTextosIdioma() {
        setTitle(IdiomaUtil.getTexto("animal.titulo"));
        lblIdioma.setText(IdiomaUtil.getTexto("app.idioma"));
        abas.setTitleAt(0, IdiomaUtil.getTexto("aba.cadastro"));
        abas.setTitleAt(1, IdiomaUtil.getTexto("aba.pesquisa"));

        lblId.setText(IdiomaUtil.getTexto("animal.id"));
        lblNome.setText(IdiomaUtil.getTexto("animal.nome"));
        lblEspecie.setText(IdiomaUtil.getTexto("animal.especie"));
        lblServico.setText(IdiomaUtil.getTexto("animal.servico"));
        lblPeso.setText(IdiomaUtil.getTexto("animal.peso"));
        lblTutor.setText(IdiomaUtil.getTexto("animal.tutor"));

        btnIncluir.setText(IdiomaUtil.getTexto("btn.incluir"));
        btnAlterar.setText(IdiomaUtil.getTexto("btn.alterar"));
        btnExcluir.setText(IdiomaUtil.getTexto("btn.excluir"));
        btnLimpar.setText(IdiomaUtil.getTexto("btn.limpar"));

        lblFiltro.setText(IdiomaUtil.getTexto("pesquisa.filtro"));
        btnPesquisar.setText(IdiomaUtil.getTexto("btn.pesquisar"));
        btnCarregar.setText(IdiomaUtil.getTexto("btn.carregar"));

        int sel = cmbFiltro.getSelectedIndex();
        cmbFiltro.removeAllItems();
        cmbFiltro.addItem(IdiomaUtil.getTexto("animal.filtro.codigo"));
        cmbFiltro.addItem(IdiomaUtil.getTexto("animal.filtro.nome"));
        cmbFiltro.addItem(IdiomaUtil.getTexto("animal.filtro.servico"));
        cmbFiltro.addItem(IdiomaUtil.getTexto("animal.filtro.todos"));
        if (sel >= 0 && sel < cmbFiltro.getItemCount()) {
            cmbFiltro.setSelectedIndex(sel);
        }

        modelo.setColumnIdentifiers(new Object[] {
            IdiomaUtil.getTexto("animal.col.id"),
            IdiomaUtil.getTexto("animal.col.nome"),
            IdiomaUtil.getTexto("animal.col.especie"),
            IdiomaUtil.getTexto("animal.col.servico"),
            IdiomaUtil.getTexto("animal.col.peso"),
            IdiomaUtil.getTexto("animal.col.tutor")
        });
    }
}
