package com.example.app_xml.ui.splash

import android.content.Intent
import android.media.MediaPlayer
import android.net.Uri
import android.os.Bundle
import android.util.Log
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import com.example.app_xml.databinding.ActivitySplashBinding
import com.example.app_xml.ui.main.MainActivity
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import com.example.core.R as CoreR

class SplashActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySplashBinding
    private var position = 0
    private var hasNavigated = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)

        position = savedInstanceState?.getInt(KEY_POSITION) ?: 0
        binding.poster.setImageResource(CoreR.drawable.splash_screen)
        playVideo()
    }

    private fun playVideo() {
        binding.video.setOnPreparedListener { player ->
            Log.d("SplashVideo", "XML splash video prepared (${player.videoWidth}x${player.videoHeight})")
            binding.video.setVideoSize(player.videoWidth, player.videoHeight)
            binding.video.seekTo(position)
            binding.video.start()
        }
        binding.video.setOnInfoListener { _, what, _ ->
            if (what == MediaPlayer.MEDIA_INFO_VIDEO_RENDERING_START) {
                binding.poster.isVisible = false
            }
            false
        }
        binding.video.setOnCompletionListener {
            Log.d("SplashVideo", "XML splash video completed")
            openMain()
        }
        binding.video.setOnErrorListener { _, what, extra ->
            Log.e("SplashVideo", "XML splash video failed: what=$what, extra=$extra")
            binding.poster.isVisible = true
            lifecycleScope.launch {
                delay(1000L)
                openMain()
            }
            true
        }
        binding.video.setVideoURI(
            Uri.parse("android.resource://$packageName/${CoreR.raw.splash_screen_vid}")
        )
    }

    override fun onPause() {
        position = binding.video.currentPosition
        super.onPause()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt(KEY_POSITION, position)
    }

    override fun onDestroy() {
        binding.video.stopPlayback()
        super.onDestroy()
    }

    private fun openMain() {
        if (hasNavigated) return
        hasNavigated = true
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }

    private companion object {
        const val KEY_POSITION = "position"
    }
}
