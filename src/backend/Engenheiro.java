package backend;

public class Engenheiro extends Habitante{
    private String especialidadeTecnica;

    public Engenheiro(String nome, String email, String profissao, Colonia colonia, String especialidadeTecnica){
        super(nome, email, profissao, colonia);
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
                "especialidadeTecnica = '" + especialidadeTecnica + ")";
    }
}