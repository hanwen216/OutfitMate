package com.example.outfitmate;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.view.View; // 用到分割线 View
import android.widget.Button;
import android.widget.EditText;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.outfitmate.model.Item;
import com.example.outfitmate.model.Outfit;
import com.example.outfitmate.storage.DataManager;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TemperatureActivity extends AppCompatActivity {

    public static final String EXTRA_TEMP = "extra_temp";
    private static final String OUTER_NONE_ID = "__OUTER_NONE__";

    private EditText etTemperature;
    private TextView tvTargetWarmth;
    private LinearLayout llResultList;

    private List<Outfit> allOutfits;
    private List<Item> allItems;

    private boolean didAutoOnce = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_temperature);

        etTemperature   = findViewById(R.id.etTemperature);
        tvTargetWarmth  = findViewById(R.id.tvTargetWarmth);
        llResultList    = findViewById(R.id.llResultList);

        Button btnGenerate = findViewById(R.id.btnGenerate);
        btnGenerate.setOnClickListener(v -> generate());

        String tempFromIntent = getIntent().getStringExtra(EXTRA_TEMP);
        if (tempFromIntent != null && tempFromIntent.trim().length() > 0) {
            etTemperature.setText(tempFromIntent.trim());
            llResultList.post(() -> {
                if (!didAutoOnce) {
                    didAutoOnce = true;
                    generate();
                }
            });
        } else {
            llResultList.post(() -> {
                String s = etTemperature.getText().toString().trim();
                if (!didAutoOnce && s.length() > 0) {
                    didAutoOnce = true;
                    generate();
                }
            });
        }
    }

    @Override
    protected void onNewIntent(android.content.Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        String tempFromIntent = getIntent().getStringExtra(EXTRA_TEMP);
        if (tempFromIntent != null && tempFromIntent.trim().length() > 0) {
            etTemperature.setText(tempFromIntent.trim());
            llResultList.post(() -> {
                didAutoOnce = true;
                generate();
            });
        }
    }

    private void generate() {
        String input = etTemperature.getText().toString().trim();
        if (input.isEmpty()) {
            Toast.makeText(this, "请输入当前温度（°C）", Toast.LENGTH_SHORT).show();
            return;
        }
        int t;
        try {
            t = Integer.parseInt(input);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "温度格式不正确", Toast.LENGTH_SHORT).show();
            return;
        }

        final int target = Math.max(1, 25 - t);
        tvTargetWarmth.setText("目标保暖度：" + target + "°");

        allOutfits = DataManager.loadOutfits(this);
        allItems   = DataManager.loadItems(this);

        llResultList.removeAllViews();

        if (allOutfits == null || allOutfits.isEmpty()) {
            addEmptyLine("暂无已保存穿搭。");
            return;
        }

        final Map<String, Item> id2Item = new HashMap<>();
        final Map<String, String> id2Uri = new HashMap<>();
        if (allItems != null) {
            for (Item it : allItems) {
                id2Item.put(it.getId(), it);
                id2Uri.put(it.getId(), it.getImageUri());
            }
        }

        List<Outfit> top = new ArrayList<>(allOutfits);
        Collections.sort(top, new Comparator<Outfit>() {
            @Override
            public int compare(Outfit o1, Outfit o2) {
                return Integer.compare(
                        Math.abs(o1.getTotalWarmth() - target),
                        Math.abs(o2.getTotalWarmth() - target)
                );
            }
        });
        if (top.size() > 3) top = top.subList(0, 3);

        int idx = 1;
        for (Outfit o : top) {
            addOneRecommendation(idx++, o, id2Item, id2Uri);
        }
    }

    private void addOneRecommendation(int index,
                                      Outfit outfit,
                                      Map<String, Item> id2Item,
                                      Map<String, String> id2Uri) {
        String name = outfit.getName();
        if (name == null || name.length() == 0) name = "未命名穿搭";

        TextView title = new TextView(this);
        title.setText(index + ". " + name + "  总保暖度 " + outfit.getTotalWarmth() + "°");
        title.setTextSize(16f);
        title.setPadding(0, dp(8), 0, dp(4));
        llResultList.addView(title);

        HorizontalScrollView hsv = new HorizontalScrollView(this);
        hsv.setHorizontalScrollBarEnabled(false);

        LinearLayout strip = new LinearLayout(this);
        strip.setOrientation(LinearLayout.HORIZONTAL);
        strip.setPadding(dp(4), dp(4), dp(4), dp(8));
        hsv.addView(strip);
        llResultList.addView(hsv);

        List<String> ids = outfit.getItemIds();
        if (ids != null && !ids.isEmpty()) {
            for (String itemId : ids) {
                if (OUTER_NONE_ID.equals(itemId)) continue;

                ImageView iv = new ImageView(this);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(96), dp(96));
                lp.setMargins(dp(6), dp(4), dp(6), dp(4));
                iv.setLayoutParams(lp);
                iv.setScaleType(ImageView.ScaleType.CENTER_CROP);

                String uriStr = null;
                Item item = id2Item.get(itemId);
                if (item != null && item.getImageUri() != null && !item.getImageUri().isEmpty()) {
                    uriStr = item.getImageUri();
                } else {
                    uriStr = id2Uri.get(itemId);
                }

                bindImage(iv, uriStr);
                strip.addView(iv);
            }
        }

        View divider = new View(this);
        LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(1));
        dlp.setMargins(0, dp(8), 0, dp(8));
        divider.setLayoutParams(dlp);
        divider.setBackgroundColor(0xFFE0E0E0);
        llResultList.addView(divider);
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
                    Bitmap bmp = BitmapFactory.decodeStream(in);
                    iv.setImageBitmap(bmp);
                    in.close();
                } else {
                    iv.setImageResource(android.R.drawable.ic_menu_report_image);
                }
            } catch (Exception ex) {
                iv.setImageResource(android.R.drawable.ic_menu_report_image);
            }
        }
    }

    private void addEmptyLine(String msg) {
        TextView tv = new TextView(this);
        tv.setText(msg);
        tv.setTextSize(16f);
        tv.setPadding(0, dp(12), 0, dp(12));
        llResultList.addView(tv);
    }

    private int dp(int v) {
        return Math.round(getResources().getDisplayMetrics().density * v);
    }
}
