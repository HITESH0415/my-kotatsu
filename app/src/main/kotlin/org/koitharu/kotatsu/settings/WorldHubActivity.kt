package org.koitharu.kotatsu.settings

import android.content.Intent
import android.content.SharedPreferences
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatTextView
import androidx.core.content.ContextCompat
import androidx.preference.PreferenceManager
import org.koitharu.kotatsu.R

class WorldHubActivity : AppCompatActivity() {

	private lateinit var sharedPrefs: SharedPreferences
	private lateinit var webView: WebView
	private lateinit var container: LinearLayout

	override fun onCreate(savedInstanceState: Bundle?) {
		super.onCreate(savedInstanceState)
		sharedPrefs = PreferenceManager.getDefaultSharedPreferences(this)

		val scroll = ScrollView(this).apply {
			setBackgroundColor(ContextCompat.getColor(this@WorldHubActivity, android.R.color.black))
		}

		container = LinearLayout(this).apply {
			orientation = LinearLayout.VERTICAL
			gravity = Gravity.CENTER_HORIZONTAL
			setPadding(32, 40, 32, 40)
		}

		webView = WebView(this).apply {
			layoutParams = LinearLayout.LayoutParams(
				LinearLayout.LayoutParams.MATCH_PARENT,
				600,
			)
			visibility = View.GONE
			settings.javaScriptEnabled = true
			webViewClient = object : WebViewClient() {
				override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
					val url = request?.url?.toString() ?: return false
					return if (url.startsWith("http://") || url.startsWith("https://")) {
						startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
						true
					} else {
						false
					}
				}
			}
		}

		renderHub()
		scroll.addView(container)
		setContentView(scroll)
	}

	private fun renderHub() {
		container.removeAllViews()

		val title = AppCompatTextView(this).apply {
			text = "CHOOSE YOUR WORLD"
			textSize = 24f
			setTextColor(ContextCompat.getColor(this@WorldHubActivity, android.R.color.white))
			setPadding(0, 0, 0, 24)
		}
		container.addView(title)

		val activeWorld = sharedPrefs.getString("world_profile", "manga") ?: "manga"
		val status = AppCompatTextView(this).apply {
			text = "Active profile: $activeWorld"
			textSize = 14f
			setTextColor(ContextCompat.getColor(this@WorldHubActivity, android.R.color.darker_gray))
			setPadding(0, 0, 0, 24)
		}
		container.addView(status)

		val defaults = listOf(
			"Manga" to "manga",
			"Hentai" to "hentai",
			"Movies & Shows" to "movies",
			"Clone Repo / Tools" to "tools",
		)

		for ((label, key) in defaults) {
			addProfileButton("$label${if (activeWorld == key) "  • Active" else ""}") {
				handleSelect(key, label)
			}
		}

		val customProfiles = sharedPrefs.getStringSet("world_profiles", emptySet()).orEmpty().sorted()
		for (custom in customProfiles) {
			val key = "custom:$custom"
			addProfileButton("$custom${if (activeWorld == key) "  • Active" else ""}") {
				handleSelect(key, custom)
			}
		}

		addProfileButton("+ Add Profile") {
			showAddProfileDialog()
		}

		(webView.parent as? LinearLayout)?.removeView(webView)
		container.addView(webView)
	}

	private fun addProfileButton(label: String, onClick: () -> Unit) {
		val btn = Button(this).apply {
			text = label
			textSize = 16f
			minimumHeight = 120
			setBackgroundResource(R.drawable.dark_aurora_card_background)
			setTextColor(ContextCompat.getColor(this@WorldHubActivity, android.R.color.white))
			val lp = LinearLayout.LayoutParams(
				LinearLayout.LayoutParams.MATCH_PARENT,
				LinearLayout.LayoutParams.WRAP_CONTENT,
			).apply {
				bottomMargin = 16
			}
			layoutParams = lp
			setOnClickListener { onClick() }
		}
		container.addView(btn)
	}

	private fun handleSelect(key: String, label: String) {
		sharedPrefs.edit().putString("world_profile", key).apply()
		when (key) {
			"manga", "hentai" -> {
				setResult(RESULT_OK, Intent().putExtra("selected_profile", key))
				finish()
			}
			"movies" -> {
				webView.visibility = View.VISIBLE
				webView.loadData(
					"<html><body style='color:#fff;background:#0b0e1a;font-family:sans-serif;padding:20px;'><h3>Movies &amp; Shows Hub</h3><p>Save streaming links or open your preferred web player.</p></body></html>",
					"text/html",
					"UTF-8",
				)
				renderHub()
			}
			"tools" -> {
				webView.visibility = View.VISIBLE
				webView.loadData(
					"<html><body style='color:#fff;background:#0b0e1a;font-family:sans-serif;padding:20px;'><h3>Clone Repo / Tools</h3><p>Manage GitHub repo URLs and custom shortcuts for Termux.</p></body></html>",
					"text/html",
					"UTF-8",
				)
				renderHub()
			}
			else -> {
				Toast.makeText(this, "Switched to $label", Toast.LENGTH_SHORT).show()
				renderHub()
			}
		}
	}

	private fun showAddProfileDialog() {
		val input = EditText(this).apply {
			hint = "Enter profile name"
		}
		AlertDialog.Builder(this)
			.setTitle("Add Profile")
			.setView(input)
			.setPositiveButton("Add") { _, _ ->
				val name = input.text.toString().trim()
				if (name.isNotEmpty()) {
					val updated = sharedPrefs.getStringSet("world_profiles", emptySet()).orEmpty().toMutableSet()
					updated.add(name)
					sharedPrefs.edit().putStringSet("world_profiles", updated).apply()
					Toast.makeText(this, "Profile added: $name", Toast.LENGTH_SHORT).show()
					renderHub()
				}
			}
			.setNegativeButton("Cancel", null)
			.show()
	}
}
