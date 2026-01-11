package example.app.service.types;

import java.time.OffsetDateTime;
import lombok.Builder;
import lombok.Value;

/**
 * Domain model for a transaction.
 * This is the internal representation used for storage, separate from the API response model.
 */
@Value
@Builder(toBuilder = true)
public class Transaction {
    String id; // Format: tan-[A-Za-z0-9]+
    String accountNumber;
    double amount;
    String currency; // "GBP"
    String type; // "deposit" or "withdrawal"
    String reference; // Optional
    String userId;
    OffsetDateTime createdTimestamp;
}
