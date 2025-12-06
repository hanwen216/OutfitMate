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

import java.util.ArrayList;
import java.util.List;

public class ItemAdapter extends BaseAdapter {
    public interface OnDeleteClickListener { void onDelete(int position, Item item); }
    public interface OnEditClickListener   { void onEdit(int position, Item item); }

    private final List<Item> data;
    private final LayoutInflater inflater;
    private final Context ctx;
    private final OnDeleteClickListener deleteListener;
    private final OnEditClickListener editListener;

    public ItemAdapter(Context ctx, List<Item> data,
                       OnDeleteClickListener del, OnEditClickListener edit) {
        this.ctx = ctx;
        this.data = data;
        this.inflater = LayoutInflater.from(ctx);
        this.deleteListener = del;
        this.editListener = edit;
    }

    @Override public int getCount() { return data.size(); }
    @Override public Object getItem(int position) { return data.get(position); }
    @Override public long getItemId(int position) { return position; }

    static class VH {
        ImageView ivThumb;
        TextView tvName, tvWarmth;
        ImageButton btnDelete, btnEdit;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        VH h;
        if (convertView == null) {
            convertView = inflater.inflate(R.layout.item_row, parent, false);
            h = new VH();
            h.ivThumb   = convertView.findViewById(R.id.ivThumb);
            h.tvName= convertView.findViewById(R.id.tvName);
            h.tvWarmth  = convertView.findViewById(R.id.tvWarmth);
            h.btnDelete = convertView.findViewById(R.id.btnDelete);
            h.btnEdit   = convertView.findViewById(R.id.btnEdit);
            convertView.setTag(h);
        } else {
            h = (VH) convertView.getTag();
        }

        Item it = data.get(position);

        String name = it.getName();
        if (name == null || name.trim().isEmpty()) {
            name = "(未命名) · " + it.getCategory();
        }
        h.tvName.setText(name);

        h.tvWarmth.setText("保暖度 +" + Math.max(1, it.getWarmth()) + "°");

        String uri = it.getImageUri();
        if (uri != null && !uri.isEmpty()) {
            try { h.ivThumb.setImageURI(Uri.parse(uri)); }
            catch (Exception e) { h.ivThumb.setImageResource(android.R.drawable.ic_menu_report_image); }
        } else {
            h.ivThumb.setImageResource(android.R.drawable.ic_menu_report_image);
        }

        h.btnDelete.setOnClickListener(v -> {
            if (deleteListener != null) deleteListener.onDelete(position, it);
        });
        h.btnEdit.setOnClickListener(v -> {
            if (editListener != null) editListener.onEdit(position, it);
        });

        View.OnClickListener openDetail = v -> {
            Intent intent = new Intent(ctx, OutfitDetailActivity.class);
            intent.putExtra(OutfitDetailActivity.EXTRA_NAME, it.getCategory() + " 单品");
            intent.putExtra(OutfitDetailActivity.EXTRA_TOTAL, it.getWarmth());
            ArrayList<String> ids = new ArrayList<>();
            ids.add(it.getId()); // 让详情页按 id 去找图片/类别/保暖度
            intent.putStringArrayListExtra(OutfitDetailActivity.EXTRA_IDS, ids);
            ctx.startActivity(intent);
        };
        h.ivThumb.setOnClickListener(openDetail);
        h.tvName.setOnClickListener(openDetail);
        h.tvWarmth.setOnClickListener(openDetail);
        convertView.setOnClickListener(openDetail); // 想点整行也能进，就保留这行

        return convertView;
    }
}
