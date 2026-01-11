package example.app.service.types;

import example.app.model.*;

/**
 * Utility class for serialization/deserialization between domain models and API models.
 */
public class SerdeUtils {

    /**
     * Convert UserResponseAddress API model to Address domain model.
     */
    public static Address toAddress(UserResponseAddress responseAddress) {
        if (responseAddress == null) {
            return null;
        }
        return Address.builder()
                .line1(responseAddress.getLine1())
                .line2(responseAddress.getLine2())
                .line3(responseAddress.getLine3())
                .town(responseAddress.getTown())
                .county(responseAddress.getCounty())
                .postcode(responseAddress.getPostcode())
                .build();
    }

    /**
     * Convert CreateUserRequestAddress API model to Address domain model.
     */
    public static Address toAddress(CreateUserRequestAddress requestAddress) {
        if (requestAddress == null) {
            return null;
        }
        return Address.builder()
                .line1(requestAddress.getLine1())
                .line2(requestAddress.getLine2())
                .line3(requestAddress.getLine3())
                .town(requestAddress.getTown())
                .county(requestAddress.getCounty())
                .postcode(requestAddress.getPostcode())
                .build();
    }

    /**
     * Convert UpdateUserRequestAddress API model to Address domain model.
     */
    public static Address toAddress(UpdateUserRequestAddress requestAddress) {
        if (requestAddress == null) {
            return null;
        }
        return Address.builder()
                .line1(requestAddress.getLine1())
                .line2(requestAddress.getLine2())
                .line3(requestAddress.getLine3())
                .town(requestAddress.getTown())
                .county(requestAddress.getCounty())
                .postcode(requestAddress.getPostcode())
                .build();
    }

    /**
     * Convert BankUser domain model to UserResponse API model.
     */
    public static UserResponse toUserResponse(BankUser user) {
        UserResponse response = new UserResponse();
        response.setId(user.getId());
        response.setName(user.getName());
        response.setPhoneNumber(user.getPhoneNumber());
        response.setEmail(user.getEmail());
        response.setAddress(user.getAddress() != null ? toUserResponseAddress(user.getAddress()) : null);
        response.setCreatedTimestamp(user.getCreatedTimestamp());
        response.setUpdatedTimestamp(user.getUpdatedTimestamp());
        return response;
    }

    /**
     * Convert Address domain model to UserResponseAddress API model.
     */
    public static UserResponseAddress toUserResponseAddress(Address address) {
        if (address == null) {
            return null;
        }
        UserResponseAddress responseAddress = new UserResponseAddress();
        responseAddress.setLine1(address.getLine1());
        responseAddress.setLine2(address.getLine2());
        responseAddress.setLine3(address.getLine3());
        responseAddress.setTown(address.getTown());
        responseAddress.setCounty(address.getCounty());
        responseAddress.setPostcode(address.getPostcode());
        return responseAddress;
    }

    /**
     * Convert BankAccount domain model to BankAccountResponse API model.
     */
    public static BankAccountResponse toBankAccountResponse(BankAccount account) {
        BankAccountResponse response = new BankAccountResponse();
        response.setAccountNumber(account.getAccountNumber());
        response.setSortCode(BankAccountResponseSortCode.fromValue(account.getSortCode()));
        response.setName(account.getName());
        response.setAccountType(BankAccountResponseAccountType.fromValue(account.getAccountType()));
        response.setBalance(account.getBalance());
        response.setCurrency(BankAccountResponseCurrency.fromValue(account.getCurrency()));
        response.setCreatedTimestamp(account.getCreatedTimestamp());
        response.setUpdatedTimestamp(account.getUpdatedTimestamp());
        return response;
    }

    /**
     * Convert Transaction domain model to TransactionResponse API model.
     */
    public static TransactionResponse toTransactionResponse(Transaction transaction) {
        TransactionResponse response = new TransactionResponse();
        response.setId(transaction.getId());
        response.setAmount(transaction.getAmount());
        response.setCurrency(TransactionResponseCurrency.fromValue(transaction.getCurrency()));
        response.setType(TransactionResponseType.fromValue(transaction.getType()));
        response.setReference(transaction.getReference());
        response.setUserId(transaction.getUserId());
        response.setCreatedTimestamp(transaction.getCreatedTimestamp());
        return response;
    }
}
