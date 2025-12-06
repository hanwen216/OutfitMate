package com.example.outfitmate;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.example.outfitmate.model.Item;
import com.example.outfitmate.model.Outfit;
import com.example.outfitmate.storage.DataManager;
import com.example.outfitmate.ui.ItemSpinnerAdapter;
import com.example.outfitmate.ui.OutfitAdapter;

import java.util.ArrayList;
import java.util.List;

public class OutfitActivity extends AppCompatActivity {

    private Spinner spTop, spBottom, spOuter, spShoes;
    private EditText etName;
    private ListView lvOutfits;
    private TextView tvSavedCount;

    private List<Item> allItems;
    private List<Item> tops, bottoms, outers, shoes;
    private List<Outfit> outfits;

    private static final String OUTER_NONE_ID = "__OUTER_NONE__";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_outfit);

        spTop = findViewById(R.id.spTop);
        spBottom = findViewById(R.id.spBottom);
        spOuter = findViewById(R.id.spOuter);
        spShoes = findViewById(R.id.spShoes);
        etName = findViewById(R.id.etOutfitName);
        lvOutfits = findViewById(R.id.lvOutfits);
        tvSavedCount = findViewById(R.id.tvSavedCount);

        findViewById(R.id.btnSaveOutfit).setOnClickListener(v -> saveOutfit());

        reloadData();
    }

    @Override
    protected void onResume() {
        super.onResume();
        reloadData();
    }

    private void reloadData() {
        allItems = DataManager.loadItems(this);
        if (allItems == null) allItems = new ArrayList<>();   // ← 必须加

        outfits = DataManager.loadOutfits(this);
        if (outfits == null) outfits = new ArrayList<>();     // ← 必须加

        tops    = new ArrayList<>();
        bottoms = new ArrayList<>();
        outers  = new ArrayList<>();
        shoes   = new ArrayList<>();
        for (Item it : allItems) {
            switch (it.getCategory()) {
                case "TOP":    tops.add(it); break;
                case "BOTTOM": bottoms.add(it); break;
                case "OUTER":  outers.add(it); break;
                case "SHOES":  shoes.add(it); break;
            }
        }

        spTop.setAdapter(new ItemSpinnerAdapter(this, tops,    "TOP（请选择）"));
        spBottom.setAdapter(new ItemSpinnerAdapter(this, bottoms, "BOTTOM（请选择）"));
        List<Item> outersWithNone = new ArrayList<>();
        outersWithNone.add(new Item(
                OUTER_NONE_ID,
                "",
                "OUTER",
                0,
                "不选外套"
        ));
        outersWithNone.addAll(outers);

        spOuter.setAdapter(new ItemSpinnerAdapter(this, outersWithNone, "OUTER（暂无）"));


        spShoes.setAdapter(new ItemSpinnerAdapter(this, shoes, "SHOES（请选择）"));

        spTop.setEnabled(!tops.isEmpty());
        spBottom.setEnabled(!bottoms.isEmpty());
        spOuter.setEnabled(true);
        spShoes.setEnabled(!shoes.isEmpty());

        OutfitAdapter adapter = new OutfitAdapter(this, outfits, allItems, (pos, o) -> {
            new AlertDialog.Builder(this)
                    .setTitle("删除穿搭")
                    .setMessage("确定删除「" + o.getName() + "」吗？")
                    .setPositiveButton("删除", (d, w) -> {
                        outfits.remove(pos);
                        DataManager.saveOutfits(this, outfits);
                        ((OutfitAdapter) lvOutfits.getAdapter()).notifyDataSetChanged();
                        updateSavedCount();                // ← 删除后刷新计数
                    })
                    .setNegativeButton("取消", null)
                    .show();
        });
        lvOutfits.setAdapter(adapter);

        updateSavedCount();
    }

    private void updateSavedCount() {
        if (tvSavedCount != null) {
            int count = (outfits == null) ? 0 : outfits.size();
            tvSavedCount.setText("Outfit Collection：" + count);
        }
    }

    private void saveOutfit() {
        String name = etName.getText().toString().trim();
        if (name.isEmpty()) {
            name = "我的穿搭 " + (outfits == null ? 1 : outfits.size() + 1);
        }

        Item top    = pickRequired(spTop, tops);
        Item bottom = pickRequired(spBottom, bottoms);
        Item shoe   = pickRequired(spShoes, shoes);
        if (top == null || bottom == null || shoe == null) {
            Toast.makeText(this, "请至少选择上衣、下装和鞋子", Toast.LENGTH_SHORT).show();
            return;
        }
        Item outer  = pickOuterAllowNone(spOuter, outers);

        int total = top.getWarmth() + bottom.getWarmth() + shoe.getWarmth();
        List<String> ids = new ArrayList<>();
        ids.add(top.getId());
        ids.add(bottom.getId());
        ids.add(shoe.getId());
        if (outer != null) {
            total += outer.getWarmth();
            ids.add(outer.getId());
        }

        if (outfits == null) outfits = new ArrayList<>();
        outfits.add(new Outfit(name, ids, total));
        DataManager.saveOutfits(this, outfits);

        etName.setText("");
        ((OutfitAdapter) lvOutfits.getAdapter()).notifyDataSetChanged();
        updateSavedCount();
        Toast.makeText(this, "Outfit Collection（Warmth " + total + "°）", Toast.LENGTH_SHORT).show();
    }

    private Item pickRequired(Spinner sp, List<Item> source) {
        if (source.isEmpty()) return null;
        int pos = sp.getSelectedItemPosition();
        if (pos < 0 || pos >= source.size()) return null;
        return source.get(pos);
    }

    private Item pickOuterAllowNone(Spinner sp, List<Item> source) {
        int pos = sp.getSelectedItemPosition();
        if (pos <= 0) return null;
        int idx = pos - 1;
        if (idx < 0 || idx >= source.size()) return null;
        return source.get(idx);
    }
}
