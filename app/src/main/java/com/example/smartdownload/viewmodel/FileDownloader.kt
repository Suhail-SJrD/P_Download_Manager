package com.example.smartdownload.viewmodel


import android.app.DownloadManager
import android.content.Context
import android.net.Uri
import android.os.Environment
import android.webkit.URLUtil

class FileDownloader(private val context: Context) {

//    fun downloadFile(url: String): Long {
//        val fileName = URLUtil.guessFileName(url, null, null);
//
//        val request = DownloadManager.Request(Uri.parse(url));
//
//        request.setTitle(fileName);
//        request.setDescription("Downloading $fileName")
//
//        request.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
//
//        request.setDestinationInExternalPublicDir(
//            Environment.DIRECTORY_DOWNLOADS,
//            fileName
//        )
//
//        val downloadManager =
//            context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
//
//        return downloadManager.enqueue(request)
//
//    }















}