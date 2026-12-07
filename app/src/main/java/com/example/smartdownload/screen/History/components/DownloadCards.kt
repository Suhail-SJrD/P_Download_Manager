package com.example.smartdownload.screen.History.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.smartdownload.database.DownloadHistoryEntity
import com.example.smartdownload.network.Post

@Composable
fun DownloadCards( data: DownloadHistoryEntity ) {

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(12.dp)
    ) {

        Text(text = data.fileName)

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = data.status)
            Text(text = data.downloadedAt.toString())
        }
    }
}
