package br.edu.pucgoias.clinica.view;

import br.edu.pucgoias.clinica.model.Usuario;
import br.edu.pucgoias.clinica.util.IdiomaUtil;
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/**
 * Janela de Menu Principal aberta apos a autenticacao bem-sucedida do usuario.
 * Apresenta acesso a Tutores (basico), Animais/Servicos (intermediario), Listagem e Usuarios.
 */
public class TelaMenuPrincipal extends JFrame {

    private final Usuario usuarioLogado;

    public TelaMenuPrincipal(Usuario usuarioLogado) {
        this.usuarioLogado = usuarioLogado;
        setTitle(IdiomaUtil.getTexto("menu.titulo"));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(580, 380);
        setLocationRelativeTo(null);

        montarBarraMenu();
        montarPainelCentral();
    }

    private void montarBarraMenu() {
        JMenuBar barra = new JMenuBar();

        JMenu menuCadastros = new JMenu(IdiomaUtil.getTexto("menu.cadastros"));
        JMenuItem itemTutores = new JMenuItem(IdiomaUtil.getTexto("menu.tutores"));
        JMenuItem itemAnimais = new JMenuItem(IdiomaUtil.getTexto("menu.animais"));
        menuCadastros.add(itemTutores);
        menuCadastros.add(itemAnimais);

        JMenu menuListagem = new JMenu(IdiomaUtil.getTexto("menu.listagem"));
        JMenuItem itemListagem = new JMenuItem(IdiomaUtil.getTexto("menu.listagem.dados"));
        menuListagem.add(itemListagem);

        JMenu menuSistema = new JMenu(IdiomaUtil.getTexto("menu.sistema"));
        JMenuItem itemUsuarios = new JMenuItem(IdiomaUtil.getTexto("menu.usuarios"));
        JMenuItem itemSair = new JMenuItem(IdiomaUtil.getTexto("menu.sair"));
        menuSistema.add(itemUsuarios);
        menuSistema.addSeparator();
        menuSistema.add(itemSair);

        barra.add(menuCadastros);
        barra.add(menuListagem);
        barra.add(menuSistema);
        setJMenuBar(barra);

        itemTutores.addActionListener(abrirTutores());
        itemAnimais.addActionListener(abrirAnimais());
        itemListagem.addActionListener(abrirListagem());
        itemUsuarios.addActionListener(abrirUsuarios());
        itemSair.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                System.exit(0);
            }
        });
    }

    private void montarPainelCentral() {
        setLayout(new BorderLayout(10, 10));

        JLabel lblTopo = new JLabel(
                IdiomaUtil.getTexto("menu.boasvindas") + " " + usuarioLogado.getNome(),
                SwingConstants.CENTER);
        lblTopo.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTopo.setBorder(BorderFactory.createEmptyBorder(15, 10, 5, 10));
        add(lblTopo, BorderLayout.NORTH);

        JPanel botoes = new JPanel(new GridLayout(2, 2, 14, 14));
        botoes.setBorder(BorderFactory.createEmptyBorder(15, 25, 25, 25));

        JButton btnTutores = new JButton(IdiomaUtil.getTexto("menu.tutores"));
        JButton btnAnimais = new JButton(IdiomaUtil.getTexto("menu.animais"));
        JButton btnListagem = new JButton(IdiomaUtil.getTexto("menu.listagem.dados"));
        JButton btnUsuarios = new JButton(IdiomaUtil.getTexto("menu.usuarios"));

        btnTutores.addActionListener(abrirTutores());
        btnAnimais.addActionListener(abrirAnimais());
        btnListagem.addActionListener(abrirListagem());
        btnUsuarios.addActionListener(abrirUsuarios());

        botoes.add(btnTutores);
        botoes.add(btnAnimais);
        botoes.add(btnListagem);
        botoes.add(btnUsuarios);

        add(botoes, BorderLayout.CENTER);
    }

    private ActionListener abrirTutores() {
        return new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new TelaCadastroTutor().setVisible(true);
            }
        };
    }

    private ActionListener abrirAnimais() {
        return new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new TelaCadastroAnimal().setVisible(true);
            }
        };
    }

    private ActionListener abrirListagem() {
        return new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new TelaListagemGeral().setVisible(true);
            }
        };
    }

    private ActionListener abrirUsuarios() {
        return new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new TelaCadastroUsuario().setVisible(true);
            }
        };
    }
}
