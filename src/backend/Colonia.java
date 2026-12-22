package backend;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Colonia implements Serializable, Identificavel { // Implementa a interface Identificavel para fornecer um método getId()
    private static final long serialVersionUID = 1L; // Adiciona um número de versão para a serialização
    private static int contadorId = 1; // Contador estático para gerar IDs únicos para cada instância de Colonia

    private final int id;
    private String nome;
    private String planeta;
    private final List<Habitante> habitantes; 
    private int missoesConcluidas;

    public Colonia(String nome, String planeta) {
        this.id = contadorId++;
        this.nome = nome;
        this.planeta = planeta;
        this.habitantes = new ArrayList<>();
        this.missoesConcluidas = 0; 
    }

    public static void setContadorId(int valor){
        contadorId=valor;
    }

    @Override 
    public int getId() { //o método getId() é obrigatório por causa da interface Identificavel
        return id;
    }


    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getPlaneta() {
        return planeta;
    }

    public void setPlaneta(String planeta) {
        this.planeta = planeta;
    }
    
    public int getMissoesConcluidas() { //o valor é calculado pelo SistemaColonias a partir das missões concluídas
        return missoesConcluidas;
    }

    //o valor é calculado pelo SistemaColonias a partir das missões concluídas
    public void setMissoesConcluidas(int missoesConcluidas) { 
        this.missoesConcluidas = missoesConcluidas;
    }

    public List<Habitante> getHabitantes() {
        return new ArrayList<>(habitantes); //vai devolver uma cópia, para ngm alterar a lista por fora
    }

    public boolean adicionarHabitante(Habitante habitante) { 
        if (habitante == null || habitante.getEmail() == null) { //verifica se o habitante é nulo ou se o email é nulo antes de adicionar
            return false;
        }

        for (int i = 0; i < habitantes.size(); i++) { //verifica se o email do habitante já existe na lista de habitantes
            Habitante h = habitantes.get(i);
            if (h.getEmail() != null && h.getEmail().equalsIgnoreCase(habitante.getEmail().trim())) {
                return false; //email duplicado
            }
        }
        return habitantes.add(habitante); //adiciona o habitante à lista e retorna true se for bem-sucedido
    }

    public boolean removerHabitante(Habitante habitante) { //remove o habitante da lista e retorna true se for bem-sucedido
        return habitantes.remove(habitante);
    }

    @Override
    public boolean equals(Object obj) { //verifica se dois objetos Colonia são iguais com base no ID
        if (this == obj) return true;  //verifica se os objetos são o mesmo
        if (obj == null || this.getClass() != obj.getClass()) return false; //verifica se o objeto é nulo ou se não é da mesma classe
        Colonia c = (Colonia) obj; //verifica se o ID é igual
        return id == c.id;
    }

    @Override
    public int hashCode(){ //gera um código hash baseado no ID da Colonia
        return Integer.hashCode(id);
    }

    @Override
    public String toString() {
        return "Colónia [ID: " + id + ", Nome: " + nome + ", Planeta: " + planeta + ", Habitantes: " + habitantes.size() + "]";
    }
}