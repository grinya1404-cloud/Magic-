package com.grinya.magic

import android.content.res.Resources
import org.json.JSONArray

class CardRepository(
    private val resources: Resources,
    private val packageName: String
) {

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
        // 1) пробуем res/raw/cards.json
        val rawId = resources.getIdentifier("cards", "raw", packageName)
        if (rawId != 0) {
            return try {
                resources.openRawResource(rawId).bufferedReader(Charsets.UTF_8).use { it.readText() }
            } catch (e: Exception) { null }
        }
        // 2) пробуем assets/cards.json
        return try {
            resources.assets.open("cards.json").bufferedReader(Charsets.UTF_8).use { it.readText() }
        } catch (e: Exception) { null }
    }
}
