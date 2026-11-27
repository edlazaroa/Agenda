package com.example.agenda;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class AgendaDB extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "agenda.db";
    private static final int DATABASE_VERSION = 1;

    public static final String TABLE_CONTACTES = "contactes";
    public static final String COL_ID = "id";
    public static final String COL_NOM = "nom";
    public static final String COL_COGNOM = "cognom";
    public static final String COL_ADRECA = "adreca";
    public static final String COL_TELEFON = "telefon";
    public static final String COL_MAIL = "mail";
    public static final String COL_DATA_NAIXEMENT = "dataNaixement";

    private static final String SQL_CREATE =
            "CREATE TABLE " + TABLE_CONTACTES + " (" +
                    COL_ID + " INTEGER PRIMARY KEY, " +
                    COL_NOM + " TEXT, " +
                    COL_COGNOM + " TEXT, " +
                    COL_ADRECA + " TEXT, " +
                    COL_TELEFON + " TEXT, " +
                    COL_MAIL + " TEXT, " +
                    COL_DATA_NAIXEMENT + " TEXT)";

    public AgendaDB(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(SQL_CREATE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_CONTACTES);
        onCreate(db);
    }

    public List<Contacte> obtenirTots() {
        List<Contacte> llista = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(TABLE_CONTACTES, null, null, null, null, null, null);

        while (cursor.moveToNext()) {
            Contacte c = new Contacte();
            c.setId(cursor.getLong(cursor.getColumnIndexOrThrow(COL_ID)));
            c.setNom(cursor.getString(cursor.getColumnIndexOrThrow(COL_NOM)));
            c.setCognom(cursor.getString(cursor.getColumnIndexOrThrow(COL_COGNOM)));
            c.setAdreca(cursor.getString(cursor.getColumnIndexOrThrow(COL_ADRECA)));
            c.setTelefon(cursor.getString(cursor.getColumnIndexOrThrow(COL_TELEFON)));
            c.setMail(cursor.getString(cursor.getColumnIndexOrThrow(COL_MAIL)));
            c.setDataNaixement(cursor.getString(cursor.getColumnIndexOrThrow(COL_DATA_NAIXEMENT)));
            llista.add(c);
        }
        cursor.close();
        db.close();
        return llista;
    }

    public void inserir(Contacte c) {
        SQLiteDatabase db = getWritableDatabase();
        db.insert(TABLE_CONTACTES, null, toContentValues(c, true));
        db.close();
    }

    public void actualitzar(Contacte c) {
        SQLiteDatabase db = getWritableDatabase();
        db.update(TABLE_CONTACTES, toContentValues(c, false),
                COL_ID + " = ?", new String[]{String.valueOf(c.getId())});
        db.close();
    }

    public void esborrar(long id) {
        SQLiteDatabase db = getWritableDatabase();
        db.delete(TABLE_CONTACTES, COL_ID + " = ?", new String[]{String.valueOf(id)});
        db.close();
    }

    private ContentValues toContentValues(Contacte c, boolean incloureId) {
        ContentValues values = new ContentValues();
        if (incloureId) {
            values.put(COL_ID, c.getId());
        }
        values.put(COL_NOM, c.getNom());
        values.put(COL_COGNOM, c.getCognom());
        values.put(COL_ADRECA, c.getAdreca());
        values.put(COL_TELEFON, c.getTelefon());
        values.put(COL_MAIL, c.getMail());
        values.put(COL_DATA_NAIXEMENT, c.getDataNaixement());
        return values;
    }
}