package com.example.aplicaciondospuntodos;

import java.io.Serializable;

public class Post implements Serializable {  // 🔹 Agregamos "implements Serializable"
    private int id;
    private String title;
    private String body;

    public int getId() { return id; }
    public String getTitle() { return title; }
    public String getBody() { return body; }

    @Override
    public String toString() {
        return id + ". " + title;
    }
}