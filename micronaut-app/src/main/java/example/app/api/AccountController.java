package example.app.api;

import example.app.model.*;
import example.app.service.AccountStorageService;
import example.app.service.types.BankAccount;
import io.micronaut.http.annotation.Controller;
import io.micronaut.http.HttpStatus;
import io.micronaut.http.exceptions.HttpStatusException;
import io.micronaut.security.utils.SecurityService;
import reactor.core.publisher.Mono;
import jakarta.inject.Inject;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Random;

/**
 * Implementation of the Account API.
 * This class implements the generated AccountApi interface and provides
 * the actual business logic. Your implementation here will NOT be overwritten
 * when you regenerate code from the OpenAPI spec.
 */
@Controller
public class AccountController implements AccountApi {

    @Inject
    private AccountStorageService accountStorageService;

    @Inject
    private SecurityService securityService;

    private static final Random random = new Random();

    private String getCurrentUserId() {
        return securityService.getAuthentication()
            .map(auth -> {
                Object userId = auth.getAttributes().get("userId");
                if (userId == null) {
                    userId = auth.getAttributes().get("sub");
                }
                return userId != null ? userId.toString() : null;
            })
            .orElseThrow(() -> new HttpStatusException(
                HttpStatus.UNAUTHORIZED,
                "User not authenticated"
            ));
    }

    // FIXME: proper id generation (atomic id?)
    private String generateAccountNumber() {
        // Generate account number following pattern ^01\d{6}$
        // Format: 01 followed by 6 digits
        int randomDigits = 100000 + random.nextInt(900000); // 100000 to 999999
        return "01" + String.format("%06d", randomDigits);
    }

    /**
     * Convert BankAccount domain model to BankAccountResponse API model.
     */
    private BankAccountResponse toBankAccountResponse(BankAccount account) {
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

    @Override
    public Mono<BankAccountResponse> createAccount(Mono<CreateBankAccountRequest> body) {
        return body.flatMap(createRequest -> {
            // Get current user ID from JWT token
            String userId = getCurrentUserId();

            // Validate request
            if (createRequest.getName() == null || createRequest.getName().isEmpty()) {
                return Mono.error(new HttpStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Account name is required"
                ));
            }
            if (createRequest.getAccountType() == null) {
                return Mono.error(new HttpStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Account type is required"
                ));
            }

            // Generate unique account number
            String accountNumber;
            int attempts = 0;
            do {
                accountNumber = generateAccountNumber();
                attempts++;
                if (attempts > 100) {
                    return Mono.error(new HttpStatusException(
                        HttpStatus.INTERNAL_SERVER_ERROR,
                        "Failed to generate unique account number"
                    ));
                }
            } while (accountStorageService.exists(accountNumber));

            // Get current timestamp
            OffsetDateTime now = OffsetDateTime.now();

            // Create BankAccount from CreateBankAccountRequest after validation
            BankAccount account = new BankAccount();
            account.setAccountNumber(accountNumber);
            account.setSortCode("10-10-10");
            account.setName(createRequest.getName());
            account.setAccountType(createRequest.getAccountType().getValue());
            account.setBalance(0.00);
            account.setCurrency("GBP");
            account.setUserId(userId);
            account.setCreatedTimestamp(now);
            account.setUpdatedTimestamp(now);

            // Save account
            accountStorageService.save(account);

            // Convert to response model
            return Mono.just(toBankAccountResponse(account));
        });
    }

    @Override
    public Mono<ListBankAccountsResponse> listAccounts() {
        // Get current user ID from JWT token
        String userId = getCurrentUserId();

        // Fetch all accounts for the user
        List<BankAccount> userAccounts = accountStorageService.findByUserId(userId);

        // Convert to response models and create response
        BankAccountResponse[] accountResponses = userAccounts.stream()
            .map(this::toBankAccountResponse)
            .toArray(BankAccountResponse[]::new);
        
        ListBankAccountsResponse response = new ListBankAccountsResponse();
        response.setAccounts(accountResponses);

        return Mono.just(response);
    }

    @Override
    public Mono<BankAccountResponse> fetchAccountByAccountNumber(String accountNumber) {
        // Get current user ID from JWT token
        String userId = getCurrentUserId();

        // Fetch account
        BankAccount account = accountStorageService.findByAccountNumber(accountNumber);
        if (account == null) {
            return Mono.error(new HttpStatusException(
                HttpStatus.NOT_FOUND,
                "Bank account was not found"
            ));
        }

        // Verify account belongs to the user
        List<BankAccount> userAccounts = accountStorageService.findByUserId(userId);
        boolean belongsToUser = userAccounts.stream()
            .anyMatch(acc -> acc.getAccountNumber().equals(accountNumber));
        
        if (!belongsToUser) {
            return Mono.error(new HttpStatusException(
                HttpStatus.FORBIDDEN,
                "The user is not allowed to access the bank account details"
            ));
        }

        // Convert to response model
        return Mono.just(toBankAccountResponse(account));
    }

    @Override
    public Mono<BankAccountResponse> updateAccountByAccountNumber(
            String accountNumber, 
            Mono<UpdateBankAccountRequest> body) {
        return body.flatMap(updateRequest -> {
            // Get current user ID from JWT token
            String userId = getCurrentUserId();

            // Fetch existing account
            BankAccount existingAccount = accountStorageService.findByAccountNumber(accountNumber);
            if (existingAccount == null) {
                return Mono.error(new HttpStatusException(
                    HttpStatus.NOT_FOUND,
                    "Bank account was not found"
                ));
            }

            // Verify account belongs to the user
            List<BankAccount> userAccounts = accountStorageService.findByUserId(userId);
            boolean belongsToUser = userAccounts.stream()
                .anyMatch(acc -> acc.getAccountNumber().equals(accountNumber));
            
            if (!belongsToUser) {
                return Mono.error(new HttpStatusException(
                    HttpStatus.FORBIDDEN,
                    "The user is not allowed to update the bank account details"
                ));
            }

            // Update fields if provided
            if (updateRequest.getName() != null) {
                existingAccount.setName(updateRequest.getName());
            }
            if (updateRequest.getAccountType() != null) {
                existingAccount.setAccountType(updateRequest.getAccountType().getValue());
            }

            // Update timestamp
            existingAccount.setUpdatedTimestamp(OffsetDateTime.now());

            // Save updated account
            accountStorageService.save(existingAccount);

            // Convert to response model
            return Mono.just(toBankAccountResponse(existingAccount));
        });
    }

    @Override
    public Mono<Void> deleteAccountByAccountNumber(String accountNumber) {
        // Get current user ID from JWT token
        String userId = getCurrentUserId();

        // Fetch account
        BankAccount account = accountStorageService.findByAccountNumber(accountNumber);
        if (account == null) {
            return Mono.error(new HttpStatusException(
                HttpStatus.NOT_FOUND,
                "Bank account was not found"
            ));
        }

        // Verify account belongs to the user
        List<BankAccount> userAccounts = accountStorageService.findByUserId(userId);
        boolean belongsToUser = userAccounts.stream()
            .anyMatch(acc -> acc.getAccountNumber().equals(accountNumber));
        
        if (!belongsToUser) {
            return Mono.error(new HttpStatusException(
                HttpStatus.FORBIDDEN,
                "The user is not allowed to delete the bank account details"
            ));
        }

        // Delete account
        accountStorageService.delete(accountNumber);

        return Mono.empty();
    }
}
