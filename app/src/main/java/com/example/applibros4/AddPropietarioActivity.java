package com.example.applibros4;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class AddPropietarioActivity extends AppCompatActivity {

    private EditText etNombre, etEmail;
    private Button btnGuardarProp;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_propietario);

        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setTitle("Datos del propietario");

        etNombre = findViewById(R.id.etNombreProp);
        etEmail = findViewById(R.id.etEmailProp);
        btnGuardarProp = findViewById(R.id.btnGuardarProp);

        btnGuardarProp.setOnClickListener(v -> guardarPropietario());
    }

    private void guardarPropietario() {

        btnGuardarProp.setEnabled(false); // Evita pulsaciones múltiples
        String nombre = etNombre.getText().toString().trim();
        String email = etEmail.getText().toString().trim();

        if (nombre.isEmpty() || email.isEmpty()) {
            Toast.makeText(this, "Rellena todos los campos", Toast.LENGTH_SHORT).show();
            btnGuardarProp.setEnabled(true);
            return;
        }

        String url = "http://epiquefe.atwebpages.com/insertar_propietario.php";

        StringRequest request = new StringRequest(Request.Method.POST, url,
                response -> {
                    try {
                        JSONObject obj = new JSONObject(response);
                        int idPropietario = obj.getInt("idpropietario");

                        Toast.makeText(this, "Propietario guardado", Toast.LENGTH_SHORT).show();

                        // Pasar a AddLibroActivity
                        Intent intent = new Intent(AddPropietarioActivity.this, LibrosDePropietarioActivity.class);
                        intent.putExtra("idpropietario", idPropietario);
                        startActivity(intent);
                        finish();

                    } catch (Exception e) {
                        e.printStackTrace();
                        Toast.makeText(this, "Error procesando respuesta", Toast.LENGTH_SHORT).show();
                        btnGuardarProp.setEnabled(true);
                    }
                },
                error -> {
                    Toast.makeText(this, "Error al guardar propietario", Toast.LENGTH_SHORT).show();
                    btnGuardarProp.setEnabled(true);
                }
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("nombreCompleto", nombre);
                params.put("email", email);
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

