package frontend; // Pacote frontend: apenas interface com o utilizador (sem regras de negócio).

import backend.Administrador;
import backend.Colonia;
import backend.DadosInvalidosException;
import backend.Descoberta;
import backend.DuplicadoException;
import backend.GestorColonia;
import backend.Habitante;
import backend.Missao;
import backend.NaoEncontradoException;
import backend.SistemaColonias;
import backend.Utilizador;
import java.io.IOException; // Erro ao gravar o ficheiro.
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class Main { // Classe principal: contém o main e todos os menus.
    private static final String FICHEIRO_DADOS = "sistema_colonia.dat"; // Ficheiro onde os dados são guardados.
    private static SistemaColonias sistema; // Instância partilhada por todos os métodos.
    private static final Scanner scanner = new Scanner(System.in); // Scanner único para todo o programa.

    public static void main(String[] args) {
        sistema = SistemaColonias.carregar(FICHEIRO_DADOS); // Carrega os dados do ficheiro (ou cria um sistema vazio).
        if (sistema == null) {
            sistema = new SistemaColonias(); // Segurança extra caso venha null.
        }
        
        garantirAdministradorInicial(); // Garante que existe sempre o administrador inicial.

        boolean sairAplicacao = false; // true quando escolhe "Guardar e Sair".
        while (!sairAplicacao) { // Repete login, menu do perfil e logout até sair.
            Utilizador utilizadorAtual = ecraLogin(); // Devolve o utilizador autenticado ou null para sair.
            if (utilizadorAtual == null) {
                sairAplicacao = true;
            } else if (utilizadorAtual instanceof Administrador) {
                sairAplicacao = menuAdministrador((Administrador) utilizadorAtual); // true se escolheu "Guardar e Sair".
            } else if (utilizadorAtual instanceof GestorColonia) {
                sairAplicacao = menuGestor((GestorColonia) utilizadorAtual); // true se escolheu "Guardar e Sair".
            } else if (utilizadorAtual instanceof Habitante) {
                sairAplicacao = menuHabitante((Habitante) utilizadorAtual); // true se escolheu "Guardar e Sair".
            }
        }

        guardarDados(); // Grava todos os dados no ficheiro ao sair.
    }

    private static void garantirAdministradorInicial() { // Cria o administrador inicial se ainda não existir.
        if (sistema.autenticar("admin@colonia.pt", "admin123") == null) {
            sistema.criarAdministrador("Administrador Principal", "admin@colonia.pt", "admin123");
        }
    }

    private static Utilizador ecraLogin() { // Devolve o utilizador autenticado ou null para sair.
        System.out.println("\n=== AUTENTICAÇÃO - SISTEMA DE COLÓNIAS ESPACIAIS ===");
        System.out.println("1. Iniciar sessão");
        System.out.println("2. Guardar e sair");
        System.out.print("Escolha uma opção: ");
        int op = lerInteiro(); // Repete se escrever texto.

        if (op == 2) {
            return null;
        }
        if (op != 1) {
            System.out.println("Opção inválida!");
            return ecraLogin(); // Recursão para voltar a mostrar o menu.
        }

        System.out.print("Email: ");
        String email = scanner.nextLine();
        System.out.print("Password: ");
        String password = scanner.nextLine();

        Utilizador u = sistema.autenticar(email, password); // Autentica no backend.
        if (u == null) {
            System.out.println("Credenciais inválidas!");
            return ecraLogin();
        }

        System.out.println("Bem-vindo(a), " + u.getNomeCompleto() + "!");
        return u;
    }

    private static boolean menuAdministrador(Administrador admin) { // true para sair, false para logout.
        int opcao;
        do {
            System.out.println("\n=== MENU ADMINISTRADOR (" + admin.getNomeCompleto() + ") ===");
            System.out.println("1. Listar Colónias"); // Gestão de colónias (1-5).
            System.out.println("2. Criar Colónia");
            System.out.println("3. Editar Colónia");
            System.out.println("4. Remover Colónia");
            System.out.println("5. Ver Estatísticas por Colónia");
            System.out.println("6. Listar Missões");
            System.out.println("7. Listar Habitantes"); // Gestão de habitantes (7-9).
            System.out.println("8. Criar Habitante");
            System.out.println("9. Remover Habitante");
            System.out.println("10. Listar Gestores de Colónia"); // Gestão de gestores (10-12).
            System.out.println("11. Criar Gestor de Colónia");
            System.out.println("12. Remover Gestor de Colónia");
            System.out.println("13. Listar Administradores"); // Gestão de administradores (13-15).
            System.out.println("14. Criar Administrador");
            System.out.println("15. Remover Administrador");
            System.out.println("16. Terminar sessão (Logout)");
            System.out.println("0. Guardar e Sair");
            System.out.print("Escolha uma opção: ");

            opcao = lerInteiro();

            switch (opcao) {
                case 1:
                    listarColonias();
                    break;
                case 2:
                    criarColonia();
                    break;
                case 3:
                    editarColonia();
                    break;
                case 4:
                    removerColonia();
                    break;
                case 5:
                    verEstatisticasColonia();
                    break;
                case 6:
                    listarMissoes(sistema.getMissoes()); // Lista todas as missões do sistema.
                    break;
                case 7:
                    listarHabitantes();
                    break;
                case 8:
                    criarHabitante();
                    break;
                case 9:
                    removerHabitante();
                    break;
                case 10:
                    listarGestores();
                    break;
                case 11:
                    criarGestor();
                    break;
                case 12:
                    removerGestor();
                    break;
                case 13:
                    listarAdministradores();
                    break;
                case 14:
                    criarAdministrador();
                    break;
                case 15:
                    removerAdministrador(admin); // Não pode remover o próprio administrador.
                    break;
                case 16:
                    System.out.println("Sessão terminada.");
                    return false; // Volta ao login sem sair.
                case 0:
                    return true;
                default:
                    System.out.println("Opção inválida!");
            }
        } while (true);
    }

    private static void editarColonia() { // Edita uma colónia (admin, opção 3).
        listarColonias();
        if (sistema.getColonias().isEmpty()) {
            return;
        }
        System.out.print("ID da colónia a editar: ");
        int id = lerInteiro();
        System.out.print("Novo nome (Enter para manter): "); // Vazio mantém o valor atual.
        String nome = scanner.nextLine();
        System.out.print("Novo planeta (Enter para manter): "); // Vazio mantém o valor atual.
        String planeta = scanner.nextLine();

        try {
            Colonia c = sistema.editarColonia(id, nome, planeta);
            System.out.println("Colónia atualizada: " + c);
        } catch (NaoEncontradoException | DadosInvalidosException | DuplicadoException e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }

    private static void removerGestor(){ // Remove um gestor (admin, opção 12).
        listarGestores();
        if(sistema.getGestores().isEmpty()){
            return;
        }
        System.out.print("ID do gestor a remover: ");
        int id = lerInteiro();

        if(sistema.removerGestor(id)){ // Falha se tiver missões supervisionadas.
            System.out.println("Gestor removido com sucesso.");
        } else {
            System.out.println("Gestor não encontrado ou não foi possível remover.");
        }
    }

    private static void removerAdministrador(Administrador admin) { // Remove um administrador (admin, opção 15).
        listarAdministradores();
        if (sistema.getAdministradores().isEmpty()) {
            return;
        }

        System.out.print("ID do administrador a remover: ");
        int id = lerInteiro();

        if (id == admin.getId()) { // Impede auto-remoção da sessão ativa.
            System.out.println("Não pode remover o administrador enquanto tiver a sessão iniciada.");
            return;
        }

        if (sistema.removerAdministrador(id)) {
            System.out.println("Administrador removido com sucesso.");
        } else {
            System.out.println("Administrador não encontrado ou não foi possível remover.");
        }
    }

    private static void listarAdministradores() { // Lista os administradores (admin, opção 13).
        System.out.println("\n--- Administradores Registados ---");
        if (sistema.getAdministradores().isEmpty()) {
            System.out.println("Não há administradores registados.");
        } else {
            for (Administrador a : sistema.getAdministradores()) {
                System.out.println("ID: " + a.getId()
                        + " | Nome: " + a.getNomeCompleto()
                        + " | Email: " + a.getEmail());
            }
        }
    }

    private static void listarGestores() { // Lista os gestores (admin, opção 10).
        System.out.println("\n--- Gestores de Colónia Registados ---");
        if (sistema.getGestores().isEmpty()) {
            System.out.println("Não há gestores registados.");
        } else {
            for (GestorColonia g : sistema.getGestores()){
                System.out.println("ID: " + g.getId()
                        + " | Nome: " + g.getNomeCompleto()
                        + " | Email: " + g.getEmail()
                        + " | Missões supervisionadas: " + g.getMissoesSupervisionadas());
            }
        }
    }

    private static boolean menuGestor(GestorColonia gestor) { // true para sair, false para logout.
        int opcao;
        do {
            System.out.println("\n=== MENU GESTOR DE COLÓNIA (" + gestor.getNomeCompleto() + ") ===");
            System.out.println("1. Criar Missão"); // Missões (1-6).
            System.out.println("2. Listar Missões");
            System.out.println("3. Adicionar Participante a Missão");
            System.out.println("4. Remover Participante de Missão");
            System.out.println("5. Alterar Estado de Missão");
            System.out.println("6. Remover Missão");
            System.out.println("7. Registar Descoberta"); // Descobertas (7-8).
            System.out.println("8. Listar Descobertas");
            System.out.println("9. Terminar sessão (Logout)");
            System.out.println("0. Guardar e Sair");
            System.out.print("Escolha uma opção: ");

            opcao = lerInteiro();

            switch (opcao) {
                case 1:
                    criarMissao(gestor);
                    break;
                case 2:
                    listarMissoes(sistema.getMissoesDoGestor(gestor)); // Lista só as missões deste gestor.
                    break;
                case 3:
                    gerirParticipanteMissao(gestor, true); // true = adicionar participante.
                    break;
                case 4:
                    gerirParticipanteMissao(gestor, false); // false = remover participante.
                    break;
                case 5:
                    alterarEstadoMissao(gestor);
                    break;
                case 6:
                    removerMissao(gestor);
                    break;
                case 7:
                    registarDescoberta(gestor);
                    break;
                case 8:
                    listarDescobertas(gestor);
                    break;
                case 9:
                    System.out.println("Sessão terminada.");
                    return false; // Volta ao login.
                case 0:
                    return true;
                default:
                    System.out.println("Opção inválida!");
            }
        } while (true);
    }

    private static void criarMissao(GestorColonia gestor) { // Cria uma missão (gestor, opção 1).
        System.out.print("Designação da missão: ");
        String designacao = scanner.nextLine();
        System.out.print("Objetivo da missão: ");
        String objetivo = scanner.nextLine();

        Missao m = sistema.criarMissao(designacao, objetivo, gestor);
        if (m != null) {
            System.out.println("Missão criada com sucesso: " + m);
        } else {
            System.out.println("Não foi possível criar a missão (verifique os campos).");
        }
    }

    private static void listarMissoes(List<Missao> lista) { // Lista as missões recebidas (admin, gestor e habitante).
        System.out.println("\n--- Missões ---");
        if (lista.isEmpty()) {
            System.out.println("Não há missões.");
        } else {
            for (Missao m : lista) {
                System.out.println(m);
            }
        }
    }

    private static Missao escolherMissao(List<Missao> permitidas) { // Mostra as permitidas e devolve a escolhida ou null.
        listarMissoes(permitidas);
        if (permitidas.isEmpty()) {
            return null;
        }
        System.out.print("ID da missão: ");
        int id = lerInteiro();
        Missao m = sistema.getMissao(id);
        if (m == null || !permitidas.contains(m)) { // Bloqueia missões de outros gestores.
            System.out.println("Missão inválida ou sem permissão.");
            return null;
        }
        return m;
    } 

    private static void gerirParticipanteMissao(GestorColonia gestor, boolean adicionar) { // Adiciona ou remove participante (gestor, opções 3 e 4).
        Missao missao = escolherMissao(sistema.getMissoesDoGestor(gestor));
        if (missao == null) {
            return;
        }
        if (sistema.getHabitantes().isEmpty()) {
            System.out.println("Não há habitantes registados.");
            return;
        }
        listarHabitantes();
        System.out.print("ID do habitante: ");
        int habitanteId = lerInteiro();

        boolean ok;
        if (adicionar) {
            ok = sistema.adicionarParticipante(missao.getId(), habitanteId);
        } else {
            ok = sistema.removerParticipante(missao.getId(), habitanteId);
        }
        if (ok) {
            System.out.println(adicionar ? "Participante adicionado." : "Participante removido.");
        } else {
            System.out.println("Operação não concluída (verifique o ID, se já participa ou se a missão já está concluída).");
        }
    }

    private static void alterarEstadoMissao(GestorColonia gestor) { // Altera o estado de uma missão (gestor, opção 5).
        Missao missao = escolherMissao(sistema.getMissoesDoGestor(gestor));
        if (missao == null) {
            return;
        }
        System.out.println("Novo estado (" + Missao.PLANEADA + ", " + Missao.EM_CURSO
                + ", " + Missao.CONCLUIDA + "):");
        String novoEstado = scanner.nextLine();

        if (sistema.alterarEstado(missao.getId(), novoEstado)) {
            System.out.println("Estado atualizado com sucesso.");
        } else {
            System.out.println("Estado inválido, ou a missão já está concluída (não pode ser reaberta).");
        }
    }

    private static void removerMissao(GestorColonia gestor) { // Remove uma missão (gestor, opção 6).
        Missao missao = escolherMissao(sistema.getMissoesDoGestor(gestor));
        if (missao == null) {
            return;
        }
        if (sistema.removerMissao(missao.getId())) { // Apaga também as descobertas associadas.
            System.out.println("Missão removida com sucesso.");
        } else {
            System.out.println("Não foi possível remover a missão.");
        }
    }

    private static void registarDescoberta(GestorColonia gestor) { // Regista uma descoberta (gestor, opção 7).
        Missao missao = escolherMissao(sistema.getMissoesDoGestor(gestor));
        if (missao == null) {
            return;
        }
        if (missao.getEquipa().isEmpty()) {
            System.out.println("A missão ainda não tem participantes.");
            return;
        }
        System.out.println("Equipa da missão:");
        for (Habitante h : missao.getEquipa()) {
            System.out.println(h.getId() + " - " + h.getNomeCompleto());
        }
        System.out.print("ID do habitante responsável: ");
        int habitanteId = lerInteiro();
        System.out.print("Tipo de descoberta: ");
        String tipo = scanner.nextLine();
        System.out.print("Data: ");
        String data = scanner.nextLine(); // Texto livre.
        System.out.print("Descrição: ");
        String descricao = scanner.nextLine();

        Descoberta d = sistema.registarDescoberta(missao.getId(), habitanteId, tipo, data, descricao);
        if (d != null) {
            System.out.println("Descoberta registada com sucesso: " + d);
        } else {
            System.out.println("Não foi possível registar (o habitante tem de estar na equipa e os campos preenchidos).");
        }
    }

    private static void listarDescobertas(GestorColonia gestor) { // Lista só as descobertas das missões do gestor (opção 8).
        System.out.println("\n--- Descobertas das minhas missões ---");
        boolean encontrou = false;
        for (Descoberta d : sistema.getDescobertas()) {
            if (d.getMissao().getGestor().equals(gestor)) {
                System.out.println(d);
                encontrou = true;
            }
        }
        if (!encontrou) {
            System.out.println("Não há descobertas registadas.");
        }
    }

    private static boolean menuHabitante(Habitante habitante) { // true para sair, false para logout.
        int opcao;
        do {
            System.out.println("\n=== MENU HABITANTE (" + habitante.getNomeCompleto() + ") ===");
            System.out.println("1. Ver os meus dados");
            System.out.println("2. Editar os meus dados");
            System.out.println("3. Ver as minhas missões");
            System.out.println("4. Ver as minhas estatísticas");
            System.out.println("5. Terminar sessão (Logout)");
            System.out.println("0. Guardar e Sair");
            System.out.print("Escolha uma opção: ");

            opcao = lerInteiro();

            switch (opcao) {
                case 1:
                    System.out.println(habitante); // Usa toString().
                    break;
                case 2:
                    editarDadosHabitante(habitante);
                    break;
                case 3:
                    listarMissoes(sistema.getMissoesDoHabitante(habitante)); // Só missões deste habitante.
                    break;
                case 4:
                    System.out.println("Missões em que participa: " + sistema.contarMissoes(habitante));
                    System.out.println("Descobertas registadas: " + sistema.contarDescobertas(habitante));
                    System.out.println("Missões realizadas (concluídas): " + sistema.contarMissoesRealizadas(habitante));
                    break;
                case 5:
                    System.out.println("Sessão terminada.");
                    return false; // Volta ao login.
                case 0:
                    return true;
                default:
                    System.out.println("Opção inválida!");
            }
        } while (true);
    }

    private static void editarDadosHabitante(Habitante habitante) { // Edita os próprios dados do habitante (opção 2).
        System.out.println("Deixe em branco para manter o valor atual.");
        System.out.print("Nome [" + habitante.getNomeCompleto() + "]: ");
        String nome = scanner.nextLine();
        System.out.print("Email [" + habitante.getEmail() + "]: ");
        String email = scanner.nextLine();
        System.out.print("Profissão [" + habitante.getProfissao() + "]: ");
        String profissao = scanner.nextLine();
        System.out.print("Nova password: ");
        String password = scanner.nextLine();

        try {
            sistema.editarDadosHabitante(habitante, nome, email, profissao, password);
            System.out.println("Dados atualizados: " + habitante);
        } catch (DadosInvalidosException | DuplicadoException e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }

    private static void listarColonias() { // Lista as colónias (admin, opção 1).
        System.out.println("\n--- Colónias Registadas ---"); // Título.
        if (sistema.getColonias().isEmpty()) { // Se está vazia...
            System.out.println("Não há colónias registadas."); // ...avisa.
        } else { // Senão, percorre as colónias...
            for (Colonia c : sistema.getColonias()) {
                System.out.println(c); // ...e mostra cada uma (toString).
            }
        }
    }

    private static void criarColonia() { // Cria uma colónia (admin, opção 2).
        System.out.print("Nome da colónia: "); // Pede o nome.
        String nome = scanner.nextLine(); // Lê o nome.
        System.out.print("Nome do planeta: "); // Pede o planeta.
        String planeta = scanner.nextLine(); // Lê o planeta.

        try { // try: o backend pode lançar exceções.
            Colonia c = sistema.criarColonia(nome, planeta); // Pede ao backend para criar.
            System.out.println("Colónia criada com sucesso: " + c); // Mostra a colónia criada.
        } catch (DadosInvalidosException | DuplicadoException e) { // Apanha as duas exceções possíveis.
            System.out.println("Erro ao criar colónia: " + e.getMessage()); // Mostra a mensagem do erro.
        }
    }

    private static void removerColonia() { // Remove uma colónia e os seus habitantes (admin, opção 4).
        listarColonias(); // Mostra as colónias.
        if (sistema.getColonias().isEmpty()) { // Se não há colónias...
            return; // ...termina.
        }
        System.out.print("ID da colónia a remover: "); // Pede o ID.
        int id = lerInteiro(); // Lê o ID.

        boolean removida = sistema.removerColonia(id); // Remove no backend (apaga também os habitantes).
        if (removida) { // Se removeu...
            System.out.println("Colónia removida com sucesso."); // ...confirma.
        } else { // Senão, avisa.
            System.out.println("Colónia não encontrada ou não foi possível remover.");
        }
    }

    private static void verEstatisticasColonia() { // Mostra estatísticas da colónia (admin, opção 5).
        listarColonias(); // Mostra as colónias.
        if (sistema.getColonias().isEmpty()) { // Se não há colónias...
            return; // ...termina.
        }
        System.out.print("ID da colónia: "); // Pede o ID.
        int id = lerInteiro(); // Lê o ID.

        try { // try: o backend pode lançar exceção.
            sistema.getColonia(id); // Garante que a colónia existe antes de ler estatísticas.
            Map<String, Integer> stats = sistema.estatisticasPorColonia(id); // Obtém as estatísticas num Map.
            System.out.println("--- Estatísticas ---"); // Título.
            System.out.println("Habitantes: " + stats.get("habitantes")); // Mostra o nº de habitantes.
            System.out.println("Missões em que a colónia participa: " + stats.get("missoes")); // Mostra o nº de missões em que a colónia participa.
            System.out.println("Missões concluídas: " + stats.get("missoesConcluidas")); // Mostra o nº de missões concluídas.
            System.out.println("Descobertas registadas: " + stats.get("descobertas")); // Mostra o nº de descobertas.
        } catch (NaoEncontradoException e) { // Se a colónia não existe...
            System.out.println("Erro: " + e.getMessage()); // ...mostra o erro.
        }
    }

    private static void listarHabitantes() { // Lista habitantes (admin, opção 7; reutilizado na gestão de equipas).
        System.out.println("\n--- Habitantes Registados ---"); // Título.
        if (sistema.getHabitantes().isEmpty()) { // Se está vazia...
            System.out.println("Não há habitantes registados."); // ...avisa.
        } else { // Senão, percorre os habitantes.
            for (Habitante h : sistema.getHabitantes()) {
                String nomeColonia = (h.getColonia() != null) ? h.getColonia().getNome() : "Sem colónia"; // Nome da colónia (ou 'Sem colónia' se for null).
                System.out.println("ID: " + h.getId() // Mostra ID, nome, email, colónia, missões e descobertas (linhas seguintes).
                        + " | Nome: " + h.getNomeCompleto()
                        + " | Email: " + h.getEmail()
                        + " | Colónia: " + nomeColonia
                        + " | Missões: " + sistema.contarMissoes(h)
                        + " (concluídas: " + sistema.contarMissoesRealizadas(h) + ")"
                        + " | Descobertas: " + sistema.contarDescobertas(h));
            }
        }
    }

    private static void criarHabitante() { // Cria habitante (admin, opção 8).
        if (sistema.getColonias().isEmpty()) { // Se não há colónias...
            System.out.println("Primeiro precisa de criar pelo menos uma colónia!"); // ...avisa.
            return; // ...e termina.
        }

        System.out.println("Selecione a colónia:"); // Pede para escolher a colónia.
        for (Colonia c : sistema.getColonias()) { // Mostra as colónias disponíveis...
            System.out.println(c.getId() + " - " + c.getNome()); // ...com ID e nome.
        }
        int idColonia = lerInteiro(); // Lê o ID da colónia.

        Colonia coloniaEscolhida = null; // Colónia escolhida (começa a null).
        for (Colonia c : sistema.getColonias()) { // Procura a colónia entre as existentes.
            if (c.getId() == idColonia) { // Se o ID coincide...
                coloniaEscolhida = c; // ...guarda-a...
                break; // ...e pára a procura.
            }
        }

        if (coloniaEscolhida == null) { // Se não encontrou...
            System.out.println("Colónia inválida."); // ...avisa.
            return; // ...e termina.
        }

        System.out.println("Tipo de Habitante:"); // Mostra os tipos de habitante (1 cientista, 2 engenheiro, 3 explorador).
        System.out.println("1. Cientista");
        System.out.println("2. Engenheiro");
        System.out.println("3. Explorador");
        String tipo = scanner.nextLine(); // Lê o tipo escolhido.

        System.out.print("Nome: "); // Pede o nome.
        String nome = scanner.nextLine(); // Lê o nome.
        System.out.print("Email: "); // Pede o email.
        String email = scanner.nextLine(); // Lê o email.
        if (!SistemaColonias.emailValido(email)) { // Valida formato básico antes de criar.
            System.out.println("Email inválido: tem de conter '@' e terminar em '.pt'."); // Avisa se for inválido.
            return; // ...e termina.
        }
        System.out.print("Profissão: "); // Pede a profissão.
        String profissao = scanner.nextLine(); // Lê a profissão.
        System.out.print("Password: "); // Pede a password.
        String password = scanner.nextLine(); // Lê a password.

        String detalhe = ""; // Campo específico do tipo; fica vazio para explorador.
        if (tipo.equals("1")) { // Cientista: pede a área científica.
            System.out.print("Área Científica: "); // Pede.
            detalhe = scanner.nextLine(); // Lê.
        } else if (tipo.equals("2")) { // Engenheiro: pede a especialidade técnica.
            System.out.print("Especialidade Técnica: "); // Pede.
            detalhe = scanner.nextLine(); // Lê.
        }

        Habitante h = sistema.criarHabitante(tipo, nome, email, profissao, coloniaEscolhida, detalhe, password); // Pede ao backend para criar o habitante.
        if (h != null) { // Se criou...
            System.out.println("Habitante criado com sucesso: " + h); // ...mostra o habitante.
        } else { // Senão, avisa.
            System.out.println("Erro ao criar habitante (verifique os campos, o tipo ou se o email já existe).");
        }
    }

    private static void removerHabitante() { // Remove habitante (admin, opção 9).
        listarHabitantes(); // Mostra os habitantes.
        if (sistema.getHabitantes().isEmpty()) { // Se não há habitantes...
            return; // ...termina.
        }
        System.out.print("ID do habitante a remover: "); // Pede o ID.
        int id = lerInteiro(); // Lê o ID.

        boolean removido = sistema.removerHabitante(id); // Remove no backend.
        if (removido) { // Se removeu...
            System.out.println("Habitante removido com sucesso."); // ...confirma.
        } else { // Senão, avisa.
            System.out.println("Habitante não encontrado ou não foi possível remover.");
        }
    }

    private static void criarGestor() { // Cria gestor (admin, opção 11).
        System.out.print("Nome: "); // Pede o nome.
        String nome = scanner.nextLine(); // Lê o nome.
        System.out.print("Email: "); // Pede o email.
        String email = scanner.nextLine(); // Lê o email.
        if (!SistemaColonias.emailValido(email)) { // Valida formato básico antes de criar.
            System.out.println("Email inválido: tem de conter '@' e terminar em '.pt'."); // Avisa se for inválido.
            return; // ...e termina.
        }
        System.out.print("Password: "); // Pede a password.
        String password = scanner.nextLine(); // Lê a password.

        if (sistema.criarGestor(nome, email, password) != null) { // Pede ao backend para criar (devolve null se falhar).
            System.out.println("Gestor de colónia criado com sucesso."); // Sucesso.
        } else { // Falha: campos vazios ou email já existe.
            System.out.println("Erro ao criar gestor (verifique os campos ou se o email já existe).");
        }
    }

    private static void criarAdministrador() { // Cria administrador (admin, opção 14).
        System.out.print("Nome: "); // Pede o nome.
        String nome = scanner.nextLine(); // Lê o nome.
        System.out.print("Email: "); // Pede o email.
        String email = scanner.nextLine(); // Lê o email.
        if (!SistemaColonias.emailValido(email)) { // Valida formato básico antes de criar.
            System.out.println("Email inválido: tem de conter '@' e terminar em '.pt'."); // Avisa se for inválido.
            return; // ...e termina.
        }
        System.out.print("Password: "); // Pede a password.
        String password = scanner.nextLine(); // Lê a password.

        if (sistema.criarAdministrador(nome, email, password) != null) { // Pede ao backend para criar (devolve null se falhar).
            System.out.println("Administrador criado com sucesso."); // Sucesso.
        } else { // Falha: campos vazios ou email já existe.
            System.out.println("Erro ao criar administrador (verifique os campos ou se o email já existe).");
        }
    }

    private static int lerInteiro() { // Repete até receber um inteiro válido.
        while (true) { // Ciclo infinito: só sai com o return.
            String linha = scanner.nextLine().trim(); // Lê a linha e retira espaços.
            try { // try: a conversão pode falhar.
                return Integer.parseInt(linha); // Converte para inteiro e devolve.
            } catch (NumberFormatException e) { // Se não for número...
                System.out.print("Introduza um número válido: "); // ...pede outra vez.
            }
        }
    }

    private static void guardarDados() { // Persiste o estado no ficheiro ao sair.
        try { // try: a gravação pode falhar.
            SistemaColonias.guardar(sistema, FICHEIRO_DADOS); // Pede ao backend para gravar.
            System.out.println("Dados guardados com sucesso. Até breve!"); // Confirma.
        } catch (IOException e) { // Se houver erro de escrita...
            System.out.println("Erro ao guardar os dados: " + e.getMessage()); // ...mostra a mensagem.
        }
    }
}