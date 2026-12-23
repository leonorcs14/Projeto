package frontend; // Pacote frontend: só a interface com o utilizador (menus no terminal). Não tem regras de negócio.

import backend.Administrador; // Imports das classes do backend usadas neste ficheiro.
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
import java.io.IOException; // IOException: erro ao gravar o ficheiro.
import java.util.List; // List: listas de missões.
import java.util.Map; // Map: estatísticas por colónia.
import java.util.Scanner; // Scanner: lê o que o utilizador escreve no teclado.

public class Main { // Classe principal: contém o main e todos os menus.
    private static final String FICHEIRO_DADOS = "sistema_colonia.dat"; // Nome do ficheiro onde os dados são guardados.
    private static SistemaColonias sistema; // O sistema com todos os dados (static: partilhado por todos os métodos).
    private static final Scanner scanner = new Scanner(System.in); // Scanner único para todo o programa.

    public static void main(String[] args) { // Ponto de entrada do programa.
        sistema = SistemaColonias.carregar(FICHEIRO_DADOS); // Carrega os dados do ficheiro (ou cria um sistema vazio).
        if (sistema == null) { // Segurança extra: se vier null...
            sistema = new SistemaColonias(); // ...cria um sistema novo.
        }
        
        garantirAdministradorInicial(); // Garante que existe sempre o administrador inicial para poder entrar.

        boolean sairAplicacao = false; // Controla o ciclo principal (true quando se escolhe 'Guardar e Sair').
        while (!sairAplicacao) { // Repete: login, menu do perfil e logout, até o utilizador sair.
            Utilizador utilizadorAtual = ecraLogin(); // Mostra o ecrã de login; devolve o utilizador ou null se escolheu sair.
            if (utilizadorAtual == null) { // Se escolheu sair...
                sairAplicacao = true; // ...termina o ciclo.
            } else if (utilizadorAtual instanceof Administrador) { // Se é Administrador, abre o menu de administrador.
                sairAplicacao = menuAdministrador((Administrador) utilizadorAtual); // O menu devolve true se escolheu 'Guardar e Sair'.
            } else if (utilizadorAtual instanceof GestorColonia) { // Se é Gestor, abre o menu de gestor.
                sairAplicacao = menuGestor((GestorColonia) utilizadorAtual); // O menu devolve true se escolheu 'Guardar e Sair'.
            } else if (utilizadorAtual instanceof Habitante) { // Se é Habitante, abre o menu de habitante.
                sairAplicacao = menuHabitante((Habitante) utilizadorAtual); // O menu devolve true se escolheu 'Guardar e Sair'.
            }
        }

        guardarDados(); // Ao sair, grava todos os dados no ficheiro.
    }

    private static void garantirAdministradorInicial() { // Cria o administrador inicial se ele ainda não existir.
        if (sistema.autenticar("admin@colonia.pt", "admin123") == null) { // Se o login com estas credenciais falha, o administrador não existe.
            sistema.criarAdministrador("Administrador Principal", "admin@colonia.pt", "admin123"); // Cria-o (admin@colonia.pt / admin123).
        }
    }

    private static Utilizador ecraLogin() { // Mostra o menu de login. Devolve o utilizador autenticado ou null para sair.
        System.out.println("\n=== AUTENTICAÇÃO - SISTEMA DE COLÓNIAS ESPACIAIS ==="); // Título do ecrã.
        System.out.println("1. Iniciar sessão"); // Opção 1: entrar.
        System.out.println("2. Guardar e sair"); // Opção 2: sair.
        System.out.print("Escolha uma opção: "); // Pede a opção.
        int op = lerInteiro(); // Lê um inteiro (repete se escrever texto).

        if (op == 2) { // Opção 2: sair.
            return null; // Devolve null para o main terminar.
        }
        if (op != 1) { // Se não é 1 nem 2...
            System.out.println("Opção inválida!"); // ...avisa.
            return ecraLogin(); // Volta a mostrar o menu (recursão).
        }

        System.out.print("Email: "); // Pede o email.
        String email = scanner.nextLine(); // Lê o email.
        System.out.print("Password: "); // Pede a password.
        String password = scanner.nextLine(); // Lê a password.

        Utilizador u = sistema.autenticar(email, password); // Tenta autenticar no backend.
        if (u == null) { // Se falhou...
            System.out.println("Credenciais inválidas!"); // ...avisa.
            return ecraLogin(); // Volta a pedir o login.
        }

        System.out.println("Bem-vindo(a), " + u.getNomeCompleto() + "!"); // Dá as boas-vindas.
        return u; // Devolve o utilizador autenticado.
    }

