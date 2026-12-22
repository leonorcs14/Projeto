package backend;


public class Explorador extends Habitante { //classe que representa um explorador, que é um tipo específico de habitante

    public Explorador(String nomeCompleto, String email, String profissao, Colonia colonia, String password) {
        super(nomeCompleto, email, profissao, colonia, password);
    }

    @Override
    public String toString() {
        return "Explorador (" + super.toString() + " )";
    }
}