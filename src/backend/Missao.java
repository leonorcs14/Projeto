package backend;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Missao implements Serializable, Identificavel {
    private static final long serialVersionUID = 1L;

    public static final String PLANEADA = "planeada";
    public static final String EM_CURSO = "em curso";
    public static final String CONCLUIDA = "concluida";

    private static int contadorId=1;

    private final int id;
    private String designacao;
    private String objetivo;
    private final List<Habitante> equipa;
    private final GestorColonia gestor;
    private String estado;


    public Missao(String designacao, String objetivo, GestorColonia gestor) {
        this.designacao = designacao;
        this.objetivo = objetivo;
        this.equipa = new ArrayList<>();
        this.gestor = gestor;
        this.estado = PLANEADA;
        this.id = contadorId++;
    }

    @Override
    public int getId() {
        return id;
    }

    public static void setContadorId(int valor) {
        contadorId = valor;
    }

    public String getDesignacao() {
        return designacao;
    }

    public void setDesignacao(String designacao) {
        this.designacao = designacao;
    }

    public String getObjetivo() {
        return objetivo;
    }

    public void setObjetivo(String objetivo) {
        this.objetivo = objetivo;
    }

    public GestorColonia getGestor() {
        return gestor;
    }

    public String getEstado() {
        return estado;
    }

    public boolean setEstado(String novoEstado) { //só permite alterar o estado para os valores válidos
        if(novoEstado.equals(PLANEADA) || novoEstado.equals(EM_CURSO) || novoEstado.equals(CONCLUIDA)) {
            this.estado = novoEstado;
            return true;
        } 
        return false;
    }

    // devolve uma cópia para ninguém alterar a lista por fora
    public List<Habitante> getEquipa() {
        return new ArrayList<>(equipa);
    }

    public boolean temParticipante(Habitante participante) {
        return equipa.contains(participante);
    }

    public boolean adicionarParticipante(Habitante participante) {
        if (!temParticipante(participante)) {
            equipa.add(participante);
            return true;
        }
        return false;
    }

    public boolean removerParticipante(Habitante participante) {
        return equipa.remove(participante);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        Missao missao = (Missao) o;

        return id == missao.id;
    }

    @Override 
    public int hashCode() { 
        return Integer.hashCode(id);
    } 

    @Override
    public String toString() {
        return "Missao ( id=" + id + ", designacao=" + designacao
                + ", objetivo=" + objetivo
                + ", estado=" + estado
                + ", gestor=" + gestor.getNomeCompleto()
                + ", participantes=" + equipa.size() + " )";
    }
}