    private static boolean menuAdministrador(Administrador admin) { // Menu do administrador. Devolve true para sair do programa, false para fazer logout.
        int opcao; // Opção escolhida.
        do { // Repete o menu até logout ou sair.
            System.out.println("\n=== MENU ADMINISTRADOR (" + admin.getNomeCompleto() + ") ==="); // Título do menu com o nome do administrador.
            System.out.println("1. Listar Colónias"); // Opções 1 a 5: gestão de colónias (listar, criar, editar, remover, estatísticas).
            System.out.println("2. Criar Colónia");
            System.out.println("3. Editar Colónia");
            System.out.println("4. Remover Colónia");
            System.out.println("5. Ver Estatísticas por Colónia");
            System.out.println("6. Listar Missões"); // Opção 6: listar missões. Opções 7 a 9: habitantes (listar, criar, remover).
            System.out.println("7. Listar Habitantes");
            System.out.println("8. Criar Habitante");
            System.out.println("9. Remover Habitante");
            System.out.println("10. Listar Gestores de Colónia"); // Opções 10 a 12: gestores (listar, criar, remover).
            System.out.println("11. Criar Gestor de Colónia");
            System.out.println("12. Remover Gestor de Colónia");
            System.out.println("13. Listar Administradores"); // Opções 13 a 15: administradores (listar, criar, remover).
            System.out.println("14. Criar Administrador");
            System.out.println("15. Remover Administrador");
            System.out.println("16. Terminar sessão (Logout)"); // Opção 16: logout. Opção 0: guardar e sair.
            System.out.println("0. Guardar e Sair");
            System.out.print("Escolha uma opção: "); // Pede a opção.

            opcao = lerInteiro(); // Lê a opção.

            switch (opcao) { // Escolhe o que fazer conforme a opção.
                case 1: // Opção 1.
                    listarColonias(); // Lista as colónias.
                    break; // Fim do case.
                case 2: // Opção 2.
                    criarColonia(); // Cria uma colónia.
                    break;
                case 3: // Opção 3.
                    editarColonia(); // Edita uma colónia.
                    break;
                case 4: // Opção 4.
                    removerColonia(); // Remove uma colónia.
                    break;
                case 5: // Opção 5.
                    verEstatisticasColonia(); // Mostra as estatísticas de uma colónia.
                    break;
                case 6: // Opção 6.
                    listarMissoes(sistema.getMissoes()); // Lista todas as missões do sistema.
                    break;
                case 7: // Opção 7.
                    listarHabitantes(); // Lista os habitantes.
                    break;
                case 8: // Opção 8.
                    criarHabitante(); // Cria um habitante.
                    break;
                case 9: // Opção 9.
                    removerHabitante(); // Remove um habitante.
                    break;
                case 10: // Opção 10.
                    listarGestores(); // Lista os gestores.
                    break;
                case 11: // Opção 11.
                    criarGestor(); // Cria um gestor.
                    break;
                case 12: // Opção 12.
                    removerGestor(); // Remove um gestor.
                    break;
                case 13: // Opção 13.
                    listarAdministradores(); // Lista os administradores.
                    break;
                case 14: // Opção 14.
                    criarAdministrador(); // Cria um administrador.
                    break;
                case 15: // Opção 15.
                    removerAdministrador(admin); // Remove um administrador (não pode ser o próprio).
                    break;
                case 16: // Opção 16: logout.
                    System.out.println("Sessão terminada."); // Avisa.
                    return false; // false: volta ao login sem sair do programa.
                case 0: // Opção 0: guardar e sair.
                    return true; // true: o programa termina.
                default: // Qualquer outra opção.
                    System.out.println("Opção inválida!"); // Avisa que é inválida.
            }
        } while (true); // Repete enquanto não houver return.
    }

