package com.endermark.bossbattle.ui

import android.app.Activity
import android.os.Build
import android.os.Bundle
import android.view.View
import android.view.WindowInsets
import android.view.WindowInsetsController
import android.widget.Button
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.SeekBar
import android.widget.Switch
import android.widget.TextView
import com.endermark.bossbattle.R
import com.endermark.bossbattle.audio.AudioSettings
import com.endermark.bossbattle.model.LevelCatalog
import kotlin.math.roundToInt

class MainActivity : Activity() {

    private lateinit var gameSurfaceView: GameSurfaceView
    private lateinit var audioSettings: AudioSettings
    private lateinit var audioPanel: LinearLayout
    private lateinit var volumeLabel: TextView
    private lateinit var volumeSeekBar: SeekBar
    private lateinit var musicSwitch: Switch
    private lateinit var sfxSwitch: Switch

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val levelId = intent.getIntExtra(EXTRA_LEVEL_ID, LevelCatalog.LEVEL_1.id)
        val selectedLevel = LevelCatalog.findById(levelId)
        audioSettings = AudioSettings(this)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            window.setDecorFitsSystemWindows(false)
        }
        setContentView(R.layout.activity_battle)

        gameSurfaceView = GameSurfaceView(
            context = this,
            level = selectedLevel,
            audioSettings = audioSettings,
            onExitToMenu = { finish() }
        )
        findViewById<FrameLayout>(R.id.gameContainer).addView(gameSurfaceView)

        setupInBattleAudioControls()
        hideSystemBars()
    }

    private fun setupInBattleAudioControls() {
        audioPanel = findViewById(R.id.audioOverlayPanel)
        volumeLabel = findViewById(R.id.battleVolumeLabel)
        volumeSeekBar = findViewById(R.id.battleVolumeSeekBar)
        musicSwitch = findViewById(R.id.battleMusicSwitch)
        sfxSwitch = findViewById(R.id.battleSfxSwitch)

        val audioButton = findViewById<Button>(R.id.audioOverlayButton)
        val closeButton = findViewById<Button>(R.id.audioCloseButton)

        syncAudioUi()

        audioButton.setOnClickListener {
            audioPanel.visibility = if (audioPanel.visibility == View.VISIBLE) {
                View.GONE
            } else {
                syncAudioUi()
                View.VISIBLE
            }
        }
        closeButton.setOnClickListener {
            audioPanel.visibility = View.GONE
        }

        volumeSeekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                volumeLabel.text = getString(R.string.audio_volume_format, progress)
                if (fromUser) {
                    audioSettings.masterVolume = progress / 100f
                    gameSurfaceView.refreshAudioSettings()
                }
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) = Unit

            override fun onStopTrackingTouch(seekBar: SeekBar?) {
                gameSurfaceView.playTestSfx()
            }
        })

        musicSwitch.setOnCheckedChangeListener { _, isChecked ->
            audioSettings.musicEnabled = isChecked
            gameSurfaceView.refreshAudioSettings()
        }

        sfxSwitch.setOnCheckedChangeListener { _, isChecked ->
            audioSettings.sfxEnabled = isChecked
            gameSurfaceView.refreshAudioSettings()
            if (isChecked) {
                gameSurfaceView.playTestSfx()
            }
        }
    }

    private fun syncAudioUi() {
        val percent = (audioSettings.masterVolume * 100f).roundToInt().coerceIn(0, 100)
        volumeLabel.text = getString(R.string.audio_volume_format, percent)
        if (volumeSeekBar.progress != percent) {
            volumeSeekBar.progress = percent
        }
        if (musicSwitch.isChecked != audioSettings.musicEnabled) {
            musicSwitch.isChecked = audioSettings.musicEnabled
        }
        if (sfxSwitch.isChecked != audioSettings.sfxEnabled) {
            sfxSwitch.isChecked = audioSettings.sfxEnabled
        }
    }

    override fun onResume() {
        super.onResume()
        hideSystemBars()
        syncAudioUi()
        gameSurfaceView.resumeGame()
    }

    override fun onPause() {
        gameSurfaceView.pauseGame()
        super.onPause()
    }

    @Suppress("DEPRECATION")
    private fun hideSystemBars() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            window.insetsController?.let { controller ->
                controller.systemBarsBehavior =
                    WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                controller.hide(WindowInsets.Type.systemBars())
            }
        } else {
            window.decorView.systemUiVisibility = (
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                    or View.SYSTEM_UI_FLAG_FULLSCREEN
                    or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                    or View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                    or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                    or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                )
        }
    }

    companion object {
        const val EXTRA_LEVEL_ID = "extra_level_id"
    }
}
