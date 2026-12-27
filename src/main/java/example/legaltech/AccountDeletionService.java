package example.legaltech;

import java.util.List;

public final class AccountDeletionService {
    public DeletionDecision decide(String userId, List<String> sessionIds, String accountKeyId) {
        if (userId == null || userId.isBlank() || accountKeyId == null || accountKeyId.isBlank()) {
            return DeletionDecision.BLOCKED;
        }
        if (sessionIds == null || sessionIds.stream().anyMatch(id -> id == null || id.isBlank())) {
            return DeletionDecision.BLOCKED;
        }
        return DeletionDecision.DELETED;
    }
}
