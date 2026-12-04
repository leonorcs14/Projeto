package backend;

public class Administrador extends Utilizador {

    public Administrador(String nomeCompleto, String email, String password) {
        super(nomeCompleto, email, password);
    }

    @Override
    public String toString() {
        return "Administrador ( " + super.toString() + ")";
    }
}