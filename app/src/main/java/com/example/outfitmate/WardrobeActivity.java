package com.example.outfitmate;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.AdapterView;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.example.outfitmate.model.Item;
import com.example.outfitmate.model.Outfit;
import com.example.outfitmate.storage.DataManager;
import com.example.outfitmate.ui.ItemAdapter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class WardrobeActivity extends AppCompatActivity {

    private ImageView ivPreview;
    private Spinner spCategory;
    private SeekBar seekWarmth;
    private TextView tvWarmth;
    private ListView lvItems;
    private EditText etItemName;
    private EditText etSearch;

    private Uri pickedImageUri = null;
    private Uri cameraOutputUri = null;

    private List<Item> itemsAll;
    private final List<Item> itemsShown = new ArrayList<>();
    private ItemAdapter itemAdapter;

    private final ActivityResultLauncher<String[]> pickFromFiles =
            registerForActivityResult(new ActivityResultContracts.OpenDocument(), uri -> {
                if (uri != null) {
                    try {
                        getContentResolver().takePersistableUriPermission(
                                uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
                    } catch (Exception ignored) {}
                    pickedImageUri = uri;
                    ivPreview.setImageURI(uri);
                }
            });
    private final ActivityResultLauncher<Uri> takePhoto =
            registerForActivityResult(new ActivityResultContracts.TakePicture(), success -> {
                if (success && cameraOutputUri != null) {
                    pickedImageUri = cameraOutputUri;
                    ivPreview.setImageURI(pickedImageUri);
                    Toast.makeText(this, "已保存到相册：Pictures/OutfitMate", Toast.LENGTH_SHORT).show();
                } else {
                    if (cameraOutputUri != null) {
                        try { getContentResolver().delete(cameraOutputUri, null, null); } catch (Exception ignored) {}
                    }
                }
                cameraOutputUri = null;
            });
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_wardrobe);

        ivPreview   = findViewById(R.id.ivPreview);
        spCategory  = findViewById(R.id.spCategory);
        seekWarmth  = findViewById(R.id.seekWarmth);
        tvWarmth    = findViewById(R.id.tvWarmth);
        lvItems     = findViewById(R.id.lvItems);
        etItemName  = findViewById(R.id.etItemName);
        etSearch    = findViewById(R.id.etSearch);

        itemsAll = DataManager.loadItems(this);

        itemAdapter = new ItemAdapter(
                this, itemsShown,
                (pos, item) -> confirmCascadeDelete(item),
                (pos, item) -> showEditWarmthDialog(item)
        );
        lvItems.setAdapter(itemAdapter);

        lvItems.setOnItemClickListener((parent, view, position, id) -> {
            if (position < 0 || position >= itemsShown.size()) return;
            Item item = itemsShown.get(position);

            Intent intent = new Intent(WardrobeActivity.this, OutfitDetailActivity.class);
            intent.putExtra(OutfitDetailActivity.EXTRA_NAME, item.getCategory() + " 单品详情");
            intent.putExtra(OutfitDetailActivity.EXTRA_TOTAL, item.getWarmth());
            ArrayList<String> ids = new ArrayList<>();
            ids.add(item.getId());
            intent.putStringArrayListExtra(OutfitDetailActivity.EXTRA_IDS, ids);

            startActivity(intent);
        });

        etSearch.setText("");
        etSearch.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) {
            }
        });

        findViewById(R.id.btnSearch).setOnClickListener(v -> {
            refilter(getSelectedCategory());
        });

        etSearch.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                refilter(getSelectedCategory());
                return true;
            }
            return false;
        });

        seekWarmth.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar s, int value, boolean fromUser) {
                tvWarmth.setText("保暖度：" + Math.max(1, value));
            }
            public void onStartTrackingTouch(SeekBar s) {}
            public void onStopTrackingTouch(SeekBar s) {}
        });

        findViewById(R.id.btnPickImage).setOnClickListener(v -> showImagePickerChoice());

        findViewById(R.id.btnAddItem).setOnClickListener(v -> addItem());

        findViewById(R.id.btnWarmthGuide).setOnClickListener(v -> showWarmthGuide());

        spCategory.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                refilter(getSelectedCategory());
            }
            @Override public void onNothingSelected(AdapterView<?> parent) { }
        });

        refilter(getSelectedCategory());
    }

    private void showImagePickerChoice() {
        String[] options = {"拍照", "从文件选择"};
        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("选择图片")
                .setItems(options, (d, which) -> {
                    if (which == 0) { // 拍照
                        cameraOutputUri = createImageUri();
                        if (cameraOutputUri != null) {
                            takePhoto.launch(cameraOutputUri);
                        } else {
                            Toast.makeText(this, "无法创建图片保存位置", Toast.LENGTH_SHORT).show();
                        }
                    } else {          // 从文件选择
                        pickFromFiles.launch(new String[]{"image/*"});
                    }
                })
                .show();
    }

    private Uri createImageUri() {
        try {
            String name = "outfit_" + System.currentTimeMillis() + ".jpg";
            ContentValues values = new ContentValues();
            values.put(MediaStore.Images.Media.DISPLAY_NAME, name);
            values.put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg");
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                values.put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/OutfitMate");
                values.put(MediaStore.Images.Media.IS_PENDING, 0);
            }
            ContentResolver cr = getContentResolver();
            return cr.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    private String getSelectedCategory() {
        return spCategory.getSelectedItem() == null ? "TOP" : spCategory.getSelectedItem().toString();
    }

    private void refilter(String category) {
        itemsShown.clear();

        String key = etSearch == null ? "" : etSearch.getText().toString().trim().toLowerCase();

        if (itemsAll != null) {
            for (Item it : itemsAll) {
                if (!category.equals(it.getCategory())) continue;
                String name = null;
                try {
                    java.lang.reflect.Method m = it.getClass().getMethod("getName");
                    Object v = m.invoke(it);
                    name = (v == null) ? "" : v.toString();
                } catch (Exception ignore) {
                    name = "";
                }

                if (key.isEmpty() || name.toLowerCase().contains(key)) {
                    itemsShown.add(it);
                }
            }
        }
        itemAdapter.notifyDataSetChanged();
    }

    private void addItem() {
        String cat = getSelectedCategory();
        int w = Math.max(1, seekWarmth.getProgress());
        String id = String.valueOf(System.currentTimeMillis());
        String uriString = pickedImageUri == null ? "" : pickedImageUri.toString();

        String name = etItemName.getText() == null ? "" : etItemName.getText().toString().trim();
        if (name.isEmpty()) {
            int idx = (itemsAll == null ? 0 : itemsAll.size()) + 1;
            name = cat + " " + idx;
        }

        Item item = new Item(id, uriString, cat, w, name);
        if (itemsAll == null) itemsAll = new ArrayList<>();
        itemsAll.add(item);
        DataManager.saveItems(this, itemsAll);

        if (cat.equals(getSelectedCategory())) {
            itemsShown.add(item);
            itemAdapter.notifyDataSetChanged();
        }
        Toast.makeText(this, "已添加到衣柜（" + cat + "）", Toast.LENGTH_SHORT).show();

        pickedImageUri = null;
        ivPreview.setImageResource(android.R.drawable.ic_menu_report_image);
        seekWarmth.setProgress(1);
        etItemName.setText("");
    }

    private void showEditWarmthDialog(Item item) {
        View panel = getLayoutInflater().inflate(R.layout.dialog_edit_warmth, null);
        SeekBar sb = panel.findViewById(R.id.dgSeek);
        TextView tv = panel.findViewById(R.id.dgValue);

        sb.setMax(9);
        sb.setProgress(Math.max(1, item.getWarmth()));
        tv.setText(String.valueOf(Math.max(1, item.getWarmth())));
        sb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar s, int p, boolean f) { tv.setText(String.valueOf(Math.max(1,p))); }
            public void onStartTrackingTouch(SeekBar s) {}
            public void onStopTrackingTouch(SeekBar s) {}
        });

        new AlertDialog.Builder(this)
                .setTitle("修改保暖度（" + item.getCategory() + "）")
                .setView(panel)
                .setPositiveButton("保存", (d, w) -> {
                    int newWarmth = Math.max(1, sb.getProgress());
                    item.setWarmth(newWarmth);
                    DataManager.saveItems(this, itemsAll);
                    refilter(getSelectedCategory());
                    recalcAndSaveOutfits();
                    Toast.makeText(this, "已更新保暖度为 +" + newWarmth + "°", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("取消", null)
                .show();
    }

    private void confirmCascadeDelete(Item item) {
        List<Outfit> outfits = DataManager.loadOutfits(this);
        int affected = 0;
        if (outfits != null) {
            for (Outfit o : outfits) {
                if (o.getItemIds() != null && o.getItemIds().contains(item.getId())) {
                    affected++;
                }
            }
        }
        final int affectedFinal = affected;

        String msg = affectedFinal == 0
                ? "确定删除该单品吗？"
                : "将同时删除包含该单品的 " + affectedFinal + " 套穿搭。确定继续？";

        new AlertDialog.Builder(this)
                .setTitle("删除单品")
                .setMessage(msg)
                .setPositiveButton("删除", (d, w) -> {
                    cascadeDeleteItemAndOutfits(item);
                    Toast.makeText(
                            WardrobeActivity.this,
                            "已删除单品" + (affectedFinal > 0 ? "及 " + affectedFinal + " 套穿搭" : ""),
                            Toast.LENGTH_SHORT
                    ).show();
                })
                .setNegativeButton("取消", null)
                .show();
    }

    private void cascadeDeleteItemAndOutfits(Item item) {
        if (itemsAll != null) {
            itemsAll.remove(item);
            DataManager.saveItems(this, itemsAll);
        }
        refilter(getSelectedCategory());

        List<Outfit> outfits = DataManager.loadOutfits(this);
        if (outfits != null && !outfits.isEmpty()) {
            List<Outfit> kept = new ArrayList<>();
            for (Outfit o : outfits) {
                if (o.getItemIds() == null || !o.getItemIds().contains(item.getId())) {
                    kept.add(o);
                }
            }
            DataManager.saveOutfits(this, kept);
        }
    }

    private void recalcAndSaveOutfits() {
        List<Outfit> outfits = DataManager.loadOutfits(this);
        if (outfits == null || outfits.isEmpty()) return;

        Map<String, Integer> wmap = new HashMap<>();
        if (itemsAll != null) {
            for (Item it : itemsAll) wmap.put(it.getId(), it.getWarmth());
        }

        List<Outfit> updated = new ArrayList<>();
        for (Outfit o : outfits) {
            int total = 0;
            if (o.getItemIds() != null) {
                for (String id : o.getItemIds()) {
                    Integer w = wmap.get(id);
                    if (w != null) total += w;
                }
            }
            updated.add(new Outfit(o.getName(), o.getItemIds(), total));
        }
        DataManager.saveOutfits(this, updated);
    }

    private void showWarmthGuide() {
        View panel = getLayoutInflater().inflate(R.layout.dialog_warmth_guide, null);
        new AlertDialog.Builder(this)
                .setTitle("衣物保暖度分析")
                .setView(panel)
                .setPositiveButton("我知道了", null)
                .show();
    }
}
