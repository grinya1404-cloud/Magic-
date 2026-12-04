package com.grinya.magic

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.Toast

class MainMenuActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main_menu)

        findViewById<Button>(R.id.btnNewGame).setOnClickListener {
            startActivity(Intent(this, MainActivity::class.java))
        }

        // Пока не готовы — заглушки
        findViewById<Button>(R.id.btnDeckEditor).setOnClickListener {
            Toast.makeText(this, "Редактор колод — в разработке", Toast.LENGTH_SHORT).show()
        }
        findViewById<Button>(R.id.btnCardEditor).setOnClickListener {
            Toast.makeText(this, "Редактор карт — в разработке", Toast.LENGTH_SHORT).show()
        }
        findViewById<Button>(R.id.btnSettings).setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }

        findViewById<Button>(R.id.btnAbout).setOnClickListener {
            Toast.makeText(this, "Магия, v1.0. Собрано в CodeAssist", Toast.LENGTH_LONG).show()
        }
    }
}
