package backend;
import java.io.Serializable;

public abstract class Utilizador implements Serializable{
    private static final long serialVersionUID = 1L;
    private static int contadorId = 1;

    private int id;
    private String nomeCompleto;
    private String email;
    private String password;

    public Utilizador(String nomeCompleto, String email) {
        this.id = contadorId++;
        this.nomeCompleto = nomeCompleto;
        this.email = email;

    }

    public boolean verificarPassword(String tentativa) {
        return password != null && password.equals(tentativa);
    }
    //é para ao carregar o sistema do ficheiro, não gerar Id repetido, pq acho que ele começa dnv do zero ao voltar a abrir
    public static void setContadorId(int valor){
        contadorId=valor;
    }

    public int getId() { 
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

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword(){
        return password;
    }

    public void setPassword(String password){
        this.password=password;
    }


    //dois usuarios são iguais se o email for igual
   @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || this.getClass() != obj.getClass()) return false;
        Utilizador u = (Utilizador) obj;
        return email.equalsIgnoreCase(u.email);
    }

    @Override
    public int hashCode() {
        return email.toLowerCase().hashCode();
    }

    @Override
    public String toString() {
        return "id=" + id + ", nome=" + nomeCompleto + ", email=" + email;
    }
}