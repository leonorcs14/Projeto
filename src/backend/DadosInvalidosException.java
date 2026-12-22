package backend;
public class DadosInvalidosException extends Exception{ //se metermos implements Serializable é redundant, porque Exception já implementa Serializable pelo Throwable, que é a superclasse de Exception.
    private static final long serialVersionUID = 1L; //serialVersionUID é um identificador único para a classe, usado durante a serialização 
    // e desserialização de objetos. Garante que uma versão compatível da classe seja usada ao desserializar um objeto.

    public DadosInvalidosException(String message) {
        super(message);
    }
}