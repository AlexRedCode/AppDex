package com.example.appdex.Adapter;

import android.app.Activity;
import android.graphics.Typeface;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.example.appdex.Model.Pokemon;
import com.example.appdex.R;
import com.example.appdex.TiposPokemon;
import com.google.android.material.chip.Chip;

import java.util.ArrayList;
import java.util.List;

public class AdaptadorPokemon extends ArrayAdapter<Pokemon> {
    private Activity context;
    private List<Pokemon> pokedex = new ArrayList<>();

    int Layout;
    public AdaptadorPokemon(Activity context, List<Pokemon> pokedex, int Layout) {
        super(context, R.layout.pokemon_pokedex, pokedex);
        this.context = context;
        this.pokedex = pokedex;
        this.Layout = Layout;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        LayoutInflater inflater = LayoutInflater.from(context);
        View item = inflater.inflate(Layout, null);
        if(Layout == R.layout.pokemon_pokedex){
            Pokemon p = pokedex.get(position);
            TextView pokemonId = item.findViewById(R.id.idPokemonTxt);
            if(p.getNational()!=0){
                pokemonId.setText(String.format("#%04d", p.getNational()));
            }
            else{
                pokemonId.setText(p.getForma().toUpperCase());
            }

            TextView pokemonNom = item.findViewById(R.id.FormaPokemonTxt);
            pokemonNom.setText(p.getName());

            ImageView imgPokemon = item.findViewById(R.id.ImgPokemonForm);
            Glide.with(context).load(p.getUrlImg()).into(imgPokemon);

            Chip type1 = item.findViewById(R.id.Type1);
            Chip type2 = item.findViewById(R.id.Type2);

            type1.setText(p.getType1());
            if(!type1.getText().toString().equals("")){
                TiposPokemon.BackgroundPorTipo(type1, this.getContext());
                type1.setText(p.getType1().toUpperCase());
                type1.setTypeface(null, Typeface.BOLD);
            }
            type2.setText(p.getType2());
            if(!type2.getText().toString().equals("")){
                type2.setText(p.getType2().toUpperCase());
                type2.setTypeface(null, Typeface.BOLD);
                TiposPokemon.BackgroundPorTipo(type2, this.getContext());
            }
            else{
                type2.setVisibility(View.INVISIBLE);
            }
        }else{
            Pokemon p = pokedex.get(position);
            TextView pokemonForm = item.findViewById(R.id.FormaPokemonTxt);
            if(p.getNational()!=0){
                pokemonForm.setText(String.format("#%04d", p.getNational()));
            }
            else{
                String nombre = p.getForma().replace("-"," ");

                if(nombre.contains("alola")){
                    nombre="Alola";
                }
                else if(nombre.contains("galar")){
                    nombre="Galar";
                }
                else if(nombre.contains("hisui")){
                    nombre="Hisui";
                }
                else if(nombre.contains("alola")){
                    nombre="Alola";
                } else if (nombre.contains("paldea")) {
                    nombre="Paldea";

                }

                pokemonForm.setText(nombre.toUpperCase());
            }

            TextView pokemonNom = item.findViewById(R.id.FormaNombrePokemonTxt);
            pokemonNom.setText(p.getName());

            ImageView imgPokemon = item.findViewById(R.id.ImgPokemonForm);
            Glide.with(context).load(p.getUrlImg()).into(imgPokemon);

            Chip type1 = item.findViewById(R.id.Type1Form);
            Chip type2 = item.findViewById(R.id.Type2Form);

            type1.setText(p.getType1());
            if(!type1.getText().toString().equals("")){
                TiposPokemon.BackgroundPorTipo(type1, this.getContext());
                type1.setText(p.getType1().toUpperCase());
                type1.setTypeface(null, Typeface.BOLD);
            }
            type2.setText(p.getType2());
            if(!type2.getText().toString().equals("")){
                type2.setText(p.getType2().toUpperCase());
                type2.setTypeface(null, Typeface.BOLD);
                TiposPokemon.BackgroundPorTipo(type2, this.getContext());
            }
            else{
                type2.setVisibility(View.INVISIBLE);
            }
        }

        return item;
    }




}
