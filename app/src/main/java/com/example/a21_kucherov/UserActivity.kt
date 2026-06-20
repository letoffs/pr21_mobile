package com.example.a21_kucherov

import android.content.ContentValues
import android.content.Intent
import android.database.sqlite.SQLiteDatabase
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class UserActivity : AppCompatActivity() {

    private lateinit var nameBox: EditText
    private lateinit var yearBox: EditText
    private lateinit var delButton: Button
    private lateinit var saveButton: Button
    private lateinit var sqlHelper: DatabaseHelper
    private lateinit var db: SQLiteDatabase
    private var userId: Long = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_user)

        nameBox = findViewById(R.id.name)
        yearBox = findViewById(R.id.year)
        delButton = findViewById(R.id.deleteButton)
        saveButton = findViewById(R.id.saveButton)

        sqlHelper = DatabaseHelper(this)
        db = sqlHelper.writableDatabase

        userId = intent.getLongExtra("id", 0)

        if (userId > 0) {
            val userCursor = db.rawQuery(
                "SELECT * FROM ${DatabaseHelper.TABLE} WHERE ${DatabaseHelper.COLUMN_ID}=?",
                arrayOf(userId.toString())
            )
            userCursor?.use {
                if (it.moveToFirst()) {
                    nameBox.setText(it.getString(1))
                    yearBox.setText(it.getInt(2).toString())
                }
            }
        } else {
            delButton.visibility = View.GONE
        }
    }

    fun save(view: View) {
        val name = nameBox.text.toString().trim()
        val yearText = yearBox.text.toString().trim()

        if (name.isEmpty() || yearText.isEmpty()) {
            Toast.makeText(this, "Заполните все поля", Toast.LENGTH_SHORT).show()
            return
        }

        val year = yearText.toIntOrNull()
        if (year == null || year < 1900 || year > 2026) {
            Toast.makeText(this, "Введите корректный год (1900-2026)", Toast.LENGTH_SHORT).show()
            return
        }

        val cv = ContentValues().apply {
            put(DatabaseHelper.COLUMN_NAME, name)
            put(DatabaseHelper.COLUMN_YEAR, year)
        }

        if (userId > 0) {
            db.update(DatabaseHelper.TABLE, cv, "${DatabaseHelper.COLUMN_ID}=$userId", null)
            Toast.makeText(this, "Пользователь обновлен", Toast.LENGTH_SHORT).show()
        } else {
            db.insert(DatabaseHelper.TABLE, null, cv)
            Toast.makeText(this, "Пользователь добавлен", Toast.LENGTH_SHORT).show()
        }
        goHome()
    }

    fun delete(view: View) {
        db.delete(DatabaseHelper.TABLE, "${DatabaseHelper.COLUMN_ID}=?", arrayOf(userId.toString()))
        Toast.makeText(this, "Пользователь удален", Toast.LENGTH_SHORT).show()
        goHome()
    }

    private fun goHome() {
        db.close()
        val intent = Intent(this, MainActivity::class.java)
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        startActivity(intent)
        finish()
    }

    override fun onDestroy() {
        super.onDestroy()
        if (::db.isInitialized && db.isOpen) {
            db.close()
        }
    }
}