    private static void editarColonia() { // Edita uma colónia (admin, opção 3).
        listarColonias(); // Mostra as colónias.
        if (sistema.getColonias().isEmpty()) { // Se não há colónias...
            return; // ...não continua.
        }
        System.out.print("ID da colónia a editar: "); // Pede o ID.
        int id = lerInteiro(); // Lê o ID.
        System.out.print("Novo nome (Enter para manter): "); // Pede o novo nome (vazio mantém).
        String nome = scanner.nextLine(); // Lê o nome.
        System.out.print("Novo planeta (Enter para manter): "); // Pede o novo planeta (vazio mantém).
        String planeta = scanner.nextLine(); // Lê o planeta.

        try { // try: o backend pode lançar exceções.
            Colonia c = sistema.editarColonia(id, nome, planeta); // Pede a edição ao backend.
            System.out.println("Colónia atualizada: " + c); // Mostra a colónia atualizada.
        } catch (NaoEncontradoException | DadosInvalidosException | DuplicadoException e) { // Apanha as três exceções possíveis.
            System.out.println("Erro: " + e.getMessage()); // Mostra a mensagem do erro.
        }
    }

    private static void removerGestor(){ // Remove um gestor (admin, opção 12).
        listarGestores(); // Mostra os gestores.
        if(sistema.getGestores().isEmpty()){ // Se não há gestores...
            return; // ...não continua.
        }
        System.out.print("ID do gestor a remover: "); // Pede o ID.
        int id = lerInteiro(); // Lê o ID.

        if(sistema.removerGestor(id)){ // Tenta remover (falha se tiver missões).
            System.out.println("Gestor removido com sucesso."); // Sucesso.
        } else {
            System.out.println("Gestor não encontrado ou não foi possível remover."); // Falha.
        }
    }

    private static void removerAdministrador(Administrador admin) { // Remove um administrador (admin, opção 15).
        listarAdministradores(); // Mostra os administradores.
        if (sistema.getAdministradores().isEmpty()) { // Se não há administradores...
            return; // ...não continua.
        }

        System.out.print("ID do administrador a remover: "); // Pede o ID.
        int id = lerInteiro(); // Lê o ID.

        if (id == admin.getId()) { // Impede que o administrador se remova a si próprio.
            System.out.println("Não pode remover o administrador enquanto tiver a sessão iniciada."); // Avisa.
            return; // Cancela.
        }

        if (sistema.removerAdministrador(id)) { // Tenta remover.
            System.out.println("Administrador removido com sucesso."); // Sucesso.
        } else {
            System.out.println("Administrador não encontrado ou não foi possível remover."); // Falha.
        }
    }

    private static void listarAdministradores() { // Lista os administradores (admin, opção 13).
        System.out.println("\n--- Administradores Registados ---"); // Título.
        if (sistema.getAdministradores().isEmpty()) { // Se a lista está vazia...
            System.out.println("Não há administradores registados."); // ...avisa.
        } else { // Senão, percorre todos...
            for (Administrador a : sistema.getAdministradores()) {
                System.out.println("ID: " + a.getId() // ...e mostra ID, nome e email nas linhas seguintes.
                        + " | Nome: " + a.getNomeCompleto()
                        + " | Email: " + a.getEmail());
            }
        }
    }

    private static void listarGestores() { // Lista os gestores (admin, opção 10).
        System.out.println("\n--- Gestores de Colónia Registados ---"); // Título.
        if (sistema.getGestores().isEmpty()) { // Se a lista está vazia...
            System.out.println("Não há gestores registados."); // ...avisa.
        } else { // Senão, percorre todos...
            for (GestorColonia g : sistema.getGestores()){
                System.out.println("ID: " + g.getId() // ...e mostra ID, nome, email e nº de missões nas linhas seguintes.
                        + " | Nome: " + g.getNomeCompleto()
                        + " | Email: " + g.getEmail()
                        + " | Missões supervisionadas: " + g.getMissoesSupervisionadas());
            }
        }
    }

