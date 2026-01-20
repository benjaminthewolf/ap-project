package com.example.final_project;

public class Booking {
    private int id;
    private String user;
    private String item;
    private String type;
    private String date;
    private String slot;
    private String status;

    public Booking(int id, String user, String item, String type, String date, String slot, String status) {
        this.id = id;
        this.user = user;
        this.item = item;
        this.type = type;
        this.date = date;
        this.slot = slot;
        this.status = status;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getUser() { return user; }
    public void setUser(String user) { this.user = user; }

    public String getItem() { return item; }
    public void setItem(String item) { this.item = item; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public String getSlot() { return slot; }
    public void setSlot(String slot) { this.slot = slot; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}