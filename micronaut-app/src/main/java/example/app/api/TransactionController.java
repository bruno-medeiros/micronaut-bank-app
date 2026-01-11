package example.app.api;

import example.app.model.*;
import io.micronaut.http.annotation.Controller;
import io.micronaut.http.HttpStatus;
import io.micronaut.http.exceptions.HttpStatusException;

/**
 * Implementation of the Transaction API.
 * This class implements the generated TransactionApi interface and provides
 * the actual business logic. Your implementation here will NOT be overwritten
 * when you regenerate code from the OpenAPI spec.
 */
@Controller
public class TransactionController implements TransactionApi {

    @Override
    public TransactionResponse createTransaction(
            String accountNumber, 
            CreateTransactionRequest body) {
        // TODO: Implement your business logic here
        // Example:
        // - Validate the transaction
        // - Check account balance for withdrawals
        // - Create the transaction in your database
        // - Update account balance
        // - Return the created transaction
        
        throw new HttpStatusException(
            HttpStatus.NOT_IMPLEMENTED, 
            "Not yet implemented"
        );
    }

    @Override
    public ListTransactionsResponse listAccountTransaction(String accountNumber) {
        // TODO: Implement your business logic here
        // Example:
        // - Fetch all transactions for the account from your database
        // - Return the list
        
        throw new HttpStatusException(
            HttpStatus.NOT_IMPLEMENTED, 
            "Not yet implemented"
        );
    }

    @Override
    public TransactionResponse fetchAccountTransactionById(
            String accountNumber, 
            String transactionId) {
        // TODO: Implement your business logic here
        // Example:
        // - Fetch transaction by ID from your database
        // - Return the transaction or throw 404 if not found
        
        throw new HttpStatusException(
            HttpStatus.NOT_IMPLEMENTED, 
            "Not yet implemented"
        );
    }
}
