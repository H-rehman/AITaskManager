package com.example.aitaskmanager;

import android.os.Handler;
import android.os.Looper;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class GeminiApiService {

    // REPLACE WITH YOUR ACTUAL API KEY
    private static final String API_KEY = "AIzaSyC5XCwmkq2CgP0-RMyz-ZxKeceR1rQKSvk";

    // UPDATED: Using v1 endpoint with gemini-1.5-flash
    private static final String GEMINI_URL = "https://generativelanguage.googleapis.com/v1/models/gemini-2.5-flash:generateContent?key=" + API_KEY;
    private static final OkHttpClient client = new OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .build();

    public static void callGemini(String task, final GeminiCallback callback) {
        new Thread(() -> {
            try {
                String prompt = "Break down this task into 5-6 specific, actionable subtasks: '" + task + "'\n\n" +
                        "Format your response EXACTLY like this example:\n" +
                        "1. [HIGH] First specific step\n" +
                        "2. [HIGH] Second specific step\n" +
                        "3. [MEDIUM] Third specific step\n" +
                        "4. [MEDIUM] Fourth specific step\n" +
                        "5. [LOW] Fifth specific step\n" +
                        "6. [LOW] Sixth specific step\n\n" +
                        "Example for 'cook biryani':\n" +
                        "1. [HIGH] Wash and soak basmati rice for 30 minutes\n" +
                        "2. [HIGH] Marinate chicken with yogurt and biryani spices\n" +
                        "3. [HIGH] Fry onions until golden brown\n" +
                        "4. [MEDIUM] Layer rice and chicken in a pot\n" +
                        "5. [MEDIUM] Cook on low flame for 20 minutes\n" +
                        "6. [LOW] Garnish with fried onions\n\n" +
                        "Now break down this task: " + task;

                JSONObject requestBody = new JSONObject();
                JSONArray contents = new JSONArray();
                JSONObject content = new JSONObject();
                JSONArray parts = new JSONArray();
                JSONObject part = new JSONObject();
                part.put("text", prompt);
                parts.put(part);
                content.put("parts", parts);
                contents.put(content);
                requestBody.put("contents", contents);

                RequestBody body = RequestBody.create(
                        requestBody.toString(),
                        MediaType.parse("application/json")
                );

                Request request = new Request.Builder()
                        .url(GEMINI_URL)
                        .post(body)
                        .addHeader("Content-Type", "application/json")
                        .build();

                Response response = client.newCall(request).execute();

                if (response.isSuccessful() && response.body() != null) {
                    String responseBody = response.body().string();
                    AIResponse aiResponse = parseGeminiResponse(responseBody, task);
                    new Handler(Looper.getMainLooper()).post(() -> callback.onSuccess(aiResponse));
                } else {
                    String errorMsg = "API Error: " + response.code() + " - " + response.message();
                    new Handler(Looper.getMainLooper()).post(() -> callback.onFailure(errorMsg));
                }

            } catch (Exception e) {
                new Handler(Looper.getMainLooper()).post(() -> callback.onFailure(e.getMessage()));
            }
        }).start();
    }

    private static AIResponse parseGeminiResponse(String jsonResponse, String originalTask) {
        AIResponse aiResponse = new AIResponse();
        List<Subtask> subtasks = new ArrayList<>();

        try {
            JSONObject json = new JSONObject(jsonResponse);
            JSONArray candidates = json.getJSONArray("candidates");
            JSONObject firstCandidate = candidates.getJSONObject(0);
            JSONObject content = firstCandidate.getJSONObject("content");
            JSONArray parts = content.getJSONArray("parts");
            String text = parts.getJSONObject(0).getString("text");

            String[] lines = text.split("\n");
            int order = 1;

            for (String line : lines) {
                if (line.matches("^\\d+\\..*\\[.*\\].*")) {
                    String priority = "MEDIUM";
                    if (line.contains("[HIGH]")) {
                        priority = "HIGH";
                    } else if (line.contains("[MEDIUM]")) {
                        priority = "MEDIUM";
                    } else if (line.contains("[LOW]")) {
                        priority = "LOW";
                    }

                    String description = line.replaceFirst("^\\d+\\.\\s*", "");
                    description = description.replaceFirst("\\[[A-Z]+\\]\\s*", "");
                    description = description.trim();

                    if (!description.isEmpty()) {
                        subtasks.add(new Subtask(order, description, priority));
                        order++;
                    }
                }
            }

            if (subtasks.isEmpty()) {
                throw new Exception("No subtasks found");
            }

        } catch (Exception e) {
            subtasks.clear();
            subtasks.add(new Subtask(1, "Plan and prepare for: " + originalTask, "HIGH"));
            subtasks.add(new Subtask(2, "Gather all required resources", "HIGH"));
            subtasks.add(new Subtask(3, "Execute the main steps carefully", "MEDIUM"));
            subtasks.add(new Subtask(4, "Review and make adjustments", "MEDIUM"));
            subtasks.add(new Subtask(5, "Complete and finalize", "LOW"));
        }

        aiResponse.setSubtasks(subtasks);
        aiResponse.setMessage("✨ AI has broken down your task! Follow this order:");

        return aiResponse;
    }

    public interface GeminiCallback {
        void onSuccess(AIResponse response);
        void onFailure(String error);
    }
}