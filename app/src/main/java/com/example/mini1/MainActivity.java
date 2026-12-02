package com.example.mini1;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    EditText taskInput;
    Button addButton;
    RecyclerView recyclerView;

    ArrayList<Task> taskList;
    TaskAdapter taskAdapter;

    SharedPreferences preferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        taskInput = findViewById(R.id.taskInput);
        addButton = findViewById(R.id.addButton);
        recyclerView = findViewById(R.id.recyclerView);

        taskList = new ArrayList<>();

        preferences = getSharedPreferences("TodoData", MODE_PRIVATE);

        loadTasks();

        taskAdapter = new TaskAdapter(taskList, this::saveTasks);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(taskAdapter);

        addButton.setOnClickListener(v -> {

            String taskText = taskInput.getText().toString().trim();

            if (!taskText.isEmpty()) {

                Task newTask = new Task(taskText);

                taskList.add(newTask);

                taskAdapter.notifyItemInserted(taskList.size() - 1);

                taskInput.setText("");

                saveTasks();
            }
        });
    }

    private void saveTasks() {

        JSONArray jsonArray = new JSONArray();

        try {

            for (Task task : taskList) {

                JSONObject jsonObject = new JSONObject();

                jsonObject.put("title", task.getTitle());
                jsonObject.put("completed", task.isCompleted());

                jsonArray.put(jsonObject);
            }

            preferences.edit()
                    .putString("tasks", jsonArray.toString())
                    .apply();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void loadTasks() {

        String savedTasks = preferences.getString("tasks", "");

        if (savedTasks.isEmpty()) {
            return;
        }

        try {

            JSONArray jsonArray = new JSONArray(savedTasks);

            for (int i = 0; i < jsonArray.length(); i++) {

                JSONObject jsonObject = jsonArray.getJSONObject(i);

                String title = jsonObject.getString("title");
                boolean completed = jsonObject.getBoolean("completed");

                Task task = new Task(title);
                task.setCompleted(completed);

                taskList.add(task);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}