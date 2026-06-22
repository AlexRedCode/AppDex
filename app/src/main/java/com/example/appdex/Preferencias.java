package com.example.appdex;

import static androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_NO;
import static androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_YES;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class Preferencias extends AppCompatActivity {

    SharedPreferences.Editor editor;
    ImageView img1;
    ImageView img2;
    ImageView img3;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_preferencias);

        EdgeToEdge.enable(this);
        SharedPreferences preferencias = getSharedPreferences("settings",MODE_PRIVATE);
        editor = preferencias.edit();
        EditText txtNombre = findViewById(R.id.editTxtUsuari);
        txtNombre.setText(preferencias.getString("Usuario","Nombre Usuario"));
        Switch switchTema = findViewById(R.id.switchTema);
        switchTema.setChecked(preferencias.getBoolean("switch",false));
        switchTema.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if(isChecked){
//                AppCompatDelegate.setDefaultNightMode(MODE_NIGHT_YES);
                editor.putBoolean("switch",true);
            }
            else{
//                AppCompatDelegate.setDefaultNightMode(MODE_NIGHT_NO);
                editor.putBoolean("switch",false);
            }
            getDelegate().applyDayNight();
        });

        Button btn = findViewById(R.id.buttonGuardarPreferencias);
        img1 = findViewById(R.id.imgIcon1);
        img2 = findViewById(R.id.imgIcon2);
        img3 = findViewById(R.id.imgIcon3);

        img1.setTag(R.drawable.ash);
        img2.setTag(R.drawable.brock);
        img3.setTag(R.drawable.misty);

        img1.setOnClickListener(v -> SeleccionarImg((Integer) v.getTag()));
        img2.setOnClickListener(v -> SeleccionarImg((Integer) v.getTag()));
        img3.setOnClickListener(v -> SeleccionarImg((Integer) v.getTag()));

        ImageView imgSo = findViewById(R.id.silenciarSonido);
        if (preferencias.getBoolean("sonido",true)){
            imgSo.setImageResource(android.R.drawable.ic_lock_silent_mode_off);
            imgSo.setTag("sonido_on");
        }else{
            imgSo.setImageResource(android.R.drawable.ic_lock_silent_mode);
            imgSo.setTag("sonido_off");
        }

        imgSo.setOnClickListener(v -> {
            ImageView img = (ImageView) v;

            if ("sonido_on".equals(img.getTag())) {
                img.setImageResource(android.R.drawable.ic_lock_silent_mode);
                img.setTag("sonido_off");
                editor.putBoolean("sonido",false);
            } else {
                img.setImageResource(android.R.drawable.ic_lock_silent_mode_off);
                img.setTag("sonido_on");
                editor.putBoolean("sonido",true);

            }
        });

        btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                editor.putString("Usuario",txtNombre.getText().toString());
                editor.apply();
                if(preferencias.getString("Usuario","Guest").length()<16){
                    Toast.makeText(Preferencias.this, R.string.MSG_UsuarioGuardado, Toast.LENGTH_SHORT).show();
                    startActivity( new Intent(Preferencias.this, MainActivity.class));

                }else{
                    Toast.makeText(Preferencias.this, R.string.MSG_UusarioError, Toast.LENGTH_SHORT).show();

                }
            }
        });

    }

    private void SeleccionarImg(int id) {
        editor.putInt("Avatar", id).apply();
        marcarSeleccion(id);
    }
    private void marcarSeleccion(int id){
        img1.setBackground(null);
        img2.setBackground(null);
        img3.setBackground(null);

        int fondo = R.drawable.bg_seleccion;

        if (id == R.drawable.ash)
            img1.setBackgroundResource(fondo);
        else if (id == R.drawable.brock)
            img2.setBackgroundResource(fondo);
        else if (id == R.drawable.misty)
            img3.setBackgroundResource(fondo);

    }
}