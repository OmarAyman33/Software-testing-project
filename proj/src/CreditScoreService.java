public final class CreditScoreService {
    public static final String INVALID_SCORE =
        "Invalid credit score. Score must be between 300 and 850.";
    public static final String HIGH_VALUE_DENIED =
        "Transaction denied: Credit score below 600 threshold for high-value requests.";

    private static final int MIN_SCORE = 300;
    private static final int MAX_SCORE = 850;
    private static final double HIGH_VALUE_THRESHOLD = 500.0;
    private static final int MIN_SCORE_FOR_HIGH_VALUE = 600;

    private static String lastMessage = "";

    private CreditScoreService() {}

    public static String getLastMessage() {
        return lastMessage;
    }

    public static boolean approve(int creditScore, double amount, String accountStatus) {
        lastMessage = "";
        if (!isOperational(accountStatus)) {
            return false;
        }
        if (creditScore < MIN_SCORE || creditScore > MAX_SCORE) {
            throw new IllegalArgumentException(INVALID_SCORE);
        }
        if (!Double.isFinite(amount) || amount <= 0.0) {
            return false;
        }
        if (amount > HIGH_VALUE_THRESHOLD && creditScore < MIN_SCORE_FOR_HIGH_VALUE) {
            lastMessage = HIGH_VALUE_DENIED;
            return false;
        }
        return true;
    }

    private static boolean isOperational(String accountStatus) {
        return "Verified".equals(accountStatus);
    }
}
