package br.edu.pucgoias.clinica.util;

import java.awt.Component;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import javax.swing.JOptionPane;
import javax.swing.JTextField;

/**
 * Classe utilitaria simples para validacao dos campos da interface grafica Swing.
 * Bloqueia caracteres invalidos em campos numericos e exibe mensagens de erro.
 */
public class ValidadorCampos {

    private ValidadorCampos() {
    }

    public static void bloquearLetrasCampoInteiro(JTextField campo) {
        campo.addKeyListener(new KeyAdapter() {
            @Override
            public void keyTyped(KeyEvent e) {
                char c = e.getKeyChar();
                if (!Character.isDigit(c) && c != KeyEvent.VK_BACK_SPACE) {
                    e.consume();
                }
            }
        });
    }

    public static void bloquearLetrasCampoDecimal(JTextField campo) {
        campo.addKeyListener(new KeyAdapter() {
            @Override
            public void keyTyped(KeyEvent e) {
                char c = e.getKeyChar();
                if (!Character.isDigit(c) && c != '.' && c != ',' && c != KeyEvent.VK_BACK_SPACE) {
                    e.consume();
                }
            }
        });
    }

    public static boolean validarCampoVazio(Component pai, JTextField campo, String nomeCampo) {
        if (campo.getText() == null || campo.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(pai,
                    IdiomaUtil.getTexto("msg.campo.vazio") + " " + nomeCampo.replace(":", ""),
                    IdiomaUtil.getTexto("msg.erro"),
                    JOptionPane.ERROR_MESSAGE);
            campo.requestFocus();
            return false;
        }
        return true;
    }

    public static boolean validarCpf(Component pai, JTextField campo) {
        String digitos = campo.getText().trim().replaceAll("\\D", "");
        if (digitos.length() != 11) {
            JOptionPane.showMessageDialog(pai,
                    IdiomaUtil.getTexto("msg.cpf.invalido"),
                    IdiomaUtil.getTexto("msg.erro"),
                    JOptionPane.ERROR_MESSAGE);
            campo.requestFocus();
            return false;
        }
        return true;
    }

    public static Integer validarNumeroInteiro(Component pai, String texto, String nomeCampo) {
        try {
            int valor = Integer.parseInt(texto.trim());
            if (valor <= 0) {
                throw new NumberFormatException();
            }
            return valor;
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(pai,
                    IdiomaUtil.getTexto("msg.numero.inteiro") + " " + nomeCampo.replace(":", ""),
                    IdiomaUtil.getTexto("msg.erro"),
                    JOptionPane.ERROR_MESSAGE);
            return null;
        }
    }

    public static Double validarNumeroDecimal(Component pai, String texto, String nomeCampo) {
        try {
            double valor = Double.parseDouble(texto.trim().replace(',', '.'));
            if (valor <= 0.0) {
                throw new NumberFormatException();
            }
            return valor;
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(pai,
                    IdiomaUtil.getTexto("msg.numero.decimal") + " " + nomeCampo.replace(":", ""),
                    IdiomaUtil.getTexto("msg.erro"),
                    JOptionPane.ERROR_MESSAGE);
            return null;
        }
    }
}
