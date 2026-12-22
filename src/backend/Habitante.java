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
    public String toString() { //sobrescreve o método toString() da classe Object para fornecer uma representação em string do objeto Habitante
        String nomeColonia = "Sem colónia"; //inicializa a variável nomeColonia com o valor "Sem colónia" para o caso de colonia ser null
        if (colonia != null) { //no caso de colónia ser null, não dá para chamar o getNome() porque dá NullPointerException
            nomeColonia = colonia.getNome(); //se colonia não for null, atribui o nome da colónia à variável nomeColonia
        }
        return "Habitante ( " + super.toString() + ", profissao=" + profissao + ", colonia=" + nomeColonia + " )"; //chama o método toString() da superclasse 
                // Utilizador para obter a representação em string dos atributos herdados, e adiciona os atributos específicos da classe Habitante 
                // (profissao e colonia)
    }
    
}