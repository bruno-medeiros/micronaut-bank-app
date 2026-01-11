package example.app.service.types;

import java.time.OffsetDateTime;
import lombok.Builder;
import lombok.Value;

/**
 * Domain model for a user.
 * This is the internal representation used for storage, separate from the API response model.
 */
@Value
@Builder(toBuilder = true)
public class BankUser {
    String id;
    String name;
    Address address;
    String phoneNumber;
    String email;
    OffsetDateTime createdTimestamp;
    OffsetDateTime updatedTimestamp;
}
