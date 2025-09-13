package sys;

import java.io.*;
import java.util.*;

public class UsuarioService {
    private static final String CSV = "src/main/java/usuarios.csv";
    private static final List<String> TIPOS_VALIDOS = Arrays.asList("cliente","lojista","admin");

    public Usuario login(String email, String senha) throws IOException {
        return carregarUsuarios().stream()
                .filter(u -> u.email.equals(email) && u.senha.equals(senha))
                .findFirst()
                .orElse(null);
    }

    public void cadastrar(Usuario u) throws IOException {
        validarUsuario(u);
        List<Usuario> usuarios = carregarUsuarios();
        u.id = usuarios.size() + 1;
        usuarios.add(u);
        salvarUsuarios(usuarios);
    }

    public List<Usuario> listar() throws IOException {
        return carregarUsuarios();
    }

    private void validarUsuario(Usuario u) {
        if (u.nome == null || u.nome.trim().isEmpty()) throw new IllegalArgumentException("Nome não pode ser vazio.");
        if (u.email == null || !u.email.contains("@")) throw new IllegalArgumentException("Email inválido.");
        if (u.senha == null || u.senha.trim().isEmpty()) throw new IllegalArgumentException("Senha não pode ser vazia.");
        if (u.tipo == null || !TIPOS_VALIDOS.contains(u.tipo.toLowerCase()))
            throw new IllegalArgumentException("Tipo inválido. Escolha: cliente, lojista ou admin.");
    }

    private List<Usuario> carregarUsuarios() throws IOException {
        List<Usuario> lista = new ArrayList<>();
        File arquivo = new File(CSV);
        if (!arquivo.exists()) return lista;

        try (BufferedReader br = new BufferedReader(new FileReader(arquivo))) {
            br.readLine();
            String linha;
            while ((linha = br.readLine()) != null) {
                String[] p = linha.split(",");
                lista.add(new Usuario(Integer.parseInt(p[0]), p[1], p[2], p[3], p[4]));
            }
        }
        return lista;
    }

    private void salvarUsuarios(List<Usuario> usuarios) throws IOException {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(CSV))) {
            bw.write("id,nome,email,senha,tipo\n");
            for (Usuario u : usuarios) bw.write(u.toCSV() + "\n");
        }
    }
}