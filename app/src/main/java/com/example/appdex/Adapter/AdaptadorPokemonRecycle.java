package com.example.appdex.Adapter;

import android.app.Activity;
import android.graphics.Typeface;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.appdex.Model.Pokemon;
import com.example.appdex.R;
import com.example.appdex.TiposPokemon;
import com.google.android.material.chip.Chip;

import java.util.List;

public class AdaptadorPokemonRecycle extends RecyclerView.Adapter<AdaptadorPokemonRecycle.PokemonViewHolder> {

    public interface OnPokemonClickListener {
        void onPokemonClick(Pokemon pokemon);
    }
    private OnPokemonClickListener listener;
    private Activity context;
    private List<Pokemon> pokedex;
    private int layout;

    public AdaptadorPokemonRecycle(Activity context, List<Pokemon> pokedex, int layout, OnPokemonClickListener listener) {
        this.context = context;
        this.pokedex = pokedex;
        this.layout = layout;
        this.listener=listener;
    }
    public AdaptadorPokemonRecycle(Activity context, List<Pokemon> pokedex, int layout) {
        this.context = context;
        this.pokedex = pokedex;
        this.layout = layout;
    }

    @NonNull
    @Override
    public PokemonViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(layout, parent, false);
        return new PokemonViewHolder(view);
    }


    @Override
    public void onBindViewHolder(@NonNull PokemonViewHolder holder, int position) {
        Pokemon p = pokedex.get(position);

        if (layout == R.layout.pokemon_pokedex) {
            // ID o Forma
            if (p.getNational() != 0) {
                holder.pokemonId.setText(String.format("#%04d", p.getNational()));
            } else {
                holder.pokemonId.setText(p.getForma().toUpperCase());
            }
            holder.pokemonNombre.setText(p.getName());
            Glide.with(context).load(p.getUrlImg()).into(holder.imgPokemon);

            configurarTipo(holder.type1, p.getType1());
            configurarTipo(holder.type2, p.getType2());

            TiposPokemon.actualizarIcono(p.getType1(),holder.imgPokemon);
            holder.itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onPokemonClick(p);
                }
            });

        } else {
            // Forma alternativa
            if (p.getNational() != 0) {
                holder.pokemonForma.setText(String.format("#%04d", p.getNational()));
            } else {
                String nombre = p.getForma().replace("-", " ");

                if (nombre.contains("alola")) nombre = "Alola";
                else if (nombre.contains("galar")) nombre = "Galar";
                else if (nombre.contains("hisui")) nombre = "Hisui";
                else if (nombre.contains("paldea")) nombre = "Paldea";

                holder.pokemonForma.setText(nombre.toUpperCase());
            }

            holder.pokemonNombreForm.setText(p.getName());
            Glide.with(context).load(p.getUrlImg()).into(holder.imgPokemon);

            configurarTipo(holder.type1Form, p.getType1());
            configurarTipo(holder.type2Form, p.getType2());
        }
    }

    @Override
    public int getItemCount() {
        return pokedex.size();
    }

    // ============================
    // MÉTODO AUXILIAR
    // ============================
    private void configurarTipo(Chip chip, String tipo) {
        if (chip == null) return;

        if (tipo != null && !tipo.isEmpty()) {
            chip.setText(tipo.toUpperCase());
            chip.setTypeface(null, Typeface.BOLD);
            TiposPokemon.BackgroundPorTipo(chip, context);
            chip.setVisibility(View.VISIBLE);
        } else {
            chip.setVisibility(View.INVISIBLE);
        }
    }

    // ============================
    // VIEW HOLDER
    // ============================
    public static class PokemonViewHolder extends RecyclerView.ViewHolder {

        // Layout pokedex
        TextView pokemonId, pokemonNombre;
        Chip type1, type2;

        // Layout formas
        TextView pokemonForma, pokemonNombreForm;
        Chip type1Form, type2Form;

        ImageView imgPokemon;

        public PokemonViewHolder(@NonNull View itemView) {
            super(itemView);

            // Comunes
            imgPokemon = itemView.findViewById(R.id.ImgPokemonForm);

            // Layout pokedex
            pokemonId = itemView.findViewById(R.id.idPokemonTxt);
            pokemonNombre = itemView.findViewById(R.id.FormaPokemonTxt);
            type1 = itemView.findViewById(R.id.Type1);
            type2 = itemView.findViewById(R.id.Type2);

            // Layout formas
            pokemonForma = itemView.findViewById(R.id.FormaPokemonTxt);
            pokemonNombreForm = itemView.findViewById(R.id.FormaNombrePokemonTxt);
            type1Form = itemView.findViewById(R.id.Type1Form);
            type2Form = itemView.findViewById(R.id.Type2Form);
        }
    }
}

