package backend;

import java.util.ArrayList;
import java.util.List;
import java.util.HashMap;
import java.util.Map;
import java.io.Serializable;

public class SistemaColonias implements Serializable {
    private static final long serialVersionUID = 1L;
    private Map<Integer, Colonia> colonias;

    public SistemaColonias() {
        this.colonias = new HashMap<>();
    }

    public void adicionarColonia(Colonia colonia) {
        colonias.put(colonia.getId(), colonia);
    }

    public Colonia getColonia(int id) {
        return colonias.get(id);
    }


    public List<Colonia> getTodasColonias() {
        return new ArrayList<>(colonias.values());
    }

    public void removerColonia(int id) {
        colonias.remove(id);
    }

    
    public class SistemaColonias(){

    }

}