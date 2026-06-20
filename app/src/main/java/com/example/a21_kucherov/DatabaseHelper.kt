package com.example.a21_kucherov

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, SCHEMA) {

    companion object {
        private const val DATABASE_NAME = "userstore.db"
        private const val SCHEMA = 1
        const val TABLE = "users"
        const val COLUMN_ID = "_id"
        const val COLUMN_NAME = "name"
        const val COLUMN_YEAR = "year"
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE $TABLE (" +
                    "$COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "$COLUMN_NAME TEXT, " +
                    "$COLUMN_YEAR INTEGER);"
        )

        // Начальные данные
        db.execSQL("INSERT INTO $TABLE ($COLUMN_NAME, $COLUMN_YEAR) VALUES ('Том Смит', 1981);")
        db.execSQL("INSERT INTO $TABLE ($COLUMN_NAME, $COLUMN_YEAR) VALUES ('Анна Иванова', 1995);")
        db.execSQL("INSERT INTO $TABLE ($COLUMN_NAME, $COLUMN_YEAR) VALUES ('Петр Петров', 2000);")
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE")
        onCreate(db)
    }
}