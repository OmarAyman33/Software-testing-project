import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/*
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
    private static final Map<String, String> ownerNames = new LinkedHashMap<>(); // keeps table order
    private static final List<String> auditLog = new ArrayList<>();

    static { // dummy data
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
                case "/admin/transition" -> handleAdminAction(ex, form);
                default -> redirect(ex, "/login.html");
            }
            return;
        }

        String page = path.equals("/") ? "login.html" : path.substring(1);
        if (!PAGES.contains(page)) { // page not found
            ex.sendResponseHeaders(404, -1);
            ex.close();
            return;
        }
        if (page.equals("dashboard.html")) { // the dashboard is only reached by logging in
            redirect(ex, "/login.html");
            return;
        }
        if (page.equals("admin.html")) {
            sendAdmin(ex);
            return;
        }
        sendHtml(ex, Files.readString(Path.of("web", page)));
    }

    // login 

    private static void handleLogin(HttpExchange ex, Map<String, String> form) throws IOException {
        String clientId = form.get("clientId");
        String role = form.get("role");

        String error = LoginController.validate(clientId, role);
        if (!error.isEmpty()) {
            sendLoginError(ex, error);
            return;
        }

        if (role.equals("Administrator")) {
            redirect(ex, "/admin.html");
            return;
        }

        Account account = accountService.findAccount(clientId);
        if (account == null) {
            sendLoginError(ex, "Account not found.");
            return;
        }
        sendDashboard(ex, account, "", "");
    }

    private static void sendLoginError(HttpExchange ex, String error) throws IOException {
        sendHtml(ex, Files.readString(Path.of("web", "login.html"))
                .replace("<p id=\"error\"></p>", "<p id=\"error\">" + error + "</p>"));
    }

    // dashboard 

    private static void handleTransaction(HttpExchange ex, Map<String, String> form) throws IOException {
        // The dashboard form sends its account number in a hidden field.
        Account account = accountService.findAccount(form.get("accountNumber"));
        if (account == null) {
            redirect(ex, "/login.html");
            return;
        }

        // Negative, zero or non-numeric amounts never reach the controller.
        double amount;
        try {
            amount = Double.parseDouble(form.getOrDefault("amount", "").trim());
        } catch (NumberFormatException e) {
            amount = 0;
        }
        if (!(amount > 0)) { // amount is negative 
            sendDashboard(ex, account, "Amount must be a positive number.", "");
            return;
        }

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
        boolean canDeposit = status.equals("Verified") || status.equals("Suspended");
        boolean canWithdraw = status.equals("Verified");

        String html = Files.readString(Path.of("web", "dashboard.html"))
                .replace("{{clientName}}", ownerNames.get(account.getAccountNumber()))
                .replace("{{accountNumber}}", account.getAccountNumber())
                .replace("{{balance}}", String.format("%.2f", account.getBalance()))
                .replace("{{status}}", status)
                .replace("{{depositDisabled}}", canDeposit ? "" : "disabled")
                .replace("{{withdrawDisabled}}", canWithdraw ? "" : "disabled")
                .replace("{{transferDisabled}}", canWithdraw ? "" : "disabled")
                .replace("{{amountError}}", amountError)
                .replace("{{notification}}", notification);
        sendHtml(ex, html);
    }

    // admin

    private static void handleAdminAction(HttpExchange ex, Map<String, String> form) throws IOException {
        // The clicked button sends <trigger>=<account number>, e.g. "Violation=ACC-1001".
        for (String trigger : List.of("Verify", "Violation", "AdminAction", "Appeal")) {
            Account account = accountService.findAccount(form.get(trigger));
            if (account != null) {
                String before = account.getStatus();
                account.updateStatus(trigger);
                auditLog.add(trigger + " on " + account.getAccountNumber() + ": " + before + " -> " + account.getStatus());
            }
        }
        sendAdmin(ex);
    }

    private static void sendAdmin(HttpExchange ex) throws IOException {
        String rows = "";
        for (String number : ownerNames.keySet()) {
            String status = accountService.findAccount(number).getStatus();
            // Only the transitions allowed by the state diagram are enabled.
            rows += "<tr id=\"row-" + number + "\"><td>" + number + "</td><td>" + ownerNames.get(number)
                    + "</td><td class=\"status\">" + status + "</td><td>"
                    + button("Verify", "Verify", number, status.equals("Unverified"))
                    + button("Violation", "Suspend", number, status.equals("Verified"))
                    + button("AdminAction", "Close", number, !status.equals("Closed"))
                    + button("Appeal", "Appeal", number, status.equals("Suspended"))
                    + "</td></tr>\n";
        }

        String log = "";
        for (String entry : auditLog) {
            log += "<li>" + entry + "</li>\n";
        }

        sendHtml(ex, Files.readString(Path.of("web", "admin.html"))
                .replace("{{rows}}", rows)
                .replace("{{auditLog}}", log));
    }

    private static String button(String trigger, String label, String number, boolean enabled) {
        return "<button id=\"" + label.toLowerCase() + "-" + number + "\" name=\"" + trigger + "\" value=\"" + number + "\""
                + (enabled ? "" : " disabled") + ">" + label + "</button> ";
    }

    // Turns "clientId=ACC-1001&role=Client" into a map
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
