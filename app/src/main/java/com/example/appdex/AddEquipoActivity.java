package com.example.appdex;

import android.app.Dialog;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.SearchView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.bumptech.glide.Glide;
import com.example.appdex.Adapter.AdaptadorBusqueda;
import com.example.appdex.Model.Equipo;
import com.example.appdex.Model.Pokemon;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

public class AddEquipoActivity extends AppCompatActivity {
    String NomEquipo;

    Equipo equipo = new Equipo();
    List<Pokemon> listaPokemons = new ArrayList<>();

    List<Pokemon> pokemonsEqp = new ArrayList<>();

    DBEquipos dbHelper;
    AdaptadorBusqueda adaptador;

    DatabaseReference pokeRef;

    DatabaseReference formRef;

    boolean editar = false;

    HashSet<String> nombresEq;

    List<View> slots = new ArrayList<>();
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_equipo);

        EdgeToEdge.enable(this);
        dbHelper = new DBEquipos(this);

        EditText txtNombre = findViewById(R.id.txtNombreEquipo);
        Button guardar = findViewById(R.id.btnGuardarEquipo);
        GridLayout grid = findViewById(R.id.gridPokemons);

        slots.clear();
        for (int i = 0; i < 6; i++) {
            View slot = grid.getChildAt(i);
            slots.add(slot);
            int finalIndex = i;
            slot.setOnClickListener(v -> abrirBuscador(finalIndex));
        }

        NomEquipo = getIntent().getStringExtra("titulo");
        nombresEq = dbHelper.obtenerNombresDeEquipos();

        if (NomEquipo != null) {
            editar = true;
            List<Equipo> locales = dbHelper.obtenerTodosLosEquipos();
            for (Equipo e : locales) {
                if (e.getTitulo().equals(NomEquipo)) {
                    equipo = e;

                    mostrarEquipoEnPantalla();
                    break;
                }
            }
        } else {
            equipo = new Equipo();
        }

        txtNombre.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                equipo.setTitulo(s.toString());
            }
            @Override
            public void afterTextChanged(Editable s) {}
        });



        guardar.setOnClickListener(v -> {
            String nombre = txtNombre.getText().toString().trim();
            boolean nombreRepetido = nombresEq.contains(nombre) && !nombre.equals(NomEquipo);

            if (nombre.isEmpty()) {
                Toast.makeText(this, getString(R.string.ERR_EquipoSinNombre), Toast.LENGTH_SHORT).show();
                return;
            }
            if (nombreRepetido) {
                Toast.makeText(this, getString(R.string.ERR_TituloExistente), Toast.LENGTH_SHORT).show();
                return;
            }

            equipo.setTitulo(nombre);

            List<Pokemon> listaLimpia = new ArrayList<>();
            for (Pokemon p : pokemonsEqp) {
                if (p != null) {
                    listaLimpia.add(p);
                }
            }
            equipo.setListaPkm(listaLimpia);

            guardarEquipo(equipo);
        });

        FirebaseDatabase database = FirebaseDatabase.getInstance();
        pokeRef = database.getReference("datos").child("pokemon");
        DatabaseReference formsRef = database.getReference("datos").child("pokemon-forms"); // Necesitamos apuntar a las formas
        java.util.HashMap<String, Pokemon> mapaFormas = new java.util.HashMap<>();
        formRef = database.getReference("datos").child("pokemon-forms"); // Asegúrate de tener formRef
        formRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot formSnapshot) {
                mapaFormas.clear();
                for (DataSnapshot formSnap : formSnapshot.getChildren()) {
                    String pokemonId = formSnap.child("pokemonid").getValue(String.class);
                    if (pokemonId == null) continue;

                    // Si es la forma base (no tiene formid extra o es la primera), guardamos sus tipos
                    if (!mapaFormas.containsKey(pokemonId)) {
                        Pokemon pTemp = new Pokemon();
                        pTemp.setType1(formSnap.child("type1").getValue(String.class));
                        pTemp.setType2(formSnap.child("type2").getValue(String.class));
                        mapaFormas.put(pokemonId, pTemp);
                    }
                }

                // 2. Una vez que tenemos los tipos en el mapa, cargamos el catálogo del buscador
                pokeRef.addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        listaPokemons.clear();

                        for (DataSnapshot pokeSnap : snapshot.getChildren()) {
                            Pokemon p = pokeSnap.getValue(Pokemon.class);
                            if (p == null) continue;

                            String idPokemon = pokeSnap.getKey(); // Ej: "bulbasaur"
                            p.setUrlImg("https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/" + p.getNational() + ".png");

                            // Sacamos los tipos del mapa instantáneamente sin hacer peticiones extra
                            if (idPokemon != null && mapaFormas.containsKey(idPokemon)) {
                                Pokemon datosForma = mapaFormas.get(idPokemon);
                                if (datosForma != null) {
                                    p.setType1(datosForma.getType1());
                                    p.setType2(datosForma.getType2());
                                }
                            }

                            listaPokemons.add(p);
                        }

                        Log.d("BUSCADOR", "Catálogo cargado correctamente: " + listaPokemons.size() + " Pokémons con tipos.");
                        // Si el adaptador ya estaba creado, le avisamos para que pinte los datos
                        if (adaptador != null) {
                            adaptador.notifyDataSetChanged();
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Log.e("BUSCADOR", "Error al cargar pokémon", error.toException());
                    }
                });
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e("BUSCADOR", "Error al cargar formas", error.toException());
            }
        });
    }
    private void mostrarEquipoEnPantalla() {

        EditText txtNombre = findViewById(R.id.txtNombreEquipo);
        txtNombre.setText(equipo.getTitulo());

        pokemonsEqp = equipo.getListaPkm();
        if (pokemonsEqp == null) pokemonsEqp = new ArrayList<>();

        for (int i = 0; i < pokemonsEqp.size(); i++) {
            colocarPokemonEnSlot(i, pokemonsEqp.get(i));
        }
    }

    private void abrirBuscador(int index) {

        Dialog dialog = new Dialog(this);
        dialog.setContentView(R.layout.dialog_buscar_pokemon);

        SearchView search = dialog.findViewById(R.id.searchPokemon);
        ListView list = dialog.findViewById(R.id.lstResultados);

        adaptador = new AdaptadorBusqueda(this, listaPokemons);
        list.setAdapter(adaptador);

        search.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                adaptador.filter(query);
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                adaptador.filter(newText);
                return true;
            }
        });

        list.setOnItemClickListener((parent, view, position, id) -> {
            Pokemon p = adaptador.getItem(position);
            colocarPokemonEnSlot(index, p);
            dialog.dismiss();
        });

        dialog.show();
    }
    private void colocarPokemonEnSlot(int index, Pokemon p) {
        View slot = slots.get(index);
        System.out.println("TIPO: "+p.getType1()+" "+p.getType2());
        ImageView img = slot.findViewById(R.id.imgSlot);
        TextView txt = slot.findViewById(R.id.txtSlot);

        Glide.with(this).load(p.getUrlImg()).into(img);
        System.out.println("IMAGEN POKEMON: "+p.getUrlImg());
        txt.setText(p.getName());



        if(index<pokemonsEqp.size()){
            pokemonsEqp.set(index, p);
        }
        else{

            pokemonsEqp.add(p);
        }
    }
    private void guardarEquipo(Equipo equipo) {
        if (equipo != null && equipo.getTitulo() != null && !equipo.getTitulo().isEmpty()) {

            dbHelper.guardarEquipo(equipo, NomEquipo, editar);

            Toast.makeText(AddEquipoActivity.this,
                    getString(R.string.MSG_EquipoGuardado) + ": " + equipo.getTitulo(),
                    Toast.LENGTH_SHORT).show();

            finish();
        } else {
            Toast.makeText(this, getString(R.string.ERR_EquipoSinNombre), Toast.LENGTH_SHORT).show();
        }
    }
    private String normalizarNombre(String name) {
        return name
                .toLowerCase()
                .replace(" ", "-")
                .replace(".", "")
                .replace("'", "")
                .replace("♀", "-f")
                .replace("♂", "-m")
                .replace(":", "")
                .replace("é", "e");
    }




}
