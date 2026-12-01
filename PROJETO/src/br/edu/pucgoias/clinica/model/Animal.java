package br.edu.pucgoias.clinica.model;

/**
 * Classe de modelo POO que representa um Animal/Pet e seu atendimento na clinica.
 * Possui associacao com o Tutor responsavel para compor o cadastro intermediario.
 */
public class Animal {

    private int id;
    private String nome;
    private String especie;
    private String servico;
    private double peso;
    private Tutor tutor;

    public Animal() {
    }

    public Animal(int id, String nome, String especie, String servico, double peso, Tutor tutor) {
        this.id = id;
        this.nome = nome;
        this.especie = especie;
        this.servico = servico;
        this.peso = peso;
        this.tutor = tutor;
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

    public String getEspecie() {
        return especie;
    }

    public void setEspecie(String especie) {
        this.especie = especie;
    }

    public String getServico() {
        return servico;
    }

    public void setServico(String servico) {
        this.servico = servico;
    }

    public double getPeso() {
        return peso;
    }

    public void setPeso(double peso) {
        this.peso = peso;
    }

    public Tutor getTutor() {
        return tutor;
    }

    public void setTutor(Tutor tutor) {
        this.tutor = tutor;
    }

    @Override
    public String toString() {
        return id + " - " + nome + " (" + servico + ")";
    }
}
