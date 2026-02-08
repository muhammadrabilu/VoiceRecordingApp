package com.voicerecordingapp.ui.screen.chat

import android.Manifest
import android.content.pm.PackageManager
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.ActivityCompat
import com.linc.audiowaveform.AudioWaveform
import com.voicerecordingapp.ui.screen.chat.MyPlayer.Companion.extractAmplitudes
import com.voicerecordingapp.R
import com.voicerecordingapp.model.Message
import com.voicerecordingapp.model.MessageType
import com.voicerecordingapp.model.conversations
import com.voicerecordingapp.ui.theme.PrimaryColor
import kotlinx.serialization.Serializable

@Serializable
object ChatScreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(onBackClick: () -> Unit) {
    var message by remember { mutableStateOf("") }

    var waveformProgress by remember { mutableFloatStateOf(0F) }
    val amplitude = remember { mutableStateListOf<Int>() }

    val context = LocalContext.current
    val recorder = remember { AudioRecorder(context) }
    var ready by remember { mutableStateOf(false) }

    RequestAudioPermission {
        ready = true
    }

//    LaunchedEffect(recorder.amplitudes) {
//        Log.d("TAG", "ChatScreen: ${recorder.amplitudes.size}")
//    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = {
                        onBackClick()
                    }) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Navigate Back"
                        )
                    }
                },
                title = {
                    Text(
                        "Details Room",
                        style = TextStyle(
                            fontFamily = FontFamily(
                                Font(
                                    R.font.instrument_sans_bold,
                                    weight = FontWeight.W600
                                )
                            )
                        )
                    )
                },
                actions = {
                    IconButton(onClick = {}) {
                        Icon(imageVector = Icons.Default.Menu, contentDescription = null)
                    }
                })
        },
        bottomBar = {
            Column(modifier = Modifier.background(color = Color(0xFFFBFBFB))) {
                if (!recorder.isRecording)
                    Column {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "# General",
                                style = TextStyle(
                                    fontSize = 12.sp,
                                    color = PrimaryColor,
                                    fontFamily = FontFamily(
                                        Font(
                                            R.font.sk_modernist_bold,
                                            weight = FontWeight.W600
                                        )
                                    )
                                )
                            )

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(
                                    imageVector = Icons.Default.KeyboardArrowUp,
                                    contentDescription = null,
                                    tint = PrimaryColor
                                )
                                Icon(
                                    imageVector = Icons.Default.MoreVert,
                                    contentDescription = null,
                                    tint = PrimaryColor
                                )
                            }
                        }
                        HorizontalDivider()
                        OutlinedTextField(
                            modifier = Modifier.fillMaxWidth(),
                            value = message,
                            onValueChange = { message = it },
                            placeholder = {
                                Text("Write our message")
                            },
                            colors = TextFieldDefaults.colors(
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent,
                                unfocusedContainerColor = Color(0xFFFBFBFB),
                                focusedContainerColor = Color(0xFFFBFBFB),
                            ),
                            leadingIcon = {
                                Icon(
                                    painter = painterResource(R.drawable.smile_symbol),
                                    contentDescription = null
                                )
                            }, trailingIcon = {

                                Row(modifier = Modifier.padding(8.dp)) {

                                    IconButton(
                                        onClick = {},
                                    ) {
                                        Icon(
                                            painter = painterResource(R.drawable.attachment),
                                            contentDescription = null
                                        )
                                    }
                                    IconButton(
                                        onClick = {
                                            if (ready) {
                                                amplitude.clear()
                                                recorder.start { peak, sizeBytes, durationMs ->
                                                    amplitude.add(peak)
                                                    waveformProgress = durationMs
                                                }
                                            }
                                        },
                                        colors = IconButtonDefaults.iconButtonColors(
                                            containerColor = PrimaryColor,
                                            contentColor = Color.White
                                        )

                                    ) {
                                        Icon(
                                            tint = Color.White,
                                            painter = painterResource(R.drawable.baseline_mic_24),
                                            contentDescription = null
                                        )
                                    }


                                }
                            })
                    }

                if (recorder.isRecording)
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            AudioWaveform(
                                modifier = Modifier.weight(1F),
                                amplitudes = amplitude,
                                progress = waveformProgress,
                                onProgressChange = { }
                            )

                            IconButton(
                                onClick = {
                                    conversations.add(
                                        Message(
                                            author = "Me",
                                            messageType = MessageType.VOICE,
                                            content = recorder.stop(),
                                            timestamp = "2:20 PM"
                                        )
                                    )

                                },
                                colors = IconButtonDefaults.iconButtonColors(
                                    containerColor = PrimaryColor,
                                    contentColor = Color.White
                                )

                            ) {
                                Icon(
                                    tint = Color.White,
                                    painter = painterResource(R.drawable.outline_send_24),
                                    contentDescription = null
                                )
                            }

                        }
                    }

                Spacer(modifier = Modifier.height(16.dp))
            }

        }) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {

            LazyColumn(contentPadding = PaddingValues(horizontal = 16.dp)) {
                items(conversations) { item ->
                    ChatBubble(
                        message = item,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }

        }
    }

}

