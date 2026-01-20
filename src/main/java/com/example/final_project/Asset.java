package com.example.final_project;

public class Asset {
    private int id;
    private String name;
    private String detail;
    private String type;
    private int quantity;
    private int isMaintenance;
    private String imagePath;

    public Asset(int id, String name, String detail, String type, int quantity, int isMaintenance, String imagePath) {
        this.id = id;
        this.name = name;
        this.detail = detail;
        this.type = type;
        this.quantity = quantity;
        this.isMaintenance = isMaintenance;
        this.imagePath = imagePath;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDetail() { return detail; }
    public void setDetail(String detail) { this.detail = detail; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public int getIsMaintenance() { return isMaintenance; }
    public void setIsMaintenance(int isMaintenance) { this.isMaintenance = isMaintenance; }

    public String getImagePath() { return imagePath; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }
}