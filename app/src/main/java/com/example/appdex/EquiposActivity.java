package com.example.appdex;

import android.content.Intent;
import android.content.SharedPreferences;
import android.media.AudioManager;
import android.media.SoundPool;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.appdex.Adapter.AdaptadorEquipos;
import com.example.appdex.Model.Equipo;
import com.example.appdex.Model.Pokemon;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class EquiposActivity extends ActivityBase{
    ListView lstEquipos;

    List<Equipo> equipos = new ArrayList<>();
    private SoundPool sound;
    AdaptadorEquipos adapter;
    int victorias;
    int derrotas;

    private DBEquipos dbHelper;
    @Override
    protected String getCurrentScreen() {
        return "equipos";
    }
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_equipos);

        dbHelper = new DBEquipos(this);

        SharedPreferences preferences = getSharedPreferences("settings",MODE_PRIVATE);
        if(preferences.getBoolean("sonido",true)) {
            sound = new SoundPool(16, AudioManager.STREAM_MUSIC, 100);
            int so = sound.load(this, R.raw.equipo_sound, 1);
            sound.setOnLoadCompleteListener((soundPool, sampleId, status) -> {
                if (status == 0 && sampleId == so) {
                    soundPool.play(so, 1, 1, 1, 0, 1f);
                }
            });
        }

        adapter = new AdaptadorEquipos(this, equipos,this::eliminarEquipo, this::editarEquipo);
        lstEquipos = findViewById(R.id.lstEquipos);
        lstEquipos.setAdapter(adapter);

        FirebaseDatabase database = FirebaseDatabase.getInstance();

        Button add = findViewById(R.id.btnAddEquipo);
        add.setOnClickListener(v-> {

            Intent i = new Intent(this,AddEquipoActivity.class);
            startActivity(i);
        });


    }
    private void cargarEquipos() {
        equipos.clear();
        equipos.addAll(dbHelper.obtenerTodosLosEquipos());
        adapter.notifyDataSetChanged();
    }

    @Override
    protected void onResume() {
        super.onResume();
        cargarEquipos();
    }

    private void eliminarEquipo(Equipo equipo, int position) {
        dbHelper.eliminarEquipoPorTitulo(equipo.getTitulo());

        equipos.remove(position);
        adapter.notifyDataSetChanged();
        Toast.makeText(this,
                "Equipo eliminado: " + equipo.getTitulo(),
                Toast.LENGTH_SHORT).show();
    }
    private void editarEquipo(Equipo equipo){
        Intent i = new Intent(this, AddEquipoActivity.class);
        i.putExtra("titulo",equipo.getTitulo());
        startActivity(i);
    }
}
