package com.example.proj1;

import android.annotation.SuppressLint;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.EditText;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.preference.PreferenceManager;

import com.google.android.material.button.MaterialButton;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class MainActivity4 extends AppCompatActivity {

    private static final String TODO_KEY = "todo_list";

    private EditText inputTask;
    private MaterialButton btnAdd;
    private RecyclerView recyclerView;

    private List<String> todoList;
    private ToDoAdapter adapter;

    private SharedPreferences prefs;
    private Gson gson;

    @SuppressLint("WrongViewCast")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main4);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        inputTask = findViewById(R.id.input_task);
        btnAdd = findViewById(R.id.btn_add);
        recyclerView = findViewById(R.id.recycler_todo);
        prefs = PreferenceManager.getDefaultSharedPreferences(this);

        gson = new Gson();

        loadTasks();

        adapter = new ToDoAdapter(todoList, position -> {
            todoList.remove(position);
            saveTasks();
            adapter.update(todoList);
        });

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        btnAdd.setOnClickListener(v -> {
            String task = inputTask.getText().toString().trim();
            if (!task.isEmpty()) {
                todoList.add(task);
                saveTasks();
                adapter.update(todoList);
                inputTask.setText("");
            }
        });
    }

    private void loadTasks() {
        String json = prefs.getString(TODO_KEY, null);
        Type type = new TypeToken<ArrayList<String>>() {}.getType();

        if (json == null) {
            todoList = new ArrayList<>();
        } else {
            todoList = gson.fromJson(json, type);
            if (todoList == null) {
                todoList = new ArrayList<>();
            }
        }
    }

    private void saveTasks() {
        String json = gson.toJson(todoList);
        prefs.edit().putString(TODO_KEY, json).apply();
    }
}
