package backend;
public class DadosInvalidosException extends Exception{ //se metermos implements Serializable é redundant, porque Exception já implementa Serializable pelo Throwable, que é a superclasse de Exception.
    private static final long serialVersionUID = 1L;

    public DadosInvalidosException(String message) {
        super(message);
    }
}