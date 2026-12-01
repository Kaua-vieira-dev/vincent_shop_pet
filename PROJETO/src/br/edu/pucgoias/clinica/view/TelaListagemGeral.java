package br.edu.pucgoias.clinica.view;

import br.edu.pucgoias.clinica.dao.AnimalDAO;
import br.edu.pucgoias.clinica.dao.TutorDAO;
import br.edu.pucgoias.clinica.model.Animal;
import br.edu.pucgoias.clinica.model.Tutor;
import br.edu.pucgoias.clinica.util.IdiomaUtil;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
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
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

/**
 * Janela de listagem geral de dados com duas opcoes de ordenacao (Codigo e Nome).
 * Exibe registros de Animais/Servicos ou Tutores em JTable usando objetos POO.
 */
public class TelaListagemGeral extends JFrame {

    private final AnimalDAO animalDAO = new AnimalDAO();
    private final TutorDAO tutorDAO = new TutorDAO();

    private final JComboBox<String> cmbTabela = new JComboBox<String>(new String[] {
        IdiomaUtil.getTexto("listagem.tab.animais"),
        IdiomaUtil.getTexto("listagem.tab.tutores")
    });
    private final JComboBox<String> cmbOrdenacao = new JComboBox<String>(new String[] {
        IdiomaUtil.getTexto("listagem.ord.codigo"),
        IdiomaUtil.getTexto("listagem.ord.nome")
    });
    private final JButton btnAtualizar = new JButton(IdiomaUtil.getTexto("btn.atualizar"));
    private final JButton btnFechar = new JButton(IdiomaUtil.getTexto("btn.fechar"));
    private final JLabel lblTotal = new JLabel();

    private final DefaultTableModel modelo = new DefaultTableModel() {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tabela = new JTable(modelo);

    public TelaListagemGeral() {
        setTitle(IdiomaUtil.getTexto("listagem.titulo"));
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(760, 440);
        setLocationRelativeTo(null);

        montarTela();
        configurarEventos();
        carregarDados();
    }

    private void montarTela() {
        setLayout(new BorderLayout(8, 8));

        JPanel topo = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        topo.add(new JLabel(IdiomaUtil.getTexto("listagem.tabela")));
        topo.add(cmbTabela);
        topo.add(new JLabel(IdiomaUtil.getTexto("listagem.ordenar")));
        topo.add(cmbOrdenacao);
        topo.add(btnAtualizar);

        JPanel centro = new JPanel(new BorderLayout());
        centro.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
        centro.add(new JScrollPane(tabela), BorderLayout.CENTER);

        JPanel rodape = new JPanel(new BorderLayout());
        rodape.setBorder(BorderFactory.createEmptyBorder(6, 12, 10, 12));
        rodape.add(lblTotal, BorderLayout.WEST);
        rodape.add(btnFechar, BorderLayout.EAST);

        add(topo, BorderLayout.NORTH);
        add(centro, BorderLayout.CENTER);
        add(rodape, BorderLayout.SOUTH);
    }

    private void configurarEventos() {
        ActionListener atualizar = new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                carregarDados();
            }
        };
        cmbTabela.addActionListener(atualizar);
        cmbOrdenacao.addActionListener(atualizar);
        btnAtualizar.addActionListener(atualizar);
        btnFechar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });
    }

    private void carregarDados() {
        int tab = cmbTabela.getSelectedIndex();
        int ordem = cmbOrdenacao.getSelectedIndex();
        modelo.setRowCount(0);

        try {
            if (tab == 0) {
                modelo.setColumnIdentifiers(new Object[] {
                    IdiomaUtil.getTexto("animal.col.id"),
                    IdiomaUtil.getTexto("animal.col.nome"),
                    IdiomaUtil.getTexto("animal.col.especie"),
                    IdiomaUtil.getTexto("animal.col.servico"),
                    IdiomaUtil.getTexto("animal.col.peso"),
                    IdiomaUtil.getTexto("animal.col.tutor")
                });
                List<Animal> animais = animalDAO.listarOrdenado(ordem);
                for (Animal a : animais) {
                    modelo.addRow(new Object[] {
                        a.getId(), a.getNome(), a.getEspecie(), a.getServico(),
                        a.getPeso(), a.getTutor() != null ? a.getTutor().getNome() : ""
                    });
                }
            } else {
                modelo.setColumnIdentifiers(new Object[] {
                    IdiomaUtil.getTexto("tutor.col.id"),
                    IdiomaUtil.getTexto("tutor.col.nome"),
                    IdiomaUtil.getTexto("tutor.col.cpf"),
                    IdiomaUtil.getTexto("tutor.col.telefone")
                });
                List<Tutor> tutores = tutorDAO.listarOrdenado(ordem);
                for (Tutor t : tutores) {
                    modelo.addRow(new Object[] {t.getId(), t.getNome(), t.getCpf(), t.getTelefone()});
                }
            }
            lblTotal.setText(IdiomaUtil.getTexto("listagem.total") + " " + modelo.getRowCount());
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, IdiomaUtil.getTexto("msg.erro.banco") + " " + ex.getMessage(),
                    IdiomaUtil.getTexto("msg.erro"), JOptionPane.ERROR_MESSAGE);
        }
    }
}
