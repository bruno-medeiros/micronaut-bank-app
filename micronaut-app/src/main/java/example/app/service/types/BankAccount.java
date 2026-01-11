package example.app.service.types;

import example.app.model.BankAccountResponse;
import example.app.model.BankAccountResponseSortCode;
import example.app.model.BankAccountResponseAccountType;
import example.app.model.BankAccountResponseCurrency;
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

    /**
     * Convert this BankAccount domain model to BankAccountResponse API model.
     * 
     * @return A BankAccountResponse instance representing this bank account
     */
    public BankAccountResponse toBankAccountResponse() {
        BankAccountResponse response = new BankAccountResponse();
        response.setAccountNumber(this.accountNumber);
        response.setSortCode(BankAccountResponseSortCode.fromValue(this.sortCode));
        response.setName(this.name);
        response.setAccountType(BankAccountResponseAccountType.fromValue(this.accountType));
        response.setBalance(this.balance);
        response.setCurrency(BankAccountResponseCurrency.fromValue(this.currency));
        response.setCreatedTimestamp(this.createdTimestamp);
        response.setUpdatedTimestamp(this.updatedTimestamp);
        return response;
    }
}
