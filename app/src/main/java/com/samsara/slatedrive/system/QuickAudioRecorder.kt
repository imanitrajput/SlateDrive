package com.samsara.slatedrive.system

import android.Manifest
import android.content.ContentValues
import android.content.Context
import android.content.pm.PackageManager
import android.media.MediaRecorder
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.os.ParcelFileDescriptor
import android.provider.MediaStore
import android.util.Log
import androidx.core.content.ContextCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

sealed class RecordingResult {
    data class Started(val fileName: String) : RecordingResult()
    data class Saved(val fileName: String, val locationHint: String) : RecordingResult()
    data object PermissionRequired : RecordingResult()
    data class Error(val message: String) : RecordingResult()
}

class QuickAudioRecorder(
    private val context: Context,
    private val scope: CoroutineScope
) {
    private val tag = "QuickAudioRecorder"

    private var recorder: MediaRecorder? = null
    private var currentPfd: ParcelFileDescriptor? = null
    private var currentMediaUri: Uri? = null
    private var currentFile: File? = null
    private var currentFileName: String = ""
    private var timerJob: Job? = null

    private val _isRecording = MutableStateFlow(false)
    val isRecording: StateFlow<Boolean> = _isRecording.asStateFlow()

    private val _elapsedSeconds = MutableStateFlow(0L)
    val elapsedSeconds: StateFlow<Long> = _elapsedSeconds.asStateFlow()

    fun hasMicrophonePermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun toggleRecording(): RecordingResult {
        return if (_isRecording.value) {
            stopAndSave()
        } else {
            startRecording()
        }
    }

    fun startRecording(): RecordingResult {
        if (!hasMicrophonePermission()) {
            return RecordingResult.PermissionRequired
        }
        if (_isRecording.value) {
            return RecordingResult.Started(currentFileName)
        }

        val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        val fileName = "SlateDrive_$timestamp.m4a"
        currentFileName = fileName

        return try {
            val mediaRecorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(context)
            } else {
                @Suppress("DEPRECATION")
                MediaRecorder()
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.Audio.Media.DISPLAY_NAME, fileName)
                    put(MediaStore.Audio.Media.MIME_TYPE, "audio/mp4")
                    val recordingsDir = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        Environment.DIRECTORY_RECORDINGS
                    } else {
                        "Recordings"
                    }
                    put(
                        MediaStore.Audio.Media.RELATIVE_PATH,
                        "$recordingsDir/SlateDrive"
                    )
                    put(MediaStore.Audio.Media.IS_PENDING, 1)
                }
                val uri = context.contentResolver.insert(
                    MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                    values
                ) ?: return RecordingResult.Error("Unable to create recording file")

                val pfd = context.contentResolver.openFileDescriptor(uri, "rw")
                    ?: run {
                        context.contentResolver.delete(uri, null, null)
                        return RecordingResult.Error("Unable to open recording output")
                    }

                currentMediaUri = uri
                currentPfd = pfd
                mediaRecorder.setAudioSource(MediaRecorder.AudioSource.MIC)
                mediaRecorder.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                mediaRecorder.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                mediaRecorder.setAudioEncodingBitRate(96000)
                mediaRecorder.setAudioSamplingRate(44100)
                mediaRecorder.setOutputFile(pfd.fileDescriptor)
            } else {
                val dir = File(
                    context.getExternalFilesDir(Environment.DIRECTORY_MUSIC) ?: context.filesDir,
                    "SlateDriveRecordings"
                ).apply { mkdirs() }
                val outFile = File(dir, fileName)
                currentFile = outFile
                mediaRecorder.setAudioSource(MediaRecorder.AudioSource.MIC)
                mediaRecorder.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                mediaRecorder.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                mediaRecorder.setAudioEncodingBitRate(96000)
                mediaRecorder.setAudioSamplingRate(44100)
                mediaRecorder.setOutputFile(outFile.absolutePath)
            }

            mediaRecorder.prepare()
            mediaRecorder.start()
            recorder = mediaRecorder
            _isRecording.value = true
            _elapsedSeconds.value = 0L

            timerJob?.cancel()
            timerJob = scope.launch {
                while (_isRecording.value) {
                    delay(1000L)
                    if (_isRecording.value) {
                        _elapsedSeconds.value += 1L
                    }
                }
            }

            Log.d(tag, "Recording started: $fileName")
            RecordingResult.Started(fileName)
        } catch (e: Exception) {
            Log.e(tag, "Failed to start recording: ${e.message}", e)
            cleanupFailedStart()
            RecordingResult.Error("Could not start recording")
        }
    }

    fun stopAndSave(): RecordingResult {
        if (!_isRecording.value && recorder == null) {
            return RecordingResult.Error("No active recording")
        }

        timerJob?.cancel()
        timerJob = null
        val savedName = currentFileName
        val uri = currentMediaUri
        val file = currentFile

        var stopSucceeded = true
        try {
            recorder?.stop()
        } catch (e: Exception) {
            Log.w(tag, "Error stopping MediaRecorder: ${e.message}")
            stopSucceeded = false
        } finally {
            try {
                recorder?.release()
            } catch (_: Exception) {}
            recorder = null
            try {
                currentPfd?.close()
            } catch (_: Exception) {}
            currentPfd = null
            currentMediaUri = null
            currentFile = null
            currentFileName = ""
            _isRecording.value = false
            _elapsedSeconds.value = 0L
        }

        return if (stopSucceeded) {
            val locationHint = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && uri != null) {
                val values = ContentValues().apply {
                    put(MediaStore.Audio.Media.IS_PENDING, 0)
                }
                try {
                    context.contentResolver.update(uri, values, null, null)
                } catch (e: Exception) {
                    Log.w(tag, "Failed clearing IS_PENDING: ${e.message}")
                }
                "Recordings/SlateDrive"
            } else {
                file?.parent ?: "App Recordings"
            }
            Log.d(tag, "Recording saved: $savedName ($locationHint)")
            RecordingResult.Saved(savedName, locationHint)
        } else {
            cleanupUnsaved(uri, file)
            RecordingResult.Error("Recording was too short or failed to save")
        }
    }

    fun release() {
        if (_isRecording.value) {
            stopAndSave()
        }
    }

    private fun cleanupFailedStart() {
        timerJob?.cancel()
        timerJob = null
        try {
            recorder?.reset()
            recorder?.release()
        } catch (_: Exception) {}
        recorder = null
        try {
            currentPfd?.close()
        } catch (_: Exception) {}
        currentPfd = null
        cleanupUnsaved(currentMediaUri, currentFile)
        currentMediaUri = null
        currentFile = null
        currentFileName = ""
        _isRecording.value = false
        _elapsedSeconds.value = 0L
    }

    private fun cleanupUnsaved(uri: Uri?, file: File?) {
        if (uri != null) {
            try {
                context.contentResolver.delete(uri, null, null)
            } catch (_: Exception) {}
        }
        if (file != null && file.exists()) {
            try {
                file.delete()
            } catch (_: Exception) {}
        }
    }
}
