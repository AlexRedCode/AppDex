package com.example.appdex;
import static androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_NO;
import static androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_YES;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.Firebase;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import java.util.Random;

public abstract class ActivityBase extends AppCompatActivity {
    private FirebaseAuth mAuth;
    protected abstract String getCurrentScreen();
    @Override
    protected void onCreate(Bundle savedInstanceState){
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_equipo);
        EdgeToEdge.enable(this);
        mAuth = FirebaseAuth.getInstance();

        if (mAuth.getCurrentUser() == null) {
            mAuth.signInAnonymously()
                    .addOnCompleteListener(task -> {
                        if (task.isSuccessful()) {
                            FirebaseUser user = mAuth.getCurrentUser();
                        }
                    });
        }
    }
    @Override
    public void setContentView(int layoutResID) {

        View base = getLayoutInflater().inflate(R.layout.activity_base, null);
        FrameLayout container = base.findViewById(R.id.contentContainer);
        getLayoutInflater().inflate(layoutResID, container, true);
        super.setContentView(base);

        SharedPreferences preferences = getSharedPreferences("settings",MODE_PRIVATE);


        TextView txtUsuario = base.findViewById(R.id.txtUsuario);
        ImageView imgUsuario = base.findViewById(R.id.imgUsuario);
        ImageButton btnPreferencias = base.findViewById(R.id.btnPreferencias);
        Random random = new Random();
        int numRand = random.nextInt(5);
        boolean dark = preferences.getBoolean("switch",false);
        if(dark){
            AppCompatDelegate.setDefaultNightMode(MODE_NIGHT_YES);
        }else{
            AppCompatDelegate.setDefaultNightMode(MODE_NIGHT_NO);
        }
        getDelegate().applyDayNight();


        txtUsuario.setText(preferences.getString("Usuario","GuestUser "+numRand));
        imgUsuario.setImageResource(preferences.getInt("Avatar",R.drawable.ash));

        btnPreferencias.setOnClickListener(v ->
                startActivity(new Intent(this, Preferencias.class))
        );

        base.findViewById(R.id.btnPokedex).setOnClickListener(v -> {
            if (!getCurrentScreen().equals("pokedex")) {
                Intent i = new Intent(this, MainActivity.class);
                i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(i);
            }
        });

        base.findViewById(R.id.btnEquipos).setOnClickListener(v -> {
            if (!getCurrentScreen().equals("equipos")) {
                Intent i = new Intent(this, EquiposActivity.class);
                i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(i);
            }
        });

    }
}
