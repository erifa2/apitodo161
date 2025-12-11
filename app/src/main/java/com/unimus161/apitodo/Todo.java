package com.unimus161.apitodo;

public class Todo {

    private int id;
    private String title;
    private String created_at;
    private String deadline;   // jam / tenggat

    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getCreated_at() {
        return created_at;
    }

    public String getDeadline() {
        return deadline;
    }

    public void setDeadline(String deadline) {
        this.deadline = deadline;
    }
}
