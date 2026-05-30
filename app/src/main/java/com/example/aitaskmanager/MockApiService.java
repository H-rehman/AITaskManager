package com.example.aitaskmanager;

import android.os.Handler;
import java.util.Arrays;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MockApiService {

    public static void mockApiCall(TaskRequest request, Callback<AIResponse> callback) {
        new Handler().postDelayed(() -> {
            String task = request.getTask();

            // Create subtasks list
            List<Subtask> subtasksList = Arrays.asList(
                    new Subtask(1, "Research and plan: " + task, "HIGH"),
                    new Subtask(2, "Gather necessary resources and tools", "HIGH"),
                    new Subtask(3, "Break down into smaller daily tasks", "MEDIUM"),
                    new Subtask(4, "Execute first phase of the plan", "MEDIUM"),
                    new Subtask(5, "Review progress and adjust", "MEDIUM"),
                    new Subtask(6, "Complete final tasks and document", "LOW")
            );

            // Create response object using setters
            AIResponse response = new AIResponse();
            response.setSubtasks(subtasksList);
            response.setMessage("Here's your optimized task breakdown! Start with high priority items.");

            // Create a successful response
            Response<AIResponse> successResponse = Response.success(response);
            callback.onResponse(null, successResponse);
        }, 2000);
    }
}