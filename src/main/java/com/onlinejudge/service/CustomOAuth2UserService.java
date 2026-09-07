package com.onlinejudge.service;

import com.onlinejudge.model.UserEntity;
import com.onlinejudge.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserService;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

import static com.onlinejudge.security.Role.ROLE_USER;

/**
 * Custom OAuth2 user service responsible for loading authenticated users
 * from external OAuth2 providers and associating them with local user
 * accounts.
 *
 * <p>If an OAuth2 user does not already exist, a new user account with
 * {@code ROLE_USER} is created using the user's email and OAuth2 provider.</p>
 */

@Service
@RequiredArgsConstructor
public class CustomOAuth2UserService implements OAuth2UserService<OAuth2UserRequest, OAuth2User> {

    private final UserRepository userRepository;

    @Override
    public OAuth2User loadUser(OAuth2UserRequest request) throws OAuth2AuthenticationException {

        OAuth2User oauthUser = new DefaultOAuth2UserService().loadUser(request);

        String provider = request.getClientRegistration().getRegistrationId();
        Map<String, Object> attributes = oauthUser.getAttributes();

        String email = extractEmail(provider, attributes);

        if (email == null) {
            throw new OAuth2AuthenticationException("Email not found from provider");
        }

        UserEntity user = userRepository.findByEmail(email)
                .orElseGet(() -> createNewUser(email, provider));

        var authorities = List.of(
                new SimpleGrantedAuthority(user.getRole().name())
        );

        String nameAttributeKey = request.getClientRegistration()
                .getProviderDetails()
                .getUserInfoEndpoint()
                .getUserNameAttributeName();

        return new DefaultOAuth2User(
                authorities,
                attributes,
                nameAttributeKey
        );
    }

    /**
     * Extract email depending on provider
     */
    private String extractEmail(String provider, Map<String, Object> attributes) {
        if ("google".equals(provider)) {
            return (String) attributes.get("email");
        } else if ("github".equals(provider)) {
            // GitHub may not always return email directly
            return (String) attributes.get("email"); // may require extra API call if null
        }
        throw new RuntimeException("Unsupported OAuth provider: " + provider);
    }

    /**
     * Create new OAuth user with ROLE_USER
     */
    private UserEntity createNewUser(String email, String provider) {
        UserEntity user = new UserEntity();
        user.setEmail(email);
        user.setPassword(""); // no password for OAuth users
        user.setRole(ROLE_USER);
        user.setProvider(provider);

        return userRepository.save(user);
    }
}
