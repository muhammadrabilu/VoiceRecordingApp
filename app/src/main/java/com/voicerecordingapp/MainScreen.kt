package com.voicerecordingapp

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kotlinx.serialization.Serializable

@Serializable
object MainScreen

@Composable
fun MainScreen(onVoiceClick: () -> Unit, onFaceRecognitionClick: () -> Unit) {

    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            Button(onClick = {
                onVoiceClick()
            }, modifier = Modifier.fillMaxWidth()) {
                Text("Voice")
            }
            Spacer(modifier = Modifier.height(32.dp))
            Button(modifier = Modifier.fillMaxWidth(), onClick = { onFaceRecognitionClick() }) {
                Text("Face Recognition")
            }

        }
    }
}

@Preview
@Composable
private fun MainScreenPreview() {
    MainScreen(onVoiceClick = {}, onFaceRecognitionClick = {})
}