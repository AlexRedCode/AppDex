package com.example.appdex.Adapter;

import android.app.Activity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;

import com.bumptech.glide.Glide;
import com.example.appdex.Model.Equipo;
import com.example.appdex.Model.Pokemon;
import com.example.appdex.OnEditarEquipoListener;
import com.example.appdex.OnEliminarEquipoListener;
import com.example.appdex.R;
import com.example.appdex.TiposPokemon;

import java.util.List;

public class AdaptadorEquipos extends ArrayAdapter<Equipo> {
    Activity context;
    OnEliminarEquipoListener listener;
    OnEditarEquipoListener editListener;
    public AdaptadorEquipos(Activity context, List<Equipo> equipos,OnEliminarEquipoListener listener, OnEditarEquipoListener listener2) {
        super(context, 0, equipos);
        this.context=context;
        this.listener=listener;
        this.editListener = listener2;
    }

    @NonNull
    @Override
    public View getView(int position, View convertView, @NonNull ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext())
                    .inflate(R.layout.item_equipo, parent, false);
        }


        Equipo e = getItem(position);



        Button btnEliminar = convertView.findViewById(R.id.btnEqBorrar);
        btnEliminar.setOnClickListener(v -> {
            if (listener != null && e != null) {
                listener.onEliminarEquipo(e, position);
            }
        });
        Button btnEditar = convertView.findViewById(R.id.btnEqEditar);
        btnEditar.setOnClickListener(v->{
            if(editListener!=null && e != null){
                editListener.onEditarEquipo(e);
            }
        });

        TextView titulo = convertView.findViewById(R.id.tituloEquipo);
        if(e.getTitulo()!=null&&!e.getTitulo().isEmpty()){
            titulo.setText(e.getTitulo());
        }
        else{
            titulo.setText("Nuevo Equipo");
        }


        int ids[]={
          R.id.slot1,
          R.id.slot2,
          R.id.slot3,
          R.id.slot4,
          R.id.slot5,
          R.id.slot6
        };
        List<Pokemon> lista = e.getListaPkm();
        if(!lista.isEmpty()){
            for(int i =0;i<ids.length;i++){
                View slot = convertView.findViewById(ids[i]);
                ImageView img = slot.findViewById(R.id.imgSlot);
                //ImageView imgObj = slot.findViewById(R.id.imgObj);
                ImageView imgTipo = slot.findViewById(R.id.imgTipo);

                TextView txt = slot.findViewById(R.id.txtSlot);

                if(i < lista.size()){
                    slot.setVisibility(View.VISIBLE);
                    Pokemon p = lista.get(i);
                    Glide.with(slot).load(p.getUrlImg()).into(img);
                    System.out.println(p);
                    imgTipo.setImageResource(TiposPokemon.actualizarSRC(p.getType1()));
                    txt.setText(p.getName());
                    System.out.println("IMAGEN "+position+": "+p.getUrlImg());



                }
                else{
                    slot.setVisibility(View.INVISIBLE);
                }
            }
        }

        return convertView;
    }

}

