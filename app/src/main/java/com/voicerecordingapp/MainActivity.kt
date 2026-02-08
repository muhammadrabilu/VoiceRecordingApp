package com.voicerecordingapp

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.app.ActivityCompat
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.voicerecordingapp.ui.screen.chat.ChatScreen
import com.voicerecordingapp.ui.screen.face.FaceDetectionDestination
import com.voicerecordingapp.ui.screen.face.FaceDetectionScreen
import com.voicerecordingapp.ui.theme.VoiceRecordingAppTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            VoiceRecordingAppTheme {

                var hasPermission by remember { mutableStateOf(false) }

                val context = LocalContext.current
                val launcher = rememberLauncherForActivityResult(
                    ActivityResultContracts.RequestMultiplePermissions()
                ) { _ ->
                    hasPermission = true
                }
                LaunchedEffect(Unit) {
                    if (ActivityCompat.checkSelfPermission(
                            context, Manifest.permission.RECORD_AUDIO
                        ) == PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(
                            context, Manifest.permission.CAMERA
                        ) == PackageManager.PERMISSION_GRANTED
                    ) {
                        hasPermission = true
                    } else {
                        launcher.launch(
                            arrayOf(
                                Manifest.permission.RECORD_AUDIO, Manifest.permission.CAMERA
                            )
                        )
                    }
                }

                val navController = rememberNavController()

                NavHost(navController = navController, startDestination = MainScreen) {
                    composable<MainScreen> {
                        MainScreen(onVoiceClick = {
                            if (hasPermission) {
                                navController.navigate(ChatScreen)
                            } else {
                                Toast.makeText(
                                    context,
                                    "You did not grant permission to record voice",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }

                        }, onFaceRecognitionClick = {
                            if (hasPermission) {
                                navController.navigate(FaceDetectionDestination)
                            } else {
                                Toast.makeText(
                                    context,
                                    "You did not grant permission to use camera",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        })
                    }

                    composable<ChatScreen> {
                        ChatScreen(onBackClick = { navController.navigateUp() })
                    }

                    composable<FaceDetectionDestination> {
                        FaceDetectionScreen(onBackClick = { navController.navigateUp() })
                    }


                }
            }
        }
    }
}


@Composable
fun RequestAudioPermission(
    onGranted: (Boolean) -> Unit
) {
    val context = LocalContext.current
    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { _ ->
        onGranted(true)
    }
    LaunchedEffect(Unit) {
        if (ActivityCompat.checkSelfPermission(
                context, Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(
                context, Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            onGranted(true)
        } else {
            launcher.launch(arrayOf(Manifest.permission.RECORD_AUDIO, Manifest.permission.CAMERA))
        }
    }
}
