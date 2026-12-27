package example.legaltech;

import java.util.List;

public final class LegalAccountDeletionApp {
    public static void main(String[] args) throws Exception {
        String userId = args.length == 0 ? "user-1042" : args[0];
        String apiKey = required("INFRAI_API_KEY");
        String accountKeyId = required("INFRAI_ACCOUNT_KEY_ID");
        InfraiHttpClient client = new InfraiHttpClient(apiKey);
        AccountDeletionService decision = new AccountDeletionService();
        List<String> sessions = client.listSessions(userId);
        if (decision.decide(userId, sessions, accountKeyId) != DeletionDecision.DELETED) {
            throw new IllegalStateException("account deletion is blocked");
        }
        for (String sessionId : sessions) client.revokeSession(sessionId);
        client.revokeAccountKey(accountKeyId);
        System.out.println("DELETED " + userId);
    }

    private static String required(String name) {
        String value = System.getenv(name);
        if (value == null || value.isBlank()) throw new IllegalStateException(name + " is required");
        return value;
    }
}
