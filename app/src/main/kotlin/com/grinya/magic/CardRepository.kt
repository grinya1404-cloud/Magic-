package com.grinya.magic

import android.content.Context
import org.json.JSONArray
import java.io.File

class CardRepository(private val context: Context) {

    fun loadAll(): List<CardModel> {
        val list = mutableListOf<CardModel>()
        val json = readCardsJson() ?: return list

        try {
            val arr = JSONArray(json)
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                val card = CardModel().apply {
                    id = o.optString("id")
                    name = o.optString("name")
                    element = o.optString("element")
                    level = o.optInt("level")
                    type = o.optString("type")
                    attack = o.optInt("attack")
                    health = o.optInt("health")
                    imageRes = o.optString("imageRes")
                    effect = o.optString("effect")
                    ability = o.optString("ability")
                    cost = level // стоимость карты = её уровень
                }
                card.index = i
                if (card.type == "creature") card.maxHealth = card.health
                list.add(card)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return list
    }

    private fun readCardsJson(): String? {
        // 1) Редакторская копия — приоритетнее всего.
        //    Появляется после первого сохранения в CardEditorActivity.
        val edited = File(context.filesDir, "cards.json")
        if (edited.exists()) {
            return try {
                edited.readText(Charsets.UTF_8)
            } catch (e: Exception) { null }
        }
        // 2) Встроенная колода res/raw/cards.json
        val rawId = context.resources.getIdentifier("cards", "raw", context.packageName)
        if (rawId != 0) {
            return try {
                context.resources.openRawResource(rawId)
                    .bufferedReader(Charsets.UTF_8).use { it.readText() }
            } catch (e: Exception) { null }
        }
        // 3) assets/cards.json — запасной вариант
        return try {
            context.assets.open("cards.json")
                .bufferedReader(Charsets.UTF_8).use { it.readText() }
        } catch (e: Exception) { null }
    }
}
