package br.edu.pucgoias.clinica.util;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.MissingResourceException;
import java.util.PropertyResourceBundle;
import java.util.ResourceBundle;

/**
 * Classe utilitaria para internacionalizacao (AED) entre Portugues e Ingles.
 * Carrega os arquivos de idioma com Locale e ResourceBundle de forma simples.
 */
public class IdiomaUtil {

    private static Locale localeAtual = new Locale("pt", "BR");
    private static ResourceBundle bundle = carregarBundle(localeAtual);

    private IdiomaUtil() {
    }

    private static ResourceBundle carregarBundle(Locale locale) {
        String arquivo = "/resources/messages_" + locale.getLanguage() + "_" + locale.getCountry() + ".properties";
        try (InputStream stream = IdiomaUtil.class.getResourceAsStream(arquivo)) {
            if (stream != null) {
                return new PropertyResourceBundle(new InputStreamReader(stream, StandardCharsets.UTF_8));
            }
        } catch (IOException e) {
            System.err.println("Erro ao carregar idioma: " + e.getMessage());
        }
        return ResourceBundle.getBundle("resources.messages", locale);
    }

    public static void definirIdioma(boolean ingles) {
        localeAtual = ingles ? new Locale("en", "US") : new Locale("pt", "BR");
        bundle = carregarBundle(localeAtual);
    }

    public static boolean isIngles() {
        return "en".equals(localeAtual.getLanguage());
    }

    public static String getTexto(String chave) {
        try {
            return bundle.getString(chave);
        } catch (MissingResourceException e) {
            return chave;
        }
    }
}
