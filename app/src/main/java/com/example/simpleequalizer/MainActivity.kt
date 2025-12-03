package com.example.simpleequalizer

import android.media.audiofx.BassBoost
import android.media.audiofx.Equalizer
import android.os.Bundle
import android.widget.SeekBar
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    private var equalizer: Equalizer? = null
    private var bassBoost: BassBoost? = null
    private val audioSessionId = 0 // Replace with your own MediaPlayer/AudioTrack session ID

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        equalizer = Equalizer(0, audioSessionId)
        equalizer?.enabled = true

        bassBoost = BassBoost(0, audioSessionId)
        bassBoost?.enabled = true

        val bands = equalizer?.numberOfBands ?: 5
        val bandSeekBars = listOf<SeekBar>(
            findViewById(R.id.seekBar1),
            findViewById(R.id.seekBar2),
            findViewById(R.id.seekBar3),
            findViewById(R.id.seekBar4),
            findViewById(R.id.seekBar5)
        )

        for (i in 0 until bands) {
            val minLevel = equalizer?.bandLevelRange?.get(0) ?: -1500
            val maxLevel = equalizer?.bandLevelRange?.get(1) ?: 1500
            bandSeekBars[i].max = maxLevel - minLevel
            bandSeekBars[i].progress = (maxLevel - minLevel) / 2
            bandSeekBars[i].setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                    equalizer?.setBandLevel(i.toShort(), (minLevel + progress).toShort())
                }
                override fun onStartTrackingTouch(seekBar: SeekBar?) {}
                override fun onStopTrackingTouch(seekBar: SeekBar?) {}
            })
        }

        val bassSeekBar = findViewById<SeekBar>(R.id.bassSeekBar)
        bassSeekBar.max = 1000
        bassSeekBar.progress = 0

        bassSeekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                val strength = progress.toShort()
                bassBoost?.setStrength(strength)
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })

        findViewById<android.widget.Button>(R.id.resetButton).setOnClickListener {
            for (i in 0 until bands) {
                val minLevel = equalizer?.bandLevelRange?.get(0) ?: -1500
                bandSeekBars[i].progress = ((equalizer?.bandLevelRange?.get(1) ?: 1500) - minLevel) / 2
            }
            bassSeekBar.progress = 0
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        equalizer?.release()
        bassBoost?.release()
    }
}