@Composable
fun ChatBubble(
    message: Message,
) {

    val player = remember { MyPlayer() }
    var waveformProgress by remember { mutableFloatStateOf(0F) }

    BoxWithConstraints(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = if (message.isMe()) Alignment.CenterEnd else Alignment.CenterStart
    ) {

        val maxBubbleWidth = maxWidth * 0.8f

        Column(
            modifier = Modifier.widthIn(max = maxBubbleWidth),
            horizontalAlignment = if (message.isMe()) Alignment.End else Alignment.Start
        ) {

            Row {

                Card(
                    shape = RoundedCornerShape(
                        topStart = 16.dp,
                        topEnd = 16.dp,
                        bottomEnd = if (!message.isMe()) 16.dp else 0.dp,
                        bottomStart = if (message.isMe()) 16.dp else 0.dp
                    ),
                    colors = CardDefaults.cardColors(
                        containerColor = if (message.isMe()) Color(0xFFE1E5F2) else Color(
                            0xFFF0F0F0
                        )
                    )
                ) {
                    if (message.messageType == MessageType.TEXT)
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                modifier = Modifier.fillMaxWidth(),
                                text = message.content as String,
                                style = TextStyle(
                                    textAlign = TextAlign.Justify,
                                    fontFamily = FontFamily(
                                        Font(
                                            R.font.sk_modernist_regular,
                                            weight = FontWeight.W500
                                        )
                                    )
                                )
                            )
                        }

                    if (message.messageType == MessageType.VOICE)
                        Column(modifier = Modifier.padding(8.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {

                                IconButton(
                                    onClick = {
                                        player.play(
                                            message.content as ShortArray,
                                            onProgress = { positionMs, progress ->
                                                waveformProgress = progress
                                            })
                                    },

                                    colors = IconButtonDefaults.iconButtonColors(
                                        containerColor = PrimaryColor,
                                        contentColor = Color.White
                                    )

                                ) {
                                    Icon(
                                        tint = Color.White,
                                        painter = painterResource(if (player.isPlaying) R.drawable.outline_stop_24 else R.drawable.outline_play_arrow_24),
                                        contentDescription = null
                                    )
                                }
                                AudioWaveform(
                                    modifier = Modifier.weight(1F),
                                    amplitudes = extractAmplitudes(message.content as ShortArray),
                                    progressBrush = SolidColor(PrimaryColor),
                                    waveformBrush = SolidColor(Color(0xFFADBCF1)),
                                    progress = waveformProgress,
                                    onProgressChange = {
                                        Log.d("TAG", "ChatBubble: $it")
                                    }
                                )

                            }
                        }
                }
            }

            if (!message.isMe())
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    Text("Hassan Sunday")
                    Spacer(Modifier.weight(1F))
                    Text("3:50 PM")
                }

            if (message.isMe())
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Start
                ) {
                    Text("3:50 PM")
                    Spacer(Modifier.weight(1F))
                    Text("Zainab Muhammad")
                }
        }

    }
}


@Preview
@Composable
private fun ChatBubblePreview() {
    ChatBubble(
        message = Message(
            author = "Me",
            content = "This is a test of a message",
            messageType = MessageType.TEXT,
            timestamp = System.currentTimeMillis().toString()
        )
    )
}


@Preview
@Composable
private fun ChatScreenPreview() {
    ChatScreen(onBackClick = {})
}

@Composable
fun RequestAudioPermission(
    onGranted: () -> Unit
) {
    val context = LocalContext.current
    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) onGranted()
    }

    LaunchedEffect(Unit) {
        if (ActivityCompat.checkSelfPermission(
                context,
                Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            onGranted()
        } else {
            launcher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }
}