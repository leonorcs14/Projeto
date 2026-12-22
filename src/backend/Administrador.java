package backend;

public class Administrador extends Utilizador { // esta classe serve para criar um administrador(tipo de utilizador com privilégios especiais)

    public Administrador(String nomeCompleto, String email, String password) { //construtor
        super(nomeCompleto, email, password);
    }

    @Override //método toString() que retorna uma representação em string do objeto Administrador
    public String toString() {
        return "Administrador ( " + super.toString() + ")";
    }
}