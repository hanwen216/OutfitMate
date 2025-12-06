package com.example.outfitmate;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private EditText etTemp;
    private TextView tvResult;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        etTemp   = findViewById(R.id.etTemp);
        tvResult = findViewById(R.id.tvResult);

        Button btnRecommend = findViewById(R.id.btnRecommend);
        Button btnWardrobe  = findViewById(R.id.btnWardrobe);
        Button btnOutfit    = findViewById(R.id.btnOutfit);

        btnWardrobe.setOnClickListener(v ->
                startActivity(new Intent(this, WardrobeActivity.class)));

        btnOutfit.setOnClickListener(v ->
                startActivity(new Intent(this, OutfitActivity.class)));

        btnRecommend.setOnClickListener(v -> {
            String s = etTemp == null ? "" : etTemp.getText().toString().trim();
            if (s.isEmpty()) {
                Toast.makeText(this, "请输入气温", Toast.LENGTH_SHORT).show();
                return;
            }
            Intent it = new Intent(this, TemperatureActivity.class);
            it.putExtra(TemperatureActivity.EXTRA_TEMP, s);
            startActivity(it);
        });
    }
}
