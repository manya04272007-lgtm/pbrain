package com.example.ai

import android.content.Context
import android.media.MediaRecorder
import android.os.Build
import android.util.Log
import java.io.File

private const val TAG = "AudioRecorderHelper"
private const val MAX_INLINE_AUDIO_BYTES = 18 * 1024 * 1024

class AudioRecorderHelper(private val context: Context) {
  private var recorder: MediaRecorder? = null
  private var outputFile: File? = null

  fun startRecording(): Result<File> {
    return try {
      stopAndCleanup()
      val file = File(context.cacheDir, "pbrain_audio_${System.currentTimeMillis()}.m4a")
      val mr = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        MediaRecorder(context)
      } else {
        @Suppress("DEPRECATION")
        MediaRecorder()
      }
      mr.apply {
        setAudioSource(MediaRecorder.AudioSource.MIC)
        setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
        setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
        setAudioEncodingBitRate(96_000)
        setAudioSamplingRate(16_000)
        setOutputFile(file.absolutePath)
        prepare()
        start()
      }
      recorder = mr
      outputFile = file
      Result.success(file)
    } catch (e: Exception) {
      Log.e(TAG, "Failed to start microphone recording", e)
      stopAndCleanup()
      Result.failure(e)
    }
  }

  fun stopRecordingAndReadBytes(): Result<ByteArray> {
    val file = outputFile
    val mr = recorder
    return try {
      mr?.apply {
        stop()
        release()
      }
      recorder = null
      if (file == null || !file.exists()) {
        return Result.failure(IllegalStateException("No audio recording found."))
      }
      val bytes = file.readBytes()
      if (bytes.isEmpty()) {
        return Result.failure(IllegalStateException("Recorded audio is empty. Please speak clearly and try again."))
      }
      if (bytes.size > MAX_INLINE_AUDIO_BYTES) {
        return Result.failure(IllegalStateException("Recording exceeds 18MB inline upload limit. Please record a shorter clip."))
      }
      Result.success(bytes)
    } catch (e: Exception) {
      Log.e(TAG, "Failed to stop or read recorded audio", e)
      Result.failure(e)
    } finally {
      recorder = null
      file?.delete()
      outputFile = null
    }
  }

  fun stopAndCleanup() {
    try {
      recorder?.run {
        try {
          stop()
        } catch (_: Exception) {
          // Ignore stop errors if recorder was not actively recording
        }
        release()
      }
    } catch (e: Exception) {
      Log.w(TAG, "Error releasing MediaRecorder", e)
    } finally {
      recorder = null
      outputFile?.delete()
      outputFile = null
    }
  }
}
