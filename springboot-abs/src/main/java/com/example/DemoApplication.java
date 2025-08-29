package com.example;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.http.*;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.reactive.function.client.WebClient;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import reactor.core.publisher.Mono;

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

        String finalQuery =
                "WITH ranked_payments AS (" +
                " SELECT p.AMOUNT AS SALARY, CONCAT(e.FIRST_NAME, ' ', e.LAST_NAME) AS NAME," +
                " TIMESTAMPDIFF(YEAR, e.DOB, CURDATE()) AS AGE, d.DEPARTMENT_NAME," +
                " ROW_NUMBER() OVER (ORDER BY p.AMOUNT DESC) AS rn" +
                " FROM PAYMENTS p" +
                " JOIN EMPLOYEE e ON p.EMP_ID = e.EMP_ID" +
                " JOIN DEPARTMENT d ON e.DEPARTMENT = d.DEPARTMENT_ID" +
                " WHERE DAY(p.PAYMENT_TIME) <> 1" +
                " ) SELECT SALARY, NAME, AGE, DEPARTMENT_NAME FROM ranked_payments WHERE rn = 1;";

        String jsonBody = "{ \"finalQuery\": \"" + finalQuery + "\" }";

        WebClient webClient = WebClient.builder()
                .baseUrl(webhookUrl)
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .defaultHeader(HttpHeaders.AUTHORIZATION, accessToken)
                .build();

        String queryResponse = webClient.post()
                .bodyValue(jsonBody)
                .retrieve()
                .bodyToMono(String.class)
                .block();

        System.out.println("Response from Webhook (WebClient): " + queryResponse);
    }
}
