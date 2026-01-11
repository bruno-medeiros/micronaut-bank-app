package example.app.service.types;

import java.time.OffsetDateTime;
import lombok.Builder;
import lombok.Value;

/**
 * Domain model for a bank account.
 * This is the internal representation used for storage, separate from the API response model.
 */
@Value
@Builder(toBuilder = true)
public class BankAccount {
    String accountNumber;
    String sortCode;
    String name;
    String accountType; // "personal"
    double balance;
    String currency; // "GBP"
    String userId;
    OffsetDateTime createdTimestamp;
    OffsetDateTime updatedTimestamp;
}
