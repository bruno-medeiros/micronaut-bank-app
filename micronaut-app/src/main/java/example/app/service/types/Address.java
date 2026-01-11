package example.app.service.types;

import example.app.model.UserResponseAddress;

/**
 * Domain model for an address.
 * This is the internal representation used for storage, separate from the API response model.
 */
public class Address {
    private String line1;
    private String line2;
    private String line3;
    private String town;
    private String county;
    private String postcode;

    public Address() {
    }

    public Address(String line1, String line2, String line3, String town, String county, String postcode) {
        this.line1 = line1;
        this.line2 = line2;
        this.line3 = line3;
        this.town = town;
        this.county = county;
        this.postcode = postcode;
    }

    public String getLine1() {
        return line1;
    }

    public void setLine1(String line1) {
        this.line1 = line1;
    }

    public String getLine2() {
        return line2;
    }

    public void setLine2(String line2) {
        this.line2 = line2;
    }

    public String getLine3() {
        return line3;
    }

    public void setLine3(String line3) {
        this.line3 = line3;
    }

    public String getTown() {
        return town;
    }

    public void setTown(String town) {
        this.town = town;
    }

    public String getCounty() {
        return county;
    }

    public void setCounty(String county) {
        this.county = county;
    }

    public String getPostcode() {
        return postcode;
    }

    public void setPostcode(String postcode) {
        this.postcode = postcode;
    }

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
