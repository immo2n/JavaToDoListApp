package org.todolist.Object;

import java.util.Date;

public class Task {
    String type; // 'work, study, sports, movies, meditation'
    String description;
    Date date;
    boolean done;

    // Default constructor for Gson
    public Task() {
    }

    public Task(String type, String description, Date date, boolean done) {
        this.type = type;
        this.description = description;
        this.date = date;
        this.done = done;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Date getDate() {
        return date;
    }

    public void setDate(Date date) {
        this.date = date;
    }

    public boolean isDone() {
        return done;
    }

    public void setDone(boolean done) {
        this.done = done;
    }
}
