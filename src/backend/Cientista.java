package backend;

public class Cientista extends Habitante{
    private String areaCientifica;

    public Cientista(String nome, String email, String profissao, Colonia colonia, String areaCientifica, String password){
        super(nome, email, profissao, colonia, password);
        this.areaCientifica=areaCientifica;
    }

    public String getAreaCientifica(){
        return areaCientifica;
    }

    public void setAreaCientifica(String areaCientifica){
        this.areaCientifica=areaCientifica;
    }

    @Override
    public String toString() {
        return "Cientista ( " + super.toString() + ", areaCientifica=" + areaCientifica + " )";
    }
}

