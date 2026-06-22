package com.example.appdex;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.widget.ImageView;

import androidx.core.content.ContextCompat;

import com.google.android.material.chip.Chip;

import java.util.ArrayList;
import java.util.List;

public class TiposPokemon {
    public static void cambiarFondoPorTipo(View fondo,String tipo) {

        int bgRes;

        switch (tipo.toLowerCase()) {
            case "bug":       bgRes = R.drawable.bg_patron_bicho;     break;
            case "dark":      bgRes = R.drawable.bg_patron_siniestro; break;
            case "dragon":    bgRes = R.drawable.bg_patron_dragon;    break;
            case "electric":  bgRes = R.drawable.bg_patron_electrico; break;
            case "fairy":     bgRes = R.drawable.bg_patron_hada;      break;
            case "fighting":  bgRes = R.drawable.bg_patron_lucha;     break;
            case "fire":      bgRes = R.drawable.bg_patron_fuego;     break;
            case "flying":    bgRes = R.drawable.bg_patron_volador;   break;
            case "ghost":     bgRes = R.drawable.bg_patron_fantasma;  break;
            case "grass":     bgRes = R.drawable.bg_patron_planta;    break;
            case "ground":    bgRes = R.drawable.bg_patron_tierra;    break;
            case "ice":       bgRes = R.drawable.bg_patron_hielo;     break;
            case "normal":    bgRes = R.drawable.bg_patron_normal;    break;
            case "poison":    bgRes = R.drawable.bg_patron_veneno;    break;
            case "psychic":   bgRes = R.drawable.bg_patron_psiquico;  break;
            case "rock":      bgRes = R.drawable.bg_patron_roca;      break;
            case "steel":     bgRes = R.drawable.bg_patron_acero;     break;
            case "water":     bgRes = R.drawable.bg_patron_agua;      break;
            default:          bgRes = R.drawable.bg_patron_normal;    break;
        }
        System.out.println("********** HOLA **********"+tipo+"; "+bgRes);
        fondo.setBackgroundResource(bgRes);fondo.invalidate();
    }
    public static void actualizarIcono(String tipo, View iconoTipo) {
        int drawableId;
        if(tipo==null) return;
        switch(tipo.toLowerCase()) {
            case "normal":   drawableId = R.drawable.icono_normal; break;
            case "fire":     drawableId = R.drawable.icono_fuego; break;
            case "water":    drawableId = R.drawable.icono_agua; break;
            case "grass":    drawableId = R.drawable.icono_planta; break;
            case "electric": drawableId = R.drawable.icono_electrico; break;
            case "ice":      drawableId = R.drawable.icono_hielo; break;
            case "fighting": drawableId = R.drawable.icono_lucha; break;
            case "poison":   drawableId = R.drawable.icono_veneno; break;
            case "ground":   drawableId = R.drawable.icono_tierra; break;
            case "flying":   drawableId = R.drawable.icono_volador; break;
            case "psychic":  drawableId = R.drawable.icono_psiquico; break;
            case "bug":      drawableId = R.drawable.icono_bicho; break;
            case "rock":     drawableId = R.drawable.icono_roca; break;
            case "ghost":    drawableId = R.drawable.icono_fantasma; break;
            case "dragon":   drawableId = R.drawable.icono_dragon; break;
            case "dark":     drawableId = R.drawable.icono_siniestro; break;
            case "steel":    drawableId = R.drawable.icono_acero; break;
            case "fairy":    drawableId = R.drawable.icono_hada; break;
            default:         drawableId = R.drawable.icono_normal; break;
        }

        iconoTipo.setBackgroundResource(drawableId);
    }
    public static int actualizarSRC(String tipo) {
        int drawableId;
        if(tipo==null) return 0;
        switch(tipo.toLowerCase()) {
            case "normal":   drawableId = R.drawable.icono_normal; break;
            case "fire":     drawableId = R.drawable.icono_fuego; break;
            case "water":    drawableId = R.drawable.icono_agua; break;
            case "grass":    drawableId = R.drawable.icono_planta; break;
            case "electric": drawableId = R.drawable.icono_electrico; break;
            case "ice":      drawableId = R.drawable.icono_hielo; break;
            case "fighting": drawableId = R.drawable.icono_lucha; break;
            case "poison":   drawableId = R.drawable.icono_veneno; break;
            case "ground":   drawableId = R.drawable.icono_tierra; break;
            case "flying":   drawableId = R.drawable.icono_volador; break;
            case "psychic":  drawableId = R.drawable.icono_psiquico; break;
            case "bug":      drawableId = R.drawable.icono_bicho; break;
            case "rock":     drawableId = R.drawable.icono_roca; break;
            case "ghost":    drawableId = R.drawable.icono_fantasma; break;
            case "dragon":   drawableId = R.drawable.icono_dragon; break;
            case "dark":     drawableId = R.drawable.icono_siniestro; break;
            case "steel":    drawableId = R.drawable.icono_acero; break;
            case "fairy":    drawableId = R.drawable.icono_hada; break;
            default:         drawableId = R.drawable.icono_normal; break;
        }
        return drawableId;
    }
    public static void BackgroundPorTipo(Chip tipo, Context context){
        String tipoTexto = tipo.getText().toString().toLowerCase();
        int colorRes;

        switch(tipoTexto){
            case "normal":   colorRes = R.color.Normal; break;
            case "water":    colorRes = R.color.Water; break;
            case "grass":    colorRes = R.color.Grass; break;
            case "fire":     colorRes = R.color.Fire; break;
            case "electric": colorRes = R.color.Electric; break;
            case "poison":   colorRes = R.color.Poison; break;
            case "ground":   colorRes = R.color.Ground; break;
            case "rock":     colorRes = R.color.Rock; break;
            case "ghost":    colorRes = R.color.Ghost; break;
            case "bug":      colorRes = R.color.Bug; break;
            case "fighting": colorRes = R.color.Fighting; break;
            case "ice":      colorRes = R.color.Ice; break;
            case "flying":   colorRes = R.color.Flying; break;
            case "psychic":  colorRes = R.color.Psychic; break;
            case "dragon":   colorRes = R.color.Dragon; break;
            case "dark":     colorRes = R.color.Dark; break;
            case "steel":    colorRes = R.color.Steel; break;
            case "fairy":    colorRes = R.color.Fairy; break;
            default:         colorRes = R.color.Normal; break;
        }

        tipo.setChipBackgroundColor(
                ColorStateList.valueOf(ContextCompat.getColor(context, colorRes))
        );
    }
    public static List<String> cargarTipos(){
        List<String> list = new ArrayList<>();
        list.add("normal");
        list.add("water");
        list.add("grass");
        list.add("fire");
        list.add("electric");
        list.add("poison");
        list.add("ground");
        list.add("rock");
        list.add("ghost");
        list.add("bug");
        list.add("fighting");
        list.add("ice");
        list.add("flying");
        list.add("psychic");
        list.add("dragon");
        list.add("dark");
        list.add("steel");
        list.add("fairy");
        return list;
    }

