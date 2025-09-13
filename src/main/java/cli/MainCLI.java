package cli;

import sys.Usuario;
import java.io.IOException;
import java.util.*;

public class MainCLI {
    private static final Scanner sc = new Scanner(System.in);

    public static void main(String[] args) throws IOException {
        System.out.println("=== Sistema de Entrega ===");
        System.out.println("1 - Login\n2 - Cadastro");
        System.out.print("Escolha: ");
        String opcao = sc.nextLine();

        if ("1".equals(opcao)) {
            fazerLogin();
        } else if ("2".equals(opcao)) {
            fazerCadastro();
            System.out.println("\nFaça login:");
            fazerLogin();
        } else {
            System.out.println("Opção inválida.");
        }
    }

    private static void fazerLogin() throws IOException {
        System.out.print("Email: ");
        String email = sc.nextLine();
        System.out.print("Senha: ");
        String senha = sc.nextLine();

        Usuario usuario = ConnCLIHTTP.login(email, senha);
        if (usuario != null) {
            System.out.println("Login bem-sucedido! Bem-vindo, " + usuario.nome + " (" + usuario.tipo + ")");
            Menu.mostrarMenu(usuario);
        } else if (confirmarCadastro()) {
            fazerCadastro();
            System.out.println("\nLogin novamente:");
            fazerLogin();
        } else {
            System.out.println("Login falhou.");
        }
    }

    private static boolean confirmarCadastro() {
        System.out.println("Usuário não encontrado. Cadastrar? (s/n)");
        return sc.nextLine().equalsIgnoreCase("s");
    }

    private static void fazerCadastro() throws IOException {
        String nome = lerEntrada("Nome", s -> !s.isEmpty(), "Nome não pode ser vazio.");
        String email = lerEntrada("Email", ConnCLIHTTP::emailDisponivel, "Email inválido ou já cadastrado.");
        String senha = lerEntrada("Senha", s -> !s.isEmpty(), "Senha não pode ser vazia.");
        String tipo = lerEntrada(
                "Tipo (cliente, lojista, admin)",
                s -> Arrays.asList("cliente", "lojista", "admin").contains(s.toLowerCase()),
                "Tipo inválido."
        );

        Usuario u = new Usuario(0, nome, email, senha, tipo);
        if (ConnCLIHTTP.cadastrar(u)) {
            System.out.println("Usuário cadastrado com sucesso!");
        } else {
            System.out.println("Erro ao cadastrar usuário.");
        }
    }

    private static String lerEntrada(String campo, Validador val, String erro) throws IOException {
        String entrada;
        do {
            System.out.print(campo + ": ");
            entrada = sc.nextLine().trim();
            if (!val.validar(entrada)) {
                System.out.println(erro);
                entrada = "";
            }
        } while (entrada.isEmpty());
        return entrada;
    }

    @FunctionalInterface
    interface Validador { boolean validar(String s) throws IOException; }
}