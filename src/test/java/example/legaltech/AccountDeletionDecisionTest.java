package example.legaltech;

import java.util.List;

public final class AccountDeletionDecisionTest {
    public static void main(String[] args) {
        AccountDeletionService service = new AccountDeletionService();
        check(service.decide("user-1", List.of("session-a", "session-b"), "key-1") == DeletionDecision.DELETED,
                "complete access inventory can be deleted");
        check(service.decide("user-1", List.of("session-a", ""), "key-1") == DeletionDecision.BLOCKED,
                "an incomplete session inventory blocks deletion");
        check(service.decide("user-1", List.of(), "") == DeletionDecision.BLOCKED,
                "missing account key blocks deletion");
        System.out.println("account deletion decision checks passed");
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
