package com.vidalwannabe.cicada.ui

import android.content.Context
import android.content.res.Configuration
import androidx.activity.ComponentActivity
import com.vidalwannabe.cicada.logic.appPreferences

/** Set the resource qualifier before the splash, Compose and system bars read the palette. */
abstract class CicadaActivity : ComponentActivity() {
    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(newBase)
        val night = when (newBase.appPreferences().getString("theme_mode", "0")) {
            "1" -> Configuration.UI_MODE_NIGHT_YES
            "2" -> Configuration.UI_MODE_NIGHT_NO
            else -> return
        }
        applyOverrideConfiguration(Configuration().apply { uiMode = night })
    }
}
