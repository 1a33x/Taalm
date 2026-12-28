package com.example

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.core.content.pm.PackageInfoCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.i18n.LocalAppLanguage
import com.example.i18n.LocalAppStrings
import com.example.i18n.stringsFor
import com.example.ui.TaallamMainApp
import com.example.ui.components.SplashQuranScreen
import com.example.ui.theme.TaallamTheme
import com.example.ui.viewmodel.TaallamViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.URL

data class AppUpdateInfo(
    val versionCode: Int,
    val versionName: String,
    val apkUrl: String,
    val changelog: String
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Must run before setContent, ViewModels, or any Firebase operation.
        configureAppCheck(this, intent)
        enableEdgeToEdge()

        val app = application as TaallamApp
        val factory = TaallamViewModel.Factory(app, app.container)

        setContent {
            val viewModel: TaallamViewModel = viewModel(factory = factory)
            val prefs by viewModel.userPrefs.collectAsStateWithLifecycle()
            val context = LocalContext.current

            var showSplash by remember { mutableStateOf(true) }
            var splashReplayKey by remember { mutableIntStateOf(0) }
            var updateInfo by remember { mutableStateOf<AppUpdateInfo?>(null) }

            // فحص التحديث أوتوماتيكياً من GitHub أول ما يفتح التطبيق
            LaunchedEffect(Unit) {
                val latest = withContext(Dispatchers.IO) {
                    try {
                        val jsonText = URL("https://raw.githubusercontent.com/1a33x/Taalm/main/version.json").readText()
                        val json = JSONObject(jsonText)
                        val remoteCode = json.getInt("versionCode")
                        val pInfo = context.packageManager.getPackageInfo(context.packageName, 0)
                        val currentCode = PackageInfoCompat.getLongVersionCode(pInfo).toInt()

                        if (remoteCode > currentCode) {
                            AppUpdateInfo(
                                versionCode = remoteCode,
                                versionName = json.getString("versionName"),
                                apkUrl = json.getString("apkUrl"),
                                changelog = json.optString("changelog", "إصدار جديد متوفر")
                            )
                        } else null
                    } catch (e: Exception) {
                        e.printStackTrace()
                        null
                    }
                }
                updateInfo = latest
            }

            val strings = stringsFor(prefs.language)

            TaallamTheme(themeMode = prefs.themeMode) {
                CompositionLocalProvider(
                    LocalAppLanguage provides prefs.language,
                    LocalAppStrings provides strings,
                    LocalLayoutDirection provides prefs.language.layoutDirection
                ) {
                    Crossfade(
                        targetState = showSplash,
                        animationSpec = tween(durationMillis = 420),
                        label = "splash_crossfade"
                    ) { isSplash ->
                        if (isSplash) {
                            androidx.compose.runtime.key(splashReplayKey) {
                                SplashQuranScreen(
                                    onFinished = { showSplash = false }
                                )
                            }
                        } else {
                            TaallamMainApp(
                                viewModel = viewModel,
                                onReplaySplash = {
                                    splashReplayKey++
                                    showSplash = true
                                }
                            )
                        }
                    }

                    // إظهار نافذة التحديث بعد ما تخلص شاشة البداية
                    val update = updateInfo
                    if (!showSplash && update != null) {
                        AlertDialog(
                            onDismissRequest = { updateInfo = null },
                            title = { Text("تحديث جديد متوفر (${update.versionName})") },
                            text = { Text(update.changelog) },
                            confirmButton = {
                                Button(onClick = {
                                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(update.apkUrl))
                                    context.startActivity(intent)
                                    updateInfo = null
                                }) {
                                    Text("تحديث الآن")
                                }
                            },
                            dismissButton = {
                                TextButton(onClick = { updateInfo = null }) {
                                    Text("لاحقاً")
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}
