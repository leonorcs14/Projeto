package backend;

public class Cientista extends Habitante{
    private String areaCientista;

    public Cientista(String nome, String email, String profissao, Colonia colonia, String areaCientista, String password){
        super(nome, email, profissao, colonia, password);
        this.areaCientista=areaCientista;
    }

    public String getAreaCientista(){
        return areaCientista;
    }

    public void setAreaCientista(String areaCientista){
        this.areaCientista=areaCientista;
    }

    @Override
    public String toString() {
        return "Cientista ( " + super.toString() + ", areaCientista=" + areaCientista + " )";
    }
}

