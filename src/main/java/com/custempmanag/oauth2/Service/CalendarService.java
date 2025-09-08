package com.custempmanag.oauth2.Service;

import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Service
public class CalendarService {
    public String getCalendarEvents(OAuth2AuthorizedClient authorizedClient) {
        String accessToken = authorizedClient.getAccessToken().getTokenValue();

//        System.out.println("Access Token: " + accessToken);
//        System.out.println("Scopes: " + authorizedClient.getAccessToken().getScopes());

        return WebClient.create()
                .get()
                .uri("https://www.googleapis.com/calendar/v3/calendars/primary/events") // Calendar API endpoint
                .headers(headers -> headers.setBearerAuth(accessToken))
                .retrieve()
                .onStatus(status -> status.is4xxClientError() || status.is5xxServerError(),
                        response -> Mono.error(new RuntimeException("API call failed: " + response.statusCode()))) // Basic error handling
                .bodyToMono(String.class)
                .block();
    }
}
