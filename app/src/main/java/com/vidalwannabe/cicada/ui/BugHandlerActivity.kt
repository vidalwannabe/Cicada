/*
 *     Copyright (C) 2024 Akane Foundation
 *
 *     Cicada is free software: you can redistribute it and/or modify
 *     it under the terms of the GNU General Public License as published by
 *     the Free Software Foundation, either version 3 of the License, or
 *     (at your option) any later version.
 *
 *     Cicada is distributed in the hope that it will be useful,
 *     but WITHOUT ANY WARRANTY; without even the implied warranty of
 *     MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *     GNU General Public License for more details.
 *
 *     You should have received a copy of the GNU General Public License
 *     along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */

package com.vidalwannabe.cicada.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.addCallback
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.vidalwannabe.cicada.BuildConfig
import com.vidalwannabe.cicada.R
import com.vidalwannabe.cicada.ui.compose.CrashReport
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

/**
 * BugHandlerActivity:
 *   An activity makes crash reporting easier.
 */
class BugHandlerActivity : AppCompatActivity() {

    companion object {
        private const val TAG = "BugHandlerActivity"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        onBackPressedDispatcher.addCallback { finish() }

        val exceptionMessage = intent.getStringExtra("exception_message")
        val threadName = intent.getStringExtra("thread")
        Log.e(TAG, "Error on thread $threadName:\n $exceptionMessage")

        val deviceBrand = Build.BRAND
        val deviceModel = Build.MODEL
        val sdkLevel = Build.VERSION.SDK_INT
        val currentDateTime = Calendar.getInstance().time
        val formatter = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
        val formattedDateTime = formatter.format(currentDateTime)
        val cicadaVersion: String = BuildConfig.VERSION_NAME

        val logString = buildString {
            append(getString(R.string.crash_cicada_version)).append(':').append(' ')
            append(cicadaVersion).append('\n').append('\n')
            append(getString(R.string.crash_phone_brand)).append(':').append("     ")
            append(deviceBrand).append('\n')
            append(getString(R.string.crash_phone_model)).append(':').append("     ")
            append(deviceModel).append('\n')
            append(getString(R.string.crash_sdk_level)).append(':').append(' ').append(sdkLevel)
            append('\n')
            append(getString(R.string.crash_thread)).append(':').append("    ").append(threadName)
            append('\n').append('\n').append('\n')
            append(getString(R.string.crash_time)).append(':').append(' ')
            append(formattedDateTime).append('\n')
            append("--------- beginning of crash").append('\n')
            append(exceptionMessage)
        }

        setContent { CrashReport(logString, ::finish) }

        // Make our life easier by copying the log to clipboard
        val clipboard: ClipboardManager = getSystemService(CLIPBOARD_SERVICE) as ClipboardManager
        val clip = ClipData.newPlainText("error msg", logString)
        clipboard.setPrimaryClip(clip)
        if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.S_V2) {
            Toast.makeText(this, R.string.crash_clipboard, Toast.LENGTH_LONG).show()
        }

    }
}