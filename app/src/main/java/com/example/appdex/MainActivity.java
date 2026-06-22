package com.example.appdex;

import android.content.Intent;
import android.content.SharedPreferences;
import android.media.AudioManager;
import android.media.SoundPool;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.SearchView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.appdex.Adapter.AdaptadorPokemonRecycle;
import com.example.appdex.Model.Pokemon;
import com.google.common.reflect.TypeToken;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.gson.Gson;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MainActivity extends ActivityBase {

    private DatabaseReference pokemonsRef;
    private DatabaseReference formsRef;

    private RecyclerView lstPokemons;
    SharedPreferences preferencias;
    SharedPreferences.Editor editor;
    String jsonPkmFav;
    ArrayList<String> listaPokemonsFav;


    private int genSeleccionada = 0;
    private int tipoSeleccionado = 0;

    private SoundPool sound;
    private AdaptadorPokemonRecycle adapter;
    String[] tipos = {"Todos","Normal","Flying","Fighting","Grass","Water","Fire","Rock",
            "Ground","Dark","Ghost","Dragon","Psychic","Bug","Ice","Electric","Poison","Steel","Fairy"};

    private final List<Pokemon> pokedex = new ArrayList<>();
    private final List<Pokemon> pokedexFiltrada = new ArrayList<>();

    protected String getCurrentScreen() {
        return "pokedex";
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        

        preferencias = getSharedPreferences("settings",MODE_PRIVATE);


        sound=new SoundPool(16, AudioManager.STREAM_MUSIC,100);
        int so = sound.load(this,R.raw.pokedex_sound,1);
        if(preferencias.getBoolean("sonido",true)){
            sound.setOnLoadCompleteListener((soundPool, sampleId, status) -> {
                if (status == 0 && sampleId == so) {
                    soundPool.play(so, 1, 1, 1, 0, 1f);
                }
            });
        }

        FirebaseDatabase database = FirebaseDatabase.getInstance();

        lstPokemons = findViewById(R.id.PokedexList);
        lstPokemons.setLayoutManager(new LinearLayoutManager(this));




        TextView txtPokedex = findViewById(R.id.txtPokedex);
        Spinner spinnerGeneraciones = findViewById(R.id.spinnerGeneraciones);
        Spinner spinnerTipos = findViewById(R.id.spinnerTipos);
        SearchView searchBar = findViewById(R.id.BuscarPokemon);

        // Adapter (UNA SOLA VEZ)
        adapter = new AdaptadorPokemonRecycle(
                this,
                pokedexFiltrada,
                R.layout.pokemon_pokedex,
                pokemon -> {
                    Intent intent = new Intent(MainActivity.this, PokemonInfo.class);
                    intent.putExtra("pokemon_name", pokemon.getName().toLowerCase());
                    startActivity(intent);
                }
        );
        lstPokemons.setAdapter(adapter);

        pokemonsRef = database.getReference("datos").child("pokemon");
        formsRef = database.getReference("datos").child("pokemon-forms");

        cargarPokemons();

        // 🔍 Buscar por nombre
        searchBar.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextChange(String newText) {
                spinnerGeneraciones.setSelection(0);
                txtPokedex.setText("Pokédex Completa");
                if (newText.trim().toLowerCase().equals("favoritos")) {
                    cargarFavoritos();
                } else {
                    filtrarPorNombre(newText);
                }
                return true;
            }

            @Override
            public boolean onQueryTextSubmit(String query) {
                searchBar.clearFocus();
                return false;
            }
        });
        spinnerTipos.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                tipoSeleccionado = position;
                aplicarFiltros();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });

        spinnerGeneraciones.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position <= 0) {
                    txtPokedex.setText("Pokédex " + parent.getItemAtPosition(position));
                } else {
                    txtPokedex.setText("Pokédex de " + parent.getItemAtPosition(position));
                }
                genSeleccionada = position;
                aplicarFiltros();
            }



            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void cargarFavoritos() {
        pokedexFiltrada.clear();
        if (listaPokemonsFav != null && !listaPokemonsFav.isEmpty()) {
            for (Pokemon p : pokedex) {
                if (listaPokemonsFav.contains(p.getName().toLowerCase())) {
                    pokedexFiltrada.add(p);
                }
            }
        }
        adapter.notifyDataSetChanged();
    }

    private void aplicarFiltros() {

        pokedexFiltrada.clear();

        String tipoStr = tipos[tipoSeleccionado];

        for (Pokemon p : pokedex) {

            // FILTRO GENERACIÓN
            if (genSeleccionada > 0 && p.getGen() != genSeleccionada) {
                continue;
            }

            // FILTRO TIPO
            if (!tipoStr.equalsIgnoreCase("Todos")) {
                String t1 = p.getType1() != null ? p.getType1() : "";
                String t2 = p.getType2() != null ? p.getType2() : "";

                if (!t1.equalsIgnoreCase(tipoStr) && !t2.equalsIgnoreCase(tipoStr)) {
                    continue;
                }
            }

            pokedexFiltrada.add(p);
        }

        adapter.notifyDataSetChanged();
    }


    // 🚀 Carga optimizada
    private void cargarPokemons() {

        pokemonsRef.orderByChild("national").addListenerForSingleValueEvent(
                new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot pokemonSnapshot) {

                        formsRef.addListenerForSingleValueEvent(
                                new ValueEventListener() {
                                    @Override
                                    public void onDataChange(@NonNull DataSnapshot formsSnapshot) {

                                        Map<String, String[]> formsMap = new HashMap<>();

                                        for (DataSnapshot formSnap : formsSnapshot.getChildren()) {
                                            String pokemonId = formSnap.child("pokemonid").getValue(String.class);

                                            if (pokemonId != null && formSnap.child("formid").getValue() == null) {
                                                String type1 = formSnap.child("type1").getValue(String.class);
                                                String type2 = formSnap.child("type2").getValue(String.class);
                                                formsMap.put(pokemonId, new String[]{type1, type2});


                                            }

                                        }

                                        pokedex.clear();

                                        for (DataSnapshot pSnap : pokemonSnapshot.getChildren()) {
                                            Pokemon p = pSnap.getValue(Pokemon.class);
                                            if (p == null) continue;

                                            p.setUrlImg(
                                                    "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/"
                                                            + p.getNational() + ".png"
                                            );
                                            String[] tipos = formsMap.get(pSnap.getKey());
                                            if (tipos != null) {
                                                p.setType1(tipos[0] != null ? tipos[0] : "");
                                                p.setType2(tipos[1] != null ? tipos[1] : "");
                                            }

                                            pokedex.add(p);
                                        }

                                        // Mostrar todo inicialmente
                                        pokedexFiltrada.clear();
                                        pokedexFiltrada.addAll(pokedex);
                                        adapter.notifyDataSetChanged();
                                    }

                                    @Override
                                    public void onCancelled(@NonNull DatabaseError error) {
                                        Log.e("FIREBASE", "Error forms", error.toException());
                                    }
                                }
                        );
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Log.e("FIREBASE", "Error pokemon", error.toException());
                    }
                }
        );
    }

    private void filtrarPorNombre(String texto) {
        pokedexFiltrada.clear();

        if (texto == null || texto.isEmpty()) {
            pokedexFiltrada.addAll(pokedex);
        } else {
            String search = texto.toLowerCase();
            for (Pokemon p : pokedex) {
                if (p.getName().toLowerCase().startsWith(search)) {
                    pokedexFiltrada.add(p);
                }
            }
        }
        adapter.notifyDataSetChanged();
    }
    @Override
    protected void onResume() {
        super.onResume();
        jsonPkmFav = preferencias.getString("lista_pokemons_fav", null);
        System.out.println(jsonPkmFav);
        if (jsonPkmFav != null) {
            Gson gson = new Gson();
            Type type = new TypeToken<ArrayList<String>>() {}.getType();
            listaPokemonsFav = gson.fromJson(jsonPkmFav, type);
        } else {
            listaPokemonsFav = new ArrayList<>();
        }
    }
}
