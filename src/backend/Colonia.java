package backend;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Colonia implements Serializable, Identificavel {
    private static final long serialVersionUID = 1L;
    private static int contadorId = 1;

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
    public int getId() {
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
    
    public int getMissoesConcluidas() {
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
        if (habitante == null || habitante.getEmail() == null) {
            return false;
        }

        for (int i = 0; i < habitantes.size(); i++) {
            Habitante h = habitantes.get(i);
            if (h.getEmail() != null && h.getEmail().equalsIgnoreCase(habitante.getEmail().trim())) {
                return false; //email duplicado
            }
        }
        return habitantes.add(habitante);
    }

    public boolean removerHabitante(Habitante habitante) {
        return habitantes.remove(habitante);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || this.getClass() != obj.getClass()) return false;
        Colonia c = (Colonia) obj;
        return id == c.id;
    }

    @Override
    public int hashCode(){
        return Integer.hashCode(id);
    }

    @Override
    public String toString() {
        return "Colónia [ID: " + id + ", Nome: " + nome + ", Planeta: " + planeta + ", Habitantes: " + habitantes.size() + "]";
    }
}