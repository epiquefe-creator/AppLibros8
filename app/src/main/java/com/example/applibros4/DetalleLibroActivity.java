package com.example.applibros4;

import android.os.Bundle;
import android.util.Log;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.squareup.picasso.Picasso;

import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class DetalleLibroActivity extends AppCompatActivity {

    private TextView tvTitulo, tvAutor, tvAnio, tvPaginas, tvDescripcion, tvEstado, tvPropietario, tvCorreo,tvGenero;
    private int idLibro;
    private ImageView imgLibro;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detalle_libro);

        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        tvTitulo = findViewById(R.id.tvTitulo);
        tvAutor = findViewById(R.id.tvAutor);
        tvAnio = findViewById(R.id.tvAnio);
        tvPaginas = findViewById(R.id.tvPaginas);
        tvEstado = findViewById(R.id.tvEstado);
        tvDescripcion = findViewById(R.id.tvDescripcion);
        imgLibro = findViewById(R.id.imgLibro);
        tvPropietario = findViewById(R.id.tvPropietario);
        tvCorreo = findViewById(R.id.tvCorreo);
        tvGenero = findViewById(R.id.tvGenero);

        idLibro = getIntent().getIntExtra("id", -1);

        if (idLibro != -1) {
            cargarDatosLibro();
        } else {
            Toast.makeText(this, "Error: ID no recibido", Toast.LENGTH_SHORT).show();
        }
    }

    private void cargarDatosLibro() {
        String url = "http://epiquefe.atwebpages.com/obtener_libro_por_id.php";

        StringRequest request = new StringRequest(Request.Method.POST, url,
                response -> {
                    Log.d("RESPUESTA", response);
                    try {
                        JSONObject obj = new JSONObject(response);

                        tvTitulo.setText("Título: " + obj.getString("titulo"));
                        tvAutor.setText("Autor: " + obj.getString("autor"));
                        tvAnio.setText("Año: " + obj.getString("anio"));
                        tvPaginas.setText("Páginas: " + obj.getString("num_paginas"));
                        tvEstado.setText("Estado: " + obj.getString("estado"));
                        tvDescripcion.setText("Descripción:\n" + obj.getString("descripcion"));
                        tvGenero.setText("Género: " + obj.getString("genero"));

                        String urlImagen = obj.getString("imagen");
                        Picasso.get().load(urlImagen).into(imgLibro);

                        // NUEVOS CAMPOS DEL PROPIETARIO
                        tvPropietario.setText("Propietario: " + obj.getString("propietario_nombre"));
                        tvCorreo.setText("Correo: " + obj.getString("propietario_email"));

                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                },
                error -> Toast.makeText(this, "Error al cargar datos", Toast.LENGTH_SHORT).show()
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("id", String.valueOf(idLibro));
                return params;
            }
        };

        Volley.newRequestQueue(this).add(request);
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
