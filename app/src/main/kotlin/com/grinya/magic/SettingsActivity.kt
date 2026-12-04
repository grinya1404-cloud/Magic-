package com.grinya.magic

import android.app.Activity
import android.os.Bundle
import android.text.InputType
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class SettingsActivity : Activity() {

    private lateinit var lifeInput: EditText
    private val elementInputs = mutableMapOf<String, EditText>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        lifeInput = findViewById(R.id.lifeInput)
        lifeInput.setText(GameSettings.initialLife(this).toString())

        val container = findViewById<LinearLayout>(R.id.elementsContainer)
        for (element in GameSettings.ELEMENTS) {
            container.addView(makeRow(element))
        }

        // findViewById<Button>(R.id.btnScan /* btnSave */).setOnClickListener { save() }
        findViewById<Button>(R.id.btnSave).setOnClickListener { save() }
    }

    private fun makeRow(element: String): LinearLayout {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }
        row.addView(TextView(this).apply {
            text = "$element:"
            setTextColor(0xFFFFFFFF.toInt())
            setPadding(0, 16, 16, 16)
        })
        row.addView(EditText(this).apply {
            layoutParams = LinearLayout.LayoutParams(120, ViewGroup.LayoutParams.WRAP_CONTENT)
            inputType = InputType.TYPE_CLASS_NUMBER
            setText(GameSettings.elementPower(context, element).toString())
            elementInputs[element] = this
        })
        return row
    }

    private fun save() {
        val life = lifeInput.text.toString().toIntOrNull()
        if (life == null || life < 1 || life > 999) {
            Toast.makeText(this, "Жизни: число от 1 до 999", Toast.LENGTH_SHORT).show()
            return
        }
        val prefs = GameSettings.prefs(this)
        prefs.edit().putInt("initial_life", life).apply()
        for ((element, input) in elementInputs) {
            val value = input.text.toString().toIntOrNull()
            if (value == null || value < 0 || value > 99) {
                Toast.makeText(this, "Сила «$element»: от 0 до 99", Toast.LENGTH_SHORT).show()
                return
            }
            prefs.edit().putInt("power_$element", value).apply()
        }
        Toast.makeText(this, "Настройки сохранены", Toast.LENGTH_SHORT).show()
        finish()
    }
}