    private static boolean menuGestor(GestorColonia gestor) { // Menu do gestor. Devolve true para sair do programa, false para logout.
        int opcao; // Opção escolhida.
        do { // Repete o menu até logout ou sair.
            System.out.println("\n=== MENU GESTOR DE COLÓNIA (" + gestor.getNomeCompleto() + ") ==="); // Título com o nome do gestor.
            System.out.println("1. Criar Missão"); // Opções 1 a 6: missões (criar, listar, adicionar/remover participante, alterar estado, remover).
            System.out.println("2. Listar Missões");
            System.out.println("3. Adicionar Participante a Missão");
            System.out.println("4. Remover Participante de Missão");
            System.out.println("5. Alterar Estado de Missão");
            System.out.println("6. Remover Missão");
            System.out.println("7. Registar Descoberta"); // Opções 7 e 8: descobertas (registar, listar).
            System.out.println("8. Listar Descobertas");
            System.out.println("9. Terminar sessão (Logout)"); // Opção 9: logout. Opção 0: guardar e sair.
            System.out.println("0. Guardar e Sair");
            System.out.print("Escolha uma opção: "); // Pede a opção.

            opcao = lerInteiro(); // Lê a opção.

            switch (opcao) { // Escolhe o que fazer.
                case 1: // Opção 1.
                    criarMissao(gestor); // Cria uma missão para este gestor.
                    break;
                case 2: // Opção 2.
                    listarMissoes(sistema.getMissoesDoGestor(gestor)); // Lista só as missões deste gestor.
                    break;
                case 3: // Opção 3.
                    gerirParticipanteMissao(gestor, true); // true = adicionar participante.
                    break;
                case 4: // Opção 4.
                    gerirParticipanteMissao(gestor, false); // false = remover participante.
                    break;
                case 5: // Opção 5.
                    alterarEstadoMissao(gestor); // Altera o estado de uma missão.
                    break;
                case 6: // Opção 6.
                    removerMissao(gestor); // Remove uma missão.
                    break;
                case 7: // Opção 7.
                    registarDescoberta(gestor); // Regista uma descoberta.
                    break;
                case 8: // Opção 8.
                    listarDescobertas(gestor); // Lista as descobertas das missões deste gestor.
                    break;
                case 9: // Opção 9: logout.
                    System.out.println("Sessão terminada."); // Avisa.
                    return false; // false: volta ao login.
                case 0: // Opção 0: guardar e sair.
                    return true; // true: o programa termina.
                default: // Qualquer outra opção.
                    System.out.println("Opção inválida!"); // Avisa que é inválida.
            }
        } while (true); // Repete enquanto não houver return.
    }

    private static void criarMissao(GestorColonia gestor) { // Cria uma missão (gestor, opção 1).
        System.out.print("Designação da missão: "); // Pede a designação.
        String designacao = scanner.nextLine(); // Lê a designação.
        System.out.print("Objetivo da missão: "); // Pede o objetivo.
        String objetivo = scanner.nextLine(); // Lê o objetivo.

        Missao m = sistema.criarMissao(designacao, objetivo, gestor); // Pede ao backend para criar a missão.
        if (m != null) { // Se criou...
            System.out.println("Missão criada com sucesso: " + m); // ...mostra a missão.
        } else { // Senão, avisa.
            System.out.println("Não foi possível criar a missão (verifique os campos).");
        }
    }

    private static void listarMissoes(List<Missao> lista) { // Lista as missões da lista recebida (serve admin, gestor e habitante).
        System.out.println("\n--- Missões ---"); // Título.
        if (lista.isEmpty()) { // Se está vazia...
            System.out.println("Não há missões."); // ...avisa.
        } else { // Senão, percorre as missões...
            for (Missao m : lista) {
                System.out.println(m); // ...e mostra cada uma.
            }
        }
    }

    private static Missao escolherMissao(List<Missao> permitidas) { // mostra as missões permitidas e devolve a escolhida, ou null / Auxiliar: o utilizador escolhe uma missão de entre as que pode usar.
        listarMissoes(permitidas); // Mostra as missões permitidas.
        if (permitidas.isEmpty()) { // Se não há nenhuma...
            return null; // ...devolve null.
        }
        System.out.print("ID da missão: "); // Pede o ID.
        int id = lerInteiro(); // Lê o ID.
        Missao m = sistema.getMissao(id); // Procura a missão.
        if (m == null || !permitidas.contains(m)) { // Se não existe ou não está nas permitidas (outro gestor)...
            System.out.println("Missão inválida ou sem permissão."); // ...avisa.
            return null; // Devolve null.
        }
        return m; // Devolve a missão escolhida.
    } 

