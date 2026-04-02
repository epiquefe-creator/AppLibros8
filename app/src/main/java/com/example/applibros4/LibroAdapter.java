package com.example.applibros4;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import java.util.ArrayList;

public class LibroAdapter extends ArrayAdapter<Libro> {

    public LibroAdapter(Context context, ArrayList<Libro> libros) {
        super(context, 0, libros);
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {

        if (convertView == null) {
            convertView = LayoutInflater.from(getContext())
                    .inflate(R.layout.item_libro, parent, false);
        }

        Libro libro = getItem(position);

        TextView txtTitulo = convertView.findViewById(R.id.txtTitulo);
        TextView txtAutor = convertView.findViewById(R.id.txtAutor);

        txtTitulo.setText(libro.getTitulo());
        txtAutor.setText(libro.getAutor());

        return convertView;
    }
}

