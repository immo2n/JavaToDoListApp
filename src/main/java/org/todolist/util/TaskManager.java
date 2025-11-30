package org.todolist.util;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import org.todolist.Object.Task;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.security.MessageDigest;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class TaskManager {
    private static final String DATA_FOLDER = "data";
    private static final Gson gson = new GsonBuilder().setPrettyPrinting().create();
    private static final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");

    /**
     * Generate MD5 hash of the current date
     */
    public static String getDateHash(Date date) {
        try {
            String dateString = dateFormat.format(date);
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] hashBytes = md.digest(dateString.getBytes());
            
            StringBuilder sb = new StringBuilder();
            for (byte b : hashBytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Get the filename for a given date (using MD5 hash)
     */
    public static String getFileNameForDate(Date date) {
        String hash = getDateHash(date);
        return hash + ".json";
    }

    /**
     * Ensure data folder exists
     */
    private static void ensureDataFolder() {
        File folder = new File(DATA_FOLDER);
        if (!folder.exists()) {
            folder.mkdirs();
        }
    }

    /**
     * Save tasks for a specific date
     */
    public static void saveTasks(Date date, List<Task> tasks) {
        ensureDataFolder();
        String fileName = getFileNameForDate(date);
        File file = new File(DATA_FOLDER, fileName);

        try (FileWriter writer = new FileWriter(file)) {
            gson.toJson(tasks, writer);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Load tasks for a specific date
     */
    public static List<Task> loadTasks(Date date) {
        ensureDataFolder();
        String fileName = getFileNameForDate(date);
        File file = new File(DATA_FOLDER, fileName);

        if (!file.exists()) {
            return new ArrayList<>();
        }

        try (FileReader reader = new FileReader(file)) {
            java.lang.reflect.Type listType = new TypeToken<List<Task>>(){}.getType();
            List<Task> tasks = gson.fromJson(reader, listType);
            return tasks != null ? tasks : new ArrayList<>();
        } catch (IOException e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    /**
     * Add a new task to the current date's tasks
     */
    public static void addTask(Task task) {
        Date taskDate = task.getDate() != null ? task.getDate() : new Date();
        List<Task> tasks = loadTasks(taskDate);
        tasks.add(task);
        saveTasks(taskDate, tasks);
    }

    /**
     * Get tasks for today
     */
    public static List<Task> getTodayTasks() {
        return loadTasks(new Date());
    }

    /**
     * Update a task (e.g., mark as done)
     */
    public static void updateTask(Date date, Task updatedTask) {
        List<Task> tasks = loadTasks(date);
        for (int i = 0; i < tasks.size(); i++) {
            Task task = tasks.get(i);
            // Match by description and type (simple matching, could be improved)
            if (task.getDescription().equals(updatedTask.getDescription()) &&
                task.getType().equals(updatedTask.getType()) &&
                task.getDate() != null && updatedTask.getDate() != null &&
                dateFormat.format(task.getDate()).equals(dateFormat.format(updatedTask.getDate()))) {
                tasks.set(i, updatedTask);
                break;
            }
        }
        saveTasks(date, tasks);
    }

    /**
     * Update task by index (more reliable)
     */
    public static void updateTaskByIndex(Date date, int index, Task updatedTask) {
        List<Task> tasks = loadTasks(date);
        if (index >= 0 && index < tasks.size()) {
            tasks.set(index, updatedTask);
            saveTasks(date, tasks);
        }
    }

    /**
     * Delete task by index
     */
    public static void deleteTaskByIndex(Date date, int index) {
        List<Task> tasks = loadTasks(date);
        if (index >= 0 && index < tasks.size()) {
            tasks.remove(index);
            saveTasks(date, tasks);
        }
    }
}

