package com.example.a21_kucherov

import android.content.Intent
import android.database.sqlite.SQLiteDatabase
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.ListView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var userList: ListView
    private lateinit var addButton: Button
    private lateinit var sqlHelper: DatabaseHelper
    private lateinit var db: SQLiteDatabase
    private val users = mutableListOf<String>()
    private lateinit var adapter: ArrayAdapter<String>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        userList = findViewById(R.id.userList)
        addButton = findViewById(R.id.addButton)

        sqlHelper = DatabaseHelper(this)
        db = sqlHelper.writableDatabase

        addButton.setOnClickListener {
            startActivity(Intent(this, UserActivity::class.java))
        }

        userList.setOnItemClickListener { _, _, position, _ ->
            val userId = getUserIdAtPosition(position)
            if (userId != null) {
                val intent = Intent(this, UserActivity::class.java).apply {
                    putExtra("id", userId)
                }
                startActivity(intent)
            }
        }

        updateUserList()
    }

    private fun updateUserList() {
        users.clear()
        val cursor = db.rawQuery("SELECT * FROM ${DatabaseHelper.TABLE}", null)

        cursor.use {
            while (it.moveToNext()) {
                val name = it.getString(1)
                val year = it.getInt(2)
                users.add("$name ($year)")
            }
        }

        if (!::adapter.isInitialized) {
            adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, users)
            userList.adapter = adapter
        } else {
            adapter.notifyDataSetChanged()
        }

        if (users.isEmpty()) {
            Toast.makeText(this, "Список пользователей пуст", Toast.LENGTH_SHORT).show()
        }
    }

    private fun getUserIdAtPosition(position: Int): Long? {
        val cursor = db.rawQuery(
            "SELECT ${DatabaseHelper.COLUMN_ID} FROM ${DatabaseHelper.TABLE} LIMIT 1 OFFSET $position",
            null
        )
        return cursor.use {
            if (it.moveToFirst()) it.getLong(0) else null
        }
    }

    override fun onResume() {
        super.onResume()
        updateUserList()
    }

    override fun onDestroy() {
        super.onDestroy()
        if (::db.isInitialized && db.isOpen) {
            db.close()
        }
    }
}