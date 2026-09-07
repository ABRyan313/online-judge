package com.onlinejudge.service;

import com.onlinejudge.dto.auth.AuthResponse;
import com.onlinejudge.dto.auth.LoginRequest;
import com.onlinejudge.dto.auth.RegisterRequest;
import com.onlinejudge.exception.InvalidCredentialsException;
import com.onlinejudge.exception.OAuthLoginRequiredException;
import com.onlinejudge.exception.UserAlreadyExistsException;
import com.onlinejudge.model.UserEntity;
import com.onlinejudge.repository.UserRepository;
import com.onlinejudge.security.AuthUser;
import com.onlinejudge.security.JwtTokenService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import static com.onlinejudge.security.Role.ROLE_USER;

/**
 * Service responsible for user registration and authentication using
 * local credentials, and for generating JWT-based authentication responses.
 */

@Service
@RequiredArgsConstructor
public class UserAuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenService jwtTokenService;

    /**
     * Registers a new local user account and generates an authentication
     * response for the newly registered user.
     *
     * @param request the registration details containing the user's email,
     *                username, and password
     * @return an authentication response containing a JWT token and its
     *         expiration time
     * @throws UserAlreadyExistsException if the email is already in use
     *                                    or the username is already taken
     */
    public AuthResponse register(RegisterRequest request){

        String email = request.email().toLowerCase().trim();
        String username = request.username().toLowerCase().trim();

        if (userRepository.existsByEmail(email)) {
            throw new UserAlreadyExistsException("Email already in use");
        }

        if (userRepository.existsByUsername(username)) {
            throw new UserAlreadyExistsException("Username already taken");
        }

        UserEntity user = new UserEntity();
        user.setEmail(email);
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setProvider("local");
        user.setRole(ROLE_USER);

        userRepository.save(user);

        AuthUser authUser = new AuthUser(user);

        Authentication authentication =
                new UsernamePasswordAuthenticationToken(
                        authUser,
                        null,
                        authUser.getAuthorities()
                );

        return buildAuthResponse(authentication);
    }

    /**
     * Authenticates a user using their email address or username and
     * generates a JWT-based authentication response.
     *
     * @param request the login details containing the user's identifier
     *                and password
     * @return an authentication response containing a JWT token and its
     *         expiration time
     * @throws InvalidCredentialsException if the user does not exist or
     *                                    the provided credentials are invalid
     * @throws OAuthLoginRequiredException if the account was registered
     *                                     through an OAuth2 provider
     */
    public AuthResponse login(LoginRequest request) {

        String identifier = request.identifier().toLowerCase().trim();

        UserEntity user = userRepository
                .findByEmailOrUsername(identifier, identifier)
                .orElseThrow(InvalidCredentialsException::new);

        if (!"local".equals(user.getProvider())) {
            throw new OAuthLoginRequiredException();
        }

        try {

            Authentication authentication =
                    authenticationManager.authenticate(
                            new UsernamePasswordAuthenticationToken(
                                    identifier,
                                    request.password()
                            )
                    );

            return buildAuthResponse(authentication);

        } catch (BadCredentialsException ex) {
            throw new InvalidCredentialsException();
        }
    }

    /**
     * Generates a JWT token for an authenticated user and builds the
     * corresponding authentication response.
     *
     * @param authentication the authenticated user's authentication details
     * @return an authentication response containing the JWT token,
     *         authenticated username, and token expiration time
     */
    private AuthResponse buildAuthResponse(Authentication authentication) {
        String jwtToken = jwtTokenService.generateToken(authentication);
        Long expiresAt = jwtTokenService.extractExpirationTime(jwtToken);

        return new AuthResponse(
                jwtToken,
                authentication.getName(),
                expiresAt
        );
    }
}
