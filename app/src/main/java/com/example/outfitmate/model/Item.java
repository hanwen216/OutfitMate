package com.example.outfitmate.model;

public class Item {
    private String id;
    private String imageUri;
    private String category;
    private int warmth;

    private String name;

    public Item(String id, String imageUri, String category, int warmth) {
        this(id, imageUri, category, warmth, null);
    }

    public Item(String id, String imageUri, String category, int warmth, String name) {
        this.id = id;
        this.imageUri = imageUri;
        this.category = category;
        this.warmth = warmth;
        this.name = name;
    }

    public String getId() { return id; }
    public String getImageUri() { return imageUri; }
    public String getCategory() { return category; }
    public int getWarmth() { return warmth; }
    public void setWarmth(int warmth) { this.warmth = warmth; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String label() {
        String tail = id != null && id.length() >= 4 ? id.substring(id.length()-4) : id;
        String n = (name == null || name.trim().isEmpty()) ? "(未命名)" : name.trim();
        return n + " · " + category + " #" + tail + " (+" + warmth + "°)";
    }
}
