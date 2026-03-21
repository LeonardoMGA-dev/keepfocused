package com.example.data.detector

import android.content.Context
import android.media.MediaRecorder
import android.os.Build
import android.util.Log
import com.example.domain.detector.NoiseDetector
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NoiseDetectorImp @Inject constructor(
    @ApplicationContext private val context: Context
) : NoiseDetector {

    private var mediaRecorder: MediaRecorder? = null
    private var outputFile: File? = null
    private var isListening = false

    override fun startListening() {
        if (isListening) return

        mediaRecorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            MediaRecorder(context)
        } else {
            @Suppress("DEPRECATION")
            MediaRecorder()
        }.apply {
            setAudioSource(MediaRecorder.AudioSource.MIC)
            setOutputFormat(MediaRecorder.OutputFormat.THREE_GPP)
            setAudioEncoder(MediaRecorder.AudioEncoder.AMR_NB)
            val file = File.createTempFile("noise", ".3gp", context.cacheDir)
            outputFile = file
            setOutputFile(file.absolutePath)
            prepare()
            start()
        }

        isListening = true
    }

    override fun stopListening() {
        if (!isListening) return

        mediaRecorder?.apply {
            stop()
            release()
        }
        mediaRecorder = null
        outputFile?.delete()
        outputFile = null
        isListening = false
    }

    override fun getNoiseLevel(): Flow<Int> = flow {
        while (isListening) {
            val amplitude = mediaRecorder?.maxAmplitude ?: 0
            val db = if (amplitude > 0) {
                (20 * kotlin.math.log10(amplitude.toDouble())).toInt()
            } else {
                0
            }
            Log.d("DETECTOR NOISE", db.toString())
            emit(db)
            delay(POLL_INTERVAL_MS)
        }
    }

    companion object {
        private const val POLL_INTERVAL_MS = 500L
    }
}
