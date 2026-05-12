package com.dolphin.platform.utility;

import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
public class SMSUtil {
	private final RestTemplate restTemplate;

    @Value("${twilio.accountSid}")
    private String accountSid;

    @Value("${twilio.authToken}")
    private String authToken;

    @Value("${twilio.fromNumber}")
    private String fromNumber;
    
    @Value("${msg91.auth-key}")
    private String authKey;

    @Value("${msg91.sender-id}")
    private String senderId;
    
    @Value("${msg91.templateId}")
    private String templateId;

    @Value("${msg91.route}")
    private String route;

    @Value("${msg91.country}")
    private String country;

    public String sendSms(String to, String body) {
    	log.info("To...{}",to);
    	log.info("Body...{}",body);
        String url = String.format("https://api.twilio.com/2010-04-01/Accounts/%s/Messages.json", accountSid);
        log.info(url);
        HttpHeaders headers = new HttpHeaders();
        headers.setBasicAuth(accountSid, authToken);
        headers.setContentType(org.springframework.http.MediaType.APPLICATION_FORM_URLENCODED);

        MultiValueMap<String, String> params = new LinkedMultiValueMap<>();
        params.add("To", to);
        params.add("From", fromNumber);
        params.add("Body", body);
        HttpEntity<MultiValueMap<String, String>> entity = new HttpEntity<>(params, headers);
        ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.POST, entity, String.class);

        return response.getBody();
    }
    
    public String sendSmsMSG91(String mobile, String message) {
    	log.info("MSG91...");
        try {
        	RestTemplate restTemplate = new RestTemplate();
            String url = "https://api.msg91.com/api/v2/sendsms";

            // Create JSON payload
            Map<String, Object> request = new HashMap<>();
            request.put("sender", senderId);
            request.put("route", route);
            request.put("country", "91");

            Map<String, Object> sms = new HashMap<>();
            sms.put("message", message);
            log.info("Mobile...{}", mobile);
            sms.put("to", Collections.singletonList(mobile));  // mobile = "919xxxxxxxxx"

            request.put("sms", new Map[]{sms});
            request.put("template_id", templateId);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("authkey", authKey);

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(request, headers);

            ResponseEntity<String> response = restTemplate.postForEntity(url, entity, String.class);
            return response.getBody();
        } catch (Exception e) {
            e.printStackTrace();
            return "Failed to send SMS: " + e.getMessage();
        }
    }
}
