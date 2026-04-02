package com.example.applibros4;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Button btnVerLibros = findViewById(R.id.btnVerLibros);
        Button btnAddLibro = findViewById(R.id.btnAddLibro);

        btnVerLibros.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, ListActivity.class);
            startActivity(intent);
        });

        btnAddLibro.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AddPropietarioActivity.class);
            startActivity(intent);
        });
    }
}
