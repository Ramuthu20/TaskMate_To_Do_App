package com.example.taskmate;

import android.content.Intent;
import android.graphics.Paint;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.checkbox.MaterialCheckBox;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

public class MainActivity extends AppCompatActivity {

    private MaterialButton btnEditTasks;
    private LinearLayout tasksContainerLayout;
    private TextView txtCompletedCount, txtPendingCount;
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;
    private String userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();
        userId = mAuth.getCurrentUser().getUid();

        btnEditTasks = findViewById(R.id.btnEditTasks);
        tasksContainerLayout = findViewById(R.id.tasksContainerLayout);
        txtCompletedCount = findViewById(R.id.txtCompletedCount);
        txtPendingCount = findViewById(R.id.txtPendingCount);

        // Open Add Task Dialog
        btnEditTasks.setOnClickListener(v -> {
            AddTaskDialog dialog = new AddTaskDialog(MainActivity.this, () -> loadTasks());
            dialog.show();
        });

        // Bottom Navigation
        BottomNavigationView bottomNav = findViewById(R.id.bottomNavigationView);
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_tasks) {
                return true;
            } else if (id == R.id.nav_about) {
                startActivity(new Intent(MainActivity.this, DevInfoActivity.class));
                return true;
            } else if (id == R.id.nav_profile) {
                startActivity(new Intent(MainActivity.this, UserInfoActivity.class));
                return true;
            }
            return false;
        });

        loadTasks();
    }

    private void loadTasks() {
        db.collection("tasks")
                .whereEqualTo("userId", userId)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    tasksContainerLayout.removeAllViews();
                    int completed = 0;
                    int pending = 0;

                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        String taskId = doc.getId();
                        String title = doc.getString("title");
                        Boolean isCompleted = doc.getBoolean("completed");
                        if (isCompleted == null) isCompleted = false;

                        if (isCompleted) completed++;
                        else pending++;

                        addTaskView(taskId, title, isCompleted);
                    }

                    txtCompletedCount.setText(String.valueOf(completed));
                    txtPendingCount.setText(String.valueOf(pending));
                });
    }

    private void addTaskView(String taskId, String title, boolean isCompleted) {
        View taskView = getLayoutInflater().inflate(R.layout.item_task,
                tasksContainerLayout, false);

        MaterialCheckBox checkBox = taskView.findViewById(R.id.taskCheckBox);
        TextView taskTitle = taskView.findViewById(R.id.taskTitle);
        ImageView btnDelete = taskView.findViewById(R.id.btnDeleteTask);

        taskTitle.setText(title);

        // Set checked without triggering listener
        checkBox.setOnCheckedChangeListener(null);
        checkBox.setChecked(isCompleted);

        // Strike through text when completed
        if (isCompleted) {
            taskTitle.setPaintFlags(taskTitle.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
        } else {
            taskTitle.setPaintFlags(taskTitle.getPaintFlags() & (~Paint.STRIKE_THRU_TEXT_FLAG));
        }

        // Set listener after checked state
        checkBox.setOnCheckedChangeListener((btn, checked) -> {
            db.collection("tasks").document(taskId)
                    .update("completed", checked)
                    .addOnSuccessListener(v -> loadTasks());
        });

        // Delete task
        btnDelete.setOnClickListener(v -> {
            db.collection("tasks").document(taskId)
                    .delete()
                    .addOnSuccessListener(unused -> loadTasks());
        });

        tasksContainerLayout.addView(taskView);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadTasks();
        // Reset bottom nav to Tasks tab
        BottomNavigationView bottomNav = findViewById(R.id.bottomNavigationView);
        bottomNav.setSelectedItemId(R.id.nav_tasks);
    }
}