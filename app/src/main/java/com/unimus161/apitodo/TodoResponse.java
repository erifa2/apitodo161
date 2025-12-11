package com.unimus161.apitodo;

import java.util.List;

public class TodoResponse {
    public boolean status;
    public String message;
    private List<Todo> data;

    public List<Todo> getData() {
        return data;
    }
}
