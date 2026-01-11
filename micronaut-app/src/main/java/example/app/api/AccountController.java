package example.app.api;

import example.app.model.*;
import io.micronaut.http.annotation.Controller;
import io.micronaut.http.HttpStatus;
import io.micronaut.http.exceptions.HttpStatusException;
import reactor.core.publisher.Mono;

/**
 * Implementation of the Account API.
 * This class extends the generated AbstractAccountController and provides
 * the actual business logic. Your implementation here will NOT be overwritten
 * when you regenerate code from the OpenAPI spec.
 */
@Controller
public class AccountController extends AbstractAccountController {

    @Override
    public Mono<BankAccountResponse> createAccount(CreateBankAccountRequest createBankAccountRequest) {
        // TODO: Implement your business logic here
        // Example:
        // - Validate the request
        // - Create the account in your database
        // - Return the created account
        
        return Mono.error(new HttpStatusException(
            HttpStatus.NOT_IMPLEMENTED, 
            "Not yet implemented"
        ));
    }

    @Override
    public Mono<ListBankAccountsResponse> listAccounts() {
        // TODO: Implement your business logic here
        // Example:
        // - Fetch all accounts from your database
        // - Return the list
        
        return Mono.error(new HttpStatusException(
            HttpStatus.NOT_IMPLEMENTED, 
            "Not yet implemented"
        ));
    }

    @Override
    public Mono<BankAccountResponse> fetchAccountByAccountNumber(String accountNumber) {
        // TODO: Implement your business logic here
        // Example:
        // - Fetch account by account number from your database
        // - Return the account or throw 404 if not found
        
        return Mono.error(new HttpStatusException(
            HttpStatus.NOT_IMPLEMENTED, 
            "Not yet implemented"
        ));
    }

    @Override
    public Mono<BankAccountResponse> updateAccountByAccountNumber(
            String accountNumber, 
            UpdateBankAccountRequest updateBankAccountRequest) {
        // TODO: Implement your business logic here
        // Example:
        // - Update the account in your database
        // - Return the updated account
        
        return Mono.error(new HttpStatusException(
            HttpStatus.NOT_IMPLEMENTED, 
            "Not yet implemented"
        ));
    }

    @Override
    public Mono<Void> deleteAccountByAccountNumber(String accountNumber) {
        // TODO: Implement your business logic here
        // Example:
        // - Delete the account from your database
        // - Return void on success
        
        return Mono.error(new HttpStatusException(
            HttpStatus.NOT_IMPLEMENTED, 
            "Not yet implemented"
        ));
    }
}
