package br.edu.pucgoias.clinica.model;

/**
 * Classe de modelo POO que representa um Usuario para autenticacao no sistema.
 * Armazena codigo, nome, login e senha de acesso.
 */
public class Usuario {

    private int id;
    private String nome;
    private String login;
    private String senha;

    public Usuario() {
    }

    public Usuario(int id, String nome, String login, String senha) {
        this.id = id;
        this.nome = nome;
        this.login = login;
        this.senha = senha;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getLogin() {
        return login;
    }

    public void setLogin(String login) {
        this.login = login;
    }

    public String getSenha() {
        return senha;
    }

    public void setSenha(String senha) {
        this.senha = senha;
    }

    @Override
    public String toString() {
        return id + " - " + nome + " (" + login + ")";
    }
}
