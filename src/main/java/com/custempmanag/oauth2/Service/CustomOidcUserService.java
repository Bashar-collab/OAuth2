package com.custempmanag.oauth2.Service;

import com.custempmanag.oauth2.Model.User;
import com.custempmanag.oauth2.Repository.UserRepository;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserRequest;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserService;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Service;

@Service
public class CustomOidcUserService extends OidcUserService {
    private final UserRepository userRepository;

    public CustomOidcUserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public OidcUser loadUser(OidcUserRequest userRequest) throws OAuth2AuthenticationException {
        OidcUser oidcUser = super.loadUser(userRequest);
        String provider = userRequest.getClientRegistration().getRegistrationId();
        String providerId = oidcUser.getSubject(); // Use 'sub' for OIDC
        User user = userRepository.findByProviderAndProviderId(provider, providerId)
                .orElseGet(User::new);
        user.setProvider(provider);
        user.setProviderId(providerId);
        user.setName(oidcUser.getFullName());
        user.setEmail(oidcUser.getEmail());
        user.setPicture(oidcUser.getPicture());
        try {
            userRepository.save(user);
        } catch (Exception e) {
            System.err.println("Error saving user: " + e.getMessage());
            e.printStackTrace();
        }
        return oidcUser;
    }
}
