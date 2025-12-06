package com.example.outfitmate.ui;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import com.example.outfitmate.OutfitDetailActivity;
import com.example.outfitmate.R;
import com.example.outfitmate.model.Item;
import com.example.outfitmate.model.Outfit;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class OutfitAdapter extends BaseAdapter {
    public interface OnDeleteClickListener { void onDelete(int position, Outfit o); }

    private final List<Outfit> data;
    private final Map<String, Item> itemMap; // id -> Item，加速查找
    private final LayoutInflater inflater;
    private final OnDeleteClickListener listener;

    public OutfitAdapter(Context ctx, List<Outfit> data, List<Item> allItems, OnDeleteClickListener l) {
        this.data = data;
        this.inflater = LayoutInflater.from(ctx);
        this.listener = l;
        this.itemMap = new HashMap<>();
        if (allItems != null) for (Item it : allItems) itemMap.put(it.getId(), it);
    }

    @Override public int getCount() { return data == null ? 0 : data.size(); }
    @Override public Object getItem(int position) { return data.get(position); }
    @Override public long getItemId(int position) { return position; }

    static class VH {
        ImageView ivTop, ivBottom, ivOuter, ivShoes;
        TextView tvTitle;
        ImageButton btnDelete;
        View root;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        VH h;
        if (convertView == null) {
            convertView = inflater.inflate(R.layout.outfit_row, parent, false);
            h = new VH();
            h.root = convertView;
            h.ivTop = convertView.findViewById(R.id.ivTop);
            h.ivBottom = convertView.findViewById(R.id.ivBottom);
            h.ivOuter = convertView.findViewById(R.id.ivOuter);
            h.ivShoes = convertView.findViewById(R.id.ivShoes);
            h.tvTitle = convertView.findViewById(R.id.tvTitle);
            h.btnDelete = convertView.findViewById(R.id.btnDeleteOutfit);
            convertView.setTag(h);
        } else {
            h = (VH) convertView.getTag();
        }

        final Outfit o = data.get(position);
        h.tvTitle.setText(o.getName() + " · 保暖度 " + o.getTotalWarmth() + "°");

        setImage(h.ivTop, null);
        setImage(h.ivBottom, null);
        setImage(h.ivOuter, null);
        setImage(h.ivShoes, null);

        if (o.getItemIds() != null) {
            for (String id : o.getItemIds()) {
                Item it = itemMap.get(id);
                if (it == null) continue;
                switch (it.getCategory()) {
                    case "TOP":    setImage(h.ivTop, it.getImageUri());    break;
                    case "BOTTOM": setImage(h.ivBottom, it.getImageUri()); break;
                    case "OUTER":  setImage(h.ivOuter, it.getImageUri());  break;
                    case "SHOES":  setImage(h.ivShoes, it.getImageUri());  break;
                }
            }
        }

        h.btnDelete.setOnClickListener(v -> { if (listener != null) listener.onDelete(position, o); });

        View.OnClickListener goDetail = v -> openDetail(v.getContext(), o);
        h.tvTitle.setOnClickListener(goDetail);
        h.ivTop.setOnClickListener(goDetail);
        h.ivBottom.setOnClickListener(goDetail);
        h.ivOuter.setOnClickListener(goDetail);
        h.ivShoes.setOnClickListener(goDetail);

        return convertView;
    }

    private void openDetail(Context ctx, Outfit o) {
        Intent it = new Intent(ctx, OutfitDetailActivity.class);
        it.putExtra(OutfitDetailActivity.EXTRA_NAME, o.getName());
        it.putExtra(OutfitDetailActivity.EXTRA_TOTAL, o.getTotalWarmth());
        ArrayList<String> ids = new ArrayList<>(
                o.getItemIds() == null ? Collections.emptyList() : o.getItemIds()
        );
        it.putStringArrayListExtra(OutfitDetailActivity.EXTRA_IDS, ids);
        ctx.startActivity(it);
    }

    private void setImage(ImageView iv, String uriStr) {
        if (uriStr != null && !uriStr.isEmpty()) {
            try { iv.setImageURI(Uri.parse(uriStr)); }
            catch (Exception e) { iv.setImageResource(android.R.drawable.ic_menu_report_image); }
        } else {
            iv.setImageResource(android.R.drawable.ic_menu_report_image);
        }
    }
}
