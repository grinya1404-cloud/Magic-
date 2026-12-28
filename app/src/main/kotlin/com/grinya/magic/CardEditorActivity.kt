package com.grinya.magic

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.text.InputType
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.BaseAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ListView
import android.widget.ScrollView
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

class CardEditorActivity : Activity() {

    private val ELEMENTS = listOf("Fire", "Water", "Air", "Earth", "Death")
    private val cards = ArrayList<JSONObject>()
    private val file by lazy { File(filesDir, "cards.json") }
    private lateinit var adapter: BaseAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        load()
        adapter = object : BaseAdapter() {
            override fun getCount() = cards.size
            override fun getItem(p: Int) = cards[p]
            override fun getItemId(p: Int) = p.toLong()
            override fun getView(p: Int, cv: View?, parent: ViewGroup): View {
                val v = (cv as? TextView) ?: TextView(this@CardEditorActivity).apply {
                    setPadding(dp(16), dp(10), dp(16), dp(10))
                    textSize = 15f
                    setTextColor(Color.WHITE)
                }
                val c = cards[p]
                v.text = "${c.optString("name")} — ${c.optString("element")}, " +
                "ур. ${c.optInt("level")}, ${c.optString("type")}"
                return v
            }

        }

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#1A1A2E"))
            setPadding(dp(16), dp(12), dp(16), dp(12))
        }
        root.addView(TextView(this).apply {
                text = "Редактор карт (${cards.size})"
                textSize = 24f
                setTextColor(Color.WHITE)
        })
        val list = ListView(this).apply { adapter = this@CardEditorActivity.adapter }
        list.setOnItemClickListener { _, _, pos, _ -> showEditor(pos) }
        root.addView(list, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f)
            .apply { topMargin = dp(8) })

        root.addView(Button(this).apply {
                text = "+ Новая карта"
                setOnClickListener { showEditor(-1) }
        })
        setContentView(root)
    }

    // ===== Редактор одной карты =====

    private fun showEditor(pos: Int) {
        val isNew = pos < 0
        val card = if (isNew) JSONObject() else cards[pos]

        fun labeled(label: String, input: View): View {
            val box = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
            box.addView(TextView(this).apply {
                    text = label; textSize = 13f; setTextColor(Color.WHITE)
            })
            box.addView(input)
            return box
        }
        fun numEdit(value: Int) = EditText(this).apply {
            inputType = InputType.TYPE_CLASS_NUMBER
            setText(value.toString())
        }
        fun textEdit(value: String, multiline: Boolean = false) = EditText(this).apply {
            setText(value)
            if (multiline) {
                inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_MULTI_LINE
                minLines = 2; maxLines = 4
            }
        }

        val etName = textEdit(card.optString("name"))
        val spElement = Spinner(this).apply {
            adapter = ArrayAdapter(this@CardEditorActivity,
                android.R.layout.simple_spinner_dropdown_item, ELEMENTS)
            setSelection(ELEMENTS.indexOf(card.optString("element", "Fire")).coerceAtLeast(0))
        }
        val etLevel = numEdit(if (card.has("level")) card.optInt("level") else 1)
        val spType = Spinner(this).apply {
            adapter = ArrayAdapter(this@CardEditorActivity,
                android.R.layout.simple_spinner_dropdown_item, listOf("creature", "spell"))
            setSelection(if (card.optString("type", "creature") == "spell") 1 else 0)
        }
        val etAttack = numEdit(card.optInt("attack"))
        val etHealth = numEdit(card.optInt("health"))
        val etImage = textEdit(card.optString("imageRes", "atlas1:0"))
        val etEffect = textEdit(card.optString("effect"), true)
        val etAbility = textEdit(card.optString("ability"), true)

        val form = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(12), dp(20), dp(4))
            addView(labeled("Название", etName))
            addView(labeled("Стихия", spElement))
            addView(labeled("Уровень (= стоимость)", etLevel))
            addView(labeled("Тип", spType))
            addView(labeled("Атака", etAttack))
            addView(labeled("Здоровье", etHealth))
            addView(labeled("Картинка (например atlas1:0)", etImage))
            addView(labeled("Эффект (токены через ;)", etEffect))
            addView(labeled("Описание (для игрока)", etAbility))
            addView(Button(this@CardEditorActivity).apply {
                    text = "Справка по эффектам"
                    setOnClickListener { showEffectHelp() }
            })
        }

        AlertDialog.Builder(this)
        .setTitle(if (isNew) "Новая карта" else "Редактирование")
        .setView(ScrollView(this).apply { addView(form) })
        .setPositiveButton("Сохранить") { _, _ ->
            val name = etName.text.toString().trim()
            if (name.isEmpty()) {
                Toast.makeText(this, "Название не может быть пустым", Toast.LENGTH_SHORT).show()
                return@setPositiveButton
            }
            val edited = JSONObject()
            edited.put("id", if (isNew) "custom_" + System.currentTimeMillis()
                else card.optString("id"))
            edited.put("name", name)
            edited.put("element", ELEMENTS[spElement.selectedItemPosition])
            edited.put("level", etLevel.text.toString().toIntOrNull()?.coerceIn(1, 20) ?: 1)
            edited.put("type", if (spType.selectedItemPosition == 1) "spell" else "creature")
            edited.put("attack", etAttack.text.toString().toIntOrNull() ?: 0)
            edited.put("health", etHealth.text.toString().toIntOrNull() ?: 1)
            edited.put("imageRes", etImage.text.toString().trim().ifEmpty { "atlas1:0" })
            edited.put("effect", etEffect.text.toString().trim())
            edited.put("ability", etAbility.text.toString().trim())
            if (isNew) cards.add(edited) else cards[pos] = edited
            save()
            adapter.notifyDataSetChanged()
        }
        .apply {
            if (!isNew) setNegativeButton("Удалить") { _, _ ->
                AlertDialog.Builder(this@CardEditorActivity)
                .setMessage("Удалить «${card.optString("name")}»?")
                .setPositiveButton("Да") { _, _ ->
                    cards.removeAt(pos); save(); adapter.notifyDataSetChanged()
                }
                .setNegativeButton("Отмена", null)
                .show()
            }
            setNeutralButton("Отмена", null)
        }
        .show()
    }

    private fun showEffectHelp() {
        val help = TextView(this).apply {
            setPadding(dp(20), dp(12), dp(20), dp(4))
            textSize = 13f
            setTextColor(Color.WHITE)
            text = """
Существа (при входе, ent_):
ent_dmg_enemy:N — урон магу противника
ent_dmg_enemy_both:N — магу и всем его существам
ent_dmg_enemy_creatures:N — всем его существам
ent_dmg_maxhp_enemy:N — самому живучему существу
ent_dmg_owner:N — урон себе (Скелет)
ent_dmg_owner_if_lt:Elem:N:N — если сила Elem меньше N, урон себе N
ent_heal_owner:N — лечит владельцу N
ent_heal_own_creatures — полное лечение своих существ
ent_plus_power_owner:Elem:N / ent_minus_power_enemy:Elem:N
ent_minus_all_enemy:N / ent_minus_all_owner:N

Каждый ход (turn_):
turn_plus:Elem:N / turn_minus:Elem:N
turn_plus_all_owner:N / turn_minus_all_enemy:N
turn_minus_power_enemy:Elem:N
turn_heal_owner:N / turn_heal_self:N / turn_heal_own_creatures:N
turn_dmg_owner_if_lt_enemy:Elem:N

Заклинания (spell_):
spell_dmg_enemy_dyn:Elem:N — (сила Elem+N) магу противника
spell_dmg_enemy_flat:N — N магу противника
spell_dmg_enemy_creatures:N — всем существам противника
spell_dmg_enemy_creatures_dyn:Elem:N:M — (сила/2+M)
spell_dmg_enemy_both_dyn:Elem:N — магу и существам
spell_dmg_all_creatures:N — всем существам на столе
spell_dmg_equal_attack — каждому по его атаке
spell_meteor — 20 всем; своих не бьёт при Elem>11
spell_armageddon:Elem:N — (сила Elem+N) магу и всем существам
spell_heal_owner_dyn:Elem:N — (сила/2+N) себе
spell_heal_owner_mult:Elem:N — (сила Elem×N) себе
spell_heal_owner_creatures:N — себе и своим существам
spell_heal_owner_per_creature:N — N жизней за каждое убитое
spell_kill_maxhp — уничтожает самое живучее
spell_kill_all_creatures — уничтожает всех
spell_drain:Elem:N — вытягивает (сила/2+N)
spell_hypnosis — 2 самых сильных атакуют противника
spell_plus_power_owner:Elem:N / spell_minus_power_enemy:Elem:N
spell_minus_all_enemy:N

Ауры и прочее:
aura_attack_pct:N — +% атаке других существ
aura_spell_pct:N — +% силе заклинаний
aura_spell_dmg:N — +N к урону заклинаний
dynamic_attack — атака = сила стихии владельца
attack_all — атакует всех врагов
dmg_reduce_owner_pct:N / dmg_reduce_owner_flat:N — щиты
death_resurrect_if_gt:Elem:N — возрождение при силе Elem>N
lifesteal_half — вампиризм (половина урона в лечение)
death_plus_power:Elem:N / death_heal_owner:N — при смерти любого существа
""".trim()
        }
        AlertDialog.Builder(this).setTitle("Токены эффектов").setView(help)
        .setPositiveButton("Закрыть", null).show()
    }

    // ===== Хранение =====

    private fun load() {
        cards.clear()
        val text = if (file.exists()) file.readText()
        else resources.openRawResource(R.raw.cards).bufferedReader().use { it.readText() }
        val arr = JSONArray(text)
        for (i in 0 until arr.length()) cards.add(arr.getJSONObject(i))
    }

    private fun save() {
        val arr = JSONArray()
        cards.forEach { arr.put(it) }
        file.writeText(arr.toString(2))
        Toast.makeText(this, "Сохранено (${cards.size} карт)", Toast.LENGTH_SHORT).show()
    }

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
}
