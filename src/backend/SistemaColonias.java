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

    //grava o sistema no ficheiro (static: não precisa de um objeto). Lança IOException se falhar
    public static void guardar(SistemaColonias sistema, String ficheiro) throws IOException { 
        if (sistema == null || ficheiro == null) { //verifica se o sistema ou o ficheiro são nulos, e lança uma exceção IOException com uma mensagem apropriada
            throw new IOException("Sistema ou ficheiro inválido.");
        }
        //Stream de escrita: começa a null oara o finally poder verificar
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
    //login: devolve o utilizador se o email e password estiverem certos, ou null.
    public Utilizador autenticar(String email, String password) { 
        if (email == null || email.trim().isEmpty() || password == null) { //se
            return null;
        }
        String alvo = email.trim().toLowerCase(); //normalizar email
        for (Administrador a : administradores) { //procura nos administradores
            if (a.getEmail() != null && alvo.equals(a.getEmail().trim().toLowerCase())
                    && password.equals(a.getPassword())) {
                return a; //login de administrador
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
        return null; //nenhuma correspondência: credenciais inválidas
    }


    // =========================================================================
    // COLÓNIAS
    // =========================================================================
    //cria uma colonia, lança exceção se os dados forem inválidos ou o nome já existir
    public Colonia criarColonia(String nome, String planeta) throws DuplicadoException, DadosInvalidosException {
        if (nome == null || nome.trim().isEmpty() || planeta == null || planeta.trim().isEmpty()) { //nome e planeta são obrigatórios
            throw new DadosInvalidosException("Nome da colónia e planeta são obrigatórios.");
        } 
        String nomeLimpo = nome.trim(); //nome sem espaços nas pontas
        for (Colonia c : colonias) { //percorre as colónias existentes
            if (c.getNome() != null && c.getNome().equalsIgnoreCase(nomeLimpo)) { //compara nomes sem distinguir maiúsculas
                throw new DuplicadoException("Já existe uma colónia com o nome: " + nomeLimpo);
            }
        }
        Colonia nova = new Colonia(nomeLimpo, planeta.trim()); //cria colónia (id gerado no construtor)
        colonias.add(nova); //guarda-a na lista
        return nova; //devolve a colónia criada
    }

    //procura pelo ID, lança exceção se não existir
    public Colonia getColonia(int id) throws NaoEncontradoException {
        Colonia c = (Colonia) procurarPorId(colonias, id); //usa o procurarPorId e converte o resultado para Colonia
        if (c == null) { //se não encontrou
            throw new NaoEncontradoException("Colónia não encontrada com o ID: " + id);
        }
        return c;
    }

    // Procura, numa lista de entidades identificáveis, a que tem o ID indicado (ou null)
    //Método genérico: procura em qualquer lista de objetos com getId() (graças à interface Identificavel).
    private Identificavel procurarPorId(List<? extends Identificavel> lista, int id) {
        for (Identificavel item : lista) { // percorre lista
            if (item.getId() == id) { //se id coincide
                return item; //devolve esse objeto
            }
        }
        return null;
    }

    public List<Colonia> getColonias() { 
        return new ArrayList<>(colonias);//devolve cópia da lista (a original fica protegida)
    }

    //remove uma colónia e todos os seus habitantes
    public boolean removerColonia(int id) {
        try { 
            Colonia alvo = getColonia(id); //obtém a colónia
            List<Habitante> habitantesColonia = new ArrayList<>(alvo.getHabitantes()); //copia lista de habitantes
            for (Habitante h : habitantesColonia) { //para cada habitante da colónia
                removerHabitante(h.getId()); //remove-o do sistema (e das missões e descobertas)
            }
            return colonias.remove(alvo); //remove colónia e devolve true
        } catch (NaoEncontradoException e) { //se colónia não existir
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
        return null; //dados inválidos não cria
        }
        try {  //exception ao ver se a colónia existe, se não existir, devolve null.
            getColonia(colonia.getId()); 
        } catch (NaoEncontradoException e) {  // se não existir
            return null; 
        }
        if (emailExiste(email)) { //email já registado por outro utilizador
            return null; 
        }
        String emailLimpo = normalizarEmail(email); //email em minusculas e sme espaços
        String nomeLimpo = nome.trim(); //nome sem espaços nas pontas
        String profissaoLimpa = profissao.trim(); //profissão sem espaços nas pontas
        String tipoLimpo = tipo == null ? "" : tipo.trim().toLowerCase(); //tipo em minúsculas (aceita '1' ou 'cientista')
        Habitante novo; //variável que vai guardar o habitante criado
        String detalheLimpo = detalhe == null ? "" : detalhe.trim(); //campo específico limpo
        if ("1".equals(tipoLimpo) || "cientista".equals(tipoLimpo)) {  //se o tipo é cientista
            if (detalheLimpo.isEmpty()) { //área científica é obrigatória
                return null; // campo específico obrigatório
            }
            novo = new Cientista(nomeLimpo, emailLimpo, profissaoLimpa, colonia, detalheLimpo, password); //cria cientístia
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
        habitantes.add(novo); //guarda o habitante na lista do sistema
        colonia.adicionarHabitante(novo); //e na lista da colónia
        return novo; //devolve habitante criado
    }

    public GestorColonia criarGestor(String nome, String email, String password) {
        if (nome == null || nome.trim().isEmpty()
            || email == null || email.trim().isEmpty() 
            || password == null || password.trim().isEmpty()
            || !emailValido(email)
            || emailExiste(email)) {
            return null;
        }
        //cria gestor com email normalizado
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
        //cria administrador com email normalizado
        Administrador admin = new Administrador(nome.trim(), normalizarEmail(email), password);
        administradores.add(admin);
        return admin;
    }

    //procura habitante pelo ID (ou null)
    public Habitante getHabitante(int id) {
        //procura e converte para Habitante
        return (Habitante) procurarPorId(habitantes, id);
    }

    //procura gestor pelo ID (ou null)
    public GestorColonia getGestor(int id) {
        //procura e converte para GestorColonia
        return (GestorColonia) procurarPorId(gestores, id);
    }

    public Administrador getAdministrador(int id) {
        return (Administrador) procurarPorId(administradores, id);
    }

    //remove habitante e tudo o que depende dele
    public boolean removerHabitante(int id) {
        Habitante alvo = getHabitante(id);  //procura
        if (alvo == null) { //se não existe
            return false;
        }
        for (Missao m : missoes) { //percorre todas as missões
            m.removerParticipante(alvo); //retira habitante da equipa de cada uma
        }
        //Iterator: permite remover da lista enquanto se percorre
        Iterator<Descoberta> it = descobertas.iterator();
        //percorre as descobertas
        while (it.hasNext()) { 
            Descoberta d = it.next(); //obtém descoberta seguinte
            //se foi feita por este habitante...
            if (d.getHabitante() != null && d.getHabitante().equals(alvo)) { 
                it.remove(); //apaga descoberta
            } 
        } 
        if (alvo.getColonia() != null) { //se habitante tem colónia
            alvo.getColonia().removerHabitante(alvo); //retira-o da lista de habitantes dela
        }

        boolean removido = habitantes.remove(alvo); //remove da lista geral
        atualizarMissoesConcluidas(); //recalcula missões concluidas de cada colónia
        return removido; //devolve resultado
    }

    public boolean removerGestor(int id) { //remove gestor (se não tiver missões)
        GestorColonia alvo = getGestor(id);  //procura gestor
        if (alvo == null || alvo.getMissoesSupervisionadas() > 0) { //não existe ou ainda supervisiona missões
            return false; //não remove
        } 
        return gestores.remove(alvo); //remove e devolve true
    }

    // Remove um administrador.
    public boolean removerAdministrador(int id) {
        // Procura o administrador.
        Administrador alvo = getAdministrador(id);
        // Remove se existir e devolve o resultado.
        return alvo != null && administradores.remove(alvo);
    }

    // Devolve os habitantes.
    public List<Habitante> getHabitantes() {
        // Devolve uma cópia da lista.
        return new ArrayList<>(habitantes);
    }

    // Devolve os gestores.
    public List<GestorColonia> getGestores() {
        // Devolve uma cópia da lista.
        return new ArrayList<>(gestores);
    }

    // Devolve os administradores.
    public List<Administrador> getAdministradores() {
        // Devolve uma cópia da lista.
        return new ArrayList<>(administradores);
    }


    // =========================================================================
    // MISSÕES
    // =========================================================================
    // Cria uma missão supervisionada por um gestor. Devolve null se os dados forem inválidos.
    public Missao criarMissao(String designacao, String objetivo, GestorColonia gestor) {
        // Designação e objetivo não podem ser vazios...
        if (designacao == null || designacao.trim().isEmpty() || objetivo == null || objetivo.trim().isEmpty()
                // ...e o gestor tem de existir no sistema.
                || gestor == null || !gestores.contains(gestor)) {
            // Inválido: não cria.
            return null;
        }
        // Cria a missão (começa 'planeada').
        Missao missao = new Missao(designacao.trim(), objetivo.trim(), gestor);
        // Guarda-a na lista.
        missoes.add(missao);
        // Soma 1 às missões supervisionadas pelo gestor.
        gestor.adicionarMissao();
        // Devolve a missão.
        return missao;
    }

     // Procura uma missão pelo ID (ou null).
    public Missao getMissao(int id) {
        // Procura e converte para Missao.
        return (Missao) procurarPorId(missoes, id);
    }

    // Adiciona um habitante à equipa de uma missão (regra: não se mexe em missões concluídas).
    public boolean adicionarParticipante(int missaoId, int habitanteId) {
        // Procura a missão.
        Missao missao = getMissao(missaoId);
        // Procura o habitante.
        Habitante habitante = getHabitante(habitanteId);
        // Se um dos dois não existe, ou a missão já está concluída...
        if (missao == null || habitante == null || Missao.CONCLUIDA.equals(missao.getEstado())) {
            // ...não faz nada.
            return false;
        }
        // Delega na Missao, que rejeita se o habitante já estiver na equipa.
        return missao.adicionarParticipante(habitante);
    }

    // Remove um habitante da equipa de uma missão (também bloqueado em missões concluídas).
    public boolean removerParticipante(int missaoId, int habitanteId) {
        // Procura a missão.
        Missao missao = getMissao(missaoId);
        // Procura o habitante.
        Habitante habitante = getHabitante(habitanteId);
        // Se um dos dois não existe, ou a missão já está concluída
        if (missao == null || habitante == null || Missao.CONCLUIDA.equals(missao.getEstado())) {
            // não faz nada.
            return false;
        }
        // Delega na Missao.
        return missao.removerParticipante(habitante);
    }

    //muda estador da missão (planeada, em curso, concluída)
    public boolean alterarEstado(int missaoId, String novoEstado) {
        Missao missao = getMissao(missaoId); //procura missão
        if (missao == null || novoEstado == null) { //missão não existe ou estado null
            return false;
        }
        String estadoLimpo = novoEstado.trim().toLowerCase(); //normaliza testo do estado
        
        //regra - uma missão concluída não pode ser reaberta
        if (Missao.CONCLUIDA.equals(missao.getEstado()) && !Missao.CONCLUIDA.equals(estadoLimpo)) {
            return false; //recusa
        }
        boolean alterou = missao.setEstado(estadoLimpo); //valida se o estado é um dos três
        atualizarMissoesConcluidas(); //recalcula 
        return alterou; //devolve se a alteração foi feita
    }

    public boolean removerMissao(int missaoId) { //remive missão e suas descobertas
        Missao missao = getMissao(missaoId); //procura missão
        if (missao == null) { //se não existe
            return false;
        }
        if (missao.getGestor() != null) { //se tem gestor
            missao.getGestor().removerMissao(); //diminui contador de missões supervisionadas
        }
        //iteratr para apagar descobertas enquanto se percorre a lista
        Iterator<Descoberta> it = descobertas.iterator();
        while (it.hasNext()) {  //percorre descobertas
            Descoberta d = it.next(); //obtém descoberta seguinte
            if (missao.equals(d.getMissao())) {  //se pertence a esta missão
                it.remove(); //apaga-a
            } 
        } 
        
        //remove missão da lista
        boolean removida = missoes.remove(missao); 
        atualizarMissoesConcluidas();//recalcula
        return removida;//devolve resultado
    }

    public List<Missao> getMissoes() {
        return new ArrayList<>(missoes); //devolve cópia da lista de todas as missões
    }

    //conta missões concluídas em que o habitante participa
    public int contarMissoesRealizadas(Habitante h) {
        if (h == null) {
            return 0;
        }
        int total = 0;
        for (Missao m : missoes) { //percorre missões
            //se habitante participa e missão concluída
            if (m.temParticipante(h) && Missao.CONCLUIDA.equals(m.getEstado())) {
                total++;
            }
        }
        return total;
    }


     // Indica se algum participante da missão pertence à colónia
    private boolean missaoEnvolveColonia(Missao missao, Colonia colonia) {
        for (Habitante h : missao.getEquipa()) { //percorre equipa da missão
            if (colonia.equals(h.getColonia())) { //se habitante pertence à colonia
                return true; //colónia está envolvida
            }
        }
        return false; //nenhum participante é da colónia
    }
    
    // =========================================================================
    // DESCOBERTAS
    // =========================================================================
    // Regista uma descoberta numa missão. Devolve null se alguma regra falhar.
    public Descoberta registarDescoberta(int missaoId, int habitanteId, String tipoDescoberta,
                                     String data, String descricao) {
        Missao missao = getMissao(missaoId); //procura missão
        Habitante habitante = getHabitante(habitanteId); // procura habitante
        if (missao == null || habitante == null || !missao.temParticipante(habitante)
            || Missao.PLANEADA.equals(missao.getEstado())
            || tipoDescoberta == null || tipoDescoberta.trim().isEmpty()
            || data == null || data.trim().isEmpty()
            || descricao == null || descricao.trim().isEmpty()) {
        return null; //alguma regra falhou, não regista
        }

        //cria descoberta (ID gerado no construtor)
        Descoberta descoberta = new Descoberta(missao, habitante, tipoDescoberta.trim(),
            data.trim(), descricao.trim());
        descobertas.add(descoberta); //guarda na lista
        return descoberta; //devolve a descoberta
    }

    // Remove uma descoberta pelo ID (ainda sem opção no menu).
    public boolean removerDescoberta(int descobertaId) {
        // Procura a descoberta.
        Descoberta alvo = (Descoberta) procurarPorId(descobertas, descobertaId);
        // Remove se existir e devolve o resultado.
        return alvo != null && descobertas.remove(alvo);
    }

    // Devolve todas as descobertas.
    public List<Descoberta> getDescobertas() {
        // Devolve uma cópia da lista.
        return new ArrayList<>(descobertas);
    }

    //-----------------------------------//
        // ---------- Filtros por perfil ----------
    // Devolve só as missões de um gestor (para ele não ver nem mexer nas dos outros).
    public List<Missao> getMissoesDoGestor(GestorColonia gestor) { //para garantir que o gestor só mexe nas suas missões, e não nas dos outros gestores.
        List<Missao> resultado = new ArrayList<>(); //lista de resultado (vazia no início)
        for (Missao m : missoes) { //percorre missões
            if (m.getGestor().equals(gestor)) { //se gestor da missão é gestor
                resultado.add(m); //adiciona resultado
            }
        }
        return resultado; //devolve missões do gestor
    }

    //devolve só as missões em que o habitante participa
    public List<Missao> getMissoesDoHabitante(Habitante habitante) {
        List<Missao> resultado = new ArrayList<>();
        for (Missao m : missoes) {
            if (m.temParticipante(habitante)) { //se habitante está na equipa
                resultado.add(m); //adiciona ao resultado
            }
        }
        return resultado; //devolve missões do habitante
    }


    // ---------- Edições ----------
    // campos vazios = manter o valor atual
    //edita nome e/ou planeta de uma colónia. Pode lançar três exceções
    public Colonia editarColonia(int id, String novoNome, String novoPlaneta) throws NaoEncontradoException, DadosInvalidosException, DuplicadoException {
        Colonia c = getColonia(id); //procura colónia (lança NaoEncontradoException se nãoe xistir)
        String nome = (novoNome == null) ? "" : novoNome.trim(); //novo nome limpo
        String planeta = (novoPlaneta == null) ? "" : novoPlaneta.trim(); //novo planeta limpo
        if (nome.isEmpty() && planeta.isEmpty()) { //se não indicou nada lança exceção
            throw new DadosInvalidosException("Indique pelo menos um campo a alterar.");
        }
        if (!nome.isEmpty()) { //se indicou novo nome
            for (Colonia outra : colonias) { //verifica outras colónias
                if (outra.getId() != c.getId() && outra.getNome().equalsIgnoreCase(nome)) { //se outra colónia já tem esse nome
                    throw new DuplicadoException("Já existe uma colónia com o nome: " + nome);
                }
            }
            c.setNome(nome); //atualiza nome
        }
        if (!planeta.isEmpty()) { //se indicou outro planeta
            c.setPlaneta(planeta); //atualiza planeta
        }
        return c; //devolve colónia editada
    }

    // campos vazios = manter o valor atual; só altera depois de validar tudo
    // Edita os dados de um habitante (campos vazios mantêm o valor). Valida tudo antes de alterar
    public void editarDadosHabitante(Habitante h, String nome, String email,
                                 String profissao, String password)
            throws DadosInvalidosException, DuplicadoException {
        // Habitante inválido ou que não existe no sistema.
        if (h == null || !habitantes.contains(h)) {
            // Lança exceção.
            throw new DadosInvalidosException("Habitante inválido.");
        }
        // Email novo normalizado.
        String emailNovo = normalizarEmail(email); // devolve "" se vazio
        // Se indicou email, tem de ter formato válido.
        if (!emailNovo.isEmpty() && !emailValido(emailNovo)) {
            // Lança exceção.
            throw new DadosInvalidosException("Email inválido: tem de conter '@' e terminar em '.pt'.");
        }
        // Se o email mudou e já existe noutro utilizador
        if (!emailNovo.isEmpty() && !emailNovo.equalsIgnoreCase(h.getEmail())
                && emailExiste(emailNovo)) {
            //lança DuplicadoException.
            throw new DuplicadoException("O email " + emailNovo + " já está registado.");
        }
        // Só altera o nome se foi indicado um novo.
        if (nome != null && !nome.trim().isEmpty()) {
            // Atualiza o nome.
            h.setNomeCompleto(nome.trim());
        }
        // Só altera o email se foi indicado.
        if (!emailNovo.isEmpty()) {
            // Atualiza o email.
            h.setEmail(emailNovo);
        }
        // Só altera a profissão se foi indicada.
        if (profissao != null && !profissao.trim().isEmpty()) {
            // Atualiza a profissão.
            h.setProfissao(profissao.trim());
        }
        // Só altera a password se foi indicada.
        if (password != null && !password.trim().isEmpty()) {
            // Atualiza a password.
            h.setPassword(password);
        }
    }

    // =========================================================================
    // CONTAGENS E ESTATÍSTICAS
    // =========================================================================
    public int contarMissoes(Habitante h) { //conta missões em que habitante participa
        if (h == null) { //habitante null
            return 0;
        }
        int total = 0;
        for (Missao m : missoes) {
            if (m.temParticipante(h)) { //se habitante está na equipa
                total++;
            }
        }
        return total;
    }

    //conta descobertas feitas pelo habitante
    public int contarDescobertas(Habitante h) {
        if (h == null) {
            return 0;
        }
        int total = 0;
        for (Descoberta d : descobertas) {
            if (h.equals(d.getHabitante())) {//se foi este habitante que a fez
                total++;
            }
        }
        return total;
    }

    //calcula estatísticas de uma colónia e devolve-as num Mao (nome da estatística -> valor)
    public Map<String, Integer> estatisticasPorColonia(int coloniaId) {
        Colonia colonia = null; //colónia a analisar
        try { //exception ao ver se a colónia existe, se não existir, devolve null.
            colonia = getColonia(coloniaId);  //procura colónia pelo ID
        } catch (NaoEncontradoException e) {  //se não existe
            colonia = null;  //fica null e estatísticas ficam a zero
        }
        int totalHabitantes = 0; //nº habitantes da colónia
        int totalMissoes = 0; //missões em que a colónia participa
        int totalDescobertas = 0; //descobertas dos seus habitantes
        int missoesConcluidas = 0; 
        if (colonia != null) { //se colónia existe
            // Vai buscar as missões concluídas já calculadas.
            missoesConcluidas = colonia.getMissoesConcluidas();
            for (Habitante h : habitantes) {
                if (colonia.equals(h.getColonia())) { //se vivem nesta colónia
                    totalHabitantes++;
                }
            }

            for (Missao m : missoes) {
                // Começa por assumir que a colónia não está envolvida.
                boolean envolveColonia = false;
                for (Habitante h : m.getEquipa()) { //percorre equipa da missão
                    if (colonia.equals(h.getColonia())) { //se um participante é da colónia
                        envolveColonia = true; //colónia está envolvida
                        break; //e não é preciso continuar
                    }
                }
                if (envolveColonia) { //se colónia está envolvida
                    totalMissoes++;
                }
            }

            for (Descoberta d : descobertas) {
                if(d.getHabitante() != null && colonia.equals(d.getHabitante().getColonia())) { //se feita por um habitante desta colónia
                    totalDescobertas++;
                }
            }
        }

        // Map com os resultados.
        Map<String, Integer> stats = new HashMap<>();
        // Guarda o número de habitantes.
        stats.put("habitantes", totalHabitantes);
        // Guarda o número de missões.
        stats.put("missoes", totalMissoes);
        // Guarda o número de missões concluídas.
        stats.put("missoesConcluidas", missoesConcluidas);
        // Guarda o número de descobertas.
        stats.put("descobertas", totalDescobertas);
        // Devolve o Map.
        return stats;
    }

    // Recalcula, a partir dos dados do sistema, as missões concluídas de cada colónia
    private void atualizarMissoesConcluidas() {
            for (Colonia c : colonias) {
                int total = 0;
                for (Missao m : missoes) {
                    if (Missao.CONCLUIDA.equals(m.getEstado()) && missaoEnvolveColonia(m, c)) { //se missão concluída e envolve colónia
                        total++;
                    }
                }
                c.setMissoesConcluidas(total); //guarda o valor na colónia
            }
        }
    }