package com.example.webhook.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.regex.*;

import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.example.webhook.model.*;

@Service
public class WebhookService {

    private final RestTemplate restTemplate;

    private static final String GENERATE_URL =
        "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";

    public WebhookService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public void executeFlowOnStartup() throws IOException {

        GenerateWebhookRequest req = new GenerateWebhookRequest();
        req.setName("John Doe");
        req.setRegNo("REG12347");
        req.setEmail("john@example.com");

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        ResponseEntity<GenerateWebhookResponse> response =
                restTemplate.postForEntity(GENERATE_URL, new HttpEntity<>(req, headers),
                                           GenerateWebhookResponse.class);

        String webhook = response.getBody().getWebhook();
        String accessToken = response.getBody().getAccessToken();

        int lastTwo = extractLastTwoDigits(req.getRegNo());

        String finalSql = (lastTwo % 2 == 1) ? QUERY_1 : QUERY_2;

        Files.writeString(Path.of("final-query.sql"), finalSql);

        HttpHeaders sendHeaders = new HttpHeaders();
        sendHeaders.set("Authorization", accessToken);
        sendHeaders.setContentType(MediaType.APPLICATION_JSON);

        FinalQueryRequest finalReq = new FinalQueryRequest(finalSql);

        restTemplate.postForEntity(webhook, new HttpEntity<>(finalReq, sendHeaders), String.class);
    }

    private int extractLastTwoDigits(String regNo) {
        Pattern p = Pattern.compile("(\d+)");
        Matcher m = p.matcher(regNo);
        String all = "";
        while (m.find()) all += m.group();
        return Integer.parseInt(all.substring(all.length() - 2));
    }

    public static final String QUERY_1 = "QUERY 1 HERE";
    public static final String QUERY_2 = "QUERY 2 HERE";
}
