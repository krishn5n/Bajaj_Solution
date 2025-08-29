package com.example;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.http.*;
import org.springframework.web.client.RestTemplate;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

@SpringBootApplication
public class DemoApplication implements CommandLineRunner {

    public static void main(String[] args) {
        SpringApplication.run(DemoApplication.class, args);
    }

    @Override
    public void run(String... args) throws Exception {
        RestTemplate restTemplate = new RestTemplate();
        ObjectMapper mapper = new ObjectMapper();
        String url = "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";
        String requestJson = "{ \"name\": \"Krishnan Narayanan\", \"regNo\": \"2bce21139\", \"email\": \"krishnannarayanan05@gmail.com\" }";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<String> entity = new HttpEntity<>(requestJson, headers);
        ResponseEntity<String> response = restTemplate.postForEntity(url, entity, String.class);
        JsonNode json = mapper.readTree(response.getBody());
        String webhookUrl = json.get("webhook").asText();
        String accessToken = json.get("accessToken").asText();
        String finalQuery = "WITH ranked_payments AS (SELECT p.AMOUNT AS SALARY, CONCAT(e.FIRST_NAME, ' ', e.LAST_NAME) AS NAME, TIMESTAMPDIFF(YEAR, e.DOB, CURDATE()) AS AGE, d.DEPARTMENT_NAME, ROW_NUMBER() OVER (ORDER BY p.AMOUNT DESC) AS rn FROM PAYMENTS p JOIN EMPLOYEE e ON p.EMP_ID = e.EMP_ID JOIN DEPARTMENT d ON e.DEPARTMENT = d.DEPARTMENT_ID WHERE DAY(p.PAYMENT_TIME) <> 1 ) SELECT SALARY, NAME, AGE, DEPARTMENT_NAME FROM ranked_payments WHERE rn = 1;";

        HttpHeaders queryHeaders = new HttpHeaders();
        queryHeaders.setContentType(MediaType.APPLICATION_JSON);
        queryHeaders.set("Authorization", accessToken);

        String jsonBody = "{ \"finalQuery\": \"" + finalQuery + "\" }";
        HttpEntity<String> queryEntity = new HttpEntity<>(jsonBody, queryHeaders);

        ResponseEntity<String> queryResponse = restTemplate.postForEntity(webhookUrl, queryEntity, String.class);
        System.out.println("👉 Response from Webhook: " + queryResponse.getBody());
    }
}
