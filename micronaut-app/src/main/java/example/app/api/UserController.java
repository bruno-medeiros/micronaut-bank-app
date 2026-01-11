package example.app.api;

import example.app.model.*;
import example.app.service.UserStorageService;
import example.app.service.UserCredentialsService;
import example.app.service.AuthenticationService;
import example.app.service.JwtTokenService;
import example.app.service.AccountStorageService;
import example.app.service.types.BankUser;
import example.app.service.types.SerdeUtils;
import io.micronaut.http.annotation.Controller;
import io.micronaut.http.HttpStatus;
import io.micronaut.http.exceptions.HttpStatusException;
import io.micronaut.security.annotation.Secured;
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

    @Override
    @Secured("isAnonymous()")
    public UserResponse createUser(CreateUserRequest body) {
        // Check if a user with this email already exists
        BankUser existingUser = userStorageService.findByEmail(body.getEmail());
        if (existingUser != null) {
            throw new HttpStatusException(
                HttpStatus.BAD_REQUEST,
                "A user with this email already exists"
            );
        }
        
        // Generate a unique user ID following the pattern usr-[A-Za-z0-9]+
        String userId = "usr-" + UUID.randomUUID().toString().replace("-", "");
        
        // Get current timestamp
        OffsetDateTime now = OffsetDateTime.now();
        
        // Create BankUser from CreateUserRequest after validation
        BankUser user = BankUser.builder()
                .id(userId)
                .name(body.getName())
                .phoneNumber(body.getPhoneNumber())
                .email(body.getEmail())
                .address(SerdeUtils.toAddress(body.getAddress()))
                .createdTimestamp(now)
                .updatedTimestamp(now)
                .build();
        
        // Hash and store the password
        if (body.getPassword() != null && !body.getPassword().isEmpty()) {
            String hashedPassword = authenticationService.hashPassword(body.getPassword());
            userCredentialsService.savePassword(userId, hashedPassword);
        }
        
        // Store in in-memory storage
        userStorageService.save(user);
        
        // Convert to response model
        return SerdeUtils.toUserResponse(user);
    }

    @Override
    public UserResponse fetchUserById(String userId) {
        BankUser user = userStorageService.findById(userId);
        if (user == null) {
            throw new HttpStatusException(
                HttpStatus.NOT_FOUND,
                "User was not found"
            );
        }
        // Convert to response model
        return SerdeUtils.toUserResponse(user);
    }

    @Override
    public UserResponse updateUserById(
            String userId, 
            UpdateUserRequest body) {
        // Fetch existing user
        BankUser existingUser = userStorageService.findById(userId);
        if (existingUser == null) {
            throw new HttpStatusException(
                HttpStatus.NOT_FOUND,
                "User was not found"
            );
        }
        
        // Update fields if provided - create new immutable instance
        BankUser.BankUserBuilder builder = existingUser.toBuilder();
        if (body.getName() != null) {
            builder.name(body.getName());
        }
        if (body.getPhoneNumber() != null) {
            builder.phoneNumber(body.getPhoneNumber());
        }
        if (body.getEmail() != null) {
            builder.email(body.getEmail());
        }
        
        // Replace entire address if provided
        if (body.getAddress() != null) {
            builder.address(SerdeUtils.toAddress(body.getAddress()));
        }
        
        // Update timestamp
        builder.updatedTimestamp(OffsetDateTime.now());
        
        // Create new immutable instance and save
        BankUser updatedUser = builder.build();
        userStorageService.save(updatedUser);
        
        // Convert to response model
        return SerdeUtils.toUserResponse(updatedUser);
    }

    @Override
    public void deleteUserById(String userId) {
        // Check if user exists
        BankUser user = userStorageService.findById(userId);
        if (user == null) {
            throw new HttpStatusException(
                HttpStatus.NOT_FOUND,
                "User was not found"
            );
        }
        
        // Check if user has associated bank accounts
        if (accountStorageService.hasAccountsForUser(userId)) {
            throw new HttpStatusException(
                HttpStatus.CONFLICT,
                "A user cannot be deleted when they are associated with a bank account"
            );
        }
        
        // Delete user credentials
        userCredentialsService.deletePassword(userId);
        
        // Delete user from storage
        userStorageService.delete(userId);
    }

    @Override
    @Secured("isAnonymous()")
    public AuthenticationResponse authenticateUser(AuthenticationRequest body) {
        // Validate request
        if (body.getEmail() == null || body.getEmail().isEmpty()) {
            throw new HttpStatusException(
                HttpStatus.BAD_REQUEST,
                "Email is required"
            );
        }
        if (body.getPassword() == null || body.getPassword().isEmpty()) {
            throw new HttpStatusException(
                HttpStatus.BAD_REQUEST,
                "Password is required"
            );
        }

        // Find user by email
        BankUser user = userStorageService.findByEmail(body.getEmail());
        if (user == null) {
            throw new HttpStatusException(
                HttpStatus.UNAUTHORIZED,
                "Invalid credentials"
            );
        }

        // Get stored hashed password
        String hashedPassword = userCredentialsService.getHashedPassword(user.getId());
        if (hashedPassword == null) {
            throw new HttpStatusException(
                HttpStatus.UNAUTHORIZED,
                "Invalid credentials"
            );
        }

        // Verify password
        if (!authenticationService.verifyPassword(body.getPassword(), hashedPassword)) {
            throw new HttpStatusException(
                HttpStatus.UNAUTHORIZED,
                "Invalid credentials"
            );
        }

        // Generate JWT token
        String accessToken = jwtTokenService.generateToken(user.getId(), user.getEmail());
        int expiresIn = jwtTokenService.getExpirationInSeconds();

        // Create response
        AuthenticationResponse response = new AuthenticationResponse();
        response.setAccessToken(accessToken);
        response.setTokenType(AuthenticationResponseTokenType.BEARER);
        response.setExpiresIn(expiresIn);

        return response;
    }
}
