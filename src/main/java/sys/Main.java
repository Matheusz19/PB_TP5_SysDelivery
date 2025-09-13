package sys;

import io.javalin.Javalin;

public class Main {
    public static void main(String[] args) {
        UsuarioService service = new UsuarioService();

        Javalin app = Javalin.create().start(8080);

        app.post("/login", ctx -> {
            Usuario u = ctx.bodyAsClass(Usuario.class);
            Usuario encontrado = service.login(u.email, u.senha);
            if (encontrado != null) ctx.json(encontrado);
            else ctx.status(401).result("Usuário ou senha inválidos");
        });

        app.post("/usuarios", ctx -> {
            try {
                Usuario u = ctx.bodyAsClass(Usuario.class);
                service.cadastrar(u);
                ctx.status(201).json(u);
            } catch (IllegalArgumentException e) {
                ctx.status(400).result(e.getMessage());
            }
        });

        app.get("/usuarios", ctx -> ctx.json(service.listar()));
    }
}