package com.grinya.magic

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.BitmapRegionDecoder
import android.graphics.Rect
import android.graphics.drawable.BitmapDrawable

object CardArt {

    private const val COLS = 5
    private const val ROWS = 5
    private const val PER_SHEET = COLS * ROWS

    private val sheetCache = HashMap<String, ByteArray>()
    private val regionCache = HashMap<String, BitmapDrawable>()

    /**
     * index    — порядковый номер карты из cards.json (0..)
     * imageRes — "" | "13" | "atlas2:7" | "имя_ресурса"
     */
    fun get(context: Context, index: Int, imageRes: String, targetSizePx: Int): BitmapDrawable? {
        val key = "$index|$imageRes@$targetSizePx"
        regionCache[key]?.let { return it }

        val img = imageRes.trim()
        if (img.isNotEmpty()) {
            val colon = img.indexOf(':')
            if (colon > 0) { // "atlas2:7"
                val sheet = img.substring(0, colon).trim()
                val cell = img.substring(colon + 1).trim().toIntOrNull() ?: return null
                return crop(context, sheet, cell, key, targetSizePx)
            }
            img.toIntOrNull()?.let { return cropByChain(context, it, key, targetSizePx) }
            return loadNamed(context, img, key) // отдельная картинка
        }
        return cropByChain(context, index, key, targetSizePx)
    }

    /** atlas1, atlas2, ... ; если листа нет — единственный atlas (заглушки). */
    private fun cropByChain(context: Context, index: Int, key: String, targetSizePx: Int): BitmapDrawable? {
        val sheet = index / PER_SHEET + 1
        val res = context.resources
        if (res.getIdentifier("atlas$sheet", "drawable", context.packageName) != 0) {
            return crop(context, "atlas$sheet", index % PER_SHEET, key, targetSizePx)
        }
        return crop(context, "atlas", index % PER_SHEET, key, targetSizePx)
    }
    @Suppress("DEPRECATION")
    private fun crop(context: Context, sheetName: String, cell: Int, key: String, targetSizePx: Int): BitmapDrawable? {
        val data = loadSheet(context, sheetName) ?: return null
        val decoder = BitmapRegionDecoder.newInstance(data, 0, data.size, false)
        val cw = decoder.width / COLS
        val ch = decoder.height / ROWS
        val row = cell / COLS
        val col = cell % COLS

        // скруглённые углы по бокам и сверху, низ срезаем — там цифры генератора
        // цифры генератора в левом верхнем углу — срезаем сверху и слева
        val inx = (cw * 0.07f).toInt()
        val iny = (ch * 0.13f).toInt()
        val inBottom = (ch * 0.05f).toInt()
        val rect = Rect(
            col * cw + inx, row * ch + iny,
            (col + 1) * cw - inx, (row + 1) * ch - inBottom
        )

        val cropped = decoder.decodeRegion(rect, BitmapFactory.Options().apply {
                inSampleSize = maxOf(1, cw / maxOf(1, targetSizePx))
        })
        decoder.recycle()

        val drawable = BitmapDrawable(context.resources, cropped)
        regionCache[key] = drawable
        return drawable
    }

    private fun loadNamed(context: Context, name: String, key: String): BitmapDrawable? {
        val res = context.resources
        val id = res.getIdentifier(name, "drawable", context.packageName)
        if (id == 0) return null
        val drawable = BitmapDrawable(res, BitmapFactory.decodeResource(res, id))
        regionCache[key] = drawable
        return drawable
    }

    private fun loadSheet(context: Context, name: String): ByteArray? {
        sheetCache[name]?.let { return it }
        val res = context.resources
        val id = res.getIdentifier(name, "drawable", context.packageName)
        if (id == 0) return null
        val data = res.openRawResource(id).readBytes()
        sheetCache[name] = data
        return data
    }
}
