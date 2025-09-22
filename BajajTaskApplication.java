package com.example.bajajtask;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.http.*;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@SpringBootApplication
public class BajajTaskApplication implements CommandLineRunner {

    private final RestTemplate restTemplate = new RestTemplate();

    public static void main(String[] args) {
        SpringApplication.run(BajajTaskApplication.class, args);
    }

    @Override
    public void run(String... args) throws Exception {
        // Step 1: Call generateWebhook API
        String url = "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";

        Map<String, String> body = new HashMap<>();
        body.put("name", "John Doe");       // <-- replace with your name
        body.put("regNo", "REG12347");      // <-- replace with your RegNo
        body.put("email", "john@example.com"); // <-- replace with your email

        ResponseEntity<Map> response = restTemplate.postForEntity(url, body, Map.class);

        if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
            String webhookUrl = (String) response.getBody().get("webhook");
            String accessToken = (String) response.getBody().get("accessToken");

            // Step 2: Your SQL solution
            String sqlQuery =
                    "SELECT \n" +
                    "    p.AMOUNT AS SALARY,\n" +
                    "    CONCAT(e.FIRST_NAME, ' ', e.LAST_NAME) AS NAME,\n" +
                    "    TIMESTAMPDIFF(YEAR, e.DOB, CURDATE()) AS AGE,\n" +
                    "    d.DEPARTMENT_NAME\n" +
                    "FROM PAYMENTS p\n" +
                    "JOIN EMPLOYEE e ON p.EMP_ID = e.EMP_ID\n" +
                    "JOIN DEPARTMENT d ON e.DEPARTMENT = d.DEPARTMENT_ID\n" +
                    "WHERE DAY(p.PAYMENT_TIME) <> 1\n" +
                    "ORDER BY p.AMOUNT DESC\n" +
                    "LIMIT 1;";

            // Step 3: Post the solution back to the webhook
            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(accessToken);
            headers.setContentType(MediaType.APPLICATION_JSON);

            Map<String, String> payload = new HashMap<>();
            payload.put("finalQuery", sqlQuery);

            HttpEntity<Map<String, String>> entity = new HttpEntity<>(payload, headers);

            ResponseEntity<String> submitResponse =
                    restTemplate.postForEntity(webhookUrl, entity, String.class);

            System.out.println("Submission response: " + submitResponse.getBody());
        } else {
            System.err.println("Failed to generate webhook. Status: " + response.getStatusCode());
        }
    }
}
