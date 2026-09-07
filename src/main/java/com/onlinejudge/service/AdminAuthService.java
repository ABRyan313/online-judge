package com.onlinejudge.service;

import com.onlinejudge.dto.auth.AuthResponse;
import com.onlinejudge.dto.auth.LoginRequest;
import com.onlinejudge.exception.InvalidCredentialsException;
import com.onlinejudge.security.JwtTokenService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Service;

/**
 * Service responsible for authenticating administrative users and
 * generating JWT tokens for successfully authenticated administrators.
 */

@Service
@RequiredArgsConstructor
public class AdminAuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtTokenService jwtTokenService;

    public AuthResponse login(LoginRequest request) {

        try {
            Authentication authentication =
                    authenticationManager.authenticate(
                            new UsernamePasswordAuthenticationToken(
                                    request.identifier().toLowerCase().trim(),
                                    request.password()
                            )
                    );

            boolean isAdmin = authentication.getAuthorities()
                    .stream()
                    .map(GrantedAuthority::getAuthority)
                    .anyMatch("ROLE_ADMIN"::equals);

            if (!isAdmin) {
                throw new InvalidCredentialsException();
            }

            String jwtToken = jwtTokenService.generateToken(authentication);
            Long expiresAt = jwtTokenService.extractExpirationTime(jwtToken);

            return new AuthResponse(
                    jwtToken,
                    authentication.getName(),
                    expiresAt
            );

        } catch (BadCredentialsException ex) {
            throw new InvalidCredentialsException();
        }
    }
}
