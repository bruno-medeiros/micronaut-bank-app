package example.app.service.types;

import example.app.model.BankAccountResponse;
import example.app.model.BankAccountResponseSortCode;
import example.app.model.BankAccountResponseAccountType;
import example.app.model.BankAccountResponseCurrency;
import java.time.OffsetDateTime;

/**
 * Domain model for a bank account.
 * This is the internal representation used for storage, separate from the API response model.
 */
public class BankAccount {
    private String accountNumber;
    private String sortCode;
    private String name;
    private String accountType; // "personal"
    private double balance;
    private String currency; // "GBP"
    private String userId;
    private OffsetDateTime createdTimestamp;
    private OffsetDateTime updatedTimestamp;

    public BankAccount() {
    }

    public BankAccount(String accountNumber, String sortCode, String name, String accountType,
                      double balance, String currency, String userId, OffsetDateTime createdTimestamp, OffsetDateTime updatedTimestamp) {
        this.accountNumber = accountNumber;
        this.sortCode = sortCode;
        this.name = name;
        this.accountType = accountType;
        this.balance = balance;
        this.currency = currency;
        this.userId = userId;
        this.createdTimestamp = createdTimestamp;
        this.updatedTimestamp = updatedTimestamp;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public void setAccountNumber(String accountNumber) {
        this.accountNumber = accountNumber;
    }

    public String getSortCode() {
        return sortCode;
    }

    public void setSortCode(String sortCode) {
        this.sortCode = sortCode;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getAccountType() {
        return accountType;
    }

    public void setAccountType(String accountType) {
        this.accountType = accountType;
    }

    public double getBalance() {
        return balance;
    }

    public void setBalance(double balance) {
        this.balance = balance;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public OffsetDateTime getCreatedTimestamp() {
        return createdTimestamp;
    }

    public void setCreatedTimestamp(OffsetDateTime createdTimestamp) {
        this.createdTimestamp = createdTimestamp;
    }

    public OffsetDateTime getUpdatedTimestamp() {
        return updatedTimestamp;
    }

    public void setUpdatedTimestamp(OffsetDateTime updatedTimestamp) {
        this.updatedTimestamp = updatedTimestamp;
    }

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
