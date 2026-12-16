package org.koitharu.kotatsu.settings

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.util.Log
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatTextView
import androidx.core.content.ContextCompat
import androidx.preference.PreferenceManager
import android.webkit.WebView
import android.webkit.WebViewClient
import org.koitharu.kotatsu.R

class WorldHubActivity : AppCompatActivity() {
    private lateinit var sharedPrefs: SharedPreferences
    private lateinit var editor: SharedPreferences.Editor
    private val PROFILE_MANGA = 0
    private val PROFILE_HENTAI = 1
    private val PROFILE_MOVIES = 2
    private val PROFILE_TOOLS = 3
    private val PROFILE_ADD = 4
    private lateinit var webView: WebView
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        sharedPrefs = PreferenceManager.getDefaultSharedPreferences(this)
        editor = sharedPrefs.edit()
        webView = WebView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                200f
            )
            setBackgroundColor(ContextCompat.getColor(this, android.R.color.darker_gray))
            setVisibility(View.GONE)
            setWebViewClient(WebViewClient { _, url ->
                if (url != null) {
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                    startActivity(intent)
                    true
                } else false
            })
        }
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(16, 16, 16, 16)
            setBackgroundColor(ContextCompat.getColor(this, android.R.color.black))
            val title = AppCompatTextView(this).apply {
                text = "CHOOSE YOUR WORLD"
                textSize = 24f
                textStyle = android.graphics.Typeface.BOLD
                textColor = ContextCompat.getColor(this, android.R.color.white)
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
                setPadding(0, 0, 0, 16)
            }
            addView(title)
            val profiles = listOf(
                "Manga",
                "Hentai",
                "Movies & Shows",
                "Clone Repo / Tools",
                "+ Add Profile"
            )
            profiles.forEachIndexed { index, name ->
                val tv = AppCompatTextView(this).apply {
                    text = name
                    textSize = 16f
                    textColor = ContextCompat.getColor(this, android.R.color.white)
                    layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    )
                    setMinimumHeight(48f)
                    setClickable(true)
                    focusable(true)
                    setPadding(16, 8, 16, 8)
                    setBackgroundResource(android.R.color.darker_gray)
                    setOnClickListener {
                        handleProfileClick(index, name)
                    }
                }
                addView(tv)
            }
            addView(webView)
            val selectedWorld = sharedPrefs.getInt("selected_world", -1)
            if (selectedWorld in 0..profiles.size - 1) {
                handleProfileClick(selectedWorld, profiles[selectedWorld])
            }
        }
        setContentView(root)
    }
    private fun handleProfileClick(type: Int, name: String) {
        when (type) {
            PROFILE_MANGA -> {
                editor.putInt("selected_world", PROFILE_MANGA).apply()
                val intent = Intent().putExtra("selected_profile", "manga")
                setResult(RESULT_OK, intent)
                finish()
            }
            PROFILE_HENTAI -> {
                editor.putInt("selected_world", PROFILE_HENTAI).apply()
                val intent = Intent().putExtra("selected_profile", "hentai")
                setResult(RESULT_OK, intent)
                finish()
            }
            PROFILE_MOVIES -> {
                editor.putInt("selected_world", PROFILE_MOVIES).apply()
                webView.loadData(
                    "<html><body style='color:#fff;background:#000;padding:20px;'>Movies & Shows Placeholder</body></html>",
                    "text/html",
                    "UTF-8"
                )
                webView.visibility = View.VISIBLE
            }
            PROFILE_TOOLS -> {
                editor.putInt("selected_world", PROFILE_TOOLS).apply()
                webView.loadData(
                    "<html><body style='color:#fff;background:#000;padding:20px;'>Clone Repo / Tools Placeholder</body></html>",
                    "text/html",
                    "UTF-8"
                )
                webView.visibility = View.VISIBLE
            }
            PROFILE_ADD -> {
                showAddProfileDialog()
            }
        }
    }
    private fun showAddProfileDialog() {
        val editText = EditText(this).apply {
            text = "New Profile Name"
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }
        AlertDialog.Builder(this)
            .setTitle("Add Profile")
            .setView(editText)
            .setPositiveButton("Add") { _, _ ->
                val profileName = editText.text.toString().trim()
                if (profileName.isNotEmpty()) {
                    val profilesSet = sharedPrefs.getStringSet("world_profiles", emptySet()) + profileName
                    editor.putStringSet("world_profiles", profilesSet).apply()
                    Toast.makeText(this, "Profile added: $profileName", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}
