package xyz.mr_mati.samp.launcher.util

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class MacroItem(
    val id: String,
    val label: String,
    val command: String
)

object MacroManager {
    private const val PREF_NAME = "persian_samp_macros"
    private const val KEY_MACROS = "user_macros"

    fun getMacros(context: Context): List<MacroItem> {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val jsonStr = prefs.getString(KEY_MACROS, null) ?: return getDefaultMacros()
        return try {
            val jsonArray = JSONArray(jsonStr)
            val list = mutableListOf<MacroItem>()
            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                list.add(
                    MacroItem(
                        id = obj.optString("id", "${System.currentTimeMillis()}_$i"),
                        label = obj.optString("label", ""),
                        command = obj.optString("command", "")
                    )
                )
            }
            if (list.isEmpty()) getDefaultMacros() else list
        } catch (e: Exception) {
            getDefaultMacros()
        }
    }

    fun saveMacros(context: Context, list: List<MacroItem>) {
        val jsonArray = JSONArray()
        for (item in list) {
            val obj = JSONObject()
            obj.put("id", item.id)
            obj.put("label", item.label)
            obj.put("command", item.command)
            jsonArray.put(obj)
        }
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_MACROS, jsonArray.toString())
            .apply()
    }

    private fun getDefaultMacros(): List<MacroItem> {
        return emptyList()
    }
}
