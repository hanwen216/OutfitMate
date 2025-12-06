package com.example.outfitmate.model;

import java.util.ArrayList;
import java.util.List;

public class Outfit {
    private String name;
    private List<String> itemIds;
    private int totalWarmth;

    public Outfit() {
        this.name = "";
        this.itemIds = new ArrayList<>();
        this.totalWarmth = 0;
    }

    public Outfit(String name, List<String> itemIds, int totalWarmth) {
        this.name = name;
        this.itemIds = itemIds;
        this.totalWarmth = totalWarmth;
    }

    public String getName() { return name; }
    public List<String> getItemIds() { return itemIds; }
    public int getTotalWarmth() { return totalWarmth; }

    public void setName(String name) { this.name = name; }
    public void setItemIds(List<String> itemIds) { this.itemIds = itemIds; }
    public void setTotalWarmth(int totalWarmth) { this.totalWarmth = totalWarmth; }
}
