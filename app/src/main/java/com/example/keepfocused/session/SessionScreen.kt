package com.example.keepfocused.session

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun SessionScreen(
    uiState: SessionUiState,
    onIntent: (SessionIntent) -> Unit
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP && uiState.isSessionActive) {
                onIntent(SessionIntent.Stop)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) {}

    LaunchedEffect(Unit) {
        val permissions = buildList {
            add(Manifest.permission.RECORD_AUDIO)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                add(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
        permissionLauncher.launch(permissions.toTypedArray())
    }

    Scaffold { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            if (uiState.isSessionActive) {
                val minutes = uiState.elapsedSeconds / 60
                val seconds = uiState.elapsedSeconds % 60
                val timeText = "%02d:%02d".format(minutes, seconds)
                Text(
                    text = timeText,
                    fontSize = 48.sp,
                    style = MaterialTheme.typography.headlineLarge,
                    modifier = Modifier.semantics {
                        contentDescription = "Session timer: $minutes minutes and $seconds seconds"
                    }
                )
                Spacer(modifier = Modifier.height(24.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.semantics(mergeDescendants = true) {
                            contentDescription = "Noise distractions: ${uiState.noiseCount}"
                        }
                    ) {
                        Text(text = "${uiState.noiseCount}", fontSize = 32.sp)
                        Text(text = "Noise", style = MaterialTheme.typography.bodySmall)
                    }
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.semantics(mergeDescendants = true) {
                            contentDescription = "Motion distractions: ${uiState.motionCount}"
                        }
                    ) {
                        Text(text = "${uiState.motionCount}", fontSize = 32.sp)
                        Text(text = "Motion", style = MaterialTheme.typography.bodySmall)
                    }
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.semantics(mergeDescendants = true) {
                            contentDescription = "Total distractions: ${uiState.noiseCount + uiState.motionCount}"
                        }
                    ) {
                        Text(
                            text = "${uiState.noiseCount + uiState.motionCount}",
                            fontSize = 32.sp
                        )
                        Text(text = "Total", style = MaterialTheme.typography.bodySmall)
                    }
                }
                Spacer(modifier = Modifier.height(48.dp))
            }

            val buttonDescription = when {
                uiState.isLoading -> "Saving session"
                uiState.isSessionActive -> "Stop session"
                else -> "Start session"
            }
            Button(
                onClick = {
                    if (!uiState.isLoading) {
                        if (!uiState.isSessionActive) {
                            onIntent(SessionIntent.Start)
                        } else {
                            onIntent(SessionIntent.Stop)
                        }
                    }
                },
                modifier = Modifier
                    .size(200.dp)
                    .semantics { contentDescription = buttonDescription },
                shape = CircleShape,
                enabled = !uiState.isLoading,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (uiState.isSessionActive) {
                        MaterialTheme.colorScheme.error
                    } else {
                        MaterialTheme.colorScheme.primary
                    }
                )
            ) {
                if (uiState.isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(48.dp),
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text(
                        text = if (uiState.isSessionActive) "Stop" else "Start",
                        fontSize = 24.sp
                    )
                }
            }
        }
    }
}