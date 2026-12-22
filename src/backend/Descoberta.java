package backend;

import java.io.Serializable;

public class Descoberta implements Serializable, Identificavel {

    private static final long serialVersionUID = 1L; // Adiciona um número de versão para a serialização
    private static int contadorId = 1; // Contador estático para gerar IDs únicos para cada instância de Descoberta
    private final int id; 
    private final Missao missao; 
    private final Habitante habitante;
    private String tipoDescoberta;
    private String data;
    private String descricao;

    public Descoberta(Missao missao, Habitante habitante, String tipoDescoberta, String data, String descricao) {
        this.id = contadorId++;
        this.missao = missao;
        this.habitante = habitante;
        this.tipoDescoberta = tipoDescoberta;
        this.data = data;
        this.descricao = descricao;
    }

    @Override
    public int getId() { //o método getId() é obrigatório por causa da interface Identificavel
        return id;
    }

    public static void setContadorId(int valor) { //método estático para definir o valor do contadorId, usado para manter a consistência dos IDs ao carregar dados de um arquivo
        contadorId = valor;
    }

    public Missao getMissao() {
        return missao;
    }

    public Habitante getHabitante() {
        return habitante;
    }

    public String getTipoDescoberta() {
        return tipoDescoberta;
    }

    public String getData() {
        return data;
    }

    public String getDescricao() {
        return descricao;
    }

    //não meti setMissao nem setHabitante porque não faz sentido alterar a missão ou o habitante de uma descoberta depois de criada

    public void setTipoDescoberta(String tipoDescoberta) {
        this.tipoDescoberta = tipoDescoberta;
    }

    public void setData(String data) { //o formato da data é validado no SistemaColonias antes de criar a Descoberta
        this.data = data;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    @Override
    public boolean equals(Object obj) { //verifica se dois objetos Descoberta são iguais com base no ID
        if (this == obj) return true; 
        if (obj == null || this.getClass() != obj.getClass()) return false; //verifica se o objeto é nulo ou se não é da mesma classe
        Descoberta d = (Descoberta) obj; //verifica se o ID é igual
        return id == d.id;
    }

    @Override
    public int hashCode() {  //gera um código hash baseado no ID da Descoberta
        return Integer.hashCode(id); 
    }

    @Override
    public String toString() {
        return "Descoberta{" +
                "id=" + id +
                ", missao=" + missao.getDesignacao() +
                ", habitante=" + habitante.getNomeCompleto() +
                ", tipoDescoberta='" + tipoDescoberta + '\'' +
                ", data='" + data + '\'' +
                ", descricao='" + descricao + '\'' +
                '}';
    }

}