package com.example.smartdownload.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "download_history")
data class DownloadHistoryEntity (

    @PrimaryKey(autoGenerate = true)
    val id: Int= 0,

    val fileName: String,

    val fileUri: String,

    val fileSize: Long = 0,

    val downloadedAt: Long = System.currentTimeMillis(),

    val status: String = "Completed"

)