package com.example.cricheroes_sample.ui.splash

import android.util.Log
import android.widget.VideoView
import com.example.core.util.CenterCropVideoView
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.viewinterop.AndroidView
import com.example.core.R as CoreR
import androidx.core.net.toUri
import kotlinx.coroutines.delay


private const val TAG = "SplashVideo"

@Composable
fun SplashScreen(
    modifier: Modifier = Modifier,
    onNavigateToMain: () -> Unit
) {

    var isVideoReady by remember { mutableStateOf(false) }
    var videoViewRef by remember { mutableStateOf<VideoView?>(null) }
    var videoFailed by remember { mutableStateOf(false) }
    var hasNavigated by remember { mutableStateOf(false) } // prevent mutiple navi...

    fun navigateOnce() {
        if (!hasNavigated) {
            hasNavigated = true
            onNavigateToMain()
        }
    }

    LaunchedEffect(videoFailed) {
        if (videoFailed) {
            delay(1000L)
            navigateOnce()
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            videoViewRef?.stopPlayback()
            videoViewRef = null // release creted obj
        }
    }


    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { context ->
                CenterCropVideoView(context).apply {

                    videoViewRef = this

                    val uri =
                       "android.resource://${context.packageName}/${CoreR.raw.splash_screen_vid}".toUri()

                    setVideoURI(uri)

                    setOnPreparedListener { mediaPlayer ->
                        Log.d(TAG, "Compose splash video prepared (${mediaPlayer.videoWidth}x${mediaPlayer.videoHeight})")
                        setVideoSize(mediaPlayer.videoWidth, mediaPlayer.videoHeight)
                        mediaPlayer.isLooping = false
                        isVideoReady = true
                        start()
                    }

                    setOnCompletionListener {
                        Log.d(TAG, "Compose splash video completed")
                        // after complete video direvt move home screen
                        navigateOnce()
                    }

                    setOnErrorListener { _, what, extra ->
                        Log.e(TAG, "Compose splash video failed: what=$what, extra=$extra")
                        videoFailed = true
                        true // error handled completed
                    }
                }
            }
        )

        if (!isVideoReady || videoFailed) { // untill show video not ready or throw error
            Image(
                painter = painterResource(id = CoreR.drawable.splash_screen),
                contentDescription = "Splash Screen",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        }
    }
}

