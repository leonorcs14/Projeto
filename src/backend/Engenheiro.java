package backend;

public class Engenheiro extends Habitante{
    private String especialidadeTecnica;

    public Engenheiro(String nome, String email, String profissao, String especialidadeTecnica){
        super(nome, email, profissao);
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