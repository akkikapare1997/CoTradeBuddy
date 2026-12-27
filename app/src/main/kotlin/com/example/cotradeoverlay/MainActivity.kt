package com.example.cotradeoverlay

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat

class MainActivity : ComponentActivity() {

    private val notificationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) {
            startOverlayIfPermitted()
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                var hasOverlayPermission by remember {
                    mutableStateOf(Settings.canDrawOverlays(this))
                }

                LaunchedEffect(Unit) {
                    hasOverlayPermission = Settings.canDrawOverlays(this@MainActivity)
                }

                Surface(modifier = Modifier.fillMaxSize()) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Co-Trade Overlay",
                            style = MaterialTheme.typography.headlineSmall
                        )
                        Text(
                            text = if (hasOverlayPermission) {
                                "Overlay permission granted. Start the bubble, then open MetaTrader."
                            } else {
                                "Grant 'Display over other apps' to float the chat over MetaTrader."
                            },
                            style = MaterialTheme.typography.bodyMedium
                        )

                        Button(
                            onClick = {
                                hasOverlayPermission = Settings.canDrawOverlays(this@MainActivity)
                                if (!hasOverlayPermission) {
                                    val intent = Intent(
                                        Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                                        Uri.parse("package:$packageName")
                                    )
                                    startActivity(intent)
                                } else {
                                    requestNotificationThenStart()
                                }
                            }
                        ) {
                            Text(
                                if (hasOverlayPermission) "Start Overlay" else "Grant Overlay Permission"
                            )
                        }

                        OutlinedButton(
                            onClick = {
                                stopService(Intent(this@MainActivity, OverlayChatService::class.java))
                            }
                        ) {
                            Text("Stop Overlay")
                        }
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
    }

    private fun requestNotificationThenStart() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                return
            }
        }
        startOverlayIfPermitted()
    }

    private fun startOverlayIfPermitted() {
        if (!Settings.canDrawOverlays(this)) return
        ContextCompat.startForegroundService(
            this,
            Intent(this, OverlayChatService::class.java)
        )
    }
}
