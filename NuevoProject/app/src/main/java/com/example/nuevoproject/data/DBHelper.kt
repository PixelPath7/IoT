package com.example.nuevoproject.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DBHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE $TABLE_USUARIOS (
              $COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
              $COL_USUARIO TEXT NOT NULL UNIQUE,
              $COL_CONTRASENA TEXT NOT NULL
            )
            """.trimIndent()
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_USUARIOS")
        onCreate(db)
    }

    fun insertarUsuario(usuario: String, contrasena: String): Boolean {
        val values = ContentValues().apply {
            put(COL_USUARIO, usuario)
            put(COL_CONTRASENA, contrasena)
        }
        val resultado = writableDatabase.insert(TABLE_USUARIOS, null, values)
        return resultado != -1L
    }


    fun validarCredenciales(usuario: String, contrasena: String): Boolean {
        val cursor = readableDatabase.rawQuery(
            "SELECT $COL_ID FROM $TABLE_USUARIOS WHERE $COL_USUARIO=? AND $COL_CONTRASENA=?",
            arrayOf(usuario, contrasena)
        )
        val valido = cursor.count > 0
        cursor.close()
        return valido
    }

    companion object {
        private const val DATABASE_NAME = "usuarios.db"
        private const val DATABASE_VERSION = 1

        const val TABLE_USUARIOS = "usuarios"
        const val COL_ID = "id"
        const val COL_USUARIO = "usuario"
        const val COL_CONTRASENA = "contrasena"
    }
}
