package backend;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;


public class SistemaColonias implements Serializable {
    private static final long serialVersionUID = 1L;
   
    private final List<Colonia> colonias;
    private final List<Habitante> habitantes;
    private final List<GestorColonia> gestores;
    private final List<Administrador> administradores;
    private final List<Missao> missoes;
    private final List<Descoberta> descobertas;
    public SistemaColonias() { //construtor que inicializa as listas de entidades do sistema
        this.colonias = new ArrayList<>();
        this.habitantes = new ArrayList<>();
        this.gestores = new ArrayList<>();
        this.administradores = new ArrayList<>();
        this.missoes = new ArrayList<>();
        this.descobertas = new ArrayList<>();
    }

    public static void guardar(SistemaColonias sistema, String ficheiro) throws IOException { 
        if (sistema == null || ficheiro == null) { //verifica se o sistema ou o ficheiro são nulos, e lança uma exceção IOException com uma mensagem apropriada
            throw new IOException("Sistema ou ficheiro inválido.");
        }
        ObjectOutputStream oos = null; //criar stream para escrever o objeto no ficheiro
        try{ //bloco try-finally para garantir que a stream será fechada mesmo que haja uma exceção
            oos=new ObjectOutputStream(new FileOutputStream(ficheiro)); //criar stream para escrever o objeto no ficheiro
            oos.writeObject(sistema); //escrever o objeto sistema no ficheiro
        }finally{ //garantia de que a stream será fechada mesmo que haja uma exceção
            if(oos!=null){
                oos.close();//fechar sempre a stream para não haver leaks de memória
            }
        }
    }

    public static SistemaColonias carregar(String ficheiro){ 
        if (ficheiro == null || ficheiro.trim().isEmpty()) { //se o ficheiro é nulo ou vazio, retorna um novo objeto SistemaColonias
            return new SistemaColonias();
        }
        
        ObjectInputStream ois = null; //criar stream para ler o objeto do ficheiro
        try { 
            ois = new ObjectInputStream(new FileInputStream(ficheiro)); //criar stream para ler o objeto do ficheiro
            SistemaColonias sistema = (SistemaColonias) ois.readObject();//ler o objeto do ficheiro e fazer cast para SistemaColonias
            sistema.atualizarContadorId();//atualizar o contador de IDs para garantir que os novos objetos criados terão IDs únicos
            return sistema;
        } catch (FileNotFoundException e) { //se o ficheiro não for encontrado, retorna um novo objeto SistemaColonias
            return new SistemaColonias(); // primeira execução: ainda não há ficheiro
        } catch (IOException | ClassNotFoundException e) { //se houver algum erro ao ler o ficheiro ou ao fazer cast, imprime uma mensagem de erro e retorna um novo objeto SistemaColonias
            System.out.println("Erro ao carregar os dados: " + e.getMessage());
            return new SistemaColonias();
        } finally { //garantia de que a stream será fechada mesmo que haja uma exceção
            if (ois != null) { //verifica se a stream não é nula antes de tentar fechá-la
                try { 
                    ois.close(); // fechar sempre a stream
                } catch (IOException e) { //se houver algum erro ao fechar a stream, imprime uma mensagem de erro
                    System.out.println("Erro ao fechar o ficheiro: " + e.getMessage());
                }
            }
        }
    }

    private void atualizarContadorId() { //permite encontrar o maior ID usado em cada tipo de entidade e atualizar o contador de IDs para garantir que os novos objetos criados terão IDs únicos
        int maxUtilizador = 0;
    
        for (Habitante h : habitantes) { //for para percorrer a lista de habitantes e encontrar o maior ID usado
            if (h.getId() > maxUtilizador) maxUtilizador = h.getId();
        }
    
        for (GestorColonia g : gestores) { //para percorrer lista de gestores e encontrar o maior ID usado
            if (g.getId() > maxUtilizador) maxUtilizador = g.getId();
        }
    
        for (Administrador a : administradores) { //lista de administradores e encontrar o maior ID usado
            if (a.getId() > maxUtilizador) maxUtilizador = a.getId();
        }
    
        Utilizador.setContadorId(maxUtilizador + 1); //atualiza o contador de IDs para garantir que os novos objetos criados terão IDs únicos
    
        int maxColonia = 0;
    
        for (Colonia c : colonias) { //percorre a lista de colônias e encontra o maior ID usado
            if (c.getId() > maxColonia) maxColonia = c.getId();
        }
    
        Colonia.setContadorId(maxColonia + 1); //atualiza o contador de IDs para garantir que os novos objetos criados terão IDs únicos
    
        int maxMissao = 0;
    
        for (Missao m : missoes) { //percorre a lista de missões e encontra o maior ID usado
            if (m.getId() > maxMissao) maxMissao = m.getId();
        }
    
        Missao.setContadorId(maxMissao + 1);
    
        int maxDescoberta = 0;
    
        for (Descoberta d : descobertas) {
            if (d.getId() > maxDescoberta) maxDescoberta = d.getId();
        }
    
        Descoberta.setContadorId(maxDescoberta + 1);
    }

