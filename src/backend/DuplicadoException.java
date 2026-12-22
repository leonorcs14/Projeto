package backend;
public class DuplicadoException extends Exception {//se metermos implements Serializable é redundant, porque Exception já implementa Serializable pelo Throwable, que é a superclasse de Exception.
    private static final long serialVersionUID = 1L;
    public DuplicadoException(String message) { 
        super(message); //chama o construtor da superclasse Exception com a mensagem fornecida
    }
}
