package cli;

import sys.Usuario;
import java.io.IOException;
import java.util.Scanner;

public class Menu {
    private static final Scanner sc = new Scanner(System.in);

    public static void mostrarMenu(Usuario usuario) throws IOException {
        while (true) {
            System.out.println("\n=== Menu do " + usuario.tipo.toUpperCase() + " ===");

            switch (usuario.tipo.toLowerCase()) {
                case "cliente":
                    System.out.println("1 - Verificar pedidos");
                    System.out.println("2 - Entrar em contato com suporte");
                    break;

                case "lojista":
                    System.out.println("1 - Gerenciar entregas");
                    System.out.println("2 - Atender chamados");
                    break;

                case "admin":
                    System.out.println("1 - Gerenciar entregas");
                    System.out.println("2 - Atender chamados");
                    System.out.println("3 - Gerar relatórios");
                    System.out.println("4 - Gerenciar usuários");
                    break;
            }
            System.out.println("0 - Sair");
            System.out.print("Escolha: ");
            String opcao = sc.nextLine();

            if (opcao.equals("0")) break;
            executarAcao(usuario.tipo, opcao);
        }
    }

    private static void executarAcao(String tipo, String opcao) throws IOException {
        switch (tipo.toLowerCase()) {
            case "cliente":
                if (opcao.equals("1")) System.out.println("[Cliente] Exibindo seus pedidos...");
                else if (opcao.equals("2")) System.out.println("[Cliente] Entrando em contato com suporte...");
                break;

            case "lojista":
                if (opcao.equals("1")) System.out.println("[Lojista] Gerenciando entregas...");
                else if (opcao.equals("2")) System.out.println("[Lojista] Atendendo chamados...");
                break;

            case "admin":
                if (opcao.equals("1")) System.out.println("[Admin] Gerenciando entregas...");
                else if (opcao.equals("2")) System.out.println("[Admin] Atendendo chamados...");
                else if (opcao.equals("3")) System.out.println("[Admin] Gerando relatórios...");
                else if (opcao.equals("4")) {
                    System.out.println("[Admin] Lista de usuários:");
                    System.out.println(ConnCLIHTTP.listarUsuarios());
                }
                break;

            default:
                System.out.println("Opção inválida.");
        }
    }
}