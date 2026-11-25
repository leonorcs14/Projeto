package backend;

public class Administrador extends Utilizador {

    public Administrador(String nomeCompleto, String email) {
        super(nomeCompleto, email);
    }

    @Override
    public String toString() {
        return "Administrador ( " + super.toString() + ", " + ")";
    }
}