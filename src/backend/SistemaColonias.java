package backend;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class SistemaColonias implements Serializable {
    private static final long serialVersionUID = 1L;
   
    private final List<Colonia> colonias;
    private final List<Habitante> habitantes;
    private final List<GestorColonia> gestores;
    private final List<Administrador> administradores;
    private final List<Missao> missoes;
    private final List<Descoberta> descobertas;

    public SistemaColonias() {
        this.colonias = new ArrayList<>();
        this.habitantes = new ArrayList<>();
        this.gestores = new ArrayList<>();
        this.administradores = new ArrayList<>();
        this.missoes = new ArrayList<>();
        this.descobertas = new ArrayList<>();
    }

    public static void guardar(SistemaColonias sistema, String ficheiro) throws IOException {
        Objects.requireNonNull(sistema, "O sistema não pode ser nulo.");
        Objects.requireNonNull(ficheiro, "O nome do ficheiro não pode ser nulo.");

        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(ficheiro))) {
            oos.writeObject(sistema);
        }
    }

    public static SistemaColonias carregar(String ficheiro) {
        Objects.requireNonNull(ficheiro, "O nome do ficheiro não pode ser nulo.");

        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(ficheiro))) {
            SistemaColonias sistema = (SistemaColonias) ois.readObject();
            sistema.atualizarContadorId();
            return sistema;
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Erro ao carregar os dados: " + e.getMessage());
            return new SistemaColonias();
    }
    }

    private void atualizarContadorId() {
        int maxUtilizador = 0;
    
        for (Habitante h : habitantes) {
            if (h.getId() > maxUtilizador) maxUtilizador = h.getId();
        }
    
        for (GestorColonia g : gestores) {
            if (g.getId() > maxUtilizador) maxUtilizador = g.getId();
        }
    
        for (Administrador a : administradores) {
            if (a.getId() > maxUtilizador) maxUtilizador = a.getId();
        }
    
        Utilizador.setContadorId(maxUtilizador + 1);
    
        int maxColonia = 0;
    
        for (Colonia c : colonias) {
            if (c.getId() > maxColonia) maxColonia = c.getId();
        }
    
        Colonia.setContadorId(maxColonia + 1);

    
        int maxMissao = 0;
    
        for (Missao m : missoes) {
            if (m.getId() > maxMissao) maxMissao = m.getId();
        }
    
        Missao.setContadorId(maxMissao + 1);

    
        int maxDescoberta = 0;
    
        for (Descoberta d : descobertas) {
            if (d.getId() > maxDescoberta) maxDescoberta = d.getId();
        }
    
        Descoberta.setContadorId(maxDescoberta + 1);
        }

    private String normalizarEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("O email não pode estar vazio.");
        }
        return email.trim().toLowerCase();
    }

    public boolean emailExiste(String email) {
        if (email == null || email.isBlank()) {
            return false;
        }
    
        String alvo = email.trim().toLowerCase();

        for (Habitante h : habitantes) {
            if (h.getEmail() != null && alvo.equals(h.getEmail().trim().toLowerCase())) {
                return true;
            }
        }
    
        for (GestorColonia g : gestores) {
            if (g.getEmail() != null && alvo.equals(g.getEmail().trim().toLowerCase())) {
                return true;
            }
        }

    
        for (Administrador a : administradores) {
            if (a.getEmail() != null && alvo.equals(a.getEmail().trim().toLowerCase())) {
                return true;
            }
        }
        return false;
    }

    //tirei a função validarEmailUnico porque não a usávamos.

    public Utilizador autenticar(String email, String password) {
        if (email == null || email.isBlank() || password == null) {
            return null;
        }
        String alvo = email.trim().toLowerCase();

        for (Administrador a : administradores) {
            if (a.getEmail() != null && alvo.equals(a.getEmail().trim().toLowerCase())
                    && password.equals(a.getPassword())) {
                return a;
            }
        }
        for (GestorColonia g : gestores) {
            if (g.getEmail() != null && alvo.equals(g.getEmail().trim().toLowerCase())
                    && password.equals(g.getPassword())) {
                return g;
            }
        }
        for (Habitante h : habitantes) {
            if (h.getEmail() != null && alvo.equals(h.getEmail().trim().toLowerCase())
                    && password.equals(h.getPassword())) {
                return h;
            }
        }
        return null;
    }

    // =========================================================================
    // COLÓNIAS
    // =========================================================================

    public Colonia criarColonia(String nome, String planeta) {
        if (nome == null || nome.isBlank() || planeta == null || planeta.isBlank()) {
            return null;
        }
        String nomeLimpo = nome.trim();
        for (Colonia c : colonias) {
            if (c.getNome() != null && c.getNome().equalsIgnoreCase(nomeLimpo)) {
                return null;
            }
        }
        Colonia nova = new Colonia(nomeLimpo, planeta.trim());
        colonias.add(nova);
        return nova;
    }

    public void adicionarColonia(Colonia colonia) {
        if (colonia != null && !colonias.contains(colonia)) {
            colonias.add(colonia);
        }
    }

    public Colonia getColonia(int id) {
        for (Colonia c : colonias) {
            if (c.getId() == id) {
                return c;
            }
        }
        return null;
    }

    public List<Colonia> getColonias() {
        return Collections.unmodifiableList(colonias);
    }

    public List<Colonia> getTodasColonias() {
        return new ArrayList<>(colonias);
    }

    public boolean removerColonia(int id) {
        Colonia alvo = getColonia(id);
        if (alvo == null) { 
            return false; 
        } 
        List<Habitante> habitantesColonia = new ArrayList<>(alvo.getHabitantes()); 
        for (Habitante h : habitantesColonia) {
            removerHabitante(h.getId()); 
        } 
        return colonias.remove(alvo); 
    }

    // =========================================================================
    // HABITANTES, GESTORES E ADMINISTRADORES
    // =========================================================================

    public Habitante criarHabitante(String tipo, String nome, String email, String profissao,
                                      Colonia colonia, String detalhe, String password) {
        
        if (nome == null || nome.trim().isEmpty() 
            || email == null || email.trim().isEmpty() 
            || profissao == null || profissao.trim().isEmpty() 
            || colonia == null || password == null || password.trim().isEmpty()) { 
        return null;
        }
        if (getColonia(colonia.getId()) == null || emailExiste(email)) {
            return null;
        }

        String emailLimpo = normalizarEmail(email);
        String nomeLimpo = nome.trim();
        String profissaoLimpa = profissao.trim();
        String tipoLimpo = tipo == null ? "" : tipo.trim().toLowerCase();

        Habitante novo;
        String detalheLimpo = detalhe == null ? "" : detalhe.trim(); 
        if ("1".equals(tipoLimpo) || "cientista".equals(tipoLimpo)) { 
            novo = new Cientista(nomeLimpo, emailLimpo, profissaoLimpa, colonia, detalheLimpo, password); 
        } else if ("2".equals(tipoLimpo) || "engenheiro".equals(tipoLimpo)) { 
            novo = new Engenheiro(nomeLimpo, emailLimpo, profissaoLimpa, colonia, detalheLimpo, password); 
        } else if ("3".equals(tipoLimpo) || "explorador".equals(tipoLimpo)) {
            novo = new Explorador(nomeLimpo, emailLimpo, profissaoLimpa, colonia, password);
        } else {
            return null; 
        } 

        habitantes.add(novo);
        colonia.adicionarHabitante(novo);
        return novo;
    }

    public GestorColonia criarGestor(String nome, String email, String password) {
        if (nome == null || nome.trim().isEmpty()
            || email == null || email.trim().isEmpty() 
            || password == null || password.trim().isEmpty()
            || emailExiste(email)) {
        return null;
    }
        GestorColonia gestor = new GestorColonia(nome.trim(), normalizarEmail(email), password);
        gestores.add(gestor);
        return gestor;
    }

    public Administrador criarAdministrador(String nome, String email, String password) {
        if (nome == null || nome.trim().isEmpty() 
            || email == null || email.trim().isEmpty() 
            || password == null || password.trim().isEmpty()
            || emailExiste(email)) {
        return null;
    }
        Administrador admin = new Administrador(nome.trim(), normalizarEmail(email), password);
        administradores.add(admin);
        return admin;
    }

    public Habitante getHabitante(int id) {
        for (Habitante h : habitantes) {
            if (h.getId() == id) {
                return h;
            }
        }
        return null;
    }

    public GestorColonia getGestor(int id) {
        for (GestorColonia g : gestores) {
            if (g.getId() == id) {
                return g;
            }
        }
        return null;
    }

    public Administrador getAdministrador(int id) {
        for (Administrador a : administradores) {
            if (a.getId() == id) {
                return a;
            }
        }
        return null;
    }

    public boolean removerHabitante(int id) {
        Habitante alvo = getHabitante(id);
        if (alvo == null) {
            return false;
        }
        for (Missao m : missoes) {
            m.removerParticipante(alvo);
        }
        Iterator<Descoberta> it = descobertas.iterator();
        while (it.hasNext()) { 
            Descoberta d = it.next();
            if (d.getHabitante() != null && d.getHabitante().equals(alvo)) { 
                it.remove();
            } 
        } 
        if (alvo.getColonia() != null) {
            alvo.getColonia().removerHabitante(alvo);
        }
        return habitantes.remove(alvo);
    }

    public boolean removerGestor(int id) {
        GestorColonia alvo = getGestor(id); 
        if (alvo == null || alvo.getMissoesSupervisionadas() > 0) { 
            return false; 
        } 
        return gestores.remove(alvo); 
    }

    public boolean removerAdministrador(int id) {
        return administradores.removeIf(a -> a.getId() == id);
    }

    public List<Habitante> getHabitantes() {
        return Collections.unmodifiableList(habitantes);
    }

    public List<GestorColonia> getGestores() {
        return Collections.unmodifiableList(gestores);
    }

    public List<Administrador> getAdministradores() {
        return Collections.unmodifiableList(administradores);
    }

    // =========================================================================
    // MISSÕES
    // =========================================================================

    public Missao criarMissao(String designacao, String objetivo, GestorColonia gestor) {
        if (designacao == null || designacao.isBlank() || objetivo == null || objetivo.isBlank()
                || gestor == null || !gestores.contains(gestor)) {
            return null;
        }
        Missao missao = new Missao(designacao.trim(), objetivo.trim(), gestor);
        missoes.add(missao);
        gestor.adicionarMissao();
        return missao;
    }

    public Missao getMissao(int id) {
        for (Missao m : missoes) {
            if (m.getId() == id) {
                return m;
            }
        }
        return null;
    }

    public boolean adicionarParticipante(int missaoId, int habitanteId) {
        Missao missao = getMissao(missaoId);
        Habitante habitante = getHabitante(habitanteId);
        if (missao == null || habitante == null) {
            return false;
        }
        return missao.adicionarParticipante(habitante);
    }

    public boolean removerParticipante(int missaoId, int habitanteId) {
        Missao missao = getMissao(missaoId);
        Habitante habitante = getHabitante(habitanteId);
        if (missao == null || habitante == null) {
            return false;
        }
        return missao.removerParticipante(habitante);
    }

    public boolean alterarEstado(int missaoId, String novoEstado) {
        Missao missao = getMissao(missaoId);
        if (missao == null || novoEstado == null) {
            return false;
        }
        String estadoLimpo = novoEstado.trim().toLowerCase();
        boolean eraConcluida = Missao.CONCLUIDA.equals(missao.getEstado());
        boolean alterou = missao.setEstado(estadoLimpo);

        if (alterou && !eraConcluida && Missao.CONCLUIDA.equals(estadoLimpo)) {
            List<Colonia> contadas = new ArrayList<>();
            for (Habitante h : missao.getEquipa()) {
                Colonia c = h.getColonia();
                if (c != null && !contadas.contains(c)) {
                    contadas.add(c);
                    c.incrementarMissoesConcluidas();
                }
            }
        }
        return alterou;
    }

    public boolean removerMissao(int missaoId) {
        Missao missao = getMissao(missaoId);
        if (missao == null) {
            return false;
        }
        if (missao.getGestor() != null) {
            missao.getGestor().removerMissao();
        }
        descobertas.removeIf(d -> missao.equals(d.getMissao()));
        return missoes.remove(missao);
    }

    public List<Missao> getMissoes() {
        return Collections.unmodifiableList(missoes);
    }

    // =========================================================================
    // DESCOBERTAS
    // =========================================================================

    public Descoberta registarDescoberta(int missaoId, int habitanteId, String tipoDescoberta,
                                     String data, String descricao) {
        Missao missao = getMissao(missaoId);
        Habitante habitante = getHabitante(habitanteId);
        if (missao == null || habitante == null || !missao.temParticipante(habitante)
            || tipoDescoberta == null || tipoDescoberta.isBlank()
            || data == null || data.isBlank()
            || descricao == null || descricao.isBlank()) {
        return null;
        }

        Descoberta descoberta = new Descoberta(missao, habitante, tipoDescoberta.trim(),
            data.trim(), descricao.trim());
        descobertas.add(descoberta);
        return descoberta;
}

    public boolean removerDescoberta(int descobertaId) {
        return descobertas.removeIf(d -> d.getId() == descobertaId);
    }

    public List<Descoberta> getDescobertas() {
        return Collections.unmodifiableList(descobertas);
    }

    // =========================================================================
    // CONTAGENS E ESTATÍSTICAS
    // =========================================================================

    public int contarMissoes(Habitante h) {
        if (h == null) {
            return 0;
        }
        int total = 0;
        for (Missao m : missoes) {
            if (m.temParticipante(h)) {
                total++;
            }
        }
        return total;
    }

    public int contarDescobertas(Habitante h) {
        if (h == null) {
            return 0;
        }
        int total = 0;
        for (Descoberta d : descobertas) {
            if (h.equals(d.getHabitante())) {
                total++;
            }
        }
        return total;
    }

    public Map<String, Integer> estatisticasPorColonia(int coloniaId) {
        Colonia colonia = getColonia(coloniaId);
        int totalHabitantes = 0;
        int totalMissoes = 0;
        int totalDescobertas = 0;
        int missoesConcluidas = 0;

        if (colonia != null) {
            missoesConcluidas = colonia.getMissoesConcluidas();

            for (Habitante h : habitantes) {
                if (colonia.equals(h.getColonia())) {
                    totalHabitantes++;
                }
            }

            for (Missao m : missoes) {
                boolean envolveColonia = false;
                for (Habitante h : m.getEquipa()) {
                    if (colonia.equals(h.getColonia())) {
                        envolveColonia = true;
                        break;
                    }
                }
                if (envolveColonia) {
                    totalMissoes++;
                }
            }

            for (Descoberta d : descobertas) {
                if(d.getHabitante() != null && colonia.equals(d.getHabitante().getColonia())) {
                    totalDescobertas++;
                }
            }
        }

        Map<String, Integer> stats = new HashMap<>();
        stats.put("habitantes", totalHabitantes);
        stats.put("missoes", totalMissoes);
        stats.put("missoesConcluidas", missoesConcluidas);
        stats.put("descobertas", totalDescobertas);
        return stats;
    }

}