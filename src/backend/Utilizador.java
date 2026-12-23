package backend;
import java.io.Serializable; //permite gravar o objeto no ficheiro .dat

//classe abstrata - não se cria um Utilizador diretamente, só os seus filhos (Habitante, GestorColonia, Administrador). Guarda o que é comum a todos.)
public abstract class Utilizador implements Serializable, Identificavel {
    // Versão da classe usada na serialização (ficheiro .dat).
    private static final long serialVersionUID = 1L;
    // Contador partilhado por todos os utilizadores (static): garante IDs únicos e automáticos.
    private static int contadorId = 1;

    private final int id; //id do utilizador. final porque nunca muda depois de criado
    private String nomeCompleto;
    private String email;
    private String password;

    public Utilizador(String nomeCompleto, String email, String password) { //construtor
        this.id = contadorId++; //Atribui o ID atual e incrementa o contador para o próximo utilizador.
        this.nomeCompleto = nomeCompleto;
        this.email = email;
        this.password=password;
    }

    // Método estático chamado ao carregar o ficheiro, para o contador continuar depois do maior ID existente.
    public static void setContadorId(int valor){
        contadorId=valor;
    }

    @Override //implementa o método da interface Identificável
    public int getId() { //devolve o id
        return id; 
    }

    public String getNomeCompleto() {
        return nomeCompleto; 
    }

    public void setNomeCompleto(String nomeCompleto) {
        this.nomeCompleto = nomeCompleto;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) { //usado quando o habitante edita os seus dados
        this.email = email;
    }

    public String getPassword(){ //usado no login
        return password;
    }

    public void setPassword(String password){
        this.password=password;
    }

    //dois utilizadores são iguais se tiverem o mesmo email e a mesma classe 
   @Override
    public boolean equals(Object obj) {
        if (this == obj) return true; //se for o mesmo objeto são iguais
        if (obj == null || this.getClass() != obj.getClass()) return false; //se for null ou de outra classe (ex: gestor vs admin), são diferentes
        Utilizador u = (Utilizador) obj; //converte o objeto recebido para Utilizador
        return email != null && email.equals(u.email); //compara os emails
    }

    // hashCode tem de ser coerente com o equals: usa o email
    @Override 
    public int hashCode() { 
        return email == null ? 0 : email.hashCode(); // Se o email for null devolve 0, senão o hash do email
    } 

    //texto que representa o utilizador quando é impresso
    @Override
    public String toString() {
        return "id=" + id + ", nome=" + nomeCompleto + ", email=" + email;
    }
}