    private static void gerirParticipanteMissao(GestorColonia gestor, boolean adicionar) { // Adiciona ou remove participante, conforme o boolean (gestor, opções 3 e 4).
        Missao missao = escolherMissao(sistema.getMissoesDoGestor(gestor)); // Escolhe uma das missões do gestor.
        if (missao == null) { // Se cancelou ou não há missões...
            return; // ...termina.
        }
        if (sistema.getHabitantes().isEmpty()) { // Se não há habitantes...
            System.out.println("Não há habitantes registados."); // ...avisa.
            return; // ...e termina.
        }
        listarHabitantes(); // Mostra os habitantes.
        System.out.print("ID do habitante: "); // Pede o ID do habitante.
        int habitanteId = lerInteiro(); // Lê o ID.

        boolean ok; // Resultado da operação.
        if (adicionar) { // Se é para adicionar...
            ok = sistema.adicionarParticipante(missao.getId(), habitanteId); // ...adiciona ao backend.
        } else { // Senão...
            ok = sistema.removerParticipante(missao.getId(), habitanteId); // ...remove no backend.
        }
        if (ok) { // Se funcionou...
            System.out.println(adicionar ? "Participante adicionado." : "Participante removido."); // ...confirma (a mensagem depende de adicionar ou remover).
        } else { // Senão, explica os motivos possíveis.
            System.out.println("Operação não concluída (verifique o ID, se já participa ou se a missão já está concluída).");
        }
    }

    private static void alterarEstadoMissao(GestorColonia gestor) { // Altera o estado de uma missão (gestor, opção 5).
        Missao missao = escolherMissao(sistema.getMissoesDoGestor(gestor)); // Escolhe uma das missões do gestor.
        if (missao == null) { // Se cancelou...
            return; // ...termina.
        }
        System.out.println("Novo estado (" + Missao.PLANEADA + ", " + Missao.EM_CURSO // Mostra os estados possíveis.
                + ", " + Missao.CONCLUIDA + "):");
        String novoEstado = scanner.nextLine(); // Lê o novo estado.

        if (sistema.alterarEstado(missao.getId(), novoEstado)) { // Tenta alterar no backend.
            System.out.println("Estado atualizado com sucesso."); // Sucesso.
        } else { // Falha: estado inválido ou missão concluída.
            System.out.println("Estado inválido, ou a missão já está concluída (não pode ser reaberta).");
        }
    }

    private static void removerMissao(GestorColonia gestor) { // Remove uma missão (gestor, opção 6).
        Missao missao = escolherMissao(sistema.getMissoesDoGestor(gestor)); // Escolhe uma das missões do gestor.
        if (missao == null) { // Se cancelou...
            return; // ...termina.
        }
        if (sistema.removerMissao(missao.getId())) { // Tenta remover (apaga também as descobertas dela).
            System.out.println("Missão removida com sucesso."); // Sucesso.
        } else { // Falha.
            System.out.println("Não foi possível remover a missão.");
        }
    }

    private static void registarDescoberta(GestorColonia gestor) { // Regista uma descoberta (gestor, opção 7).
        Missao missao = escolherMissao(sistema.getMissoesDoGestor(gestor)); // Escolhe uma das missões do gestor.
        if (missao == null) { // Se cancelou...
            return; // ...termina.
        }
        if (missao.getEquipa().isEmpty()) { // Se a equipa está vazia...
            System.out.println("A missão ainda não tem participantes."); // ...avisa.
            return; // ...e termina.
        }
        System.out.println("Equipa da missão:"); // Mostra a equipa.
        for (Habitante h : missao.getEquipa()) { // Percorre os participantes...
            System.out.println(h.getId() + " - " + h.getNomeCompleto()); // ...e mostra ID e nome.
        }
        System.out.print("ID do habitante responsável: "); // Pede o habitante responsável.
        int habitanteId = lerInteiro(); // Lê o ID.
        System.out.print("Tipo de descoberta: "); // Pede o tipo.
        String tipo = scanner.nextLine(); // Lê o tipo.
        System.out.print("Data: "); // Pede a data.
        String data = scanner.nextLine(); // Lê a data (texto livre).
        System.out.print("Descrição: "); // Pede a descrição.
        String descricao = scanner.nextLine(); // Lê a descrição.

        Descoberta d = sistema.registarDescoberta(missao.getId(), habitanteId, tipo, data, descricao); // Pede ao backend para registar.
        if (d != null) { // Se registou...
            System.out.println("Descoberta registada com sucesso: " + d); // ...mostra a descoberta.
        } else { // Senão, avisa.
            System.out.println("Não foi possível registar (o habitante tem de estar na equipa e os campos preenchidos).");
        }
    }

