package com.example.outfitmate.storage;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.outfitmate.model.Item;
import com.example.outfitmate.model.Outfit;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.util.ArrayList;
import java.util.List;

public class DataManager {
    private static final String PREFS = "OutfitMatePrefs";
    private static final String KEY_ITEMS = "items";
    private static final String KEY_OUTFITS = "outfits";
    private static final Gson GSON = new Gson();

    public static List<Item> loadItems(Context ctx) {
        SharedPreferences sp = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        String json = sp.getString(KEY_ITEMS, "[]");
        return GSON.fromJson(json, new TypeToken<ArrayList<Item>>(){}.getType());
    }

    public static void saveItems(Context ctx, List<Item> items) {
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit().putString(KEY_ITEMS, GSON.toJson(items)).apply();
    }

    public static List<Outfit> loadOutfits(Context ctx) {
        SharedPreferences sp = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        String json = sp.getString(KEY_OUTFITS, "[]");
        return GSON.fromJson(json, new TypeToken<ArrayList<Outfit>>(){}.getType());
    }

    public static void saveOutfits(Context ctx, List<Outfit> outfits) {
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit().putString(KEY_OUTFITS, GSON.toJson(outfits)).apply();
    }
}
