package com.example.c030_to_dolist_assignment2;

import android.app.AlertDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MainActivity extends AppCompatActivity {

    private DatabaseReference tasksRef;
    private TaskAdapter adapter;
    private final List<Task> taskList = new ArrayList<>();
    private RecyclerView recyclerView;
    private Button button;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tasksRef = FirebaseDatabase.getInstance().getReference("tasks");

        recyclerView = findViewById(R.id.recyclerView);
        button = findViewById(R.id.button);

        adapter = new TaskAdapter(taskList, this::showAddDialog);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        button.setOnClickListener(v -> showAddDialog(null));

        setupSwipeToDelete();
        listenForTasks();
    }

    private void listenForTasks() {
        tasksRef.orderByChild("priorityValue")
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        taskList.clear();
                        for (DataSnapshot child : snapshot.getChildren()) {
                            Task t = child.getValue(Task.class);
                            if (t != null) {
                                // ensure id is set (RTDB doesn't auto-inject key)
                                if (t.getId() == null || t.getId().isEmpty()) {
                                    t.setId(child.getKey());
                                }
                                taskList.add(t);
                            }
                        }
                        adapter.setTasks(taskList);
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Toast.makeText(MainActivity.this, "Load failed: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void setupSwipeToDelete() {
        ItemTouchHelper.SimpleCallback simpleCallback = new ItemTouchHelper.SimpleCallback(0,
                ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT) {
            @Override
            public boolean onMove(@NonNull RecyclerView rv, @NonNull RecyclerView.ViewHolder vh, @NonNull RecyclerView.ViewHolder target) {
                return false;
            }

            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder vh, int direction) {
                int pos = vh.getAdapterPosition();
                Task t = adapter.getTaskAt(pos);
                if (t != null && t.getId() != null) {
                    tasksRef.child(t.getId()).removeValue()
                            .addOnSuccessListener(aVoid -> Toast.makeText(MainActivity.this, "Deleted", Toast.LENGTH_SHORT).show())
                            .addOnFailureListener(ex -> Toast.makeText(MainActivity.this, "Delete failed: " + ex.getMessage(), Toast.LENGTH_SHORT).show());
                }
            }
        };
        new ItemTouchHelper(simpleCallback).attachToRecyclerView(recyclerView);
    }

    private void showAddDialog(@Nullable Task toEdit) {
        boolean isEdit = toEdit != null;
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View view = LayoutInflater.from(this).inflate(R.layout.dialogbox, null);
        builder.setView(view);

        EditText input = view.findViewById(R.id.input);
        RadioGroup rgPriority = view.findViewById(R.id.priority);
        RadioButton high = view.findViewById(R.id.high);
        RadioButton medium = view.findViewById(R.id.medium);
        RadioButton low = view.findViewById(R.id.low);

        if (isEdit) {
            input.setText(toEdit.getDescription());
            switch (toEdit.getPriority()) {
                case "High": high.setChecked(true); break;
                case "Medium": medium.setChecked(true); break;
                default: low.setChecked(true); break;
            }
        } else {
            medium.setChecked(true);
        }

        builder.setTitle(isEdit ? "Edit Task" : "Add Task");
        builder.setPositiveButton(isEdit ? "Update" : "Add", (d, which) -> {});
        builder.setNegativeButton("Cancel", (d, which) -> {});

        AlertDialog dialog = builder.create();
        dialog.setOnShowListener(dlg -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String description = input.getText().toString().trim();
            if (TextUtils.isEmpty(description)) {
                input.setError("Enter description");
                return;
            }

            int checkedId = rgPriority.getCheckedRadioButtonId();
            String priorityStr = "Medium";
            int priorityValue = 2;
            if (checkedId == R.id.high) { priorityStr = "High"; priorityValue = 1; }
            else if (checkedId == R.id.medium) { priorityStr = "Medium"; priorityValue = 2; }
            else if (checkedId == R.id.low) { priorityStr = "Low"; priorityValue = 3; }

            if (isEdit) {
                Task updateTask = toEdit;
                updateTask.setDescription(description);
                updateTask.setPriority(priorityStr);
                updateTask.setPriorityValue(priorityValue);

                Map<String, Object> updates = new HashMap<>();
                updates.put("description", description);
                updates.put("priority", priorityStr);
                updates.put("priorityValue", priorityValue);

                tasksRef.child(updateTask.getId()).updateChildren(updates)
                        .addOnSuccessListener(aVoid -> Toast.makeText(MainActivity.this, "Updated", Toast.LENGTH_SHORT).show())
                        .addOnFailureListener(ex -> Toast.makeText(MainActivity.this, "Update failed: " + ex.getMessage(), Toast.LENGTH_SHORT).show());

                dialog.dismiss();
            } else {
                String id = tasksRef.push().getKey();
                if (id == null) {
                    Toast.makeText(MainActivity.this, "Failed to create id", Toast.LENGTH_SHORT).show();
                    return;
                }
                Task newTask = new Task(id, description, priorityStr, priorityValue);
                tasksRef.child(id).setValue(newTask)
                        .addOnSuccessListener(aVoid -> Toast.makeText(MainActivity.this, "Task added", Toast.LENGTH_SHORT).show())
                        .addOnFailureListener(ex -> Toast.makeText(MainActivity.this, "Add failed: " + ex.getMessage(), Toast.LENGTH_SHORT).show());

                dialog.dismiss();
            }
        }));

        dialog.show();
    }
}
