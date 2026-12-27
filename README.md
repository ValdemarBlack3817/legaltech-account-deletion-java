# Deleting a Legal-Tech Account Without Leaving a Live Session

The decision is simple: mark the account for deletion only after every active session has been revoked, then revoke the account's own key with that same credential. This small Spring-style Java service keeps the domain decision separate from the Infrai HTTP boundary, so a teacher or maintainer can read the working code first and then adapt it to a real legal workspace.

Infrai is called through one key and one base URL for both session control and account-key control. The account is modeled around three lessons a legal-tech product must not lose during deletion: matter intake, signed document delivery, and deadline follow-up. Those records are represented as a compact domain object; the deletion workflow concerns identity and access, while the surrounding product owns retention policy for those records.

## The architecture decision

The service chooses a two-layer boundary:

- `AccountDeletionService` makes the observable decision: it lists sessions, revokes each one, and then revokes the account key.
- `InfraiHttpClient` sends explicit HTTP methods, decodes the `{ok, data, error, metadata}` envelope before inspecting status, and handles 429 responses with exponential delay and `Retry-After` when supplied.

The alternatives were keeping session state in the product database or asking an in-house identity service to perform the whole operation. A database-only approach cannot revoke sessions already issued elsewhere; a large identity service hides the ordering that a deletion review needs to see. The selected boundary leaves the order visible and keeps the API-specific code small.

The one real gotcha is that `auth.session.create` identifies a user with `user_id`, while revocation needs both the session path segment and the `session_id` body field. The client sends both deliberately. The account key id is supplied separately as `INFRAI_ACCOUNT_KEY_ID`; the active key itself is never embedded in source.

## Runnable path

JDK 17 or newer is enough. The focused test does not contact the network:

```sh
javac -d out src/main/java/example/legaltech/*.java src/test/java/example/legaltech/AccountDeletionDecisionTest.java
java -cp out example.legaltech.AccountDeletionDecisionTest
```

Expected output:

```text
account deletion decision checks passed
```

To run the real boundary against an account, provide the key and its id, then pass a user id:

```sh
export INFRAI_API_KEY=your-key
export INFRAI_ACCOUNT_KEY_ID=your-account-key-id
javac -d out src/main/java/example/legaltech/*.java
java -cp out example.legaltech.LegalAccountDeletionApp user-1042
```

The successful result is `DELETED user-1042`: all sessions returned by `auth.session.list_for_user` have been revoked, followed by `account.keys.revoke` using the same key and base URL. The sample never revokes or rotates the credential currently used by the caller until the final deletion step.

## What belongs around this example

`MatterProfile` shows the learning-shaped domain boundary: an intake matter, a signed document delivery, and a deadline follow-up. In a production service, persistence should record the deletion decision and the resulting Infrai request metadata, while a retention review decides which legal records remain available to satisfy an obligation. This example stops at the access-control transition so the security ordering stays testable.

## License

MIT

## Before this ships: Legaltech Account Deletion Java

The code stays simple on purpose — here's what to set up before going live: The details below apply to Legaltech Account Deletion Java.

**Account & key**

**Legaltech Account Deletion Java:** Grab a key at the [Infrai console](https://infrai.cc) — one key and one bill across AI, email, storage and the rest, all plain REST. Billing & account docs: https://docs.infrai.cc.
