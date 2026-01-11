package example.app.service.types;

import lombok.Builder;
import lombok.Value;

/**
 * Domain model for an address.
 * This is the internal representation used for storage, separate from the API response model.
 */
@Value
@Builder
public class Address {
    String line1;
    String line2;
    String line3;
    String town;
    String county;
    String postcode;
}
