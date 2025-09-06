package com.example.agente_ia.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.agente_ia.models.Producto;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "ListaCompras.db";
    private static final int DATABASE_VERSION = 1;

    private static final String TABLE_PRODUCTOS = "productos";
    private static final String COLUMN_ID = "id";
    private static final String COLUMN_NOMBRE = "nombre";
    private static final String COLUMN_ESTADO = "estado";
    private static final String COLUMN_FECHA = "fecha";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String CREATE_PRODUCTOS_TABLE = "CREATE TABLE " + TABLE_PRODUCTOS + "("
                + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_NOMBRE + " TEXT,"
                + COLUMN_ESTADO + " TEXT,"
                + COLUMN_FECHA + " TEXT"
                + ")";
        db.execSQL(CREATE_PRODUCTOS_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PRODUCTOS);
        onCreate(db);
    }

    // Agregar un producto
    public long insertarProducto(Producto producto) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_NOMBRE, producto.getNombre());
        values.put(COLUMN_ESTADO, producto.getEstado());
        values.put(COLUMN_FECHA, producto.getFecha());
        long id = db.insert(TABLE_PRODUCTOS, null, values);
        db.close();
        return id;
    }

    // Obtener todos los productos
    public List<Producto> getAllProductos() {
        List<Producto> productoList = new ArrayList<>();
        String selectQuery = "SELECT * FROM " + TABLE_PRODUCTOS;
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);

        if (cursor.moveToFirst()) {
            do {
                Producto producto = new Producto(
                    cursor.getInt(0),
                    cursor.getString(1),
                    cursor.getString(2),
                    cursor.getString(3)
                );
                productoList.add(producto);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return productoList;
    }

    // Filtrar productos por estado
    public List<Producto> getProductosPorEstado(String estado) {
        List<Producto> productoList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_PRODUCTOS, null,
                COLUMN_ESTADO + "=?", new String[]{estado},
                null, null, null);

        if (cursor.moveToFirst()) {
            do {
                Producto producto = new Producto(
                    cursor.getInt(0),
                    cursor.getString(1),
                    cursor.getString(2),
                    cursor.getString(3)
                );
                productoList.add(producto);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return productoList;
    }

    // Filtrar productos por fecha
    public List<Producto> getProductosPorFecha(String fecha) {
        List<Producto> productoList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_PRODUCTOS, null,
                COLUMN_FECHA + "=?", new String[]{fecha},
                null, null, null);

        if (cursor.moveToFirst()) {
            do {
                Producto producto = new Producto(
                    cursor.getInt(0),
                    cursor.getString(1),
                    cursor.getString(2),
                    cursor.getString(3)
                );
                productoList.add(producto);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return productoList;
    }

    // Actualizar estado de un producto
    public int actualizarEstadoProducto(int id, String nuevoEstado) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_ESTADO, nuevoEstado);
        return db.update(TABLE_PRODUCTOS, values, COLUMN_ID + "=?",
                new String[]{String.valueOf(id)});
    }
}
