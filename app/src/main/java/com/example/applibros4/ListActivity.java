package com.example.applibros4;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Spinner;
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

public class ListActivity extends AppCompatActivity {

    private ListView listView;
    private ArrayList<Libro> listaLibros;
    private ArrayAdapter<Libro> adapter;
    private Spinner spinnerGeneroFiltro;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_list);

        getSupportActionBar().setTitle("Listado de libros disponibles");
        //flecha hacia atras
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        listView = findViewById(R.id.listView);
        spinnerGeneroFiltro = findViewById(R.id.spinnerGeneroFiltro);

        //Definimos el adaptador del ListView
        listaLibros = new ArrayList<>();
        adapter = new LibroAdapter(this, listaLibros);
        listView.setAdapter(adapter);

        // Cargar géneros en el Spinner
        ArrayAdapter<CharSequence> adapterGenero = ArrayAdapter.createFromResource(
                this,
                R.array.genero_libro,
                //Mostrar el elemento seleccionado
                R.layout.spinner_item
        );
        //Cuando se despliega el spinner
        adapterGenero.setDropDownViewResource(R.layout.spinner_dropdown_item);
        spinnerGeneroFiltro.setAdapter(adapterGenero);

        // Evento del Spinner
        spinnerGeneroFiltro.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, android.view.View view, int position, long id) {
                String genero = parent.getItemAtPosition(position).toString();

                if (genero.equals("Selecciona género")) {
                    cargarLibros(); // carga todos los libros
                } else {
                    cargarLibrosPorGenero(genero);
                }
            }
            //Si no seleccionas ningún género no hace nada
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        // Cargar todos los libros al inicio
        cargarLibros();

        //Si seleccionamos un elemento de la lista accedemos a DetalleLibroActivity
        //Pasamos el id del libro
        listView.setOnItemClickListener((parent, view, position, id) -> {
            Libro libro = listaLibros.get(position);
            Intent intent = new Intent(this, DetalleLibroActivity.class);
            intent.putExtra("id", libro.getId());
            startActivity(intent);
        });
    }
    //Flecha hacia atrás
    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }

    private void cargarLibros() {
        String url = "http://epiquefe.atwebpages.com/libros.php";

        StringRequest request = new StringRequest(Request.Method.GET, url,
                response -> {
                    try {
                        JSONArray array = new JSONArray(response);
                        listaLibros.clear();

                        for (int i = 0; i < array.length(); i++) {
                            JSONObject obj = array.getJSONObject(i);

                            int id = obj.getInt("id");
                            String titulo = obj.getString("titulo");
                            String autor = obj.getString("autor");

                            listaLibros.add(new Libro(id, titulo, autor));
                        }

                        adapter.notifyDataSetChanged();

                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                },
                error -> Toast.makeText(this, "Error al cargar libros", Toast.LENGTH_SHORT).show()
        );

        Volley.newRequestQueue(this).add(request);
    }

    private void cargarLibrosPorGenero(String genero) {
        String url = "http://epiquefe.atwebpages.com/listar_libros_por_genero.php";

        StringRequest request = new StringRequest(Request.Method.POST, url,
                response -> {
                    try {
                        JSONArray array = new JSONArray(response);
                        listaLibros.clear();

                        for (int i = 0; i < array.length(); i++) {
                            JSONObject obj = array.getJSONObject(i);

                            int id = obj.getInt("id");
                            String titulo = obj.getString("titulo");
                            String autor = obj.getString("autor");

                            listaLibros.add(new Libro(id, titulo, autor));
                        }

                        adapter.notifyDataSetChanged();

                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                },
                error -> Toast.makeText(this, "Error al filtrar por género", Toast.LENGTH_SHORT).show()
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("genero", genero);
                return params;
            }
        };

        Volley.newRequestQueue(this).add(request);
    }
}
