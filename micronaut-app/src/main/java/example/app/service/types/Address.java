package example.app.service.types;

import example.app.model.UserResponseAddress;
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

    /**
     * Convert this Address domain model to UserResponseAddress API model.
     * 
     * @return A UserResponseAddress instance representing this address
     */
    public UserResponseAddress toUserResponseAddress() {
        UserResponseAddress responseAddress = new UserResponseAddress();
        responseAddress.setLine1(this.line1);
        responseAddress.setLine2(this.line2);
        responseAddress.setLine3(this.line3);
        responseAddress.setTown(this.town);
        responseAddress.setCounty(this.county);
        responseAddress.setPostcode(this.postcode);
        return responseAddress;
    }
}
