package com.example.aitaskmanager;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

public class MainViewModel extends ViewModel {

    private MutableLiveData<AIResponse> taskResult = new MutableLiveData<>();
    private MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private MutableLiveData<String> error = new MutableLiveData<>();

    public LiveData<AIResponse> getTaskResult() {
        return taskResult;
    }

    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }

    public LiveData<String> getError() {
        return error;
    }

    public void breakDownTask(String taskDescription) {
        isLoading.setValue(true);
        error.setValue(null);

        // Call Gemini API instead of mock
        GeminiApiService.callGemini(taskDescription, new GeminiApiService.GeminiCallback() {
            @Override
            public void onSuccess(AIResponse response) {
                isLoading.setValue(false);
                taskResult.setValue(response);
            }

            @Override
            public void onFailure(String errorMsg) {
                isLoading.setValue(false);
                error.setValue("AI Error: " + errorMsg);
            }
        });
    }

    public void clearError() {
        error.setValue(null);
    }
}