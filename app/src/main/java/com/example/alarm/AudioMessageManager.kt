package com.example.alarm

import android.content.Context
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.net.Uri
import android.os.Build
import android.provider.OpenableColumns
import android.util.Log
import java.io.File
import java.io.FileOutputStream

object AudioMessageManager {
  private var mediaRecorder: MediaRecorder? = null
  private var activeOutputFile: File? = null
  private var previewPlayer: MediaPlayer? = null

  fun startRecording(context: Context): File? {
    stopRecording()
    stopPreview()

    return try {
      val dir = File(context.filesDir, "audio_messages").apply { if (!exists()) mkdirs() }
      val file = File(dir, "voice_note_${System.currentTimeMillis()}.m4a")
      activeOutputFile = file

      val recorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        MediaRecorder(context)
      } else {
        @Suppress("DEPRECATION")
        MediaRecorder()
      }

      recorder.apply {
        setAudioSource(MediaRecorder.AudioSource.MIC)
        setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
        setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
        setAudioEncodingBitRate(128000)
        setAudioSamplingRate(44100)
        setOutputFile(file.absolutePath)
        prepare()
        start()
      }
      mediaRecorder = recorder
      file
    } catch (e: Exception) {
      Log.e("AudioMessageManager", "Failed to start recording", e)
      stopRecording()
      null
    }
  }

  fun stopRecording(): File? {
    val recordedFile = activeOutputFile
    try {
      mediaRecorder?.apply {
        stop()
        release()
      }
    } catch (e: Exception) {
      Log.e("AudioMessageManager", "Error stopping recorder", e)
    }
    mediaRecorder = null
    return recordedFile
  }

  fun playAudio(filePath: String, onCompletion: (() -> Unit)? = null): MediaPlayer? {
    stopPreview()
    return try {
      val player = MediaPlayer().apply {
        setDataSource(filePath)
        prepare()
        setOnCompletionListener {
          onCompletion?.invoke()
          stopPreview()
        }
        start()
      }
      previewPlayer = player
      player
    } catch (e: Exception) {
      Log.e("AudioMessageManager", "Failed to play audio preview", e)
      null
    }
  }

  fun stopPreview() {
    try {
      previewPlayer?.apply {
        if (isPlaying) stop()
        release()
      }
    } catch (_: Exception) {}
    previewPlayer = null
  }

  fun playPreview(filePath: String, onCompletion: (() -> Unit)? = null): MediaPlayer? {
    return playAudio(filePath, onCompletion)
  }

  fun deleteAudioFile(filePath: String) {
    try {
      val file = File(filePath)
      if (file.exists()) {
        file.delete()
      }
    } catch (e: Exception) {
      Log.e("AudioMessageManager", "Failed to delete audio file: $filePath", e)
    }
  }

  /**
   * Copies picked content URI into app's private directory so it has permanent access
   */
  fun copySoundFromUri(context: Context, uri: Uri): Pair<String, String>? {
    return try {
      val contentResolver = context.contentResolver
      var fileName = "custom_alarm_sound_${System.currentTimeMillis()}.mp3"

      contentResolver.query(uri, null, null, null, null)?.use { cursor ->
        val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
        if (nameIndex >= 0 && cursor.moveToFirst()) {
          val name = cursor.getString(nameIndex)
          if (!name.isNullOrBlank()) {
            fileName = name
          }
        }
      }

      val dir = File(context.filesDir, "custom_sounds").apply { if (!exists()) mkdirs() }
      val targetFile = File(dir, "${System.currentTimeMillis()}_$fileName")

      contentResolver.openInputStream(uri)?.use { input ->
        FileOutputStream(targetFile).use { output ->
          input.copyTo(output)
        }
      }

      Pair(targetFile.absolutePath, fileName)
    } catch (e: Exception) {
      Log.e("AudioMessageManager", "Failed to import custom sound", e)
      null
    }
  }
}
