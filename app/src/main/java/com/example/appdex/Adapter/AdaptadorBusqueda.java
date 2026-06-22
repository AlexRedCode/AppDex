package com.example.appdex.Adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.example.appdex.Model.Pokemon;
import com.example.appdex.R;

import java.util.ArrayList;
import java.util.List;

public class AdaptadorBusqueda extends BaseAdapter {

    private Context ctx;
    private List<Pokemon> original;
    private List<Pokemon> filtrado;

    public AdaptadorBusqueda(Context ctx, List<Pokemon> lista) {
        this.ctx = ctx;
        this.original = lista;
        this.filtrado = new ArrayList<>(lista);
    }

    @Override
    public int getCount() {
        return filtrado.size();
    }

    @Override
    public Pokemon getItem(int position) {
        return filtrado.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        if(convertView == null){
            convertView = LayoutInflater.from(ctx)
                    .inflate(R.layout.item_busqueda, parent, false);
        }

        TextView txt = convertView.findViewById(R.id.txtBusqueda);
        ImageView img = convertView.findViewById(R.id.imgBusqueda);
        txt.setText(filtrado.get(position).getName());
        Glide.with(convertView).load(filtrado.get(position).getUrlImg()).into(img);
        return convertView;
    }

    public void filter(String query){
        filtrado.clear();

        if(query == null || query.isEmpty()){
            filtrado.addAll(original);
        } else {
            query = query.toLowerCase();
            for(Pokemon p : original){
                if(p.getName().toLowerCase().contains(query)){
                    filtrado.add(p);
                }
            }
        }

        notifyDataSetChanged();
    }
}
