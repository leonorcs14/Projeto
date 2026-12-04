package backend;

public class GestorColonia extends Utilizador{
    private int missoesSupervisionadas;
    
    public GestorColonia(String nomeCompleto, String email, String password){
        super(nomeCompleto, email, password);
        this.missoesSupervisionadas = 0;
    }

    public int getMissoesSupervisionadas(){
        return missoesSupervisionadas;
    }
    
    public void adicionarMissao(){
        this.missoesSupervisionadas++;
    }
    
    public void removerMissao(){
        if(this.missoesSupervisionadas > 0){
            this.missoesSupervisionadas--;
        }
    }

    @Override
    public String toString() {
        return "GestorColonia ( " + super.toString() + ", " +
                "missoesSupervisionadas = " + missoesSupervisionadas +
                ')';
    }
}