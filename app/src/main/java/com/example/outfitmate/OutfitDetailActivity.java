package com.example.outfitmate;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.outfitmate.model.Item;
import com.example.outfitmate.storage.DataManager;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

public class OutfitDetailActivity extends AppCompatActivity {

    public static final String EXTRA_NAME = "extra_name";
    public static final String EXTRA_TOTAL = "extra_total";
    public static final String EXTRA_IDS   = "extra_ids";
    private static final String OUTER_NONE_ID = "__OUTER_NONE__";

    private LinearLayout llItems;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_outfit_detail);

        TextView tvTitle = findViewById(R.id.tvTitle);
        TextView tvTotal = findViewById(R.id.tvTotal);
        llItems          = findViewById(R.id.llItems);

        String name = getIntent().getStringExtra(EXTRA_NAME);
        int total   = getIntent().getIntExtra(EXTRA_TOTAL, 0);
        ArrayList<String> ids = getIntent().getStringArrayListExtra(EXTRA_IDS);

        tvTitle.setText(name == null ? "穿搭详情" : name);
        tvTotal.setText("总保暖度：" + total + "°");

        List<Item> all = DataManager.loadItems(this);
        if (ids != null && all != null) {
            for (String id : ids) {
                if (OUTER_NONE_ID.equals(id)) continue;
                Item target = null;
                for (Item it : all) {
                    if (id.equals(it.getId())) { target = it; break; }
                }
                if (target != null) addOneItem(target);
            }
        }
    }

    private void addOneItem(Item item) {

        ImageView iv = new ImageView(this);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(96), dp(96));
        lp.setMargins(0, dp(8), dp(12), dp(8));
        iv.setLayoutParams(lp);
        iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
        bindImage(iv, item.getImageUri());

        String nm = item.getName();
        if (nm == null || nm.trim().isEmpty()) nm = "(未命名)";
        TextView tv = new TextView(this);
        tv.setText(nm + " ·  保暖度 +" + item.getWarmth() + "°");
        tv.setTextSize(16f);

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.addView(iv);
        row.addView(tv);

        llItems.addView(row);

        ImageView divider = new ImageView(this);
        divider.setBackgroundColor(0xFFEAEAEA);
        LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(1));
        dlp.setMargins(0, dp(6), 0, dp(6));
        divider.setLayoutParams(dlp);
        llItems.addView(divider);
    }

    private void bindImage(ImageView iv, String uriStr) {
        if (uriStr == null || uriStr.isEmpty()) {
            iv.setImageResource(android.R.drawable.ic_menu_report_image);
            return;
        }
        try {
            Uri uri = Uri.parse(uriStr);
            iv.setImageURI(uri);
            if (iv.getDrawable() == null) throw new RuntimeException("null drawable");
        } catch (Exception e) {
            try {
                Uri uri = Uri.parse(uriStr);
                InputStream in = getContentResolver().openInputStream(uri);
                if (in != null) {
                    iv.setImageBitmap(BitmapFactory.decodeStream(in));
                    in.close();
                } else {
                    iv.setImageResource(android.R.drawable.ic_menu_report_image);
                }
            } catch (Exception ex) {
                iv.setImageResource(android.R.drawable.ic_menu_report_image);
            }
        }
    }

    private int dp(int v) {
        return Math.round(getResources().getDisplayMetrics().density * v);
    }
}
