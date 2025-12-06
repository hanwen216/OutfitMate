package com.example.outfitmate.ui;

import android.content.Context;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import com.example.outfitmate.R;
import com.example.outfitmate.model.Item;

import java.util.List;

public class ItemSpinnerAdapter extends BaseAdapter {
    private final Context ctx;
    private final List<Item> data;
    private final String placeholder; // 如 "BOTTOM（暂无）"
    private final LayoutInflater inflater;

    public ItemSpinnerAdapter(Context ctx, List<Item> data, String placeholder) {
        this.ctx = ctx;
        this.data = data;
        this.placeholder = placeholder;
        this.inflater = LayoutInflater.from(ctx);
    }

    @Override public int getCount() { return Math.max(1, data.size()); } // 无数据也返回1（占位）
    @Override public Object getItem(int position) { return data.size() == 0 ? null : data.get(position); }
    @Override public long getItemId(int position) { return position; }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        View v = inflater.inflate(R.layout.spinner_selected_image, parent, false);
        ImageView iv = v.findViewById(R.id.ivSelected);
        TextView tv = v.findViewById(R.id.tvPlaceholder);

        if (data.size() == 0) {
            iv.setVisibility(View.GONE);
            tv.setVisibility(View.VISIBLE);
            tv.setText(placeholder);
        } else {
            Item it = data.get(position);
            iv.setVisibility(View.VISIBLE);
            tv.setVisibility(View.GONE);
            String uri = it.getImageUri();
            if (uri != null && !uri.isEmpty()) {
                try { iv.setImageURI(Uri.parse(uri)); }
                catch (Exception e) { iv.setImageResource(android.R.drawable.ic_menu_report_image); }
            } else {
                iv.setImageResource(android.R.drawable.ic_menu_report_image);
            }
        }
        return v;
    }

    @Override
    public View getDropDownView(int position, View convertView, ViewGroup parent) {
        View v = inflater.inflate(R.layout.spinner_dropdown_row, parent, false);
        ImageView iv = v.findViewById(R.id.ivThumb);
        TextView tv = v.findViewById(R.id.tvLabel);

        if (data.size() == 0) {
            iv.setVisibility(View.GONE);
            tv.setText(placeholder);
        } else {
            Item it = data.get(position);
            tv.setText(it.getCategory() + " (+" + it.getWarmth() + "°)");
            String uri = it.getImageUri();
            if (uri != null && !uri.isEmpty()) {
                try { iv.setImageURI(Uri.parse(uri)); }
                catch (Exception e) { iv.setImageResource(android.R.drawable.ic_menu_report_image); }
            } else {
                iv.setImageResource(android.R.drawable.ic_menu_report_image);
            }
        }
        return v;
    }

    public boolean hasData() { return data != null && !data.isEmpty(); }
}
