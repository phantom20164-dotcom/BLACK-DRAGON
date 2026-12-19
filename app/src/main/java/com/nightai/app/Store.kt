package com.nightai.app

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

class Store(context: Context) {

    private val p = context.getSharedPreferences(
        "night", Context.MODE_PRIVATE
    )

    var url: String
        get() = p.getString("url", "") ?: ""
        set(v) {
            p.edit()
                .putString("url", v.trim().trimEnd('/'))
                .apply()
        }

    var token: String
        get() = p.getString("token", "") ?: ""
        set(v) {
            p.edit().putString("token", v.trim()).apply()
        }

    fun chats(): JSONArray =
        try {
            JSONArray(p.getString("chats", "[]"))
        } catch (_: Exception) {
            JSONArray()
        }

    fun save(a: JSONArray) {
        p.edit().putString("chats", a.toString()).apply()
    }

    fun newChat(): Int {
        val a = chats()
        a.put(
            JSONObject()
                .put("title", "New chat")
                .put("messages", JSONArray())
        )
        save(a)
        return a.length() - 1
    }

    fun messages(i: Int): JSONArray =
        chats().optJSONObject(i)?.optJSONArray("messages")
            ?: JSONArray()

    fun add(i: Int, role: String, content: String) {
        val a = chats()
        val c = a.optJSONObject(i) ?: return
        val m = c.optJSONArray("messages") ?: JSONArray()

        m.put(
            JSONObject()
                .put("role", role)
                .put("content", content)
        )

        c.put("messages", m)

        if (role == "user" && m.length() == 1) {
            c.put("title", content.take(45))
        }

        save(a)
    }
}
