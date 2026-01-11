package example.app.api;

import example.app.model.*;
import io.micronaut.http.annotation.Controller;
import io.micronaut.http.HttpStatus;
import io.micronaut.http.exceptions.HttpStatusException;
import reactor.core.publisher.Mono;

/**
 * Implementation of the User API.
 * This class extends the generated AbstractUserController and provides
 * the actual business logic. Your implementation here will NOT be overwritten
 * when you regenerate code from the OpenAPI spec.
 */
@Controller
public class UserController extends AbstractUserController {

    @Override
    public Mono<UserResponse> createUser(CreateUserRequest createUserRequest) {
        // TODO: Implement your business logic here
        // Example:
        // - Validate the request
        // - Create the user in your database
        // - Return the created user
        
        return Mono.error(new HttpStatusException(
            HttpStatus.NOT_IMPLEMENTED, 
            "Not yet implemented"
        ));
    }

    @Override
    public Mono<UserResponse> fetchUserByID(String userId) {
        // TODO: Implement your business logic here
        // Example:
        // - Fetch user by ID from your database
        // - Return the user or throw 404 if not found
        
        return Mono.error(new HttpStatusException(
            HttpStatus.NOT_IMPLEMENTED, 
            "Not yet implemented"
        ));
    }

    @Override
    public Mono<UserResponse> updateUserByID(
            String userId, 
            UpdateUserRequest updateUserRequest) {
        // TODO: Implement your business logic here
        // Example:
        // - Update the user in your database
        // - Return the updated user
        
        return Mono.error(new HttpStatusException(
            HttpStatus.NOT_IMPLEMENTED, 
            "Not yet implemented"
        ));
    }

    @Override
    public Mono<Void> deleteUserByID(String userId) {
        // TODO: Implement your business logic here
        // Example:
        // - Check if user has associated bank accounts (should return 409 if they do)
        // - Delete the user from your database
        // - Return void on success
        
        return Mono.error(new HttpStatusException(
            HttpStatus.NOT_IMPLEMENTED, 
            "Not yet implemented"
        ));
    }
}
