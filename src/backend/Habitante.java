package backend;

public class Habitante extends Utilizador{
    private String profissao;
    private Colonia colonia;

    public Habitante(String nome, String email, String profissao, Colonia colonia){
        super(nome, email);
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
        return "Habitante ( " + super.toString() + ", profissao=" + profissao + ", colonia=" + colonia.getNome() + " )";
    }
    
}