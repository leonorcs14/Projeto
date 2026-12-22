package backend;

public class Engenheiro extends Habitante{ //engenheiro é uma subclasse de Habitante, porque é um habitante especializado em engenharia, e herda os atributos e métodos da classe Habitante.
    private String especialidadeTecnica;

    public Engenheiro(String nome, String email, String profissao, Colonia colonia, String especialidadeTecnica, String password){
        super(nome, email, profissao, colonia, password);
        this.especialidadeTecnica=especialidadeTecnica;
    }

    public String getEspecialidadeTecnica(){
        return especialidadeTecnica;
    }

    public void setEspecialidadeTecnica(String especialidadeTecnica){
        this.especialidadeTecnica=especialidadeTecnica;
    }

    @Override
    public String toString() {
        return "Engenheiro ( " + super.toString() + ", " +
        "especialidadeTecnica = '" + especialidadeTecnica + "' )";
    }
}