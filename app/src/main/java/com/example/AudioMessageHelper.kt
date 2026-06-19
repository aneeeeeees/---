package com.example

import android.content.Context
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.util.Base64
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream

object AudioMessageHelper {
    private var mediaRecorder: MediaRecorder? = null
    private var mediaPlayer: MediaPlayer? = null
    private var currentTempFile: File? = null

    fun startRecording(context: Context): File? {
        try {
            stopRecording()
            val tempFile = File.createTempFile("voice_", ".amr", context.cacheDir)
            currentTempFile = tempFile

            @Suppress("DEPRECATION")
            val recorder = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
                MediaRecorder(context)
            } else {
                MediaRecorder()
            }

            recorder.apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.AMR_NB)
                setAudioEncoder(MediaRecorder.AudioEncoder.AMR_NB)
                setOutputFile(tempFile.absolutePath)
                prepare()
                start()
            }
            mediaRecorder = recorder
            return tempFile
        } catch (e: Exception) {
            e.printStackTrace()
            return null
        }
    }

    fun stopRecordingAndGetBase64(): String? {
        try {
            mediaRecorder?.apply {
                stop()
                release()
            }
            mediaRecorder = null

            val file = currentTempFile ?: return null
            if (!file.exists()) return null

            val bytes = file.readBytes()
            // Delete temp file asynchronously/promptly to save memory/storage
            try { file.delete() } catch(ex: Exception) {}
            currentTempFile = null

            return Base64.encodeToString(bytes, Base64.NO_WRAP)
        } catch (e: Exception) {
            e.printStackTrace()
            try { mediaRecorder?.release() } catch(ex: Exception) {}
            mediaRecorder = null
            return null
        }
    }

    fun stopRecording() {
        try {
            mediaRecorder?.stop()
        } catch (e: Exception) {
            // Ignore Stop error
        }
        try {
            mediaRecorder?.release()
        } catch (e: Exception) {
            // Ignore Release error
        }
        mediaRecorder = null
        currentTempFile?.let { file ->
            if (file.exists()) {
                try { file.delete() } catch(ex: Exception) {}
            }
        }
        currentTempFile = null
    }

    fun playAudioFromBase64(context: Context, base64: String) {
        try {
            stopPlaying()
            val bytes = Base64.decode(base64, Base64.NO_WRAP)
            val tempPlayFile = File.createTempFile("play_", ".amr", context.cacheDir)
            FileOutputStream(tempPlayFile).use { fos ->
                fos.write(bytes)
            }

            val player = MediaPlayer().apply {
                setDataSource(tempPlayFile.absolutePath)
                prepare()
                start()
                setOnCompletionListener { mp ->
                    try { mp.release() } catch (e: Exception) {}
                    if (mediaPlayer == mp) {
                        mediaPlayer = null
                    }
                    try { tempPlayFile.delete() } catch(ex: Exception) {}
                }
            }
            mediaPlayer = player
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun stopPlaying() {
        try {
            mediaPlayer?.stop()
        } catch (e: Exception) {
            // Ignore
        }
        try {
            mediaPlayer?.release()
        } catch (e: Exception) {
            // Ignore
        }
        mediaPlayer = null
    }
}
