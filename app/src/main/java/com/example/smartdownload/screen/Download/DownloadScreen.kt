package com.example.smartdownload.screen.Download

import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.smartdownload.repository.DownloadRepository
import com.example.smartdownload.viewmodel.FileDownloader
import kotlinx.coroutines.launch
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.core.app.ActivityCompat
import com.example.smartdownload.DownloadService
import com.example.smartdownload.MainActivity
import java.util.jar.Manifest

@Composable
fun DownloadScreen(navController: NavHostController) {

    var url = remember { mutableStateOf("") }
    var downloadPercentage = remember { mutableStateOf(0.01f) }

    val context = LocalContext.current

    val scope = rememberCoroutineScope()

    val keyboardController = LocalSoftwareKeyboardController.current

    Column() {
        Text(
            text = "Download Screen", style = TextStyle(
                fontSize = 24.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center
            ), modifier = Modifier
                .fillMaxWidth()
                .padding(top = 20.dp)
        )

        Spacer(modifier = Modifier.padding(top = 40.dp))

        OutlinedTextField(
            value = url.value,
            onValueChange = {
                url.value = it
            },
            label = {
                Text(text = "Url")
            },
            placeholder = {
                Text("Enter your name")
            },
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            shape = RoundedCornerShape(15.dp)
        )

        Spacer(modifier = Modifier.padding(top = 30.dp))

//        Button(
//            onClick = {
//
//                scope.launch {
//
//
//                    try {
//
//                        keyboardController?.hide()
//
//                        val downloader = DownloadRepository(context)
//
//
//                        downloader.downloadFile(url.value) { download, total ->
//
//                            val progress = if (total > 0) {
//                                download.toFloat() / total.toFloat()
//                            } else {
//                                0f
//                            }
//
////                            Log.d("Progress", "${(progress * 100).toInt()}%")
//                            downloadPercentage.value = progress
//
////                            Toast.makeText(
////                                context, "Progress: $download", Toast.LENGTH_SHORT
////                            ).show()
//                        }
//
//                        Toast.makeText(
//                            context, "Download Started", Toast.LENGTH_SHORT
//                        ).show()
//
//                        url.value = "";
//
//                    } catch (e: Exception) {
//
//                        Toast.makeText(
//                            context, "Download failed: ${e.message}", Toast.LENGTH_LONG
//                        ).show()
//
//                        Log.e("Error", e.message.toString())
//
//                    }
//                }
//            },
//            modifier = Modifier
//                .align(Alignment.CenterHorizontally)
//                .fillMaxWidth()
//                .padding(horizontal = 16.dp)
//                .height(50.dp),
//        ) {
//            Text("Submit")
//        }


        Button(
            onClick = {

                keyboardController?.hide()

                ActivityCompat.requestPermissions(
                    context as MainActivity,
                    arrayOf(android.Manifest.permission.FOREGROUND_SERVICE),
                    0
                )

                if (url.value.isNotBlank()) {

                    try {
                        DownloadService.start(
                            context = context,
                            url = url.value
                        )

                        Toast.makeText(
                            context,
                            "Download Started",
                            Toast.LENGTH_SHORT
                        ).show()

                        url.value = ""

                    } catch (e: Exception) {

                        Toast.makeText(
                            context,
                            "Download failed: ${e.message}",
                            Toast.LENGTH_LONG
                        ).show()

                        Log.e("DownloadError", e.message.toString())
                    }
                }
            },
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .height(50.dp)
        ) {
            Text("Submit")
        }


        Spacer(modifier = Modifier.padding(top = 30.dp))


        if (downloadPercentage.value != 1f && downloadPercentage.value > 0.01f)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                ),
                elevation = CardDefaults.cardElevation(3.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "MyVideo.mp4", fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = (downloadPercentage.value * 100).toString() + "%",
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    LinearProgressIndicator(
                        progress = { downloadPercentage.value },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(10.dp))
                    )
                }
            }

    }

}