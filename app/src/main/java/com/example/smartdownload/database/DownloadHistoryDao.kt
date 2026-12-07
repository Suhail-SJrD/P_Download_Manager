package com.example.smartdownload.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.smartdownload.navigation.NavigationRoutes
import kotlinx.coroutines.flow.Flow

@Dao
interface DownloadHistoryDao{

    @Insert
    suspend fun insertDownload(download : DownloadHistoryEntity);

    @Query("SELECT * FROM download_history")
    fun getAllHistory(): Flow<List<DownloadHistoryEntity>>

    @Query("DELETE FROM download_history WHERE id = :id")
    suspend fun deleteHistory(id: Int)

}