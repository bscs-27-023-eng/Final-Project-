package com.echolens.app.ui.common

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.media.MediaPlayer
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import com.echolens.app.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder

class WaveformView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private var amplitudes: FloatArray = floatArrayOf()
    private var progress: Float = 0f
    private var _isPlaying = false
    val isPlaying: Boolean get() = _isPlaying
    var onPlaybackStateChanged: ((isPlaying: Boolean) -> Unit)? = null
    private var mediaPlayer: MediaPlayer? = null
    private val scope = CoroutineScope(Dispatchers.Main + SupervisorJob())
    private var playbackJob: Job? = null

    private val barPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = resolveColor(android.R.attr.colorPrimary, Color.parseColor("#6750A4"))
        strokeCap = Paint.Cap.ROUND
    }

    private val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = resolveColor(com.google.android.material.R.attr.colorSurfaceVariant, Color.parseColor("#E7E0EC"))
    }

    private val scrubberPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = resolveColor(android.R.attr.colorPrimary, Color.parseColor("#6750A4"))
        strokeWidth = 3f
    }

    fun setAudioFile(path: String) {
        scope.launch {
            val amps = withContext(Dispatchers.IO) { extractAmplitudes(path) }
            amplitudes = amps
            invalidate()
            setupMediaPlayer(path)
        }
    }

    fun togglePlayback() {
        if (isPlaying) pause() else play()
    }

    private fun play() {
        mediaPlayer?.let { player ->
            player.start()
            _isPlaying = true
            onPlaybackStateChanged?.invoke(true)
            playbackJob = scope.launch {
                while (isActive && player.isPlaying) {
                    progress = player.currentPosition.toFloat() / player.duration.toFloat()
                    invalidate()
                    delay(50)
                }
                if (!player.isPlaying) {
                    _isPlaying = false
                    progress = 0f
                    invalidate()
                    onPlaybackStateChanged?.invoke(false)
                }
            }
        }
    }

    private fun pause() {
        mediaPlayer?.pause()
        _isPlaying = false
        playbackJob?.cancel()
        onPlaybackStateChanged?.invoke(false)
    }

    private fun setupMediaPlayer(path: String) {
        mediaPlayer?.release()
        mediaPlayer = MediaPlayer().apply {
            setDataSource(path)
            prepare()
            setOnCompletionListener {
                _isPlaying = false
                progress = 0f
                invalidate()
                onPlaybackStateChanged?.invoke(false)
            }
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (amplitudes.isEmpty()) {
            canvas.drawRoundRect(0f, height / 2f - 4f, width.toFloat(), height / 2f + 4f, 4f, 4f, bgPaint)
            return
        }

        val centerY = height / 2f
        val barWidth = width.toFloat() / amplitudes.size

        amplitudes.forEachIndexed { i, amp ->
            val x = i * barWidth
            val barH = (amp * centerY * 0.9f).coerceAtLeast(4f)
            val isPlayed = (i.toFloat() / amplitudes.size) <= progress
            barPaint.color = if (isPlayed)
                resolveColor(android.R.attr.colorPrimary, Color.parseColor("#6750A4"))
            else
                resolveColor(com.google.android.material.R.attr.colorSurfaceVariant, Color.parseColor("#E7E0EC"))

            canvas.drawRoundRect(
                x + 1f, centerY - barH,
                x + barWidth - 1f, centerY + barH,
                3f, 3f, barPaint
            )
        }

        // Scrubber line
        val scrubX = progress * width
        canvas.drawLine(scrubX, 0f, scrubX, height.toFloat(), scrubberPaint)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (event.action == MotionEvent.ACTION_UP) {
            val seekRatio = (event.x / width).coerceIn(0f, 1f)
            mediaPlayer?.let { player ->
                player.seekTo((seekRatio * player.duration).toInt())
                progress = seekRatio
                invalidate()
            }
            return true
        }
        return super.onTouchEvent(event)
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        mediaPlayer?.release()
        mediaPlayer = null
        playbackJob?.cancel()
        scope.cancel()
    }

    private fun extractAmplitudes(path: String): FloatArray {
        val file = File(path)
        if (!file.exists() || file.length() < 44) return FloatArray(0)

        return runCatching {
            val bytes = FileInputStream(file).use { it.readBytes() }
            val pcmStart = 44
            val pcmBytes = bytes.copyOfRange(pcmStart, bytes.size)
            val sampleCount = pcmBytes.size / 2
            val targetBuckets = 150
            val windowSize = (sampleCount / targetBuckets).coerceAtLeast(1)

            val amplitudes = FloatArray(targetBuckets)
            for (i in 0 until targetBuckets) {
                val start = i * windowSize * 2
                val end = ((start + windowSize * 2)).coerceAtMost(pcmBytes.size)
                if (start >= pcmBytes.size) break

                var sumSquares = 0.0
                var count = 0
                var j = start
                while (j < end - 1) {
                    val sample = ByteBuffer.wrap(pcmBytes, j, 2).order(ByteOrder.LITTLE_ENDIAN).short.toFloat()
                    sumSquares += sample * sample
                    count++
                    j += 2
                }
                amplitudes[i] = if (count > 0) Math.sqrt(sumSquares / count).toFloat() else 0f
            }

            val maxAmp = amplitudes.maxOrNull()?.takeIf { it > 0 } ?: 1f
            amplitudes.map { it / maxAmp }.toFloatArray()
        }.getOrDefault(FloatArray(0))
    }

    private fun resolveColor(attr: Int, fallback: Int): Int {
        val typedArray = context.obtainStyledAttributes(intArrayOf(attr))
        val color = typedArray.getColor(0, fallback)
        typedArray.recycle()
        return color
    }
}
