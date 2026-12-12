import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;

/*
Serves the pages in proj/web and links their forms together.
No banking logic is called yet.
Run from the proj folder: java src/WebServer.java, then open http://localhost:8080
*/
public class WebServer {
    private static final Set<String> PAGES = Set.of("login.html", "dashboard.html", "admin.html");

    public static void main(String[] args) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);
        server.createContext("/", WebServer::handle);
        server.start();
        System.out.println("Running at http://localhost:8080");
    }

    private static void handle(HttpExchange ex) throws IOException {
        String path = ex.getRequestURI().getPath();

        if (ex.getRequestMethod().equals("POST")) {
            String form = new String(ex.getRequestBody().readAllBytes());
            System.out.println(path + " " + form);

            // TODO: call ClientController / AccountService here.
            String next = switch (path) {
                case "/login" -> form.contains("role=Administrator") ? "/admin.html" : "/dashboard.html";
                case "/transaction" -> "/dashboard.html";
                case "/admin/transition" -> "/admin.html";
                default -> "/login.html";
            };
            ex.getResponseHeaders().set("Location", next);
            ex.sendResponseHeaders(303, -1);
            ex.close();
            return;
        }

        String page = path.equals("/") ? "login.html" : path.substring(1);
        if (!PAGES.contains(page)) {
            ex.sendResponseHeaders(404, -1);
            ex.close();
            return;
        }
        byte[] html = Files.readAllBytes(Path.of("web", page));
        ex.getResponseHeaders().set("Content-Type", "text/html; charset=utf-8");
        ex.sendResponseHeaders(200, html.length);
        ex.getResponseBody().write(html);
        ex.close();
    }
}
