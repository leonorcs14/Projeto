package backend;


public class Explorador extends Utilizador {
    private String localizacao;

    public Explorador(String nomeCompleto, String email, String profissao, Colonia colonia) {
        super(nomeCompleto, email, profissao, colonia);
    }

    @Override
    public String toString() {
        return "Explorador (" + super.toString() + " )";
    }
}