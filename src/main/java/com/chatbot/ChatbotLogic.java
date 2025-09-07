package com.chatbot;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import okhttp3.*;

import java.util.Optional;

public class ChatbotLogic {

    private static final String OPEN_API_KEY = "";
    private static final String OPEN_API_URL = "https://api.openai.com/v1/responses";

    public static String getBotReply(String userInput) {

        try {
            var client = new OkHttpClient();
            var mediaType = MediaType.parse("application/json");

            var jsonBody = new JsonObject();
            jsonBody.addProperty("model", "gpt-3.5-turbo");
            jsonBody.addProperty("input", userInput);

            var body = RequestBody.create(jsonBody.toString(), mediaType);

            var request = new Request.Builder()
                    .url(OPEN_API_URL)
                    .post(body)
                    .addHeader("Authorization", "Bearer "+OPEN_API_KEY)
                    .addHeader("Content-Type", "application/json")
                    .build();
            var response = client.newCall(request).execute();
            var responseBody = Optional.ofNullable(response.body())
                    .map(Object::toString)
                    .orElseThrow( () -> new RuntimeException("Empty response"));

            JsonObject jsonResponse = JsonParser.parseString(responseBody).getAsJsonObject();

            JsonArray outputArray = jsonResponse.getAsJsonArray("output");
            if (outputArray != null && !outputArray.isEmpty()) {
                JsonObject firstOutput = outputArray.get(0).getAsJsonObject();
                JsonArray contentArray = firstOutput.getAsJsonArray("content");
                if (contentArray != null && !contentArray.isEmpty()) {
                    JsonObject firstContent = contentArray.get(0).getAsJsonObject();
                    String text = firstContent.get("text").getAsString();
                    return text.trim();
                }
            }

            return "No response from AI.";
        } catch(Exception e) {
            e.printStackTrace();
            return "Error connecting to AI service.";
        }
    }
}
