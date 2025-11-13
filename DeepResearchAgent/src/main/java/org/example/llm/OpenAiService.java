package org.example.llm;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import okhttp3.*;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class OpenAiService {
    private static final String OPENAI_API_URL = "https://api.openai.com/v1/chat/completions";
    private final String apiKey;
    private final OkHttpClient client;
    private final ObjectMapper objectMapper;
    private final String model;
    private final double temperature;
    private int totalTokensUsed;
    private double estimatedCost;

    public OpenAiService() {
        Properties config = loadConfig();
        this.apiKey = config.getProperty("openai.api.key");
        this.model = config.getProperty("openai.model", "gpt-3.5-turbo");
        this.temperature = Double.parseDouble(config.getProperty("openai.temperature", "0.7"));
        this.client = new OkHttpClient();
        this.objectMapper = new ObjectMapper();
        this.totalTokensUsed = 0;
        this.estimatedCost = 0.0;
    }

    private Properties loadConfig() {
        try (InputStream input = getClass().getClassLoader().getResourceAsStream("config.properties")) {
            Properties prop = new Properties();
            prop.load(input);
            return prop;
        } catch (IOException e) {
            throw new RuntimeException("Could not load config.properties", e);
        }
    }


    public String chat(String prompt) throws IOException {
        return chat(prompt, null);
    }


    public String chat(String prompt, String systemMessage) throws IOException {
        StringBuilder jsonBuilder = new StringBuilder();
        jsonBuilder.append("{\"model\":\"").append(model).append("\",\"messages\":[");

        if (systemMessage != null) {
            jsonBuilder.append("{\"role\":\"system\",\"content\":\"")
                    .append(escapeJson(systemMessage))
                    .append("\"},");
        }

        jsonBuilder.append("{\"role\":\"user\",\"content\":\"")
                .append(escapeJson(prompt))
                .append("\"}],\"temperature\":").append(temperature).append("}");

        RequestBody body = RequestBody.create(
                jsonBuilder.toString(),
                MediaType.parse("application/json")
        );

        Request request = new Request.Builder()
                .url(OPENAI_API_URL)
                .addHeader("Authorization", "Bearer " + apiKey)
                .addHeader("Content-Type", "application/json")
                .post(body)
                .build();

        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new IOException("OpenAI API error: " + response.code() + " - " + response.body().string());
            }

            String responseBody = response.body().string();
            JsonNode jsonNode = objectMapper.readTree(responseBody);

            if (jsonNode.has("usage")) {
                int tokens = jsonNode.get("usage").get("total_tokens").asInt();
                totalTokensUsed += tokens;
                estimatedCost += (tokens / 1000.0) * 0.002;
            }

            return jsonNode
                    .get("choices")
                    .get(0)
                    .get("message")
                    .get("content")
                    .asText();
        }
    }

    public int getTotalTokensUsed() {
        return totalTokensUsed;
    }

    public double getEstimatedCost() {
        return estimatedCost;
    }

    public void resetCostTracking() {
        totalTokensUsed = 0;
        estimatedCost = 0.0;
    }


    private String escapeJson(String text) {
        return text.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }


    public void setModel(String model) {
        System.out.println("Model set to: " + model);
    }
}
