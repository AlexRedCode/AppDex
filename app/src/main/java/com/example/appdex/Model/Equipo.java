package com.example.appdex.Model;

import java.util.*;

public class Equipo {
    private String titulo;
    private int victorias;

    private int derrotas;
    private List<Pokemon> listaPkm = new ArrayList<>();


    public Equipo(String nombre){
        this.titulo = nombre;
    }
    public Equipo(){

    }

    public String getTitulo() {
        return titulo;
    }


    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public List<Pokemon> getListaPkm() {
        return listaPkm;
    }

    @Override
    public String toString() {
        return "Equipo{" +
                "titulo='" + titulo + '\'' +
                ", victorias=" + victorias +
                ", derrotas=" + derrotas +
                ", listaPkm=" + listaPkm +
                '}';
    }

    public void setListaPkm(List<Pokemon> listaPkm) {
        this.listaPkm = listaPkm;
    }
}
