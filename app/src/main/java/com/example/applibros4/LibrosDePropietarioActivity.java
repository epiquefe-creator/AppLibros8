package com.example.applibros4;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class LibrosDePropietarioActivity extends AppCompatActivity {

    private ListView listView;
    private ArrayList<Libro> listaLibros;
    private LibroAdapter adapter;
    private int idPropietario;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_libros_propietario);

        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setTitle("Libros del propietario");

        listView = findViewById(R.id.listViewLibrosProp);
        listaLibros = new ArrayList<>();
        adapter = new LibroAdapter(this, listaLibros);
        listView.setAdapter(adapter);

        listView.setOnItemClickListener((parent, view, position, id) -> {
            Libro libro = listaLibros.get(position);
            mostrarMenuBorrar(libro);
        });



       idPropietario = getIntent().getIntExtra("idpropietario", -1);

        if (idPropietario != -1) {
            cargarLibros(idPropietario);
        }
        Button btnAdd = findViewById(R.id.btnAddLibro);

        btnAdd.setOnClickListener(v -> {
            Intent intent = new Intent(this, AddLibroActivity.class);
            intent.putExtra("idpropietario", idPropietario);
            startActivity(intent);
        });

    }
    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }


    private void cargarLibros(int idPropietario) {

        String url = "http://epiquefe.atwebpages.com/buscar_libros_por_idpropietario.php";

        StringRequest request = new StringRequest(Request.Method.POST, url,
                response -> {
                    try {
                        JSONArray array = new JSONArray(response);
                        listaLibros.clear();

                        for (int i = 0; i < array.length(); i++) {
                            JSONObject obj = array.getJSONObject(i);

                            Libro libro = new Libro(
                                    obj.getInt("id"),
                                    obj.getString("titulo"),
                                    obj.getString("autor")
                            );

                            listaLibros.add(libro);
                        }

                        adapter.notifyDataSetChanged();

                    } catch (Exception e) {
                        Toast.makeText(this, "Error procesando datos", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> Toast.makeText(this, "Error en la conexión", Toast.LENGTH_SHORT).show()
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("idpropietario", String.valueOf(idPropietario));
                return params;
            }


        };

        Volley.newRequestQueue(this).add(request);
    }
    private void mostrarMenuBorrar(Libro libro) {
        String[] opciones = {"Borrar libro", "Cancelar"};

        new android.app.AlertDialog.Builder(this)
                .setTitle(libro.getTitulo())
                .setItems(opciones, (dialog, which) -> {
                    if (which == 0) {
                        confirmarBorrado(libro);
                    }
                })
                .show();
    }
    private void confirmarBorrado(Libro libro) {
        new android.app.AlertDialog.Builder(this)
                .setTitle("¿Borrar libro?")
                .setMessage("Se eliminará \"" + libro.getTitulo() + "\" de la lista.")
                .setPositiveButton("Sí", (dialog, which) -> borrarLibro(libro.getId()))
                .setNegativeButton("No", null)
                .show();
    }
    private void borrarLibro(int idLibro) {
        String url = "http://epiquefe.atwebpages.com/borrar_libro.php";

        StringRequest request = new StringRequest(Request.Method.POST, url,
                response -> {
                    if (response.equals("OK")) {
                        Toast.makeText(this, "Libro borrado", Toast.LENGTH_SHORT).show();
                        cargarLibros(idPropietario); // refrescar lista
                    } else {
                        Toast.makeText(this, "Error al borrar", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> Toast.makeText(this, "Error de conexión", Toast.LENGTH_SHORT).show()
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
}