    public static double getMultiplicador(String atacante, String defensor) {
        atacante = atacante.toLowerCase();
        defensor = defensor.toLowerCase();
        double mult=0;
        System.out.println("Atacante: "+atacante+"; Defensor: "+defensor);
        switch (atacante) {

            case "normal":
                switch (defensor) {
                    case "rock":
                    case "steel":
                        mult = 0.5;
                        break;
                    case "ghost":
                        mult = 0.0;
                        break;
                    default:
                        mult = 1.0;
                        break;
                }
            break;
            case "fire":
                switch (defensor) {
                    case "grass":
                    case "ice":
                    case "steel":
                    case "bug":
                        mult = 2.0;
                        break;

                    case "fire":
                    case "water":
                    case "rock":
                    case "dragon":
                        mult = 0.5;
                        break;
                    default:
                        mult = 1.0;
                        break;
                }
                break;
            case "water":
                switch (defensor) {
                    case "fire":
                    case "ground":
                    case "rock":
                        mult = 2.0;
                        break;

                    case "water":
                    case "grass":
                    case "dragon":
                        mult = 0.5;
                        break;
                    default:
                        mult = 1.0;
                        break;
                }
                break;
            case "grass":
                switch (defensor) {
                    case "water":
                    case "ground":
                    case "rock":
                        mult = 2.0;
                        break;

                    case "fire":
                    case "grass":
                    case "flying":
                    case "poison":
                    case "bug":
                    case "dragon":
                    case "steel":
                        mult = 0.5;
                        break;
                    default:
                        mult = 1.0;
                        break;
                }
                break;
            case "electric":
                switch (defensor) {
                    case "water":
                    case "flying":
                        mult = 2.0;
                        break;
                    case "electric":
                    case "grass":
                    case "dragon":
                        mult = 0.5;
                        break;

                    case "ground":
                        mult = 0.0;
                        break;
                    default:
                        mult = 1.0;
                        break;

                }
                break;
            case "ice":
                switch (defensor) {
                    case "grass":
                    case "ground":
                    case "flying":
                    case "dragon":
                        mult = 2.0;
                        break;
                    case "fire":
                    case "water":
                    case "ice":
                    case "steel":
                        mult = 0.5;
                        break;
                    default:
                        mult = 1.0;
                        break;
                }
                break;
            case "fighting":
                switch (defensor) {
                    case "normal":
                    case "ice":
                    case "dark":
                    case "rock":
                    case "steel":
                        mult = 2.0;
                        break;
                    case "poison":
                    case "flying":
                    case "psychic":
                    case "bug":
                    case "fairy":
                        mult = 0.5;
                        break;
                    case "ghost":
                        mult = 0.0;
                        break;
                    default:
                        mult = 1.0;
                        break;
                }
                break;
            case "poison":
                switch (defensor) {
                    case "grass":
                    case "fairy":
                        mult = 2.0;
                        break;
                    case "poison":
                    case "ground":
                    case "rock":
                    case "ghost":
                        mult = 0.5;
                        break;
                    case "steel":
                        mult = 0.0;
                        break;
                    default:
                        mult = 1.0;
                        break;
                }
                break;
            case "ground":
                switch (defensor) {
                    case "fire":
                    case "poison":
                    case "rock":
                    case "electric":
                    case "steel":
                        mult = 2.0;
                        break;

                    case "grass":
                    case "bug":
                        mult = 0.5;
                        break;

                    case "flying":
                        mult = 0.0;
                        break;
                    default:
                        mult = 1.0;
                        break;
                }
                break;
            case "flying":
                switch (defensor) {
                    case "grass":
                    case "fighting":
                    case "bug":
                        mult = 2.0;
                        break;

                    case "electric":
                    case "rock":
                    case "steel":
                        mult = 0.5;
                    default:
                        mult = 1.0;
                }
                break;
            case "psychic":
                switch (defensor) {
                    case "fighting":
                    case "poison":
                        mult = 2.0;
                        break;

                    case "psychic":
                    case "steel":
                        mult = 0.5;
                        break;

                    case "dark":
                        mult = 0.0;
                        break;
                    default:
                        mult = 1.0;
                        break;
                }
                break;
            case "bug":
                switch (defensor) {
                    case "grass":
                    case "psychic":
                    case "dark":
                        mult = 2.0;
                        break;

                    case "fire":
                    case "fighting":
                    case "poison":
                    case "flying":
                    case "ghost":
                    case "steel":
                    case "fairy":
                        mult = 0.5;
                        break;
                    default:
                        mult = 1.0;
                        break;
                }
                break;
            case "rock":
                switch (defensor) {
                    case "fire":
                    case "ice":
                    case "flying":
                    case "bug":
                        mult = 2.0;
                        break;

                    case "fighting":
                    case "ground":
                    case "steel":
                        mult = 0.5;
                        break;
                    default:
                        mult = 1.0;
                        break;
                }
                break;
            case "ghost":
                switch (defensor) {
                    case "psychic":
                    case "ghost":
                        mult = 2.0;
                        break;

                    case "dark":
                        mult = 0.5;
                        break;
                    case "normal":
                        mult = 0.0;
                        break;
                    default:
                        mult = 1.0;
                        break;
                }
                break;
            case "dragon":
                switch (defensor) {
                    case "dragon":
                        mult = 2.0;
                        break;
                    case "steel":
                        mult = 0.5;
                        break;
                    case "fairy":
                        mult = 0.0;
                        break;
                    default:
                        mult = 1.0;
                        break;
                }
                break;
            case "dark":
                switch (defensor) {
                    case "psychic":
                    case "ghost":
                        mult = 2.0;
                        break;
                    case "fighting":
                    case "dark":
                    case "fairy":
                        mult = 0.5;
                        break;
                    default:
                        mult = 1.0;
                        break;
                }
                break;
            case "steel":
                switch (defensor) {
                    case "ice":
                    case "rock":
                    case "fairy":
                        mult = 2.0;
                        break;
                    case "fire":
                    case "water":
                    case "steel":
                    case "electric":
                        mult = 0.5;
                        break;
                    default:
                        mult = 1.0;
                        break;
                }
                break;
            case "fairy":
                switch (defensor) {
                    case "fighting":
                    case "dragon":
                    case "dark":
                        mult = 2.0;
                        break;
                    case "fire":
                    case "poison":
                    case "steel":
                        mult = 0.5;
                        break;
                    default:
                        mult = 1.0;
                        break;
                }
                break;
            default:
                mult=1.0;
                break;
        }
        System.out.println("Resultado: "+mult+"\n-------------------------------------------------------------------------------\n\n");
        return mult;
    }

}
