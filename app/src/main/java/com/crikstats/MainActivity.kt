package com.crikstats

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.google.android.play.core.splitinstall.SplitInstallException
import com.google.android.play.core.splitinstall.SplitInstallManager
import com.google.android.play.core.splitinstall.SplitInstallManagerFactory
import com.google.android.play.core.splitinstall.SplitInstallRequest
import com.google.android.play.core.splitinstall.SplitInstallStateUpdatedListener
import com.google.android.play.core.splitinstall.model.SplitInstallErrorCode
import com.google.android.play.core.splitinstall.model.SplitInstallSessionStatus
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private lateinit var splitInstallManager: SplitInstallManager
    private val moduleName = "feature_player"
    private val fqcnFeatureActivity = "com.crikstats.PlayerStatsActivity"

    // Listener will be registered in onCreate and unregistered in onDestroy
    private val listener = SplitInstallStateUpdatedListener { state ->
        when (state.status()) {
            SplitInstallSessionStatus.DOWNLOADING -> {
                // You can read state.bytesDownloaded() & totalBytesToDownload() here
            }

            SplitInstallSessionStatus.INSTALLED -> {
                // Module installed — launch feature activity
                launchFeatureActivity()
            }

            SplitInstallSessionStatus.FAILED -> {
                // show error
                runOnUiThread {
                    Toast.makeText(
                        this,
                        "Module install failed: ${state.errorCode()}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        splitInstallManager = SplitInstallManagerFactory.create(this)
        splitInstallManager.registerListener(listener)

        setContent {
            MainScreen()
        }
    }

    override fun onDestroy() {
        try {
            splitInstallManager.unregisterListener(listener)
        } catch (t: Throwable) {
            // ignore
        }
        super.onDestroy()
    }

    @Composable
    private fun MainScreen() {
        var statusText by remember { mutableStateOf("Ready") }
        var downloading by remember { mutableStateOf(false) }

        MaterialTheme {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(text = statusText)
                Button(onClick = {
                    if (splitInstallManager.installedModules.contains(moduleName)) {
                        // feature already installed -> launch
                        statusText = "Launching feature..."
                        launchFeatureActivity()
                    } else {
                        // request download
                        statusText = "Requesting download..."
                        downloading = true
                        startModuleInstall(
                            onProgress = { downloaded, total ->
                                // optional: update a progress indicator
                                statusText = "Downloading: $downloaded / $total"
                            },
                            onError = { err ->
                                statusText = "Install failed: $err"
                                downloading = false
                            }
                        )
                    }
                }) {
                    Text(text = "Download Player Stats Module")
                }
            }
        }
    }

    private fun startModuleInstall(
        onProgress: (Long, Long) -> Unit = { _, _ -> },
        onError: (String) -> Unit = {}
    ) {
        val request = SplitInstallRequest.newBuilder()
            .addModule(moduleName)
            .build()

        splitInstallManager.startInstall(request)
            .addOnSuccessListener { sessionId ->
                // Optionally listen for progress by sessionId using the listener above
            }
            .addOnFailureListener { exc ->
                //onError(exc.localizedMessage ?: "unknown")
                // If a user requests downloading an on demand module and an error occurs,
                // consider displaying a dialog that provides two options for the user:
                // Try again (which attempts the request again) and
                // Cancel (which abandons the request).
                when ((exc as SplitInstallException).errorCode) {
                    SplitInstallErrorCode.NETWORK_ERROR -> {
                        // Display a message that requests the user to establish a
                        // network connection.
                    }
                    SplitInstallErrorCode.ACTIVE_SESSIONS_LIMIT_EXCEEDED -> {
                        TODO()
                    }

                    SplitInstallErrorCode.ACCESS_DENIED -> {
                        TODO()
                    }

                    SplitInstallErrorCode.API_NOT_AVAILABLE -> {
                        TODO()
                    }

                    SplitInstallErrorCode.APP_NOT_OWNED -> {
                        TODO()
                    }

                    SplitInstallErrorCode.INCOMPATIBLE_WITH_EXISTING_SESSION -> {
                        TODO()
                    }

                    SplitInstallErrorCode.INSUFFICIENT_STORAGE -> {
                        TODO()
                    }

                    SplitInstallErrorCode.INTERNAL_ERROR -> {
                        TODO()
                    }

                    SplitInstallErrorCode.INVALID_REQUEST -> {
                        TODO()
                    }

                    SplitInstallErrorCode.MODULE_UNAVAILABLE -> {
                        TODO()
                    }

                    SplitInstallErrorCode.NO_ERROR -> {
                        TODO()
                    }

                    SplitInstallErrorCode.PLAY_STORE_NOT_FOUND -> {
                        TODO()
                    }

                    SplitInstallErrorCode.SERVICE_DIED -> {
                        TODO()
                    }

                    SplitInstallErrorCode.SESSION_NOT_FOUND -> {
                        TODO()
                    }

                    SplitInstallErrorCode.SPLITCOMPAT_COPY_ERROR -> {
                        TODO()
                    }

                    SplitInstallErrorCode.SPLITCOMPAT_EMULATION_ERROR -> {
                        TODO()
                    }

                    SplitInstallErrorCode.SPLITCOMPAT_VERIFICATION_ERROR -> {
                        TODO()
                    }
                }
            }
    }

    private fun launchFeatureActivity() {
        try {
            val intent = Intent().setClassName(packageName, fqcnFeatureActivity)
            // Add flag if launching from non-activity context; here we are in Activity
            startActivity(intent)
        } catch (t: Throwable) {
            Toast.makeText(this, "Failed to launch feature: ${t.localizedMessage}", Toast.LENGTH_LONG).show()
        }
    }

}