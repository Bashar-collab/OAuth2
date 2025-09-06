package com.custempmanag.oauth2.Service;

import com.custempmanag.oauth2.Model.User;
import com.custempmanag.oauth2.Repository.UserRepository;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserService;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

@Service
public class CustomOAuth2UserService implements OAuth2UserService<OAuth2UserRequest, OAuth2User> {

    private final UserRepository userRepository;
    private final DefaultOAuth2UserService delegate = new DefaultOAuth2UserService();

    public CustomOAuth2UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
        OAuth2User oauthUser = delegate.loadUser(userRequest);
        String provider = userRequest.getClientRegistration().getRegistrationId(); // google/github
        String providerId = oauthUser.getName(); // unique id from provider

        // Save or update user in database
        User user = userRepository.findByProviderAndProviderId(provider, providerId)
                .orElseGet(User::new);

        user.setProvider(provider);
        user.setProviderId(providerId);
        user.setName(oauthUser.getAttribute("name"));
        user.setEmail(oauthUser.getAttribute("email"));
        user.setPicture(oauthUser.getAttribute("picture"));

//        userRepository.save(user);
        try {
            User savedUser = userRepository.save(user);
            System.out.println("User saved with ID: " + savedUser.getId());
        } catch (Exception e) {
            System.err.println("Error saving user: " + e.getMessage());
            e.printStackTrace();
        }


        return oauthUser;
    }

}
