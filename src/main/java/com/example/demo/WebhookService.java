package com.example.demo;

import com.example.demo.model.WebhookResponse;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.*;

import java.util.HashMap;
import java.util.Map;

@Service
public class WebhookService implements CommandLineRunner {

    private static final String REGISTER_URL =
        "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";

    @Override
    public void run(String... args) throws Exception {
        RestTemplate restTemplate = new RestTemplate();

        // 1. Call generateWebhook API
        Map<String, String> requestBody = new HashMap<>();
        requestBody.put("name", "John Doe");   // <-- Replace with your details
        requestBody.put("regNo", "REG12348");  // <-- Replace with your RegNo
        requestBody.put("email", "john@example.com");

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<Map<String, String>> entity = new HttpEntity<>(requestBody, headers);
        ResponseEntity<WebhookResponse> response = restTemplate.exchange(
                REGISTER_URL,
                HttpMethod.POST,
                entity,
                WebhookResponse.class
        );

        WebhookResponse webhookResponse = response.getBody();
        if (webhookResponse == null) {
            System.out.println("Failed to get webhook response");
            return;
        }

        String webhookUrl = webhookResponse.getWebhookUrl();
        String accessToken = webhookResponse.getAccessToken();

        System.out.println("Webhook URL: " + webhookUrl);
        System.out.println("Access Token: " + accessToken);

        // 2. SQL Solution
        String sqlQuery =
            "SELECT e1.EMP_ID, e1.FIRST_NAME, e1.LAST_NAME, d.DEPARTMENT_NAME, " +
            "COUNT(e2.EMP_ID) AS YOUNGER_EMPLOYEES_COUNT " +
            "FROM EMPLOYEE e1 " +
            "JOIN DEPARTMENT d ON e1.DEPARTMENT = d.DEPARTMENT_ID " +
            "LEFT JOIN EMPLOYEE e2 ON e1.DEPARTMENT = e2.DEPARTMENT " +
            "AND e2.DOB > e1.DOB " +
            "GROUP BY e1.EMP_ID, e1.FIRST_NAME, e1.LAST_NAME, d.DEPARTMENT_NAME " +
            "ORDER BY e1.EMP_ID DESC;";

        Map<String, String> answerBody = new HashMap<>();
        answerBody.put("finalQuery", sqlQuery);

        HttpHeaders answerHeaders = new HttpHeaders();
        answerHeaders.setContentType(MediaType.APPLICATION_JSON);
        answerHeaders.setBearerAuth(accessToken);

        HttpEntity<Map<String, String>> answerEntity =
                new HttpEntity<>(answerBody, answerHeaders);

        ResponseEntity<String> finalResponse = restTemplate.exchange(
                webhookUrl,
                HttpMethod.POST,
                answerEntity,
                String.class
        );

        System.out.println("Final submission response: " + finalResponse.getBody());
    }
}
