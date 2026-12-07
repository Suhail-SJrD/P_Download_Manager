package com.example.smartdownload.screen.History

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Download
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.smartdownload.screen.History.components.DownloadCards
import com.example.smartdownload.viewmodel.PostViewModel
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.example.smartdownload.database.SmartDownloadDatabase
import okhttp3.OkHttpClient

@Composable
fun DownloadHistory(navController: NavHostController, viewModel: PostViewModel = viewModel()) {

    val uiState by viewModel.uiState.collectAsState()

    val context = LocalContext.current
    val database = remember { SmartDownloadDatabase.getDatabase(context.applicationContext) }

    // Automatically updates the UI whenever new items are inserted
    val historyData by database.dao().getAllHistory().collectAsState(initial = emptyList())



    Box(
        modifier = Modifier.fillMaxSize()
    ) {

        LazyColumn(
            modifier = Modifier
                .padding(top = 20.dp)
                .fillMaxWidth()
        ) {

            item {
                Text(
                    text = "Download History",
                    style = TextStyle(
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black,
                        textAlign = TextAlign.Center,
                        letterSpacing = 1.sp,
                        lineHeight = 30.sp,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 20.dp)
                )
            }

            items(historyData) { item ->

                DownloadCards(item)

            }
        }

        FloatingActionButton(
            onClick = {
                navController.navigate("download_screen")
            },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = "Add"
            )
        }

        FloatingActionButton(
            onClick = {
                println("FAB clicked")
            },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(bottom = 90.dp, end = 20.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Download,
                contentDescription = "Add"
            )
        }
    }
}
