package com.grinya.magic

import android.content.Context
import android.util.Log


object GameSettings {
    private const val PREFS = "game_settings"

    // Впиши сюда коды стихий ровно как в cards.json (значения card.element)
    val ELEMENTS = arrayOf("Fire", "Water", "Earth", "Air", "Death")

    fun prefs(ctx: Context) = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun initialLife(ctx: Context): Int = prefs(ctx).getInt("initial_life", 30)
    fun elementPower(ctx: Context, element: String): Int =
    prefs(ctx).getInt("power_$element", 1)

    fun dumpAll(ctx: Context) {
        val all = prefs(ctx).all
        for ((k, v) in all) Log.d("GS", "$k = $v")
    }

}