    private String normalizarEmail(String email) { //remove espaços em branco e converte para minúsculas
        if (email == null || email.trim().isEmpty()) {
            return ""; // Retorna uma string vazia para emails nulos ou vazios
        }
        return email.trim().toLowerCase();
    }

    // um email válido tem um único '@', com texto antes e depois, e termina em ".pt"
    public static boolean emailValido(String email) {
        return email != null && email.trim().toLowerCase().matches("^[^@\\s]+@[^@\\s]+\\.pt$");
    }

    public boolean emailExiste(String email) { //verifica se o email já existe entre os habitantes, gestores ou administradores
        if (email == null || email.trim().isEmpty()) { //se nulo ou vazio, retorna false
            return false;
        }
    
        String alvo = email.trim().toLowerCase(); //normaliza o email para comparação
        for (Habitante h : habitantes) { //percorre lista de habitantes e verifica se o email já existe
            if (h.getEmail() != null && alvo.equals(h.getEmail().trim().toLowerCase())) {  //se não for null e for igual ao email normalizado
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
        if (email == null || email.trim().isEmpty() || password == null) { 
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
    public Colonia criarColonia(String nome, String planeta) throws DuplicadoException, DadosInvalidosException {
        if (nome == null || nome.trim().isEmpty() || planeta == null || planeta.trim().isEmpty()) { 
            throw new DadosInvalidosException("Nome da colónia e planeta são obrigatórios.");
        }
        String nomeLimpo = nome.trim();
        for (Colonia c : colonias) {
            if (c.getNome() != null && c.getNome().equalsIgnoreCase(nomeLimpo)) {
                throw new DuplicadoException("Já existe uma colónia com o nome: " + nomeLimpo);
            }
        }
        Colonia nova = new Colonia(nomeLimpo, planeta.trim());
        colonias.add(nova);
        return nova;
    }


    public Colonia getColonia(int id) throws NaoEncontradoException {
        Colonia c = (Colonia) procurarPorId(colonias, id);
        if (c == null) {
            throw new NaoEncontradoException("Colónia não encontrada com o ID: " + id);
        }
        return c;
    }

    // Procura, numa lista de entidades identificáveis, a que tem o ID indicado (ou null)
    private Identificavel procurarPorId(List<? extends Identificavel> lista, int id) {
        for (Identificavel item : lista) {
            if (item.getId() == id) {
                return item;
            }
        }
        return null;
    }

    public List<Colonia> getColonias() {
        return new ArrayList<>(colonias);
    }


    public boolean removerColonia(int id) {
        try { 
            Colonia alvo = getColonia(id);
            List<Habitante> habitantesColonia = new ArrayList<>(alvo.getHabitantes());
            for (Habitante h : habitantesColonia) {
                removerHabitante(h.getId());
            }
            return colonias.remove(alvo);
        } catch (NaoEncontradoException e) {
            return false;
        }
    }
    
    // =========================================================================
    // HABITANTES, GESTORES E ADMINISTRADORES
    // =========================================================================
    public Habitante criarHabitante(String tipo, String nome, String email, String profissao,
                                      Colonia colonia, String detalhe, String password) {
        
        if (nome == null || nome.trim().isEmpty() 
            || email == null || email.trim().isEmpty() 
            || profissao == null || profissao.trim().isEmpty() 
            || colonia == null || password == null || password.trim().isEmpty()
            || !emailValido(email)) { 
        return null;
        }
        try {  //exception ao ver se a colónia existe, se não existir, devolve null.
            getColonia(colonia.getId()); 
        } catch (NaoEncontradoException e) { 
            return null; 
        }
        if (emailExiste(email)) { 
            return null; 
        }
        String emailLimpo = normalizarEmail(email);
        String nomeLimpo = nome.trim();
        String profissaoLimpa = profissao.trim();
        String tipoLimpo = tipo == null ? "" : tipo.trim().toLowerCase();
        Habitante novo;
        String detalheLimpo = detalhe == null ? "" : detalhe.trim(); 
        if ("1".equals(tipoLimpo) || "cientista".equals(tipoLimpo)) { 
            if (detalheLimpo.isEmpty()) {
                return null; // campo específico obrigatório
            }
            novo = new Cientista(nomeLimpo, emailLimpo, profissaoLimpa, colonia, detalheLimpo, password); 
        } else if ("2".equals(tipoLimpo) || "engenheiro".equals(tipoLimpo)) { 
            if (detalheLimpo.isEmpty()) {
                return null; // campo específico obrigatório
            }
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
            || !emailValido(email)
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
            || !emailValido(email)
            || emailExiste(email)) {
            return null;
        }
        Administrador admin = new Administrador(nome.trim(), normalizarEmail(email), password);
        administradores.add(admin);
        return admin;
    }

    public Habitante getHabitante(int id) {
        return (Habitante) procurarPorId(habitantes, id);
    }

    public GestorColonia getGestor(int id) {
        return (GestorColonia) procurarPorId(gestores, id);
    }

    public Administrador getAdministrador(int id) {
        return (Administrador) procurarPorId(administradores, id);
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

        boolean removido = habitantes.remove(alvo);
        atualizarMissoesConcluidas();
        return removido;
    }

    public boolean removerGestor(int id) {
        GestorColonia alvo = getGestor(id); 
        if (alvo == null || alvo.getMissoesSupervisionadas() > 0) { 
            return false; 
        } 
        return gestores.remove(alvo); 
    }

    public boolean removerAdministrador(int id) {
        Administrador alvo = getAdministrador(id);
        return alvo != null && administradores.remove(alvo);
    }

    public List<Habitante> getHabitantes() {
        return new ArrayList<>(habitantes);
    }

    public List<GestorColonia> getGestores() {
        return new ArrayList<>(gestores);
    }

    public List<Administrador> getAdministradores() {
        return new ArrayList<>(administradores);
    }


    // =========================================================================
    // MISSÕES
    // =========================================================================
    public Missao criarMissao(String designacao, String objetivo, GestorColonia gestor) {
        if (designacao == null || designacao.trim().isEmpty() || objetivo == null || objetivo.trim().isEmpty()
                || gestor == null || !gestores.contains(gestor)) {
            return null;
        }
        Missao missao = new Missao(designacao.trim(), objetivo.trim(), gestor);
        missoes.add(missao);
        gestor.adicionarMissao();
        return missao;
    }

    public Missao getMissao(int id) {
        return (Missao) procurarPorId(missoes, id);
    }

    public boolean adicionarParticipante(int missaoId, int habitanteId) {
        Missao missao = getMissao(missaoId);
        Habitante habitante = getHabitante(habitanteId);
        if (missao == null || habitante == null || Missao.CONCLUIDA.equals(missao.getEstado())) {
            return false;
        }
        return missao.adicionarParticipante(habitante);
    }

    public boolean removerParticipante(int missaoId, int habitanteId) {
        Missao missao = getMissao(missaoId);
        Habitante habitante = getHabitante(habitanteId);
        if (missao == null || habitante == null || Missao.CONCLUIDA.equals(missao.getEstado())) {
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
        
        if (Missao.CONCLUIDA.equals(missao.getEstado()) && !Missao.CONCLUIDA.equals(estadoLimpo)) {
            return false;
        }
        boolean alterou = missao.setEstado(estadoLimpo);
        atualizarMissoesConcluidas();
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
        Iterator<Descoberta> it = descobertas.iterator();
        while (it.hasNext()) { 
            Descoberta d = it.next(); 
            if (missao.equals(d.getMissao())) { 
                it.remove(); 
            } 
        } 
        
        boolean removida = missoes.remove(missao);
        atualizarMissoesConcluidas();
        return removida;
    }
    public List<Missao> getMissoes() {
        return new ArrayList<>(missoes);
    }

    public int contarMissoesRealizadas(Habitante h) {
        if (h == null) {
            return 0;
        }
        int total = 0;
        for (Missao m : missoes) {
            if (m.temParticipante(h) && Missao.CONCLUIDA.equals(m.getEstado())) {
                total++;
            }
        }
        return total;
    }


     // Indica se algum participante da missão pertence à colónia
    private boolean missaoEnvolveColonia(Missao missao, Colonia colonia) {
        for (Habitante h : missao.getEquipa()) {
            if (colonia.equals(h.getColonia())) {
                return true;
            }
        }
        return false;
    }
    
    // =========================================================================
    // DESCOBERTAS
    // =========================================================================
    public Descoberta registarDescoberta(int missaoId, int habitanteId, String tipoDescoberta,
                                     String data, String descricao) {
        Missao missao = getMissao(missaoId);
        Habitante habitante = getHabitante(habitanteId);
        if (missao == null || habitante == null || !missao.temParticipante(habitante)
            || Missao.PLANEADA.equals(missao.getEstado())
            || tipoDescoberta == null || tipoDescoberta.trim().isEmpty()
            || data == null || data.trim().isEmpty()
            || descricao == null || descricao.trim().isEmpty()) {
        return null;
        }
        Descoberta descoberta = new Descoberta(missao, habitante, tipoDescoberta.trim(),
            data.trim(), descricao.trim());
        descobertas.add(descoberta);
        return descoberta;
    }

    public boolean removerDescoberta(int descobertaId) {
        Descoberta alvo = (Descoberta) procurarPorId(descobertas, descobertaId);
        return alvo != null && descobertas.remove(alvo);
    }

    public List<Descoberta> getDescobertas() {
        return new ArrayList<>(descobertas);
    }

    //-----------------------------------//
        // ---------- Filtros por perfil ----------
    public List<Missao> getMissoesDoGestor(GestorColonia gestor) { //para garantir que o gestor só mexe nas suas missões, e não nas dos outros gestores.
        List<Missao> resultado = new ArrayList<>();
        for (Missao m : missoes) {
            if (m.getGestor().equals(gestor)) {
                resultado.add(m);
            }
        }
        return resultado;
    }

    public List<Missao> getMissoesDoHabitante(Habitante habitante) {
        List<Missao> resultado = new ArrayList<>();
        for (Missao m : missoes) {
            if (m.temParticipante(habitante)) {
                resultado.add(m);
            }
        }
        return resultado;
    }


    // ---------- Edições ----------
    // campos vazios = manter o valor atual
    public Colonia editarColonia(int id, String novoNome, String novoPlaneta) throws NaoEncontradoException, DadosInvalidosException, DuplicadoException {
        Colonia c = getColonia(id);
        String nome = (novoNome == null) ? "" : novoNome.trim();
        String planeta = (novoPlaneta == null) ? "" : novoPlaneta.trim();
        if (nome.isEmpty() && planeta.isEmpty()) {
            throw new DadosInvalidosException("Indique pelo menos um campo a alterar.");
        }
        if (!nome.isEmpty()) {
            for (Colonia outra : colonias) {
                if (outra.getId() != c.getId() && outra.getNome().equalsIgnoreCase(nome)) {
                 throw new DuplicadoException("Já existe uma colónia com o nome: " + nome);
                }
            }
            c.setNome(nome);
        }
        if (!planeta.isEmpty()) {
            c.setPlaneta(planeta);
        }
        return c;
    }

    // campos vazios = manter o valor atual; só altera depois de validar tudo
    public void editarDadosHabitante(Habitante h, String nome, String email,
                                 String profissao, String password)
            throws DadosInvalidosException, DuplicadoException {
        if (h == null || !habitantes.contains(h)) {
            throw new DadosInvalidosException("Habitante inválido.");
        }
        String emailNovo = normalizarEmail(email); // devolve "" se vazio
        if (!emailNovo.isEmpty() && !emailValido(emailNovo)) {
            throw new DadosInvalidosException("Email inválido: tem de conter '@' e terminar em '.pt'.");
        }
        if (!emailNovo.isEmpty() && !emailNovo.equalsIgnoreCase(h.getEmail())
                && emailExiste(emailNovo)) {
            throw new DuplicadoException("O email " + emailNovo + " já está registado.");
        }
        if (nome != null && !nome.trim().isEmpty()) {
            h.setNomeCompleto(nome.trim());
        }
        if (!emailNovo.isEmpty()) {
            h.setEmail(emailNovo);
        }
        if (profissao != null && !profissao.trim().isEmpty()) {
            h.setProfissao(profissao.trim());
        }
        if (password != null && !password.trim().isEmpty()) {
            h.setPassword(password);
        }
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
        Colonia colonia = null;
        try { //exception ao ver se a colónia existe, se não existir, devolve null.
            colonia = getColonia(coloniaId); 
        } catch (NaoEncontradoException e) { 
            colonia = null; 
        }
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




    // Recalcula, a partir dos dados do sistema, as missões concluídas de cada colónia
    private void atualizarMissoesConcluidas() {
            for (Colonia c : colonias) {
                int total = 0;
                for (Missao m : missoes) {
                    if (Missao.CONCLUIDA.equals(m.getEstado()) && missaoEnvolveColonia(m, c)) {
                        total++;
                    }
                }
                c.setMissoesConcluidas(total);
            }
        }
    }