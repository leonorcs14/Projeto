package backend;

public class GestorColonia extends Utilizador{ //classe que representa um gestor de colônia, que é um tipo específico de utilizador
    private int missoesSupervisionadas;
    
    public GestorColonia(String nomeCompleto, String email, String password){
        super(nomeCompleto, email, password);
        this.missoesSupervisionadas = 0; //inicializa o número de missões supervisionadas como 0
    }

    public int getMissoesSupervisionadas(){
        return missoesSupervisionadas;
    }
    
    public void adicionarMissao(){
        this.missoesSupervisionadas++;
    }
    
    public void removerMissao(){ //método para remover uma missão supervisionada
        if(this.missoesSupervisionadas > 0){ //se o número de missões supervisionadas for maior que 0
            this.missoesSupervisionadas--; //decrementa 
        }
    }

    @Override
    public String toString() { //sobrescreve o método toString() da classe Object para fornecer uma representação em string do objeto GestorColonia
        return "GestorColonia ( " + super.toString() + ", " +
                "missoesSupervisionadas = " + missoesSupervisionadas +
                ')';
    }
}