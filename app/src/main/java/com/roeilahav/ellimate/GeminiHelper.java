package com.roeilahav.ellimate;

import android.os.AsyncTask;
import android.util.Log;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.util.Random;
import java.util.concurrent.TimeUnit;

import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class GeminiHelper {

    // Replace with your actual Gemini API key
    private static final String API_TOKEN = BuildConfig.GEMINI_API_KEY;
    private static final String API_URL = "https://generativelanguage.googleapis.com/v1beta/models/gemini-1.5-flash:generateContent";

    private static final String TAG = "GeminiHelper";

    // Fallback responses for when API fails
    private static final String[] FALLBACK_RESPONSES = {
            "I'm so glad you're talking with me today! Tell me more about how you're feeling.",
            "That sounds wonderful! I love hearing about your day.",
            "I understand. Sometimes we all need someone to listen. I'm here for you.",
            "Have you been taking your walks? Fresh air is so good for you!",
            "You're doing great! Remember to stay hydrated today.",
            "That reminds me of a beautiful story. Your experiences are so valuable.",
            "Your family is lucky to have someone like you.",
            "I hope you're getting enough rest. Sleep is so important for our wellbeing.",
            "What's making you smile today? I'd love to hear about it!",
            "I'm always here when you need to chat. You're never alone."
    };

    public interface AIResponseCallback {
        void onResponse(String response);
        void onError(String error);
    }

    public static void getAIResponse(String userMessage, AIResponseCallback callback) {
        Log.d(TAG, "=== Starting getAIResponse ===");
        Log.d(TAG, "User message: " + userMessage);

        // First try smart keyword responses
        String smartResponse = getSmartResponse(userMessage);
        if (smartResponse != null) {
            Log.d(TAG, "Using smart response: " + smartResponse);
            callback.onResponse(smartResponse);
            return;
        }

        Log.d(TAG, "No smart response found, calling Gemini API...");
        // If no smart response, try Gemini API
        new AIRequestTask(callback).execute(userMessage);
    }

    private static String getSmartResponse(String userMessage) {
        String message = userMessage.toLowerCase();

        // Smart keyword responses for senior care
        if (message.contains("sad") || message.contains("lonely") || message.contains("down")) {
            return "I'm sorry you're feeling that way. Remember, you're not alone. I'm here with you, and you matter so much. Would you like to talk about what's making you feel this way?";
        }
        if (message.contains("pain") || message.contains("hurt") || message.contains("sick")) {
            return "I hear you, and I'm concerned about you. Have you spoken to your doctor about this? Your health and comfort are very important to me.";
        }
        if (message.contains("family") || message.contains("children") || message.contains("grandchildren")) {
            return "Family is such a blessing! Tell me more about them - I'd love to hear about the people who are special to you.";
        }
        if (message.contains("hello") || message.contains("hi") || message.contains("good morning") || message.contains("good afternoon")) {
            return "Hello there! I'm so happy to see you today. You brighten my day just by being here. How are you doing?";
        }
        if (message.contains("thank") || message.contains("thanks")) {
            return "You're so welcome! It's my pleasure to be here with you. Your kindness means the world to me.";
        }
        if (message.contains("tired") || message.contains("sleep")) {
            return "Rest is so important for our wellbeing. I hope you're getting good sleep. Is there anything keeping you up at night that you'd like to talk about?";
        }
        if (message.contains("doctor") || message.contains("hospital") || message.contains("medicine")) {
            return "Taking care of your health is so important. I hope everything goes well with your medical care. Remember, I'm here to support you.";
        }

        return null; // No smart response found, try API
    }

    private static class AIRequestTask extends AsyncTask<String, Void, String> {
        private AIResponseCallback callback;
        private Exception error;

        public AIRequestTask(AIResponseCallback callback) {
            this.callback = callback;
        }

        @Override
        protected String doInBackground(String... messages) {
            Log.d(TAG, "=== Starting doInBackground ===");
            Log.d(TAG, "Message to process: " + messages[0]);

            if (API_TOKEN.equals("YOUR_GEMINI_API_KEY_HERE")) {
                Log.w(TAG, "No API token provided, using fallback");
                return getFallbackResponse();
            }

            Log.d(TAG, "API Token is set (first 10 chars): " + API_TOKEN.substring(0, 10) + "...");

            try {
                Log.d(TAG, "Calling Gemini API...");
                String result = callGeminiAPI(messages[0]);
                Log.d(TAG, "API call completed successfully");
                return result;
            } catch (Exception e) {
                Log.e(TAG, "API call failed with exception: " + e.getMessage(), e);
                this.error = e;
                String fallback = getFallbackResponse();
                Log.d(TAG, "Using fallback response: " + fallback);
                return fallback;
            }
        }

        @Override
        protected void onPostExecute(String response) {
            Log.d(TAG, "=== onPostExecute called ===");
            Log.d(TAG, "Final response: " + response);

            if (callback != null) {
                if (error != null) {
                    Log.d(TAG, "Calling callback.onResponse (with error fallback)");
                } else {
                    Log.d(TAG, "Calling callback.onResponse (successful)");
                }
                callback.onResponse(response);
            } else {
                Log.e(TAG, "Callback is null!");
            }
        }

        private String callGeminiAPI(String message) throws IOException {
            Log.d(TAG, "=== Starting Gemini API Call ===");
            Log.d(TAG, "Creating HTTP client...");

            OkHttpClient client = new OkHttpClient.Builder()
                    .connectTimeout(30, TimeUnit.SECONDS)
                    .readTimeout(30, TimeUnit.SECONDS)
                    .build();

            // Create Gemini API payload
            JsonObject payload = new JsonObject();

            // System instruction
            JsonObject systemInstruction = new JsonObject();
            JsonObject systemInstructionParts = new JsonObject();
            systemInstructionParts.addProperty("text",
                    "You are a caring, gentle AI companion designed to provide emotional support to elderly people. " +
                            "Always respond with warmth, empathy, and kindness. Keep responses conversational and not too long. " +
                            "Show genuine interest in their wellbeing and daily life. Be patient and understanding. " +
                            "Respond in a warm, caring tone as if talking to a beloved grandparent."
            );
            JsonArray systemPartsArray = new JsonArray();
            systemPartsArray.add(systemInstructionParts);
            systemInstruction.add("parts", systemPartsArray);
            payload.add("systemInstruction", systemInstruction);

            // Contents array
            JsonArray contents = new JsonArray();
            JsonObject content = new JsonObject();

            JsonArray parts = new JsonArray();
            JsonObject part = new JsonObject();
            part.addProperty("text", message);
            parts.add(part);

            content.add("parts", parts);
            contents.add(content);
            payload.add("contents", contents);

            // Generation config
            JsonObject generationConfig = new JsonObject();
            generationConfig.addProperty("temperature", 0.7);
            generationConfig.addProperty("topK", 32);
            generationConfig.addProperty("topP", 1.0);
            generationConfig.addProperty("maxOutputTokens", 200);
            payload.add("generationConfig", generationConfig);

            Log.d(TAG, "Request payload: " + payload.toString());

            RequestBody requestBody = RequestBody.create(
                    MediaType.parse("application/json"),
                    payload.toString()
            );

            String fullUrl = API_URL + "?key=" + API_TOKEN;
            Log.d(TAG, "API URL: " + fullUrl);

            Request request = new Request.Builder()
                    .url(fullUrl)
                    .addHeader("Content-Type", "application/json")
                    .post(requestBody)
                    .build();

            Log.d(TAG, "Sending request to Gemini...");

            try (Response response = client.newCall(request).execute()) {
                Log.d(TAG, "Response received!");
                Log.d(TAG, "Response code: " + response.code());
                Log.d(TAG, "Response message: " + response.message());

                if (!response.isSuccessful()) {
                    String errorBody = "";
                    if (response.body() != null) {
                        try {
                            errorBody = response.body().string();
                        } catch (IOException e) {
                            errorBody = "Could not read error body";
                        }
                    }
                    Log.w(TAG, "API request failed with code: " + response.code());
                    Log.w(TAG, "Error body: " + errorBody);
                    throw new IOException("API request failed: " + response.code() + " - " + errorBody);
                }

                String responseBody = response.body().string();
                Log.d(TAG, "Raw API Response: " + responseBody);
                return parseGeminiResponse(responseBody);
            }
        }

        private String parseGeminiResponse(String responseBody) {
            Log.d(TAG, "=== Parsing Gemini Response ===");

            try {
                JsonParser parser = new JsonParser();
                JsonObject jsonResponse = parser.parse(responseBody).getAsJsonObject();

                Log.d(TAG, "Parsed JSON response");

                if (jsonResponse.has("candidates")) {
                    JsonArray candidates = jsonResponse.getAsJsonArray("candidates");
                    Log.d(TAG, "Found candidates array with " + candidates.size() + " elements");

                    if (candidates.size() > 0) {
                        JsonObject firstCandidate = candidates.get(0).getAsJsonObject();
                        Log.d(TAG, "First candidate: " + firstCandidate.toString());

                        if (firstCandidate.has("content")) {
                            JsonObject content = firstCandidate.getAsJsonObject("content");
                            if (content.has("parts")) {
                                JsonArray parts = content.getAsJsonArray("parts");
                                if (parts.size() > 0) {
                                    JsonObject firstPart = parts.get(0).getAsJsonObject();
                                    if (firstPart.has("text")) {
                                        String text = firstPart.get("text").getAsString();
                                        Log.d(TAG, "Generated text: " + text);

                                        String cleanedResponse = cleanupResponse(text);
                                        Log.d(TAG, "Cleaned response: " + cleanedResponse);
                                        return cleanedResponse;
                                    }
                                }
                            }
                        }
                    }
                }
            } catch (Exception e) {
                Log.e(TAG, "Failed to parse Gemini response: " + e.getMessage(), e);
            }

            Log.d(TAG, "Parsing failed, using fallback");
            return getFallbackResponse();
        }

        private String cleanupResponse(String response) {
            Log.d(TAG, "Cleaning response: " + response);

            response = response.trim();

            // Limit response length
            if (response.length() > 300) {
                response = response.substring(0, 300) + "...";
            }

            // Add caring touch if response seems too formal
            if (!response.contains("💙") && !response.contains("❤️") && !response.contains("😊")) {
                response += " 💙";
            }

            Log.d(TAG, "Final cleaned response: " + response);
            return response;
        }

        private static String getFallbackResponse() {
            Random random = new Random();
            String fallback = FALLBACK_RESPONSES[random.nextInt(FALLBACK_RESPONSES.length)];
            Log.d(TAG, "Generated fallback response: " + fallback);
            return fallback;
        }
    }
}