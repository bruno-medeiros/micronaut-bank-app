package example.app.api;

import example.app.model.*;
import example.app.service.UserStorageService;
import example.app.service.UserCredentialsService;
import example.app.service.AuthenticationService;
import example.app.service.JwtTokenService;
import example.app.service.AccountStorageService;
import example.app.service.types.BankUser;
import example.app.service.types.Address;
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

    @Inject
    private AccountStorageService accountStorageService;


    /**
     * Convert UserResponseAddress API model to Address domain model.
     */
    private Address toAddress(UserResponseAddress responseAddress) {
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
    private Address toAddress(CreateUserRequestAddress requestAddress) {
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
    private Address toAddress(UpdateUserRequestAddress requestAddress) {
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
    private UserResponse toUserResponse(BankUser user) {
        UserResponse response = new UserResponse();
        response.setId(user.getId());
        response.setName(user.getName());
        response.setPhoneNumber(user.getPhoneNumber());
        response.setEmail(user.getEmail());
        response.setAddress(user.getAddress() != null ? user.getAddress().toUserResponseAddress() : null);
        response.setCreatedTimestamp(user.getCreatedTimestamp());
        response.setUpdatedTimestamp(user.getUpdatedTimestamp());
        return response;
    }

    @Override
    @Secured("isAnonymous()")
    public Mono<UserResponse> createUser(Mono<CreateUserRequest> body) {
        return body.flatMap(createUserRequest -> {
            // Check if a user with this email already exists
            BankUser existingUser = userStorageService.findByEmail(createUserRequest.getEmail());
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
            
            // Create BankUser from CreateUserRequest after validation
            BankUser user = BankUser.builder()
                    .id(userId)
                    .name(createUserRequest.getName())
                    .phoneNumber(createUserRequest.getPhoneNumber())
                    .email(createUserRequest.getEmail())
                    .address(toAddress(createUserRequest.getAddress()))
                    .createdTimestamp(now)
                    .updatedTimestamp(now)
                    .build();
            
            // Hash and store the password
            if (createUserRequest.getPassword() != null && !createUserRequest.getPassword().isEmpty()) {
                String hashedPassword = authenticationService.hashPassword(createUserRequest.getPassword());
                userCredentialsService.savePassword(userId, hashedPassword);
            }
            
            // Store in in-memory storage
            userStorageService.save(user);
            
            // Convert to response model
            return Mono.just(toUserResponse(user));
        });
    }

    @Override
    public Mono<UserResponse> fetchUserById(String userId) {
        BankUser user = userStorageService.findById(userId);
        if (user == null) {
            return Mono.error(new HttpStatusException(
                HttpStatus.NOT_FOUND,
                "User was not found"
            ));
        }
        // Convert to response model
        return Mono.just(toUserResponse(user));
    }

    @Override
    public Mono<UserResponse> updateUserById(
            String userId, 
            Mono<UpdateUserRequest> body) {
        return body.flatMap(updateRequest -> {
            // Fetch existing user
            BankUser existingUser = userStorageService.findById(userId);
            if (existingUser == null) {
                return Mono.error(new HttpStatusException(
                    HttpStatus.NOT_FOUND,
                    "User was not found"
                ));
            }
            
            // Update fields if provided - create new immutable instance
            BankUser.BankUserBuilder builder = existingUser.toBuilder();
            if (updateRequest.getName() != null) {
                builder.name(updateRequest.getName());
            }
            if (updateRequest.getPhoneNumber() != null) {
                builder.phoneNumber(updateRequest.getPhoneNumber());
            }
            if (updateRequest.getEmail() != null) {
                builder.email(updateRequest.getEmail());
            }
            
            // Replace entire address if provided
            if (updateRequest.getAddress() != null) {
                builder.address(toAddress(updateRequest.getAddress()));
            }
            
            // Update timestamp
            builder.updatedTimestamp(OffsetDateTime.now());
            
            // Create new immutable instance and save
            BankUser updatedUser = builder.build();
            userStorageService.save(updatedUser);
            
            // Convert to response model
            return Mono.just(toUserResponse(updatedUser));
        });
    }

    @Override
    public Mono<Void> deleteUserById(String userId) {
        // Check if user exists
        BankUser user = userStorageService.findById(userId);
        if (user == null) {
            return Mono.error(new HttpStatusException(
                HttpStatus.NOT_FOUND,
                "User was not found"
            ));
        }
        
        // Check if user has associated bank accounts
        if (accountStorageService.hasAccountsForUser(userId)) {
            return Mono.error(new HttpStatusException(
                HttpStatus.CONFLICT,
                "A user cannot be deleted when they are associated with a bank account"
            ));
        }
        
        // Delete user credentials
        userCredentialsService.deletePassword(userId);
        
        // Delete user from storage
        userStorageService.delete(userId);
        
        return Mono.empty();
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
            BankUser user = userStorageService.findByEmail(authRequest.getEmail());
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
