package backend;

public class Habitante extends Utilizador{
    private String profissao;
    private Colonia colonia;

    public Habitante(String nome, String email, String profissao, Colonia colonia, String password){
        super(nome, email, password);
        this.colonia=colonia;
        this.profissao=profissao;
    }

    public String getProfissao(){
        return profissao;
    }

    public void setProfissao(String profissao){
        this.profissao=profissao;
    }

    public Colonia getColonia(){
        return colonia;
    }

    @Override
    public String toString() {
        String nomeColonia = "Sem colónia";
        if (colonia != null) { //no caso de colónia ser null, não dá para chamar o getNome() porque dá NullPointerException
            nomeColonia = colonia.getNome();
        }
        return "Habitante ( " + super.toString() + ", profissao=" + profissao + ", colonia=" + nomeColonia + " )";
    }
    
}