package com.example.aitaskmanager;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    private EditText taskInput;
    private Button analyzeButton;
    private ProgressBar progressBar;
    private TextView errorText, resultTitle;
    private RecyclerView recyclerView;
    private MainViewModel viewModel;
    private SubtasksAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        taskInput = findViewById(R.id.taskInput);
        analyzeButton = findViewById(R.id.analyzeButton);
        progressBar = findViewById(R.id.progressBar);
        errorText = findViewById(R.id.errorText);
        resultTitle = findViewById(R.id.resultTitle);
        recyclerView = findViewById(R.id.subtasksRecyclerView);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new SubtasksAdapter(new ArrayList<>());
        recyclerView.setAdapter(adapter);

        viewModel = new ViewModelProvider(this).get(MainViewModel.class);

        viewModel.getIsLoading().observe(this, isLoading -> {
            if (isLoading) {
                progressBar.setVisibility(View.VISIBLE);
                analyzeButton.setEnabled(false);
            } else {
                progressBar.setVisibility(View.GONE);
                analyzeButton.setEnabled(true);
            }
        });

        viewModel.getTaskResult().observe(this, result -> {
            if (result != null) {
                resultTitle.setVisibility(View.VISIBLE);
                adapter = new SubtasksAdapter(result.getSubtasks());
                recyclerView.setAdapter(adapter);
                Toast.makeText(this, result.getMessage(), Toast.LENGTH_LONG).show();
            }
        });

        viewModel.getError().observe(this, error -> {
            if (error != null && !error.isEmpty()) {
                errorText.setText(error);
                errorText.setVisibility(View.VISIBLE);
                Toast.makeText(this, error, Toast.LENGTH_LONG).show();
            }
        });

        analyzeButton.setOnClickListener(v -> {
            String task = taskInput.getText().toString().trim();
            if (!task.isEmpty()) {
                errorText.setVisibility(View.GONE);
                resultTitle.setVisibility(View.GONE);
                viewModel.breakDownTask(task);
            } else {
                Toast.makeText(this, "Please enter a task", Toast.LENGTH_SHORT).show();
            }
        });
    }
}