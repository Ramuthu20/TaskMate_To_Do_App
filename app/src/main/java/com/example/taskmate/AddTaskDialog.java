package com.example.taskmate;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.Window;
import android.widget.Toast;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class AddTaskDialog extends Dialog {

    private TextInputEditText etTaskInput;
    private MaterialButton btnOk, btnCancel;
    private FirebaseFirestore db;
    private String userId;
    private OnTaskAddedListener listener;

    public interface OnTaskAddedListener {
        void onTaskAdded();
    }

    public AddTaskDialog(Context context, OnTaskAddedListener listener) {
        super(context);
        this.listener = listener;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setContentView(R.layout.dialog_add_task);

        // Transparent background + dim
        getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        getWindow().setDimAmount(0.5f);

        db = FirebaseFirestore.getInstance();
        userId = FirebaseAuth.getInstance().getCurrentUser().getUid();

        etTaskInput = findViewById(R.id.etTaskInput);
        btnOk = findViewById(R.id.btnOk);
        btnCancel = findViewById(R.id.btnCancel);

        btnOk.setOnClickListener(v -> addTask());
        btnCancel.setOnClickListener(v -> dismiss());
    }

    private void addTask() {
        String taskTitle = etTaskInput.getText().toString().trim();

        if (taskTitle.isEmpty()) {
            etTaskInput.setError("Please enter a task");
            etTaskInput.requestFocus();
            return;
        }

        Map<String, Object> task = new HashMap<>();
        task.put("title", taskTitle);
        task.put("completed", false);
        task.put("userId", userId);
        task.put("timestamp", System.currentTimeMillis());

        db.collection("tasks")
                .add(task)
                .addOnSuccessListener(ref -> {
                    Toast.makeText(getContext(), "Task added!", Toast.LENGTH_SHORT).show();
                    if (listener != null) listener.onTaskAdded();
                    dismiss();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(getContext(), "Failed: " + e.getMessage(),
                                Toast.LENGTH_SHORT).show());
    }
}