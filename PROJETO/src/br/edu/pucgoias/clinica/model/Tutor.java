package br.edu.pucgoias.clinica.model;

/**
 * Classe de modelo POO que representa um Tutor (cliente proprietario de animais).
 * Utilizada no cadastro basico e vinculada ao Animal por meio de JComboBox.
 */
public class Tutor {

    private int id;
    private String nome;
    private String cpf;
    private String telefone;

    public Tutor() {
    }

    public Tutor(int id, String nome, String cpf, String telefone) {
        this.id = id;
        this.nome = nome;
        this.cpf = cpf;
        this.telefone = telefone;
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

    public String getCpf() {
        return cpf;
    }

    public void setCpf(String cpf) {
        this.cpf = cpf;
    }

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }

    @Override
    public String toString() {
        return id + " - " + nome;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Tutor)) {
            return false;
        }
        Tutor outro = (Tutor) obj;
        return this.id > 0 && this.id == outro.id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }
}
