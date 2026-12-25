package com.example.dzhanaev_8_cafe;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.dzhanaev_8_cafe.databinding.ActivityMainBinding;

import java.io.OutputStream;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;

    private final ActivityResultLauncher<String> exportLauncher =
            registerForActivityResult(new ActivityResultContracts.CreateDocument("text/plain"),
                    uri -> {
                        if (uri != null) writeMenuToFile(uri);
                    });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.btnShare.setOnClickListener(v -> {
            String dish = binding.dish1.getText() + " — " + binding.price1.getText();
            String text = "Меню кафе: " + dish;
            Intent intent = new Intent(Intent.ACTION_SEND);
            intent.setType("text/plain");
            intent.putExtra(Intent.EXTRA_TEXT, text);
            startActivity(Intent.createChooser(intent, "Поделиться"));
        });

        binding.btnExport.setOnClickListener(v ->
                new AlertDialog.Builder(this)
                        .setTitle("Экспорт меню")
                        .setMessage("Сохранить меню в файл?")
                        .setNegativeButton(android.R.string.cancel, null)
                        .setPositiveButton(android.R.string.ok, (dialog, which) ->
                                exportLauncher.launch("menu.txt"))
                        .show());
    }

    private void writeMenuToFile(Uri uri) {
        boolean isDark = (getResources().getConfiguration().uiMode &
                android.content.res.Configuration.UI_MODE_NIGHT_MASK)
                == android.content.res.Configuration.UI_MODE_NIGHT_YES;
        String themeName = isDark ? "dark" : "Theme.Cafe";

        StringBuilder sb = new StringBuilder();
        sb.append("Тема: ").append(themeName).append("\n");
        sb.append("Категория: ").append("Завтраки").append("\n");
        sb.append(binding.dish1.getText()).append(" — ").append(binding.price1.getText()).append("\n");
        sb.append(binding.dish2.getText()).append(" — ").append(binding.price2.getText()).append("\n");
        sb.append(binding.dish3.getText()).append(" — ").append(binding.price3.getText()).append("\n");

        try (OutputStream out = getContentResolver().openOutputStream(uri)) {
            if (out != null) out.write(sb.toString().getBytes());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
