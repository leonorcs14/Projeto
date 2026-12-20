package frontend;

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
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class Main {
    private static final String FICHEIRO_DADOS = "sistema_colonia.dat";
    private static SistemaColonias sistema;
    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        sistema = SistemaColonias.carregar(FICHEIRO_DADOS);
        if (sistema == null) {
            sistema = new SistemaColonias();
        }
        
        garantirAdministradorInicial();

        boolean sairAplicacao = false;
        while (!sairAplicacao) {
            Utilizador utilizadorAtual = ecraLogin();
            if (utilizadorAtual == null) {
                sairAplicacao = true;
            } else if (utilizadorAtual instanceof Administrador) {
                sairAplicacao = menuAdministrador((Administrador) utilizadorAtual);
            } else if (utilizadorAtual instanceof GestorColonia) {
                sairAplicacao = menuGestor((GestorColonia) utilizadorAtual);
            } else if (utilizadorAtual instanceof Habitante) {
                sairAplicacao = menuHabitante((Habitante) utilizadorAtual);
            }
        }

        guardarDados();
    }

    private static void garantirAdministradorInicial() {
        if (sistema.autenticar("admin@colonia.pt", "admin123") == null) {
            sistema.criarAdministrador("Administrador Principal", "admin@colonia.pt", "admin123");
        }
    }

    private static Utilizador ecraLogin() {
        System.out.println("\n=== AUTENTICAÇÃO - SISTEMA DE COLÓNIAS ESPACIAIS ===");
        System.out.println("1. Iniciar sessão");
        System.out.println("2. Guardar e sair");
        System.out.print("Escolha uma opção: ");
        int op = lerInteiro();

        if (op == 2) {
            return null;
        }
        if (op != 1) {
            System.out.println("Opção inválida!");
            return ecraLogin();
        }

        System.out.print("Email: ");
        String email = scanner.nextLine();
        System.out.print("Password: ");
        String password = scanner.nextLine();

        Utilizador u = sistema.autenticar(email, password);
        if (u == null) {
            System.out.println("Credenciais inválidas!");
            return ecraLogin();
        }

        System.out.println("Bem-vindo(a), " + u.getNomeCompleto() + "!");
        return u;
    }

    private static boolean menuAdministrador(Administrador admin) {
        int opcao;
        do {
            System.out.println("\n=== MENU ADMINISTRADOR (" + admin.getNomeCompleto() + ") ===");
            System.out.println("1. Listar Colónias");
            System.out.println("2. Criar Colónia");
            System.out.println("3. Editar Colónia");
            System.out.println("4. Remover Colónia");
            System.out.println("5. Ver Estatísticas por Colónia");
            System.out.println("6. Listar Missões");
            System.out.println("7. Listar Habitantes");
            System.out.println("8. Criar Habitante");
            System.out.println("9. Remover Habitante");
            System.out.println("10. Listar Gestores de Colónia");
            System.out.println("11. Criar Gestor de Colónia");
            System.out.println("12. Remover Gestor de Colónia");
            System.out.println("13. Listar Administradores");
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
                    listarMissoes(sistema.getMissoes());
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
                    removerAdministrador(admin);
                    break;
                case 16:
                    System.out.println("Sessão terminada.");
                    return false;
                case 0:
                    return true;
                default:
                    System.out.println("Opção inválida!");
            }
        } while (true);
    }

    private static void editarColonia() {
        listarColonias();
        if (sistema.getColonias().isEmpty()) {
            return;
        }
        System.out.print("ID da colónia a editar: ");
        int id = lerInteiro();
        System.out.print("Novo nome (Enter para manter): ");
        String nome = scanner.nextLine();
        System.out.print("Novo planeta (Enter para manter): ");
        String planeta = scanner.nextLine();

        try {
            Colonia c = sistema.editarColonia(id, nome, planeta);
            System.out.println("Colónia atualizada: " + c);
        } catch (NaoEncontradoException | DadosInvalidosException | DuplicadoException e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }

    private static void removerGestor(){
        listarGestores();
        if(sistema.getGestores().isEmpty()){
            return;
        }
        System.out.print("ID do gestor a remover: ");
        int id = lerInteiro();

        if(sistema.removerGestor(id)){
            System.out.println("Gestor removido com sucesso.");
        } else {
            System.out.println("Gestor não encontrado ou não foi possível remover.");
        }
    }

    private static void removerAdministrador(Administrador admin) {
        listarAdministradores();
        if (sistema.getAdministradores().isEmpty()) {
            return;
        }

        System.out.print("ID do administrador a remover: ");
        int id = lerInteiro();

        if (id == admin.getId()) {
            System.out.println("Não pode remover o administrador enquanto tiver a sessão iniciada.");
            return;
        }

        if (sistema.removerAdministrador(id)) {
            System.out.println("Administrador removido com sucesso.");
        } else {
            System.out.println("Administrador não encontrado ou não foi possível remover.");
        }
    }

    private static void listarAdministradores() {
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

    private static void listarGestores() {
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

    private static boolean menuGestor(GestorColonia gestor) {
        int opcao;
        do {
            System.out.println("\n=== MENU GESTOR DE COLÓNIA (" + gestor.getNomeCompleto() + ") ===");
            System.out.println("1. Criar Missão");
            System.out.println("2. Listar Missões");
            System.out.println("3. Adicionar Participante a Missão");
            System.out.println("4. Remover Participante de Missão");
            System.out.println("5. Alterar Estado de Missão");
            System.out.println("6. Remover Missão");
            System.out.println("7. Registar Descoberta");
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
                    listarMissoes(sistema.getMissoesDoGestor(gestor));
                    break;
                case 3:
                    gerirParticipanteMissao(gestor, true);
                    break;
                case 4:
                    gerirParticipanteMissao(gestor, false);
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
                    return false;
                case 0:
                    return true;
                default:
                    System.out.println("Opção inválida!");
            }
        } while (true);
    }

    private static void criarMissao(GestorColonia gestor) {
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

    private static void listarMissoes(List<Missao> lista) {
        System.out.println("\n--- Missões ---");
        if (lista.isEmpty()) {
            System.out.println("Não há missões.");
        } else {
            for (Missao m : lista) {
                System.out.println(m);
            }
        }
    }

    // mostra as missões permitidas e devolve a escolhida, ou null
    private static Missao escolherMissao(List<Missao> permitidas) {
        listarMissoes(permitidas);
        if (permitidas.isEmpty()) {
            return null;
        }
        System.out.print("ID da missão: ");
        int id = lerInteiro();
        Missao m = sistema.getMissao(id);
        if (m == null || !permitidas.contains(m)) {
            System.out.println("Missão inválida ou sem permissão.");
            return null;
        }
        return m;
    } 

    private static void gerirParticipanteMissao(GestorColonia gestor, boolean adicionar) {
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

    private static void alterarEstadoMissao(GestorColonia gestor) {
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

    private static void removerMissao(GestorColonia gestor) {
        Missao missao = escolherMissao(sistema.getMissoesDoGestor(gestor));
        if (missao == null) {
            return;
        }
        if (sistema.removerMissao(missao.getId())) {
            System.out.println("Missão removida com sucesso.");
        } else {
            System.out.println("Não foi possível remover a missão.");
        }
    }

    private static void registarDescoberta(GestorColonia gestor) {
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
        String data = scanner.nextLine();
        System.out.print("Descrição: ");
        String descricao = scanner.nextLine();

        Descoberta d = sistema.registarDescoberta(missao.getId(), habitanteId, tipo, data, descricao);
        if (d != null) {
            System.out.println("Descoberta registada com sucesso: " + d);
        } else {
            System.out.println("Não foi possível registar (o habitante tem de estar na equipa e os campos preenchidos).");
        }
    }

    // lista só as descobertas das missões supervisionadas pelo gestor
    private static void listarDescobertas(GestorColonia gestor) {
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

    private static boolean menuHabitante(Habitante habitante) {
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
                    System.out.println(habitante);
                    break;
                case 2:
                    editarDadosHabitante(habitante);
                    break;
                case 3:
                    listarMissoes(sistema.getMissoesDoHabitante(habitante));
                    break;
                case 4:
                    System.out.println("Missões em que participa: " + sistema.contarMissoes(habitante));
                    System.out.println("Descobertas registadas: " + sistema.contarDescobertas(habitante));
                    System.out.println("Missões realizadas (concluídas): " + sistema.contarMissoesRealizadas(habitante));
                    break;
                case 5:
                    System.out.println("Sessão terminada.");
                    return false;
                case 0:
                    return true;
                default:
                    System.out.println("Opção inválida!");
            }
        } while (true);
    }

    private static void editarDadosHabitante(Habitante habitante) {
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

    private static void listarColonias() {
        System.out.println("\n--- Colónias Registadas ---");
        if (sistema.getColonias().isEmpty()) {
            System.out.println("Não há colónias registadas.");
        } else {
            for (Colonia c : sistema.getColonias()) {
                System.out.println(c);
            }
        }
    }

    private static void criarColonia() {
        System.out.print("Nome da colónia: ");
        String nome = scanner.nextLine();
        System.out.print("Nome do planeta: ");
        String planeta = scanner.nextLine();

        try {
            Colonia c = sistema.criarColonia(nome, planeta);
            System.out.println("Colónia criada com sucesso: " + c);
        } catch (DadosInvalidosException | DuplicadoException e) {
            System.out.println("Erro ao criar colónia: " + e.getMessage());
        }
    }

    private static void removerColonia() {
        listarColonias();
        if (sistema.getColonias().isEmpty()) {
            return;
        }
        System.out.print("ID da colónia a remover: ");
        int id = lerInteiro();

        boolean removida = sistema.removerColonia(id);
        if (removida) {
            System.out.println("Colónia removida com sucesso.");
        } else {
            System.out.println("Colónia não encontrada ou não foi possível remover.");
        }
    }

    private static void verEstatisticasColonia() {
        listarColonias();
        if (sistema.getColonias().isEmpty()) {
            return;
        }
        System.out.print("ID da colónia: ");
        int id = lerInteiro();

        try {
            sistema.getColonia(id);
            Map<String, Integer> stats = sistema.estatisticasPorColonia(id);
            System.out.println("--- Estatísticas ---");
            System.out.println("Habitantes: " + stats.get("habitantes"));
            System.out.println("Missões em que a colónia participa: " + stats.get("missoes"));
            System.out.println("Missões concluídas: " + stats.get("missoesConcluidas"));
            System.out.println("Descobertas registadas: " + stats.get("descobertas"));
        } catch (NaoEncontradoException e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }

    private static void listarHabitantes() {
        System.out.println("\n--- Habitantes Registados ---");
        if (sistema.getHabitantes().isEmpty()) {
            System.out.println("Não há habitantes registados.");
        } else {
            for (Habitante h : sistema.getHabitantes()) {
                String nomeColonia = (h.getColonia() != null) ? h.getColonia().getNome() : "Sem colónia";
                System.out.println("ID: " + h.getId()
                        + " | Nome: " + h.getNomeCompleto()
                        + " | Email: " + h.getEmail()
                        + " | Colónia: " + nomeColonia
                        + " | Missões: " + sistema.contarMissoes(h)
                        + " (concluídas: " + sistema.contarMissoesRealizadas(h) + ")"
                        + " | Descobertas: " + sistema.contarDescobertas(h));
            }
        }
    }

    private static void criarHabitante() {
        if (sistema.getColonias().isEmpty()) {
            System.out.println("Primeiro precisa de criar pelo menos uma colónia!");
            return;
        }

        System.out.println("Selecione a colónia:");
        for (Colonia c : sistema.getColonias()) {
            System.out.println(c.getId() + " - " + c.getNome());
        }
        int idColonia = lerInteiro();

        Colonia coloniaEscolhida = null;
        for (Colonia c : sistema.getColonias()) {
            if (c.getId() == idColonia) {
                coloniaEscolhida = c;
                break;
            }
        }

        if (coloniaEscolhida == null) {
            System.out.println("Colónia inválida.");
            return;
        }

        System.out.println("Tipo de Habitante:");
        System.out.println("1. Cientista");
        System.out.println("2. Engenheiro");
        System.out.println("3. Explorador");
        String tipo = scanner.nextLine();

        System.out.print("Nome: ");
        String nome = scanner.nextLine();
        System.out.print("Email: ");
        String email = scanner.nextLine();
        if (!SistemaColonias.emailValido(email)) {
            System.out.println("Email inválido: tem de conter '@' e terminar em '.pt'.");
            return;
        }
        System.out.print("Profissão: ");
        String profissao = scanner.nextLine();
        System.out.print("Password: ");
        String password = scanner.nextLine();

        String detalhe = "";
        if (tipo.equals("1")) {
            System.out.print("Área Científica: ");
            detalhe = scanner.nextLine();
        } else if (tipo.equals("2")) {
            System.out.print("Especialidade Técnica: ");
            detalhe = scanner.nextLine();
        }

        Habitante h = sistema.criarHabitante(tipo, nome, email, profissao, coloniaEscolhida, detalhe, password);
        if (h != null) {
            System.out.println("Habitante criado com sucesso: " + h);
        } else {
            System.out.println("Erro ao criar habitante (verifique os campos, o tipo ou se o email já existe).");
        }
    }

    private static void removerHabitante() {
        listarHabitantes();
        if (sistema.getHabitantes().isEmpty()) {
            return;
        }
        System.out.print("ID do habitante a remover: ");
        int id = lerInteiro();

        boolean removido = sistema.removerHabitante(id);
        if (removido) {
            System.out.println("Habitante removido com sucesso.");
        } else {
            System.out.println("Habitante não encontrado ou não foi possível remover.");
        }
    }

    private static void criarGestor() {
        System.out.print("Nome: ");
        String nome = scanner.nextLine();
        System.out.print("Email: ");
        String email = scanner.nextLine();
        if (!SistemaColonias.emailValido(email)) {
            System.out.println("Email inválido: tem de conter '@' e terminar em '.pt'.");
            return;
        }
        System.out.print("Password: ");
        String password = scanner.nextLine();

        if (sistema.criarGestor(nome, email, password) != null) {
            System.out.println("Gestor de colónia criado com sucesso.");
        } else {
            System.out.println("Erro ao criar gestor (verifique os campos ou se o email já existe).");
        }
    }

    private static void criarAdministrador() {
        System.out.print("Nome: ");
        String nome = scanner.nextLine();
        System.out.print("Email: ");
        String email = scanner.nextLine();
        if (!SistemaColonias.emailValido(email)) {
            System.out.println("Email inválido: tem de conter '@' e terminar em '.pt'.");
            return;
        }
        System.out.print("Password: ");
        String password = scanner.nextLine();

        if (sistema.criarAdministrador(nome, email, password) != null) {
            System.out.println("Administrador criado com sucesso.");
        } else {
            System.out.println("Erro ao criar administrador (verifique os campos ou se o email já existe).");
        }
    }

    private static int lerInteiro() {
        while (true) {
            String linha = scanner.nextLine().trim();
            try {
                return Integer.parseInt(linha);
            } catch (NumberFormatException e) {
                System.out.print("Introduza um número válido: ");
            }
        }
    }

    private static void guardarDados() {
        try {
            SistemaColonias.guardar(sistema, FICHEIRO_DADOS);
            System.out.println("Dados guardados com sucesso. Até breve!");
        } catch (IOException e) {
            System.out.println("Erro ao guardar os dados: " + e.getMessage());
        }
    }
}