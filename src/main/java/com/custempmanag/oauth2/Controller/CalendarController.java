package com.custempmanag.oauth2.Controller;

import com.custempmanag.oauth2.Service.CalendarService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.annotation.RegisteredOAuth2AuthorizedClient;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
public class CalendarController {

    private final CalendarService calendarService;

    public CalendarController(CalendarService calendarService) {
        this.calendarService = calendarService;
    }

//    @GetMapping("/calendar")
//    public String getCalendar(Model model, @RegisteredOAuth2AuthorizedClient("google") OAuth2AuthorizedClient authorizedClient) {
//        try {
//            String calendarEvents = calendarService.getCalendarEvents(authorizedClient);
//            model.addAttribute("calendarData", calendarEvents);
//            return "calendar";
//        } catch (Exception e) {
//            model.addAttribute("error", "Failed to fetch calendar: " + e.getMessage());
//            return "error";
//        }
//    }

    @GetMapping("/calendar")
    public String getCalendar(
            Model model,
            @RegisteredOAuth2AuthorizedClient("google") OAuth2AuthorizedClient authorizedClient) {
        try {
            String calendarEvents = calendarService.getCalendarEvents(authorizedClient);
            model.addAttribute("calendarData", calendarEvents); // raw JSON string
            return "calendar";
        } catch (Exception e) {
            model.addAttribute("error", "Failed to fetch calendar: " + e.getMessage());
            return "error";
        }
    }


    @GetMapping("/calendar-data")
    public ResponseEntity<Object> getCalendarData(
            @RegisteredOAuth2AuthorizedClient("google") OAuth2AuthorizedClient authorizedClient) {
        try {
            String responseJson = calendarService.getCalendarEvents(authorizedClient);

            ObjectMapper mapper = new ObjectMapper();
            JsonNode jsonNode = mapper.readTree(responseJson); // parse into JSON
            return ResponseEntity.ok(jsonNode);
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("error", "Failed to fetch calendar"));
        }
    }


}
