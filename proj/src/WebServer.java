import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/*
Serves the pages in proj/web and links their forms to the banking logic.
Linked so far: login (LoginController) and dashboard (ClientController).
Run from the proj folder:
    javac -d bin src/*.java
    java -cp bin WebServer
then open http://localhost:8080
*/
public class WebServer {
    private static final Set<String> PAGES = Set.of("login.html", "dashboard.html", "admin.html");

    // In-memory sample data; resets every time the server restarts.
    private static final AccountService accountService = new AccountService();
    private static final ClientController controller = new ClientController(accountService);
    private static final Map<String, String> ownerNames = new HashMap<>();

    static {
        addAccount("ACC-1001", "John Doe", 1000, "Verified");
        addAccount("ACC-1002", "Jane Smith", 500, "Suspended");
        addAccount("ACC-1003", "Ali Hassan", 250, "Closed");
        addAccount("ACC-1004", "Sara Adel", 0, "Unverified");
    }

    private static void addAccount(String number, String owner, double balance, String status) {
        accountService.addAccount(new Account(number, balance, status));
        ownerNames.put(number, owner);
    }

    public static void main(String[] args) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);
        server.createContext("/", WebServer::handle);
        server.start();
        System.out.println("Running at http://localhost:8080");
    }

    private static void handle(HttpExchange ex) throws IOException {
        String path = ex.getRequestURI().getPath();

        if (ex.getRequestMethod().equals("POST")) {
            Map<String, String> form = parseForm(new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
            System.out.println(path + " " + form);

            switch (path) {
                case "/login" -> handleLogin(ex, form);
                case "/transaction" -> handleTransaction(ex, form);
                // TODO: link the admin page to the logic.
                case "/admin/transition" -> redirect(ex, "/admin.html");
                default -> redirect(ex, "/login.html");
            }
            return;
        }

        String page = path.equals("/") ? "login.html" : path.substring(1);
        if (!PAGES.contains(page)) {
            ex.sendResponseHeaders(404, -1);
            ex.close();
            return;
        }
        if (page.equals("dashboard.html")) {
            Account account = loggedInAccount(ex);
            if (account == null) redirect(ex, "/login.html");
            else sendDashboard(ex, account, "", "");
            return;
        }
        sendHtml(ex, Files.readString(Path.of("web", page)));
    }

    // ---- login ----

    private static void handleLogin(HttpExchange ex, Map<String, String> form) throws IOException {
        String clientId = form.get("clientId");
        String role = form.get("role");
        String error = LoginController.validate(clientId, role);
        if (error.isEmpty() && role.equals("Client") && accountService.findAccount(clientId) == null) {
            error = "Account not found.";
        }
        if (!error.isEmpty()) {
            sendHtml(ex, Files.readString(Path.of("web", "login.html"))
                    .replace("<p id=\"error\" style=\"color:red\"></p>",
                             "<p id=\"error\" style=\"color:red\">" + error + "</p>"));
            return;
        }
        // Remember who logged in, so the dashboard knows which account to show.
        ex.getResponseHeaders().add("Set-Cookie", "clientId=" + clientId + "; Path=/");
        redirect(ex, role.equals("Administrator") ? "/admin.html" : "/dashboard.html");
    }

    // ---- dashboard ----

    private static void handleTransaction(HttpExchange ex, Map<String, String> form) throws IOException {
        Account account = loggedInAccount(ex);
        if (account == null) {
            redirect(ex, "/login.html");
            return;
        }

        // Negative, zero or non-numeric amounts never reach the controller.
        String amountText = form.getOrDefault("amount", "").trim();
        if (!amountText.matches("\\d+(\\.\\d{1,2})?") || Double.parseDouble(amountText) <= 0) {
            sendDashboard(ex, account, "Amount must be a positive number.", "");
            return;
        }
        double amount = Double.parseDouble(amountText);

        String number = account.getAccountNumber();
        String message = switch (form.getOrDefault("action", "")) {
            case "deposit" -> controller.handleDeposit(number, amount);
            case "withdraw" -> controller.handleWithdrawal(number, amount);
            case "transfer" -> controller.handleTransfer(number, form.getOrDefault("targetAccount", "").trim(), amount);
            default -> "Unknown action";
        };
        sendDashboard(ex, account, "", message);
    }

    private static void sendDashboard(HttpExchange ex, Account account, String amountError, String notification) throws IOException {
        String status = account.getStatus();
        String color = switch (status) {
            case "Verified" -> "green";
            case "Suspended" -> "orange";
            case "Closed" -> "red";
            default -> "gray";
        };
        // Verified: everything. Suspended: deposit only. Closed / Unverified: nothing.
        boolean canDeposit = status.equals("Verified") || status.equals("Suspended");
        boolean canWithdraw = status.equals("Verified");

        String html = Files.readString(Path.of("web", "dashboard.html"))
                .replace("{{clientName}}", ownerNames.get(account.getAccountNumber()))
                .replace("{{accountNumber}}", account.getAccountNumber())
                .replace("{{balance}}", String.format("%.2f", account.getBalance()))
                .replace("{{status}}", status)
                .replace("{{statusColor}}", color)
                .replace("{{depositDisabled}}", canDeposit ? "" : "disabled")
                .replace("{{withdrawDisabled}}", canWithdraw ? "" : "disabled")
                .replace("{{transferDisabled}}", canWithdraw ? "" : "disabled")
                .replace("{{amountError}}", amountError)
                .replace("{{notification}}", notification);
        sendHtml(ex, html);
    }

    // ---- helpers ----

    // Reads the clientId cookie set at login and looks up that account.
    private static Account loggedInAccount(HttpExchange ex) {
        String cookies = ex.getRequestHeaders().getFirst("Cookie");
        if (cookies == null) return null;
        for (String cookie : cookies.split(";")) {
            String[] kv = cookie.trim().split("=", 2);
            if (kv.length == 2 && kv[0].equals("clientId")) {
                return accountService.findAccount(kv[1]);
            }
        }
        return null;
    }

    // Turns "clientId=ACC-1001&role=Client" into a map, decoding %xx and '+'.
    private static Map<String, String> parseForm(String body) {
        Map<String, String> form = new HashMap<>();
        for (String pair : body.split("&")) {
            String[] kv = pair.split("=", 2);
            if (kv.length == 2) {
                form.put(URLDecoder.decode(kv[0], StandardCharsets.UTF_8),
                         URLDecoder.decode(kv[1], StandardCharsets.UTF_8));
            }
        }
        return form;
    }

    private static void redirect(HttpExchange ex, String location) throws IOException {
        ex.getResponseHeaders().set("Location", location);
        ex.sendResponseHeaders(303, -1);
        ex.close();
    }

    private static void sendHtml(HttpExchange ex, String html) throws IOException {
        byte[] bytes = html.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", "text/html; charset=utf-8");
        ex.sendResponseHeaders(200, bytes.length);
        ex.getResponseBody().write(bytes);
        ex.close();
    }
}
