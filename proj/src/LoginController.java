/**
 * Validates the login form (Page 1 of the GUI spec).
 * Login is by Client ID only: the PIN is validated in the browser (login.html)
 * and is not checked here.
 * Returns the error message to show, or an empty string if the input is valid.
 */
public class LoginController {

    public static String validate(String clientId, String role) {
        if (clientId == null || clientId.isEmpty()) {
            return "Client ID cannot be blank.";
        }
        if (!clientId.matches("ACC-\\d{4}")) {
            return "Invalid format. Expected format: ACC-XXXX.";
        }
        if (!"Client".equals(role) && !"Administrator".equals(role)) {
            return "Please select a user role.";
        }
        return "";
    }
}