    private static void listarDescobertas(GestorColonia gestor) { // lista só as descobertas das missões supervisionadas pelo gestor / Lista as descobertas das missões do gestor (opção 8).
        System.out.println("\n--- Descobertas das minhas missões ---"); // Título.
        boolean encontrou = false; // Indica se encontrou alguma.
        for (Descoberta d : sistema.getDescobertas()) { // Percorre todas as descobertas do sistema.
            if (d.getMissao().getGestor().equals(gestor)) { // Só mostra as das missões deste gestor.
                System.out.println(d); // Mostra a descoberta.
                encontrou = true; // Registou que encontrou.
            }
        }
        if (!encontrou) { // Se não encontrou nenhuma...
            System.out.println("Não há descobertas registadas."); // ...avisa.
        }
    }

    private static boolean menuHabitante(Habitante habitante) { // Menu do habitante. Devolve true para sair do programa, false para logout.
        int opcao; // Opção escolhida.
        do { // Repete o menu até logout ou sair.
            System.out.println("\n=== MENU HABITANTE (" + habitante.getNomeCompleto() + ") ==="); // Título com o nome do habitante.
            System.out.println("1. Ver os meus dados"); // Opções 1 a 4: ver dados, editar dados, ver missões, ver estatísticas.
            System.out.println("2. Editar os meus dados");
            System.out.println("3. Ver as minhas missões");
            System.out.println("4. Ver as minhas estatísticas");
            System.out.println("5. Terminar sessão (Logout)"); // Opção 5: logout. Opção 0: guardar e sair.
            System.out.println("0. Guardar e Sair");
            System.out.print("Escolha uma opção: "); // Pede a opção.

            opcao = lerInteiro(); // Lê a opção.

            switch (opcao) { // Escolhe o que fazer.
                case 1: // Opção 1.
                    System.out.println(habitante); // Mostra os dados do habitante (toString).
                    break;
                case 2: // Opção 2.
                    editarDadosHabitante(habitante); // Edita os dados do próprio habitante.
                    break;
                case 3: // Opção 3.
                    listarMissoes(sistema.getMissoesDoHabitante(habitante)); // Lista só as missões deste habitante.
                    break;
                case 4: // Opção 4.
                    System.out.println("Missões em que participa: " + sistema.contarMissoes(habitante)); // Nº de missões em que participa.
                    System.out.println("Descobertas registadas: " + sistema.contarDescobertas(habitante)); // Nº de descobertas que registou.
                    System.out.println("Missões realizadas (concluídas): " + sistema.contarMissoesRealizadas(habitante)); // Nº de missões concluídas.
                    break;
                case 5: // Opção 5: logout.
                    System.out.println("Sessão terminada."); // Avisa.
                    return false; // false: volta ao login.
                case 0: // Opção 0: guardar e sair.
                    return true; // true: o programa termina.
                default: // Qualquer outra opção.
                    System.out.println("Opção inválida!"); // Avisa que é inválida.
            }
        } while (true); // Repete enquanto não houver return.
    }

    private static void editarDadosHabitante(Habitante habitante) { // O habitante edita os seus próprios dados (opção 2).
        System.out.println("Deixe em branco para manter o valor atual."); // Explica que vazio mantém o valor.
        System.out.print("Nome [" + habitante.getNomeCompleto() + "]: "); // Pede o nome (mostra o atual).
        String nome = scanner.nextLine(); // Lê o nome.
        System.out.print("Email [" + habitante.getEmail() + "]: "); // Pede o email (mostra o atual).
        String email = scanner.nextLine(); // Lê o email.
        System.out.print("Profissão [" + habitante.getProfissao() + "]: "); // Pede a profissão (mostra a atual).
        String profissao = scanner.nextLine(); // Lê a profissão.
        System.out.print("Nova password: "); // Pede a nova password.
        String password = scanner.nextLine(); // Lê a password.

        try { // try: o backend pode lançar exceções.
            sistema.editarDadosHabitante(habitante, nome, email, profissao, password); // Pede a edição ao backend.
            System.out.println("Dados atualizados: " + habitante); // Mostra os dados atualizados.
        } catch (DadosInvalidosException | DuplicadoException e) { // Apanha as duas exceções possíveis.
            System.out.println("Erro: " + e.getMessage()); // Mostra a mensagem do erro.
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