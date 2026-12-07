package com.example.smartdownload.repository

import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.webkit.URLUtil
import com.example.smartdownload.database.DownloadHistoryEntity
import com.example.smartdownload.database.SmartDownloadDatabase
import okhttp3.OkHttpClient
import okhttp3.Request
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

class DownloadRepository(context: Context) {

    private val appContext = context.applicationContext

    private val client = OkHttpClient()

    // Get database instance
    val database = SmartDownloadDatabase.getDatabase(appContext)


    suspend fun downloadFile(
        url: String,
        onProgress: (Long, Long) -> Unit = { _, _ -> }
    ) = withContext(Dispatchers.IO) {

        val request = Request.Builder()
            .url(url)
            .build()

        client.newCall(request).execute().use { response ->

            // Check whether the server returned a successful response
            if (!response.isSuccessful) {
                throw Exception("Download failed: HTTP ${response.code}")
            }

            val body = response.body
                ?: throw Exception("Server returned an empty response")

            // Get filename and file type from the server response
            val fileName = URLUtil.guessFileName(
                url,
                response.header("Content-Disposition"),
                response.header("Content-Type")
            )

            val mimeType = body.contentType()?.toString()
                ?: "application/octet-stream"

            val totalBytes = body.contentLength()

            // Create the destination file
            val destinationUri = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {

                val values = ContentValues().apply {
                    put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                    put(MediaStore.MediaColumns.MIME_TYPE, mimeType)
                    put(
                        MediaStore.MediaColumns.RELATIVE_PATH,
                        "${Environment.DIRECTORY_DOWNLOADS}/SmartDownload"
                    )
                    put(MediaStore.MediaColumns.IS_PENDING, 1)
                }

                appContext.contentResolver.insert(
                    MediaStore.Downloads.EXTERNAL_CONTENT_URI,
                    values
                ) ?: throw Exception("Unable to create destination file")

            } else {
                val directory = File(
                    appContext.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS),
                    "SmartDownload"
                )

                if (!directory.exists()) {
                    directory.mkdirs()
                }

                Uri.fromFile(File(directory, fileName))
            }

            try {

// Create history record
                val downloadHistory = DownloadHistoryEntity(
                    fileName = fileName,
                    fileUri = url,
                    status = "Pending",
//                    fileSize = fileSize,
                )

// Save in Room
                database.dao().insertDownload(downloadHistory)
            } catch (e: Exception) {

            }

            try {
                val outputStream = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    appContext.contentResolver.openOutputStream(destinationUri, "w")
                        ?: throw Exception("Unable to open destination file")
                } else {
                    FileOutputStream(File(destinationUri.path!!))
                }

                body.byteStream().use { inputStream ->
                    outputStream.use { output ->

                        val buffer = ByteArray(8 * 1024)
                        var downloadedBytes = 0L

                        while (true) {
                            val bytesRead = inputStream.read(buffer)

                            if (bytesRead == -1) break

                            output.write(buffer, 0, bytesRead)

                            downloadedBytes += bytesRead

                            onProgress(downloadedBytes, totalBytes)
                        }

                        output.flush()
                    }
                }

                // Make the downloaded file visible in Downloads
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    val values = ContentValues().apply {
                        put(MediaStore.MediaColumns.IS_PENDING, 0)
                    }

                    appContext.contentResolver.update(
                        destinationUri,
                        values,
                        null,
                        null
                    )
                }


// Create history record
                val downloadHistory = DownloadHistoryEntity(
                    fileName = fileName,
                    fileUri = url,
                    status = "Success",
                    fileSize = totalBytes,
                )

// Save in Room
                database.dao().insertDownload(downloadHistory)

                destinationUri

            } catch (error: Exception) {


// Create history record
                val downloadHistory = DownloadHistoryEntity(
                    fileName = fileName,
                    fileUri = url,
                    status = "Failed",
                    fileSize = 0,
                )

// Save in Room
                database.dao().insertDownload(downloadHistory)

                // Remove an incomplete file if downloading fails
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    appContext.contentResolver.delete(
                        destinationUri,
                        null,
                        null
                    )
                } else {
                    File(destinationUri.path!!).delete()
                }

                throw error
            }
        }
    }
}
