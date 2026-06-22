package com.example.appdex;

import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.TypedArray;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import android.content.res.ColorStateList;
import android.widget.Toast;


import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.example.appdex.Adapter.AdaptadorEvos;
import com.example.appdex.Adapter.AdaptadorPokemon;
import com.example.appdex.Model.EvoItem;
import com.example.appdex.Model.Pokemon;
import com.google.android.material.chip.ChipGroup;
import com.google.common.reflect.TypeToken;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import com.bumptech.glide.Glide;
import com.google.android.material.chip.Chip;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;


import java.io.IOException;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class PokemonInfo extends AppCompatActivity {

    DatabaseReference pokemonsRef;
    DatabaseReference formsRef;
    ListView formasPokemon;

    AdaptadorPokemon adapter;

    ImageButton favButton;
    SharedPreferences preferencias;
    SharedPreferences.Editor editor;
    String jsonPkmFav;
    ArrayList<String> listaPokemonsFav;

    List<Pokemon> listaFormas = new ArrayList<>();

    ListView lstEvos;
    ArrayList<EvoItem> listaEvos = new ArrayList<>();
    AdaptadorEvos adapterEvos;


    OkHttpClient client = new OkHttpClient();

    String p_name = "";

    List<String> debilidadesX4 = new ArrayList<>();
    List<String> debilidadesX2 = new ArrayList<>();
    List<String> debNeutro = new ArrayList<>();
    List<String> resistencias = new ArrayList<>();
    List<String> superResistencias = new ArrayList<>();

    List<String> debInmune=new ArrayList<>();

    List<String> allTipos = new ArrayList<>();

    boolean formaUnica;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pokemon_info);

        EdgeToEdge.enable(this);
        FirebaseDatabase database = FirebaseDatabase.getInstance();
        preferencias = getSharedPreferences("settings",MODE_PRIVATE);
        editor = preferencias.edit();

        pokemonsRef = database.getReference("datos").child("pokemon");
        formsRef = database.getReference("datos").child("pokemon-forms");

        allTipos = TiposPokemon.cargarTipos();

        p_name = getIntent().getStringExtra("pokemon_name");

        if (p_name != null) {
            p_name = p_name.toLowerCase();

            p_name = p_name.replace("♀", "-f");
            p_name = p_name.replace("♂", "-m");
            p_name = p_name.replace("é", "e");

            p_name = p_name.replace(" ", "-");
        }
        System.out.println("ID:  "+p_name);
        formasPokemon = findViewById(R.id.listFormas);
        favButton = findViewById(R.id.favButton);
        listaFormas.clear();
        adapter = new AdaptadorPokemon(this, listaFormas, R.layout.pokemon_forms);
        formasPokemon.setAdapter(adapter);

        lstEvos = findViewById(R.id.listEvos);
        adapterEvos = new AdaptadorEvos(this, listaEvos);
        lstEvos.setAdapter(adapterEvos);


        formasPokemon.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                System.out.println("PORQUE TE TATUATIS?!");
                Pokemon p = adapter.getItem(position);
                Intent intent = new Intent(PokemonInfo.this, PokemonInfo.class);
                assert p != null;
                intent.putExtra("pokemon_name",p.getName().toLowerCase());
                startActivity(intent);
            }
        });

        // 1. Leer datos base del Pokémon
        pokemonsRef.child(p_name)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {

                        Pokemon p = snapshot.getValue(Pokemon.class);

                        if (p == null) return;

                        // Construir URL de imagen
                        p.setUrlImg("https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/"
                                + p.getNational() + ".png");
                        p.setUrlShiny("https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/shiny/"
                                + p.getNational() + ".png");

                        formsRef.orderByChild("pokemonid")
                                .equalTo(p_name)
                                .addListenerForSingleValueEvent(new ValueEventListener() {
                                    @Override
                                    public void onDataChange(@NonNull DataSnapshot formSnap) {
                                        String formaUsada = "";
                                        if (formSnap.getChildrenCount()<2) formaUnica=true;
                                        for (DataSnapshot form : formSnap.getChildren()) {
                                            if(form==null) return;

                                            if(form.child("formid").getValue()==null){
                                                p.setGen(form.child("gen").getValue(int.class));
                                                p.setRelease(form.child("release").getValue(String.class));
                                                p.setSpecie(form.child("species").getValue(String.class));
                                                p.setType1(form.child("type1").getValue(String.class));
                                                p.setType2(form.child("type2").getValue(String.class));
                                                p.setHeigth(form.child("height").getValue(double.class));
                                                p.setWeigth(form.child("weight").getValue(double.class));
                                                if(form.child("gender").getValue() instanceof Long){
                                                    p.setGender(""+form.child("gender").getValue(int.class));
                                                }
                                                else{

                                                    p.setGender(form.child("gender").getValue(String.class));
                                                }
                                                p.setEggGroup(form.child("eggGroup").getValue(String.class));
                                                p.setCatchRating(form.child("catch-rate").getValue(int.class));

                                                DataSnapshot stats = form.child("stats");

                                                if (stats.exists()) {
                                                    p.setHp(stats.child("hp").getValue(Integer.class));
                                                    p.setAtk(stats.child("attack").getValue(Integer.class));
                                                    p.setDef(stats.child("defense").getValue(Integer.class));
                                                    p.setAtkSp(stats.child("spatk").getValue(Integer.class));
                                                    p.setDefSp(stats.child("spdef").getValue(Integer.class));
                                                    p.setVel(stats.child("speed").getValue(Integer.class));
                                                }
                                                break;
                                            }
                                            else{
                                                formaUsada=form.child("formid").getValue(String.class);
                                                p.setGen(form.child("gen").getValue(int.class));
                                                p.setRelease(form.child("release").getValue(String.class));
                                                p.setSpecie(form.child("species").getValue(String.class));
                                                p.setType1(form.child("type1").getValue(String.class));
                                                p.setType2(form.child("type2").getValue(String.class));
                                                p.setHeigth(form.child("height").getValue(double.class));
                                                p.setWeigth(form.child("weight").getValue(double.class));
                                                if(form.child("gender").getValue() instanceof Long){
                                                    p.setGender(""+form.child("gender").getValue(int.class));
                                                }
                                                else{

                                                    p.setGender(form.child("gender").getValue(String.class));
                                                }
                                                p.setEggGroup(form.child("eggGroup").getValue(String.class));
                                                p.setCatchRating(form.child("catch-rate").getValue(int.class));

                                                DataSnapshot stats = form.child("stats");

                                                if (stats.exists()) {
                                                    p.setHp(stats.child("hp").getValue(Integer.class));
                                                    p.setAtk(stats.child("attack").getValue(Integer.class));
                                                    p.setDef(stats.child("defense").getValue(Integer.class));
                                                    p.setAtkSp(stats.child("spatk").getValue(Integer.class));
                                                    p.setDefSp(stats.child("spdef").getValue(Integer.class));
                                                    p.setVel(stats.child("speed").getValue(Integer.class));
                                                }
                                                break;
                                            }

                                        }
                                        for(DataSnapshot form:formSnap.getChildren()){
                                            if(form.child("formid").getValue()!=null && !form.child("formid").getValue(String.class).equals(formaUsada)){
                                                Pokemon forma = new Pokemon();
                                                forma.setName(form.child("formname").getValue(String.class));
                                                String formId = form.getKey();

                                                if (formId.contains("alolan")) {
                                                    formId = formId.replace("-alolan", "-alola");
                                                } else if (formId.contains("galarian")) {
                                                    formId = formId.replace("-galarian", "-galar");
                                                } else if (formId.contains("hisuian")) {
                                                    formId = formId.replace("-hisuian", "-hisui");
                                                } else if (formId.contains("paldean")) {
                                                    formId = formId.replace("-paldean", "-paldea");
                                                }


                                                forma.setForma(formId);

                                                System.out.println("************NOMBRE*********     "+forma.getForma());
                                                if(form.child("type1").getValue(String.class) != null) forma.setType1(form.child("type1").getValue(String.class));
                                                if(form.child("type2").getValue(String.class) != null) forma.setType2(form.child("type2").getValue(String.class));

                                                String url = "https://pokeapi.co/api/v2/pokemon-form/" + forma.getForma();

                                                Request request = new Request.Builder()
                                                        .url(url)
                                                        .build();

                                                client.newCall(request).enqueue(new Callback() {
                                                    @Override
                                                    public void onFailure(@NonNull Call call, @NonNull IOException e) {
                                                        e.printStackTrace();
                                                    }

                                                    @Override
                                                    public void onResponse(@NonNull Call call, @NonNull Response response) throws IOException {
                                                        if (response.isSuccessful()) {
                                                            if(forma.getForma().contains("flabebe")||forma.getForma().contains("flabébé"))return;
                                                            String jsonString = response.body().string();
                                                            JsonObject json = JsonParser.parseString(jsonString).getAsJsonObject();
                                                            JsonObject sprites = json.getAsJsonObject("sprites");
                                                            String spriteUrl = sprites.get("front_default").getAsString();
                                                            if(!forma.getForma().contains("burmy")){
                                                                spriteUrl = spriteUrl.replace("/sprites/pokemon/", "/sprites/pokemon/other/official-artwork/");
                                                            }
                                                            forma.setUrlImg(spriteUrl);
                                                            runOnUiThread(() -> {
                                                                listaFormas.add(forma);
                                                                adapter.notifyDataSetChanged();
                                                            });
                                                        }
                                                    }

                                                });
                                            }
                                        }
                                        mostrarPokemon(p);
                                    }

                                    @Override
                                    public void onCancelled(@NonNull DatabaseError error) {}
                                });
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {}
                });

        favButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Gson gson = new Gson();

                if(listaPokemonsFav.contains(p_name)){
                    listaPokemonsFav.remove(p_name);
                    favButton.setImageDrawable(ContextCompat.getDrawable(favButton.getContext(), R.drawable.favoff));
                    Toast.makeText(favButton.getContext(),p_name+" eliminado de Favoritos",Toast.LENGTH_SHORT).show();

                }else{
                    listaPokemonsFav.add(p_name);
                    favButton.setImageDrawable(ContextCompat.getDrawable(favButton.getContext(), R.drawable.favon));
                    Toast.makeText(favButton.getContext(),p_name+" añadido a Favoritos",Toast.LENGTH_SHORT).show();
                }

                jsonPkmFav = gson.toJson(listaPokemonsFav);
                System.out.println(jsonPkmFav);
                editor.putString("lista_pokemons_fav", jsonPkmFav);
                editor.apply();
            }
        });
    }

    private void mostrarPokemon(Pokemon p) {
//        View bg = (View)findViewById(R.id.Fondo_info);
//        TiposPokemon.cambiarFondoPorTipo(bg,p.getType1());
        ImageView imgPokemon = findViewById(R.id.imgPokemonInfo);
        System.out.println("URL IMAGEN PRINCIPAL: "+p.getUrlImg());
        Glide.with(this).load(p.getUrlImg()).diskCacheStrategy(DiskCacheStrategy.AUTOMATIC).into(imgPokemon);

        TextView pokemonName = findViewById(R.id.pokemonName);
        String nom = p.getName();
        if(nom.contains("_")){
            nom = p.getName().replace("_"," ");
        }
        pokemonName.setText(nom);

        TextView pokemonId = findViewById(R.id.pokemonId);
        pokemonId.setText(String.format("#%04d", p.getNational()));
        TextView bgId = findViewById(R.id.bgId);
        bgId.setText(pokemonId.getText());

        TextView Generacion = findViewById(R.id.txtGen);
        Generacion.setText(getString(R.string.GeneracionTxt)+p.getGen());

        TextView Release = findViewById(R.id.txtJuego);
        Release.setText(getString(R.string.ReleaseTxt)+p.getRelease());

        TextView Especie = findViewById(R.id.txtEspecie);
        Especie.setText("Especie: "+p.getSpecie());

        TextView Altura = findViewById(R.id.txtAltura);
        Altura.setText(getString(R.string.AlturaTxt)+p.getHeigth()+" m");

        TextView Peso = findViewById(R.id.txtPeso);
        Peso.setText(getString(R.string.PesoTxt)+p.getWeigth()+" kg");

        TextView Genero = findViewById(R.id.txtGenero);
        Genero.setText(getString(R.string.GeneroTxt)+p.getGender());

        TextView Rating = findViewById(R.id.txtCaptura);
        Rating.setText(getString(R.string.RatingTxt)+p.getCatchRating());

//        TextView Huevos = findViewById(R.id.txtHuevo);
//        Huevos.setText("Grupo de huevo: "+p.getEggGroup());

        TextView Hp = findViewById(R.id.txtHp);
        Hp.setText(""+p.getHp());

        TextView Atk = findViewById(R.id.txtAtk);
        Atk.setText(""+p.getAtk());

        TextView Def = findViewById(R.id.txtDef);
        Def.setText(""+p.getDef());

        TextView AtkSp = findViewById(R.id.txtAtkSp);
        AtkSp.setText(""+p.getAtkSp());

        TextView DefSp = findViewById(R.id.txtDefSp);
        DefSp.setText(""+p.getDefSp());

        TextView Vel = findViewById(R.id.txtSpd);
        Vel.setText(""+p.getVel());

        ProgressBar PBhp = findViewById(R.id.PBhp);
        valorProgresBar(PBhp, p.getHp());
        ProgressBar PBatk = findViewById(R.id.PBatk);
        valorProgresBar(PBatk, p.getAtk());
        ProgressBar PBdef = findViewById(R.id.PBdef);
        valorProgresBar(PBdef, p.getDef());
        ProgressBar PBatksp = findViewById(R.id.PBatksp);
        valorProgresBar(PBatksp, p.getAtkSp());
        ProgressBar PBdefsp = findViewById(R.id.PBdefsp);
        valorProgresBar(PBdefsp, p.getDefSp());
        ProgressBar PBvel= findViewById(R.id.PBvel);
        valorProgresBar(PBvel, p.getVel());

        ImageView shiny = findViewById(R.id.imgShiny);
        System.out.println("IMG SHINY: "+p.getUrlShiny());
        Glide.with(this).load(p.getUrlShiny()).diskCacheStrategy(DiskCacheStrategy.AUTOMATIC).into(shiny);

        Chip tipo1 = findViewById(R.id.PokemonTipo1);
        Chip tipo2 = findViewById(R.id.PokemonTipo2);

        if(p.getType1() != null && !p.getType1().isEmpty()){
            tipo1.setText(p.getType1().toUpperCase());
            TiposPokemon.BackgroundPorTipo(tipo1, this);
        }
        else{
            tipo1.setVisibility(TextView.GONE);
        }
        if(p.getType2() != null && !p.getType2().isEmpty()){
            tipo2.setText(p.getType2().toUpperCase());
            TiposPokemon.BackgroundPorTipo(tipo2, this);
        }
        else{
            tipo2.setVisibility(TextView.GONE);
        }
        if(formaUnica){
            TextView txtFormas = findViewById(R.id.txtFormas);
            txtFormas.setVisibility(TextView.GONE);
        }
        calcularEfectividad(p.getType1(),p.getType2(),allTipos);
        ChipGroup x4 = findViewById(R.id.chipsX4);
        ChipGroup x2 = findViewById(R.id.chipsX2);
        ChipGroup neutro = findViewById(R.id.chipsNeutro);
        ChipGroup half = findViewById(R.id.chipsHalf);
        ChipGroup quart = findViewById(R.id.chipsQuart);
        ChipGroup inmune = findViewById(R.id.chipsInmune);
        for(String debil:debilidadesX4){
            Chip chip = new Chip(this);
            chip.setText(debil.toUpperCase());
            estiloChip(chip);

            x4.addView(chip);
        }
        for(String debil:debilidadesX2){
            Chip chip = new Chip(this);
            chip.setText(debil.toUpperCase());
            estiloChip(chip);

            x2.addView(chip);
        }
        for(String debil:debNeutro){
            Chip chip = new Chip(this);
            chip.setText(debil.toUpperCase());
            estiloChip(chip);

            neutro.addView(chip);
        }
        for(String debil:resistencias){
            Chip chip = new Chip(this);
            chip.setText(debil.toUpperCase());
            estiloChip(chip);

            half.addView(chip);
        }
        for(String debil:superResistencias){
            Chip chip = new Chip(this);
            chip.setText(debil.toUpperCase());
            estiloChip(chip);

            quart.addView(chip);
        }
        for(String debil:debInmune){
            Chip chip = new Chip(this);
            chip.setText(debil.toUpperCase());
            estiloChip(chip);

            inmune.addView(chip);
        }
        System.out.println("*** DEBILIDADES X4 ***\n"+debilidadesX4+"\n\n");
        System.out.println("*** DEBILIDADES X2 ***\n"+debilidadesX2+"\n\n");
        System.out.println("*** NEUTRO ***\n"+neutro+"\n\n");
        System.out.println("*** RESISTENCIA 1/2 ***\n"+resistencias+"\n\n");
        System.out.println("*** RESISTENCIA 1/4 ***\n"+superResistencias+"\n\n");
        System.out.println("*** INMUNE ***\n"+debInmune+"\n\n");
        cargarEvoluciones(p.getNational());

    }



    private void estiloChip(Chip chip) {
        TiposPokemon.BackgroundPorTipo(chip, this);
        chip.setTextAppearanceResource(R.style.ChipTextWithOutline);
        chip.setTextSize(TypedValue.COMPLEX_UNIT_SP,10);
        chip.setChipStrokeWidth(0);
        chip.setElevation(15);
        chip.setTypeface(chip.getTypeface(), Typeface.BOLD);
        chip.setClickable(false);
        chip.setCheckable(false);
    }

    private void valorProgresBar(ProgressBar bar, int valor){

        int porcentaje = (valor * 100) / 255;
        bar.setProgress(valor);
        if(porcentaje <10){
            bar.setProgressTintList(ColorStateList.valueOf( ContextCompat.getColor(this, R.color.Fighting)));

        }
        if (porcentaje < 25) {bar.setProgressTintList(ColorStateList.valueOf( ContextCompat.getColor(this, R.color.Fire)));
        }
        else if (porcentaje < 50) {
            bar.setProgressTintList(ColorStateList.valueOf( ContextCompat.getColor(this, R.color.Electric)));
        }
        else if (porcentaje < 75) {
            bar.setProgressTintList(ColorStateList.valueOf( ContextCompat.getColor(this, R.color.Bug)));
        }
        else {
            bar.setProgressTintList(ColorStateList.valueOf( ContextCompat.getColor(this, R.color.Grass)));
        }

        bar.setProgress(valor);
    }
    private void cargarEvoluciones(int nationalId) {
        listaEvos.clear();

        String url = "https://pokeapi.co/api/v2/pokemon-species/" + nationalId;

        Request request = new Request.Builder().url(url).build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onResponse(@NonNull Call call, @NonNull Response response) throws IOException {
                JsonObject species = JsonParser.parseString(response.body().string()).getAsJsonObject();
                String evoUrl = species
                        .getAsJsonObject("evolution_chain")
                        .get("url")
                        .getAsString();

                cargarCadenaEvolutiva(evoUrl);
            }

            @Override
            public void onFailure(@NonNull Call call, @NonNull IOException e) {}
        });
    }
    private void cargarCadenaEvolutiva(String url) {
        Request request = new Request.Builder().url(url).build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onResponse(@NonNull Call call, @NonNull Response response) throws IOException {
                JsonObject json = JsonParser.parseString(response.body().string()).getAsJsonObject();
                JsonObject chain = json.getAsJsonObject("chain");

                parseChain(chain);

                runOnUiThread(() -> adapterEvos.notifyDataSetChanged());
            }

            @Override
            public void onFailure(@NonNull Call call, @NonNull IOException e) {}
        });
    }
    private void parseChain(JsonObject chain) {

        String from = chain.getAsJsonObject("species").get("name").getAsString();
        String urlFrom = chain.getAsJsonObject("species").get("url").getAsString();

        for (var evo : chain.getAsJsonArray("evolves_to")) {

            JsonObject evoObj = evo.getAsJsonObject();

            String to = evoObj.getAsJsonObject("species").get("name").getAsString();
            String urlTo = evoObj.getAsJsonObject("species").get("url").getAsString();

            JsonObject details = null;

            if (evoObj.has("evolution_details")) {
                var arr = evoObj.getAsJsonArray("evolution_details");

                if (arr != null && arr.size() > 0) {
                    JsonObject tmp = arr.get(0).getAsJsonObject();
                    if (tmp != null) {
                        details = tmp;
                    }
                }
            }

            EvoItem evoItem = new EvoItem();
            obtenerMetodoEvolucion(details, evoItem);


            evoItem.setFrom(from);
            evoItem.setTo(to);

            // Cargar sprite FROM
            obtenerSpritePokemon(urlFrom, sprite -> {
                evoItem.setImgPreEvo(sprite);
                adapterEvos.notifyDataSetChanged();
            });

            // Cargar sprite TO
            obtenerSpritePokemon(urlTo, sprite -> {
                evoItem.setImgEvo(sprite);
                adapterEvos.notifyDataSetChanged();
            });

            listaEvos.add(evoItem);

            // Recursión
            parseChain(evoObj);
        }
    }

    private void obtenerMetodoEvolucion(JsonObject d, EvoItem evoItem) {
        if (d == null || d.size() == 0) {
            evoItem.setMethod("Método desconocido");
            return;
        }
        if (!d.get("min_level").isJsonNull()) {
            evoItem.setMethod( "nv." + d.get("min_level").getAsInt());
            return;
        }

        if (!d.get("item").isJsonNull()) {
            String nomItem=d.getAsJsonObject("item").get("name").getAsString().toUpperCase();
           evoItem.setMethod(nomItem);

            urlImagenItem(d.getAsJsonObject("item").get("url").getAsString(),evoItem);
            return;
        }

        if (!d.get("trigger").isJsonNull()) {
            evoItem.setMethod(d.getAsJsonObject("trigger").get("name").getAsString());
            return;
        }

        evoItem.setMethod("evolución especial");
    }
    private void urlImagenItem(String urlImg, EvoItem evoItem) {
        Request request = new Request.Builder().url(urlImg).build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(@NonNull Call call, @NonNull IOException e) {}

            @Override
            public void onResponse(@NonNull Call call, @NonNull Response response) throws IOException {
                JsonObject item = JsonParser.parseString(response.body().string()).getAsJsonObject();

                JsonObject sprites = item.getAsJsonObject("sprites");

                String img = null;

                if (sprites != null && sprites.has("default") && !sprites.get("default").isJsonNull()) {
                    img = sprites.get("default").getAsString();
                }

                String finalImg = img; // puede ser null

                runOnUiThread(() -> {
                    if (finalImg != null) {
                        evoItem.setImgObj(finalImg);
                    } else {
                        if(evoItem.getMethod().equalsIgnoreCase("BLACK-AUGURITE")){
                            evoItem.setImgObj("https://archives.bulbagarden.net/media/upload/2/2d/Bag_Black_Augurite_LA_Sprite.png");

                        }
                        else if(evoItem.getMethod().equalsIgnoreCase("CRACKED-POT")){
                            evoItem.setImgObj("https://pkm.gg/cdn/shop/files/item_1253_swsh.png?v=1760336873&width=512");

                        }
                        else if(evoItem.getMethod().equalsIgnoreCase("AUSPICIOUS-ARMOR")){
                            evoItem.setImgObj("https://i.mcmod.cn/item/icon/128x128/78/784413.png?v=3");
                        }
                        else if(evoItem.getMethod().equalsIgnoreCase("MALICIOUS-ARMOR")){
                            evoItem.setImgObj("https://i.mcmod.cn/item/icon/128x128/78/784414.png?v=3");
                        }
                    }
                });
            }
        });
    }

    private void obtenerSpritePokemon(String url,SpriteCallback callback) {
        Request request = new Request.Builder().url(url).build();

        client.newCall(request).enqueue(new Callback(){

            @Override
            public void onResponse(@NonNull Call call, @NonNull Response response) throws IOException {
                JsonObject specie = JsonParser.parseString(response.body().string()).getAsJsonObject();
                int national = specie
                        .getAsJsonArray("pokedex_numbers")
                        .get(0)
                        .getAsJsonObject()
                        .get("entry_number")
                        .getAsInt();
                String spriteUrl = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/" + national + ".png";
                runOnUiThread(() -> callback.onSpriteReady(spriteUrl));
            }

            @Override
            public void onFailure(@NonNull Call call, @NonNull IOException e) {

            }
        });
    }

    private void calcularEfectividad(String tipo1, String tipo2, List<String> tipos) {

        // tipos = lista de TODOS los tipos (Fuego, Agua, Planta, etc.)
        // tipo1 y tipo2 = tipos del Pokémon defensor

        for (String atacante : tipos) {

            double mult1 = TiposPokemon.getMultiplicador(atacante, tipo1);
            double mult2 = tipo2 != null && !tipo2.isEmpty()
                    ? TiposPokemon.getMultiplicador(atacante, tipo2)
                    : 1.0;

            double total = mult1 * mult2;

            // --- INMUNE ---
            if (total==0) {
                debInmune.add(atacante);
                continue;
            }

            // --- DEBILIDAD x4 ---
            if (total==4) {
                debilidadesX4.add(atacante);
                continue;
            }

            // --- DEBILIDAD x2 ---
            if (total==2) {
                debilidadesX2.add(atacante);
                continue;
            }

            // --- SUPER RESISTENCIA (x0.25) ---
            if (total==0.25) {
                superResistencias.add(atacante);
                continue;
            }

            // --- RESISTENCIA (x0.5) ---
            if (total==0.5) {
                resistencias.add(atacante);
                continue;
            }

            // --- NEUTRO ---
            if(total==1){
                debNeutro.add(atacante);
            }
        }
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
        if (!listaPokemonsFav.isEmpty()&& listaPokemonsFav.contains(p_name)) {
            favButton.setImageResource(R.drawable.favon);
        } else {
            favButton.setImageResource(R.drawable.favoff);
        }
    }
}

