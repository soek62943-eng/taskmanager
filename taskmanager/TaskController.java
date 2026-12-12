package com.example.taskmanager;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    private final List<Task> tasks = new ArrayList<>();
    private final AtomicInteger idCounter = new AtomicInteger(1);

    public TaskController() {
        tasks.add(new Task(idCounter.getAndIncrement(), "Setup Spring Boot Project", true));
        tasks.add(new Task(idCounter.getAndIncrement(), "Build Task Tracker UI", false));
    }

    public static class Task {
        private int id;
        private String title;
        private boolean completed;

        public Task(int id, String title, boolean completed) {
            this.id = id;
            this.title = title;
            this.completed = completed;
        }

        public int getId() {
            return id;
        }

        public void setId(int id) {
            this.id = id;
        }

        public String getTitle() {
            return title;
        }

        public void setTitle(String title) {
            this.title = title;
        }

        public boolean isCompleted() {
            return completed;
        }

        public void setCompleted(boolean completed) {
            this.completed = completed;
        }
    }

    @GetMapping
    public List<Task> getAllTasks() {
        synchronized (tasks) {
            return new ArrayList<>(tasks);
        }
    }

    @PostMapping
    public ResponseEntity<?> createTask(@RequestBody Map<String, String> payload) {
        String title = payload.get("title");
        if (title == null || title.trim().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Title is required"));
        }
        Task created = new Task(idCounter.getAndIncrement(), title.trim(), false);
        synchronized (tasks) {
            tasks.add(created);
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> toggleTask(@PathVariable int id) {
        synchronized (tasks) {
            for (Task t : tasks) {
                if (t.getId() == id) {
                    t.setCompleted(!t.isCompleted());
                    return ResponseEntity.ok(t);
                }
            }
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "Task not found"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteTask(@PathVariable int id) {
        boolean removed;
        synchronized (tasks) {
            removed = tasks.removeIf(t -> t.getId() == id);
        }
        if (removed) {
            return ResponseEntity.ok(Map.of("deleted", true));
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "Task not found"));
    }
}