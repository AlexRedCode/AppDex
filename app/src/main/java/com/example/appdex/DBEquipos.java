package com.example.appdex;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import androidx.annotation.Nullable;

import com.example.appdex.Model.Equipo;
import com.example.appdex.Model.Pokemon;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

public class DBEquipos extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "pokedex_equipos.db";
    private static final int DATABASE_VERSION = 1;

    private static final String TABLA_EQUIPOS = "equipos";
    private static final String KEY_EQ_ID = "id";
    private static final String KEY_EQ_TITULO = "titulo";

    private static final String TABLA_POKEMON = "pokemon_equipo";
    private static final String KEY_PK_ID = "id";
    private static final String KEY_PK_EQ_ID = "equipo_id";
    private static final String KEY_PK_NAME = "name";
    private static final String KEY_PK_URL = "urlImg";
    private static final String KEY_PK_TYPE1 = "type1";
    private static final String KEY_PK_TYPE2 = "type2";

    public DBEquipos(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("PRAGMA foreign_keys = ON;");

        String CREATE_EQUIPOS_TABLE = "CREATE TABLE " + TABLA_EQUIPOS + "("
                + KEY_EQ_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + KEY_EQ_TITULO + " TEXT UNIQUE"+ ")";

        String CREATE_POKEMON_TABLE = "CREATE TABLE " + TABLA_POKEMON + "("
                + KEY_PK_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + KEY_PK_EQ_ID + " INTEGER,"
                + KEY_PK_NAME + " TEXT,"
                + KEY_PK_URL + " TEXT,"
                + KEY_PK_TYPE1 + " TEXT,"
                + KEY_PK_TYPE2 + " TEXT,"
                + "FOREIGN KEY(" + KEY_PK_EQ_ID + ") REFERENCES " + TABLA_EQUIPOS + "(" + KEY_EQ_ID + ") ON DELETE CASCADE" + ")";

        db.execSQL(CREATE_EQUIPOS_TABLE);
        db.execSQL(CREATE_POKEMON_TABLE);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLA_POKEMON);
        db.execSQL("DROP TABLE IF EXISTS " + TABLA_EQUIPOS);
        onCreate(db);
    }


    public void guardarEquipo(Equipo equipo, String antiguoTitulo, boolean esEditar) {
        SQLiteDatabase db = this.getWritableDatabase();

        db.beginTransaction();
        try {
            ContentValues values = new ContentValues();
            values.put(KEY_EQ_TITULO, equipo.getTitulo());

            long equipoId = -1;

            if (esEditar) {
                Cursor cursor = db.rawQuery("SELECT " + KEY_EQ_ID + " FROM " + TABLA_EQUIPOS + " WHERE " + KEY_EQ_TITULO + " = ?", new String[]{antiguoTitulo});
                if (cursor.moveToFirst()) {
                    equipoId = cursor.getLong(0);
                }
                cursor.close();

                if (equipoId != -1) {
                    db.update(TABLA_EQUIPOS, values, KEY_EQ_ID + " = ?", new String[]{String.valueOf(equipoId)});
                    db.delete(TABLA_POKEMON, KEY_PK_EQ_ID + " = ?", new String[]{String.valueOf(equipoId)});
                } else {
                    equipoId = db.insert(TABLA_EQUIPOS, null, values);
                }
            } else {
                equipoId = db.insert(TABLA_EQUIPOS, null, values);
            }

            if (equipoId != -1 && equipo.getListaPkm() != null) {
                for (Pokemon p : equipo.getListaPkm()) {
                    ContentValues pkmValues = new ContentValues();
                    pkmValues.put(KEY_PK_EQ_ID, equipoId);
                    pkmValues.put(KEY_PK_NAME, p.getName());
                    pkmValues.put(KEY_PK_URL, p.getUrlImg());
                    pkmValues.put(KEY_PK_TYPE1, p.getType1());
                    pkmValues.put(KEY_PK_TYPE2, p.getType2());
                    db.insert(TABLA_POKEMON, null, pkmValues);
                }
            }

            db.setTransactionSuccessful();
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (db.inTransaction()) {
                db.endTransaction();
            }
            db.close();
        }
    }

    public List<Equipo> obtenerTodosLosEquipos() {
        List<Equipo> listaEquipos = new ArrayList<>();
        String selectQuery = "SELECT * FROM " + TABLA_EQUIPOS;
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);

        if (cursor.moveToFirst()) {
            int idIndex = cursor.getColumnIndex(KEY_EQ_ID);
            int tituloIndex = cursor.getColumnIndex(KEY_EQ_TITULO);

            do {
                Equipo e = new Equipo();
                long idEquipo = cursor.getLong(idIndex);
                e.setTitulo(cursor.getString(tituloIndex));

                List<Pokemon> pokemons = new ArrayList<>();
                String pkmQuery = "SELECT * FROM " + TABLA_POKEMON + " WHERE " + KEY_PK_EQ_ID + " = " + idEquipo;
                Cursor pkmCursor = db.rawQuery(pkmQuery, null);

                if (pkmCursor.moveToFirst()) {
                    int nameIndex = pkmCursor.getColumnIndex(KEY_PK_NAME);
                    int urlIndex = pkmCursor.getColumnIndex(KEY_PK_URL);
                    int t1Index = pkmCursor.getColumnIndex(KEY_PK_TYPE1);
                    int t2Index = pkmCursor.getColumnIndex(KEY_PK_TYPE2);

                    do {
                        Pokemon p = new Pokemon();
                        p.setName(pkmCursor.getString(nameIndex));
                        p.setUrlImg(pkmCursor.getString(urlIndex));
                        p.setType1(pkmCursor.getString(t1Index));
                        p.setType2(pkmCursor.getString(t2Index));
                        pokemons.add(p);
                    } while (pkmCursor.moveToNext());
                }
                pkmCursor.close();
                e.setListaPkm(pokemons);

                listaEquipos.add(e);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return listaEquipos;
    }

    public void eliminarEquipoPorTitulo(String titulo) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLA_EQUIPOS, KEY_EQ_TITULO + " = ?", new String[]{titulo});
        db.close();
    }

    public HashSet<String> obtenerNombresDeEquipos() {
        HashSet<String> nombres = new HashSet<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT " + KEY_EQ_TITULO + " FROM " + TABLA_EQUIPOS, null);
        if (cursor.moveToFirst()) {
            do {
                nombres.add(cursor.getString(0));
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return nombres;
    }
}