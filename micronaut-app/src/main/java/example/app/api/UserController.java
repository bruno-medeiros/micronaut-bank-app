package example.app.api;

import example.app.model.*;
import example.app.service.UserStorageService;
import example.app.service.UserCredentialsService;
import example.app.service.AuthenticationService;
import example.app.service.JwtTokenService;
import io.micronaut.http.annotation.Controller;
import io.micronaut.http.HttpStatus;
import io.micronaut.http.exceptions.HttpStatusException;
import io.micronaut.security.annotation.Secured;
import reactor.core.publisher.Mono;
import jakarta.inject.Inject;
import java.time.OffsetDateTime;
import java.util.UUID;

/**
 * Implementation of the User API.
 * This class implements the generated UserApi interface and provides
 * the actual business logic. Your implementation here will NOT be overwritten
 * when you regenerate code from the OpenAPI spec.
 */
@Controller
public class UserController implements UserApi {

    @Inject
    private UserStorageService userStorageService;

    @Inject
    private UserCredentialsService userCredentialsService;

    @Inject
    private AuthenticationService authenticationService;

    @Inject
    private JwtTokenService jwtTokenService;

    @Override
    @Secured("isAnonymous()")
    public Mono<UserResponse> createUser(Mono<CreateUserRequest> body) {
        return body.flatMap(createUserRequest -> {
            // Check if a user with this email already exists
            UserResponse existingUser = userStorageService.findByEmail(createUserRequest.getEmail());
            if (existingUser != null) {
                return Mono.error(new HttpStatusException(
                    HttpStatus.BAD_REQUEST,
                    "A user with this email already exists"
                ));
            }
            
            // Generate a unique user ID following the pattern usr-[A-Za-z0-9]+
            String userId = "usr-" + UUID.randomUUID().toString().replace("-", "");
            
            // Get current timestamp
            OffsetDateTime now = OffsetDateTime.now();
            
            // Create UserResponse from CreateUserRequest
            UserResponse userResponse = new UserResponse();
            userResponse.setId(userId);
            userResponse.setName(createUserRequest.getName());
            userResponse.setPhoneNumber(createUserRequest.getPhoneNumber());
            userResponse.setEmail(createUserRequest.getEmail());
            userResponse.setCreatedTimestamp(now);
            userResponse.setUpdatedTimestamp(now);
            
            // Convert address from CreateUserRequestAddress to UserResponseAddress
            if (createUserRequest.getAddress() != null) {
                UserResponseAddress address = new UserResponseAddress();
                address.setLine1(createUserRequest.getAddress().getLine1());
                address.setLine2(createUserRequest.getAddress().getLine2());
                address.setLine3(createUserRequest.getAddress().getLine3());
                address.setTown(createUserRequest.getAddress().getTown());
                address.setCounty(createUserRequest.getAddress().getCounty());
                address.setPostcode(createUserRequest.getAddress().getPostcode());
                userResponse.setAddress(address);
            }
            
            // Hash and store the password
            if (createUserRequest.getPassword() != null && !createUserRequest.getPassword().isEmpty()) {
                String hashedPassword = authenticationService.hashPassword(createUserRequest.getPassword());
                userCredentialsService.savePassword(userId, hashedPassword);
            }
            
            // Store in in-memory storage
            userStorageService.save(userResponse);
            
            // Return the created user
            return Mono.just(userResponse);
        });
    }

    @Override
    public Mono<UserResponse> fetchUserById(String userId) {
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
    public Mono<UserResponse> updateUserById(
            String userId, 
            Mono<UpdateUserRequest> body) {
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
    public Mono<Void> deleteUserById(String userId) {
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

    @Override
    @Secured("isAnonymous()")
    public Mono<AuthenticationResponse> authenticateUser(Mono<AuthenticationRequest> body) {
        return body.flatMap(authRequest -> {
            // Validate request
            if (authRequest.getEmail() == null || authRequest.getEmail().isEmpty()) {
                return Mono.error(new HttpStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Email is required"
                ));
            }
            if (authRequest.getPassword() == null || authRequest.getPassword().isEmpty()) {
                return Mono.error(new HttpStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Password is required"
                ));
            }

            // Find user by email
            UserResponse user = userStorageService.findByEmail(authRequest.getEmail());
            if (user == null) {
                return Mono.error(new HttpStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid credentials"
                ));
            }

            // Get stored hashed password
            String hashedPassword = userCredentialsService.getHashedPassword(user.getId());
            if (hashedPassword == null) {
                return Mono.error(new HttpStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid credentials"
                ));
            }

            // Verify password
            if (!authenticationService.verifyPassword(authRequest.getPassword(), hashedPassword)) {
                return Mono.error(new HttpStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid credentials"
                ));
            }

            // Generate JWT token
            String accessToken = jwtTokenService.generateToken(user.getId(), user.getEmail());
            int expiresIn = jwtTokenService.getExpirationInSeconds();

            // Create response
            AuthenticationResponse response = new AuthenticationResponse();
            response.setAccessToken(accessToken);
            response.setTokenType(AuthenticationResponseTokenType.BEARER);
            response.setExpiresIn(expiresIn);

            return Mono.just(response);
        });
    }
}
