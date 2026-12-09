package com.brightcast.taskdiary

import android.content.Context
import android.os.Bundle
import com.google.firebase.FirebaseApp
import com.google.firebase.analytics.FirebaseAnalytics

/** Thin wrapper so the app also runs when Firebase is not configured. */
object Analytics {
    private var fa: FirebaseAnalytics? = null

    fun init(context: Context) {
        fa = try {
            if (FirebaseApp.getApps(context).isNotEmpty()) FirebaseAnalytics.getInstance(context) else null
        } catch (e: Exception) {
            null
        }
    }

    fun log(event: String, vararg params: Pair<String, Any>) {
        val a = fa ?: return
        val b = Bundle()
        params.forEach { (k, v) ->
            when (v) {
                is Int -> b.putLong(k, v.toLong())
                is Long -> b.putLong(k, v)
                is Double -> b.putDouble(k, v)
                else -> b.putString(k, v.toString())
            }
        }
        a.logEvent(event, b)
    }
}
