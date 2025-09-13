package cli;

import sys.Usuario;
import java.io.*;
import java.net.*;

public class ConnCLIHTTP {
    private static final String BASE_URL = "http://localhost:8080";

    public static Usuario login(String email, String senha) throws IOException {
        String json = String.format("{\"email\":\"%s\",\"senha\":\"%s\"}", email, senha);
        HttpURLConnection con = post("/login", json);
        if (con.getResponseCode() == 200) {
            return parseUsuario(lerResposta(con));
        }
        return null;
    }

    public static boolean cadastrar(Usuario u) throws IOException {
        String json = String.format(
                "{\"nome\":\"%s\",\"email\":\"%s\",\"senha\":\"%s\",\"tipo\":\"%s\"}",
                u.nome, u.email, u.senha, u.tipo
        );
        HttpURLConnection con = post("/usuarios", json);
        return con.getResponseCode() == 201;
    }

    public static boolean emailDisponivel(String email) throws IOException {
        HttpURLConnection con = get("/usuarios");
        if (con.getResponseCode() == 200) {
            return !lerResposta(con).contains("\"email\":\"" + email + "\"");
        }
        return false;
    }

    public static String listarUsuarios() throws IOException {
        HttpURLConnection con = get("/usuarios");
        return lerResposta(con);
    }

    private static HttpURLConnection post(String endpoint, String json) throws IOException {
        HttpURLConnection con = (HttpURLConnection) new URL(BASE_URL + endpoint).openConnection();
        con.setRequestMethod("POST");
        con.setRequestProperty("Content-Type", "application/json");
        con.setDoOutput(true);
        try (OutputStream os = con.getOutputStream()) {
            os.write(json.getBytes());
        }
        return con;
    }

    private static HttpURLConnection get(String endpoint) throws IOException {
        return (HttpURLConnection) new URL(BASE_URL + endpoint).openConnection();
    }

    private static String lerResposta(HttpURLConnection con) throws IOException {
        try (BufferedReader br = new BufferedReader(new InputStreamReader(con.getInputStream()))) {
            StringBuilder resp = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) resp.append(line);
            return resp.toString();
        }
    }

    private static Usuario parseUsuario(String json) {
        Usuario u = new Usuario();
        u.id = getInt(json, "id");
        u.nome = getString(json, "nome");
        u.email = getString(json, "email");
        u.senha = getString(json, "senha");
        u.tipo = getString(json, "tipo");
        return u;
    }

    private static String getString(String json, String key) {
        String busca = "\"" + key + "\":\"";
        int start = json.indexOf(busca) + busca.length();
        int end = json.indexOf("\"", start);
        return (start > busca.length() - 1 && end > start) ? json.substring(start, end) : "";
    }

    private static int getInt(String json, String key) {
        String busca = "\"" + key + "\":";
        int start = json.indexOf(busca) + busca.length();
        int end = json.indexOf(",", start);
        if (end == -1) end = json.indexOf("}", start);
        try { return Integer.parseInt(json.substring(start, end)); }
        catch (Exception e) { return 0; }
    }
}
