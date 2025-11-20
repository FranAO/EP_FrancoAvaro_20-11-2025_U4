package com.example.ep_francoavaro_20_11_2025_u4;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import androidx.annotation.Nullable;

import java.util.ArrayList;

public class DBHelper extends SQLiteOpenHelper
{
    public DBHelper(@Nullable Context context) {
        super(context, "EmpresasDB", null, 1);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE empresas (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "nombre TEXT, " +
                "telefonos TEXT, " +
                "domicilio TEXT, " +
                "observaciones TEXT, " +
                "contacto TEXT, " +
                "abreviatura TEXT)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS empresas");
        onCreate(db);
    }

    public boolean insertarEmpresa(Empresa e)
    {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("nombre", e.getNombre());
        values.put("telefonos", e.getTelefonos());
        values.put("domicilio", e.getDomicilio());
        values.put("observaciones", e.getObservaciones());
        values.put("contacto", e.getContacto());
        values.put("abreviatura", e.getAbreviatura());

        long resultado = db.insert("empresas", null, values);
        return resultado != -1;
    }

    public boolean editarEmpresa(Empresa e)
    {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("nombre", e.getNombre());
        values.put("telefonos", e.getTelefonos());
        values.put("domicilio", e.getDomicilio());
        values.put("observaciones", e.getObservaciones());
        values.put("contacto", e.getContacto());
        values.put("abreviatura", e.getAbreviatura());

        int editar = db.update(
                "empresas",
                values,
                "id = ?",
                new String[]{String.valueOf(e.getId())}
        );

        return editar > 0;
    }

    public boolean eliminarEmpresa(int id)
    {
        SQLiteDatabase db = this.getWritableDatabase();
        int eliminar = db.delete(
                "empresas",
                "id = ?",
                new String[]{String.valueOf(id)}
        );

        return eliminar > 0;
    }

    public ArrayList<Empresa> obtenerEmpresas()
    {
        ArrayList<Empresa> lista = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM empresas", null);
        if(cursor.moveToFirst())
        {
            do{
                Empresa empresa = new Empresa();
                empresa.setId(cursor.getInt(0));
                empresa.setNombre(cursor.getString(1));
                empresa.setTelefonos(cursor.getString(2));
                empresa.setDomicilio(cursor.getString(3));
                empresa.setObservaciones(cursor.getString(4));
                empresa.setContacto(cursor.getString(5));
                empresa.setAbreviatura(cursor.getString(6));
                lista.add(empresa);
            } while (cursor.moveToNext());
        }

        cursor.close();
        return lista;
    }
}

