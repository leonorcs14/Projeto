package backend;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Missao implements Serializable, Identificavel { //classe que representa uma missão, que é uma tarefa ou objetivo a 
// ser realizado por uma equipa de habitantes sob a supervisão de um gestor de colônia 
    private static final long serialVersionUID = 1L;

    public static final String PLANEADA = "planeada"; //inicializa a constante PLANEADA com o valor "planeada", representando o estado inicial de uma missão
    public static final String EM_CURSO = "em curso"; //inicializa a constante EM_CURSO com o valor "em curso", representando o estado de uma missão em execução
    public static final String CONCLUIDA = "concluida"; //inicializa a constante CONCLUIDA com o valor "concluida", representando o estado de uma missão concluída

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

    public boolean temParticipante(Habitante participante) { //verifica se um determinado habitante já faz parte da equipa da missão
        return equipa.contains(participante); //retorna true se o participante estiver na lista equipa, caso contrário retorna false
    }

    public boolean adicionarParticipante(Habitante participante) { //
        if (!temParticipante(participante)) { //se o participante não estiver na lista equipa, adiciona-o à lista e retorna true, caso contrário retorna false
            equipa.add(participante);
            return true;
        }
        return false;
    }

    public boolean removerParticipante(Habitante participante) {
        return equipa.remove(participante);
    }

    @Override //sobrescreve o método equals() da classe Object para comparar objetos Missao com base no seu identificador único (id)
    public boolean equals(Object o) { 
        if (this == o) return true; //verifica se os dois objetos referenciam o mesmo endereço de memória, ou seja, se são o mesmo objeto. Se forem iguais, retorna true
        if (o == null || getClass() != o.getClass()) return false; //verifica se o objeto passado como parâmetro é null ou se pertence a uma
        // classe diferente da classe Missao. Se for null ou de classe diferente, retorna false

        Missao missao = (Missao) o; //faz o cast do objeto para a classe Missao, permitindo acessar o atributo id do objeto missao

        return id == missao.id; //compara o identificador único (id) do objeto atual com o identificador único do objeto missao. Se forem iguais, retorna true, caso contrário retorna false
    }

    @Override //sobrescreve o método hashCode() da classe Object para fornecer um código hash baseado no identificador único (id) da missão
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