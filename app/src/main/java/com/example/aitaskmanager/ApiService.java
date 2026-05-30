package com.example.aitaskmanager;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;

public interface ApiService {
    @POST("api/breakdown-task")
    Call<AIResponse> breakDownTask(@Body TaskRequest taskRequest);
}