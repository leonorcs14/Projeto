package frontend;

import backend.Colonia;
import backend.DadosInvalidosException;
import backend.DuplicadoException;
import backend.Habitante;
import backend.SistemaColonias;
import java.io.IOException;
import java.util.Scanner;


public class Main {
    private static final String FICHEIRO_DADOS = "sistema_colonia.dat";
    private static SistemaColonias sistema;
    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        sistema = SistemaColonias.carregar(FICHEIRO_DADOS);
        
        int opcao;
        do {
            System.out.println("\n=== SISTEMA DE GESTÃO DE COLÓNIAS ESPACIAIS ===");
            System.out.println("1. Listar Colónias");
            System.out.println("2. Criar Colónia");
            System.out.println("3. Listar Habitantes");
            System.out.println("4. Criar Habitante");
            System.out.println("5. Guardar e Sair");
            System.out.print("Escolha uma opção: ");
            
            opcao = scanner.nextInt();
            scanner.nextLine(); // Limpar o buffer

            switch (opcao) {
                case 1:
                    listarColonias();
                    break;
                case 2:
                    criarColonia();
                    break;
                case 3:
                    listarHabitantes();
                    break;
                case 4:
                    criarHabitante();
                    break;
                case 5:
                    try {
                        SistemaColonias.guardar(sistema, FICHEIRO_DADOS);
                        System.out.println("Dados guardados com sucesso. Até breve!");
                    } catch (IOException e) {
                        System.out.println("Erro ao guardar os dados: " + e.getMessage());
                    }
                    break;
                default:
                    System.out.println("Opção inválida!");
            }
        } while (opcao != 5);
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

    private static void listarHabitantes() {
        System.out.println("\n--- Habitantes Registados ---");
        if (sistema.getHabitantes().isEmpty()) {
            System.out.println("Não há habitantes registados.");
        } else {
            for (Habitante h : sistema.getHabitantes()) {
                System.out.println(h + " | Colónia: " + h.getColonia().getNome() 
                        + " | Missões: " + sistema.contarMissoes(h) 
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
        int idColonia = scanner.nextInt();
        scanner.nextLine();
        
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
            System.out.println("Erro ao criar habitante (email já existe ou dados inválidos).");
        }
    }
}