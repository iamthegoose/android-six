package com.example.lab4media

import android.media.MediaPlayer
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.MediaController
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast
import android.widget.VideoView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var mediaTypeRadioGroup: RadioGroup
    private lateinit var demoButton: Button
    private lateinit var chooseFileButton: Button
    private lateinit var loadUrlButton: Button
    private lateinit var playButton: Button
    private lateinit var pauseButton: Button
    private lateinit var stopButton: Button
    private lateinit var urlEditText: EditText
    private lateinit var statusTextView: TextView
    private lateinit var videoView: VideoView

    private var mediaPlayer: MediaPlayer? = null
    private var currentMediaUri: Uri? = null
    private var currentMediaType: MediaType = MediaType.AUDIO
    private var isVideoPrepared = false

    private val pickMediaFileLauncher =
        registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            if (uri == null) {
                updateStatus(getString(R.string.status_file_not_selected))
                return@registerForActivityResult
            }

            try {
                contentResolver.takePersistableUriPermission(
                    uri,
                    android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: SecurityException) {
            }

            currentMediaUri = uri
            releaseAllPlayback()
            updateVideoVisibility()
            updateStatus(getString(R.string.status_file_selected))
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        mediaTypeRadioGroup = findViewById(R.id.mediaTypeRadioGroup)
        demoButton = findViewById(R.id.demoButton)
        chooseFileButton = findViewById(R.id.chooseFileButton)
        loadUrlButton = findViewById(R.id.loadUrlButton)
        playButton = findViewById(R.id.playButton)
        pauseButton = findViewById(R.id.pauseButton)
        stopButton = findViewById(R.id.stopButton)
        urlEditText = findViewById(R.id.urlEditText)
        statusTextView = findViewById(R.id.statusTextView)
        videoView = findViewById(R.id.videoView)
        videoView.setMediaController(MediaController(this))

        mediaTypeRadioGroup.setOnCheckedChangeListener { _, checkedId ->
            // При зміні типу медіа повністю очищаємо попередній програвач.
            releaseAllPlayback()

            currentMediaType = if (checkedId == R.id.videoRadioButton) {
                MediaType.VIDEO
            } else {
                MediaType.AUDIO
            }

            currentMediaUri = null
            updateVideoVisibility()
            updateStatus(getString(R.string.status_media_type_changed))
        }

        demoButton.setOnClickListener {
            loadDemoSource()
        }

        chooseFileButton.setOnClickListener {
            openFilePicker()
        }

        loadUrlButton.setOnClickListener {
            loadMediaFromUrl()
        }

        playButton.setOnClickListener {
            playSelectedMedia()
        }

        pauseButton.setOnClickListener {
            pausePlayback()
        }

        stopButton.setOnClickListener {
            stopPlayback()
            updateStatus(getString(R.string.status_stopped))
        }

        updateVideoVisibility()
        updateStatus(getString(R.string.status_ready))
    }

    private fun loadDemoSource() {
        // Demo-аудіо беремо з ресурсів застосунку, а demo-відео — з готового URL.
        releaseAllPlayback()

        if (currentMediaType == MediaType.AUDIO) {
            currentMediaUri = Uri.parse(
                "android.resource://$packageName/${R.raw.sample_audio}"
            )
            updateStatus(getString(R.string.status_demo_audio_loaded))
            playSelectedMedia()
        } else {
            currentMediaUri = Uri.parse(getString(R.string.demo_video_url))
            updateStatus(getString(R.string.status_demo_video_loaded))
            playSelectedMedia()
        }

        updateVideoVisibility()
    }

    private fun openFilePicker() {
        val mimeTypes = if (currentMediaType == MediaType.AUDIO) {
            arrayOf("audio/*")
        } else {
            arrayOf("video/*")
        }

        pickMediaFileLauncher.launch(mimeTypes)
    }

    private fun loadMediaFromUrl() {
        val urlText = urlEditText.text.toString().trim()

        if (urlText.isBlank()) {
            Toast.makeText(this, getString(R.string.toast_enter_url), Toast.LENGTH_SHORT).show()
            return
        }

        val uri = Uri.parse(urlText)

        if (uri.scheme.isNullOrBlank()) {
            updateStatus(getString(R.string.status_invalid_url))
            Toast.makeText(this, getString(R.string.status_invalid_url), Toast.LENGTH_SHORT).show()
            return
        }

        if (isYouTubeUrl(uri)) {
            updateStatus(getString(R.string.status_youtube_not_supported))
            Toast.makeText(
                this,
                getString(R.string.status_youtube_not_supported),
                Toast.LENGTH_LONG
            ).show()
            return
        }

        if (!isUrlSuitableForSelectedType(uri)) {
            updateStatus(getString(R.string.status_wrong_media_type))
            Toast.makeText(
                this,
                getString(R.string.status_wrong_media_type),
                Toast.LENGTH_LONG
            ).show()
            return
        }

        // Зберігаємо URI з поля вводу, а відтворення запускаємо окремою кнопкою Play.
        releaseAllPlayback()
        currentMediaUri = uri
        updateVideoVisibility()
        updateStatus(getString(R.string.status_url_loaded))
        playSelectedMedia()
    }

    private fun playSelectedMedia() {
        val uri = currentMediaUri

        if (uri == null) {
            Toast.makeText(
                this,
                getString(R.string.toast_select_file_first),
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        if (currentMediaType == MediaType.AUDIO) {
            playAudio(uri)
        } else {
            playVideo(uri)
        }
    }

    private fun playAudio(uri: Uri) {
        try {
            // Audio відтворюється через MediaPlayer.
            if (mediaPlayer == null) {
                mediaPlayer = MediaPlayer().apply {
                    setDataSource(this@MainActivity, uri)
                    setOnPreparedListener {
                        it.start()
                        updateStatus(getString(R.string.status_playing))
                    }
                    setOnCompletionListener {
                        updateStatus(getString(R.string.status_completed))
                    }
                    setOnErrorListener { player, _, _ ->
                        player.reset()
                        updateStatus(getString(R.string.status_open_error))
                        true
                    }
                    prepareAsync()
                }
            } else {
                mediaPlayer?.start()
                updateStatus(getString(R.string.status_playing))
            }
        } catch (exception: Exception) {
            releaseAudioPlayer()
            updateStatus(getString(R.string.status_open_error))
            Toast.makeText(this, getString(R.string.status_open_error), Toast.LENGTH_SHORT).show()
        }
    }

    private fun playVideo(uri: Uri) {
        try {
            // Video відтворюється через VideoView.
            if (!isVideoPrepared) {
                videoView.setMediaController(MediaController(this))
                videoView.requestFocus()
                videoView.setVideoURI(uri)
                videoView.setOnPreparedListener {
                    isVideoPrepared = true
                    it.isLooping = false
                    videoView.start()
                    updateStatus(getString(R.string.status_playing))
                }
                videoView.setOnCompletionListener {
                    updateStatus(getString(R.string.status_completed))
                }
                videoView.setOnErrorListener { _, _, _ ->
                    isVideoPrepared = false
                    updateStatus(getString(R.string.status_open_error))
                    true
                }
            } else {
                videoView.start()
                updateStatus(getString(R.string.status_playing))
            }
        } catch (exception: Exception) {
            isVideoPrepared = false
            updateStatus(getString(R.string.status_open_error))
            Toast.makeText(this, getString(R.string.status_open_error), Toast.LENGTH_SHORT).show()
        }
    }

    private fun pausePlayback() {
        if (currentMediaType == MediaType.AUDIO) {
            if (mediaPlayer?.isPlaying == true) {
                mediaPlayer?.pause()
                updateStatus(getString(R.string.status_paused))
            }
        } else {
            if (videoView.isPlaying) {
                videoView.pause()
                updateStatus(getString(R.string.status_paused))
            }
        }
    }

    private fun stopPlayback() {
        releaseAllPlayback()
    }

    private fun releaseAllPlayback() {
        releaseAudioPlayer()
        videoView.stopPlayback()
        isVideoPrepared = false
    }

    private fun releaseAudioPlayer() {
        try {
            mediaPlayer?.stop()
        } catch (_: IllegalStateException) {
        }
        mediaPlayer?.release()
        mediaPlayer = null
    }

    private fun updateStatus(statusText: String) {
        statusTextView.text = statusText
    }

    private fun updateVideoVisibility() {
        videoView.visibility = if (currentMediaType == MediaType.VIDEO) {
            View.VISIBLE
        } else {
            View.GONE
        }
    }

    private fun isYouTubeUrl(uri: Uri): Boolean {
        val host = uri.host?.lowercase() ?: return false
        return host.contains("youtube.com") ||
            host.contains("youtu.be") ||
            host.contains("youtube-nocookie.com")
    }

    private fun isUrlSuitableForSelectedType(uri: Uri): Boolean {
        val urlText = uri.toString().lowercase()

        if (currentMediaType == MediaType.AUDIO) {
            return urlText.endsWith(".mp3") ||
                urlText.endsWith(".wav") ||
                urlText.endsWith(".m4a") ||
                urlText.endsWith(".ogg")
        }

        return urlText.endsWith(".mp4") ||
            urlText.endsWith(".3gp") ||
            urlText.endsWith(".webm")
    }

    override fun onDestroy() {
        releaseAllPlayback()
        super.onDestroy()
    }
}

enum class MediaType {
    AUDIO,
    VIDEO
}
