package backend;

import java.io.Serializable;

public class Descoberta implements Serializable, Identificavel {

    private static final long serialVersionUID = 1L;
    private static int contadorId = 1;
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
    public int getId() {
        return id;
    }

    public static void setContadorId(int valor) {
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

    public void setData(String data) {
        this.data = data;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || this.getClass() != obj.getClass()) return false;
        Descoberta d = (Descoberta) obj;
        return id == d.id;
    }

    @Override
    public int hashCode() { 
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