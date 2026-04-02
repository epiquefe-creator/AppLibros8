package com.example.applibros4;

import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Base64;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import org.json.JSONObject;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

public class AddLibroActivity extends AppCompatActivity {

    private EditText etTitulo, etAutor, etAnio, etPaginas, etDescripcion;
    private Button btnGuardar, btnSeleccionarImagen;
    private Spinner spEstado, spinnerGenero;
    private ImageView ivPortada;
    private static final int PICK_IMAGE = 100;
    private Uri imagenSeleccionadaUri;
    private int idPropietario;

    // Variables temporales para guardar los datos del libro
    private static final int TAKE_PHOTO = 200;
    private String titulo, autor, anio, numPaginas, estado, descripcion,genero;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_libro);

        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setTitle("Nuevo libro");

        etTitulo = findViewById(R.id.etTitulo);
        etAutor = findViewById(R.id.etAutor);
        etAnio = findViewById(R.id.etAnio);
        etPaginas = findViewById(R.id.etPaginas);
        etDescripcion = findViewById(R.id.etDescripcion);
        btnGuardar = findViewById(R.id.btnGuardar);
        btnSeleccionarImagen = findViewById(R.id.btnSeleccionarImagen);
        ivPortada = findViewById(R.id.ivPortada);
        spEstado = findViewById(R.id.spEstado);
        spinnerGenero = findViewById(R.id.spinnerGenero);

        //Adapter genero
        ArrayAdapter<CharSequence> adapterGenero = ArrayAdapter.createFromResource(
                this,
                R.array.genero_libro,
                R.layout.spinner_estado
        );

        spinnerGenero.setAdapter(adapterGenero);

        //Adapter del spinner de estado
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this,
                R.array.estado_libro,
                R.layout.spinner_estado
        );
        adapter.setDropDownViewResource(R.layout.spinner_estado);
        spEstado.setAdapter(adapter);

        // Botón para elegir entre cámara o galería
        btnSeleccionarImagen.setOnClickListener(v -> mostrarOpcionesImagen());

        // Botón guardar
        btnGuardar.setOnClickListener(v -> validarYSubir());
        //Recojo idpropietario de AddPropietarioActivity
        idPropietario = getIntent().getIntExtra("idpropietario", -1);

    }

    private void mostrarOpcionesImagen() {
        String[] opciones = {"Hacer foto", "Elegir de la galería"};

        new AlertDialog.Builder(this)
                .setTitle("Seleccionar imagen")
                .setItems(opciones, (dialog, which) -> {
                    if (which == 0) abrirCamara();
                    else abrirGaleria();
                })
                .show();
    }

    private void abrirGaleria() {
        Intent intent = new Intent(Intent.ACTION_PICK);
        intent.setType("image/*");
        startActivityForResult(intent, PICK_IMAGE);
    }

    private void abrirCamara() {
        Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        startActivityForResult(intent, TAKE_PHOTO);
    }
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (resultCode != RESULT_OK || data == null) return;

        if (requestCode == PICK_IMAGE) {
            imagenSeleccionadaUri = data.getData();
            ivPortada.setImageURI(imagenSeleccionadaUri);
        }

        if (requestCode == TAKE_PHOTO) {
            Bitmap foto = (Bitmap) data.getExtras().get("data");
            ivPortada.setImageBitmap(foto);
            imagenSeleccionadaUri = guardarBitmapTemporal(foto);
        }
    }
    private Uri guardarBitmapTemporal(Bitmap bitmap) {
        try {
            File archivo = new File(getCacheDir(), "foto_temp.jpg");
            FileOutputStream fos = new FileOutputStream(archivo);
            bitmap.compress(Bitmap.CompressFormat.JPEG, 100, fos);
            fos.flush();
            fos.close();
            return Uri.fromFile(archivo);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    private void validarYSubir() {
        titulo = etTitulo.getText().toString().trim();
        autor = etAutor.getText().toString().trim();
        anio = etAnio.getText().toString().trim();
        numPaginas = etPaginas.getText().toString().trim();
        estado = spEstado.getSelectedItem().toString();
        descripcion = etDescripcion.getText().toString().trim();
        genero = spinnerGenero.getSelectedItem().toString();


        if (titulo.isEmpty() || autor.isEmpty() || anio.isEmpty() || numPaginas.isEmpty()) {
            Toast.makeText(this, "Rellena todos los campos", Toast.LENGTH_SHORT).show();
            return;
        }

        if (imagenSeleccionadaUri == null) {
            Toast.makeText(this, "Selecciona una imagen primero", Toast.LENGTH_SHORT).show();
            return;
        }

        subirImagenAImgBB(imagenSeleccionadaUri);
    }
    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed(); // vuelve atrás
        return true;
    }


    private String convertirUriABase64(Uri uri) throws IOException {
        InputStream inputStream = getContentResolver().openInputStream(uri);
        byte[] bytes = new byte[inputStream.available()];
        inputStream.read(bytes);
        inputStream.close();
        return Base64.encodeToString(bytes, Base64.DEFAULT);
    }

    private void subirImagenAImgBB(Uri uri) {
        try {
            String imageBase64 = convertirUriABase64(uri);

            String url = "https://api.imgbb.com/1/upload?key=88daac08ae26196b6f0b0e51fabce354";

            StringRequest request = new StringRequest(Request.Method.POST, url,
                    response -> {
                        try {
                            JSONObject json = new JSONObject(response);
                            String urlImagen = json.getJSONObject("data").getString("url");

                            Toast.makeText(this, "Imagen subida correctamente", Toast.LENGTH_SHORT).show();

                            guardarLibro(urlImagen);

                        } catch (Exception e) {
                            e.printStackTrace();
                            Toast.makeText(this, "Error procesando respuesta", Toast.LENGTH_SHORT).show();
                        }
                    },
                    error -> {
                        error.printStackTrace();
                        Toast.makeText(this, "Error al subir imagen", Toast.LENGTH_SHORT).show();
                    }
            ) {
                @Override
                protected Map<String, String> getParams() {
                    Map<String, String> params = new HashMap<>();
                    params.put("image", imageBase64);
                    return params;
                }
            };

            RequestQueue queue = Volley.newRequestQueue(this);
            queue.add(request);

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Error preparando imagen", Toast.LENGTH_SHORT).show();
        }
    }


    private void guardarLibro(String urlImagen) {

        String url = "http://epiquefe.atwebpages.com/insertar_libro.php";

        StringRequest request = new StringRequest(Request.Method.POST, url,
                response -> {
                    Toast.makeText(AddLibroActivity.this, "Libro guardado correctamente", Toast.LENGTH_SHORT).show();

                    Intent intent = new Intent(AddLibroActivity.this, LibrosDePropietarioActivity.class);
                    intent.putExtra("idpropietario", idPropietario);
                    startActivity(intent);

                    finish();

                },
                error -> Toast.makeText(AddLibroActivity.this, "Error al guardar", Toast.LENGTH_SHORT).show()
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("titulo", titulo);
                params.put("autor", autor);
                params.put("anio", anio);
                params.put("num_paginas", numPaginas);
                params.put("estado", estado);
                params.put("descripcion", descripcion);
                params.put("imagen", urlImagen);
                params.put("idpropietario", String.valueOf(idPropietario));
                params.put("genero", genero);


                return params;
            }
        };

        RequestQueue queue = Volley.newRequestQueue(this);
        queue.add(request);
    }
}
