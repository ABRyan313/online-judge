package com.onlinejudge.config.security;

import com.onlinejudge.security.JwtTokenService;
import com.onlinejudge.service.CustomOAuth2UserService;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Configures application security for public pages, OAuth2 authentication,
 * and protected REST API endpoints.
 *
 * <p>The application uses JWT-based authentication for API requests.
 * Public pages and authentication endpoints are accessible without
 * authentication, while administrative API endpoints require the
 * {@code ROLE_ADMIN} authority and submission endpoints require an
 * authenticated user.</p>
 *
 * <p>OAuth2 authentication is supported through the configured
 * {@link CustomOAuth2UserService}, with a JWT generated after successful
 * OAuth2 authentication.</p>
 */

@EnableWebSecurity
@RequiredArgsConstructor
@Configuration
public class SecurityConfig {

    private final JwtTokenService jwtTokenService;
    private final CustomOAuth2UserService oAuth2UserService;

    /**
     * Configures the security filter chain for publicly accessible pages
     * and static resources.
     *
     * @param http the HTTP security configuration
     * @return the configured public security filter chain
     * @throws Exception if the security configuration cannot be built
     */
    @Bean @Order(1)
    public SecurityFilterChain publicSecurity(HttpSecurity http) throws Exception {
        http
                .securityMatcher(
                        "/",
                        "/index",
                        "/auth",
                        "/admin",
                        "/admin-dashboard",
                        "/css/**",
                        "/js/**"
                )
                .authorizeHttpRequests(auth -> auth.anyRequest().permitAll())
                .csrf(csrf -> csrf.disable());

        return http.build();
    }

    /**
     * Configures OAuth2 login endpoints and generates a JWT after
     * successful OAuth2 authentication.
     *
     * @param http the HTTP security configuration
     * @return the configured OAuth2 security filter chain
     * @throws Exception if the security configuration cannot be built
     */
    @Bean @Order(2)
    public SecurityFilterChain oauth2Security(HttpSecurity http) throws Exception {
        http
                .securityMatcher("/oauth2/**", "/login/oauth2/**")

                .authorizeHttpRequests(auth -> auth.anyRequest().permitAll())

                .oauth2Login(oauth2 -> oauth2
                        .userInfoEndpoint(userInfo -> userInfo.userService(oAuth2UserService))
                        .successHandler((request, response, authentication) -> {
                            String token = jwtTokenService.generateToken(authentication);
                            response.sendRedirect("/index.html?token=" + token);
                        })
                )
                .csrf(csrf -> csrf.disable());

        return http.build();
    }

    /**
     * Configures security for REST API endpoints using stateless JWT
     * authentication and role-based authorization.
     *
     * <p>Authentication endpoints and problem retrieval endpoints are
     * publicly accessible. Administrative endpoints require
     * {@code ROLE_ADMIN}, while submission endpoints require an
     * authenticated user.</p>
     *
     * @param http the HTTP security configuration
     * @return the configured API security filter chain
     * @throws Exception if the security configuration cannot be built
     */
    @Bean @Order(3)
    public SecurityFilterChain apiSecurity(HttpSecurity http) throws Exception {
        http
                .securityMatcher("/api/**")

                .csrf(AbstractHttpConfigurer::disable)

                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/auth/**").permitAll()
                        .requestMatchers("/api/admin/auth/login").permitAll()
                        .requestMatchers("/api/problems/**").permitAll()
                        .requestMatchers("/api/admin/**").hasRole("ADMIN")
                        .requestMatchers("/api/submissions/**").authenticated()
                        .anyRequest().authenticated()
                )

                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint((req, res, ex2) -> {
                            res.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                        })
                )

                .oauth2ResourceServer(oauth2 ->
                        oauth2.jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter()))
                );

        return http.build();
    }


    /**
     * Configures the JWT authority converter to extract roles from the
     * {@code scope} claim without adding an authority prefix.
     *
     * @return the configured JWT authentication converter
     */
    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter() {

        JwtGrantedAuthoritiesConverter converter = new JwtGrantedAuthoritiesConverter();
        converter.setAuthoritiesClaimName("scope");
        converter.setAuthorityPrefix("");

        JwtAuthenticationConverter jwtConverter = new JwtAuthenticationConverter();
        jwtConverter.setJwtGrantedAuthoritiesConverter(converter);

        return jwtConverter;
    }

    /**
     * Creates the password encoder used to securely hash user passwords.
     *
     * @return a BCrypt password encoder configured with a strength of 10
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(10);
    }

    // =========================
    // ADMIN AUTH MANAGER
    // =========================

    /**
     * Creates the authentication manager used to authenticate users
     * against the application's {@link UserDetailsService}.
     *
     * @param authUserDetailsService the service used to load user details
     * @param passwordEncoder the password encoder used to verify passwords
     * @return the configured authentication manager
     */
    @Bean
    public AuthenticationManager authManager(UserDetailsService authUserDetailsService,
                                             PasswordEncoder passwordEncoder) {
        var authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(authUserDetailsService);
        authProvider.setPasswordEncoder(passwordEncoder);
        return new ProviderManager(authProvider);
    }
}