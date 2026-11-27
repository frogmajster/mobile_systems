package com.example.mobile_project.ui.admin

import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.view.LayoutInflater
import android.widget.TextView
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.example.mobile_project.R
import com.example.mobile_project.viewmodel.AttendanceViewModel
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun AdminAttendanceScreen(viewModel: AttendanceViewModel){
    val currentPIN by viewModel.currentPIN.collectAsState()
    val attendees by viewModel.attendees.collectAsState()
    var csvOutput by remember { mutableStateOf("") }
    val context = LocalContext.current
    val formatter = DateTimeFormatter.ofPattern("HH:mm, dd-MM-yyyy")

    val saveCsv = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.openOutputStream(uri)?.use { outputStream ->
                    outputStream.write("\uFEFF".toByteArray(Charsets.UTF_8))
                    outputStream.write(csvOutput.toByteArray(Charsets.UTF_8))
                }
                Toast.makeText(context, "Zapisano csv", Toast.LENGTH_SHORT).show()

            } catch (e: Exception) {
                Toast.makeText(context, "Bład zapisu", Toast.LENGTH_SHORT).show()
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)){
        Text(text = "Panel zarządu")
        Spacer(modifier = Modifier.height(16.dp))

        //przycisk generowanie pinu
        ButtonStyle(
            text = "Generuj PIN",
            onClick = {viewModel.generatePIN()}, modifier = Modifier.fillMaxWidth().height(80.dp))

        Spacer(modifier = Modifier.height(20.dp))

        //wyswietl aktualny pin
        if (currentPIN.isNotEmpty()){
            Text(text = "Aktualny PIN: $currentPIN")
        }

        Spacer(modifier = Modifier.height(20.dp))
        //generowanie listy obecnosci

        ButtonStyle(
            text = "Generuj listę obecności",
            onClick = {
                val header = "Imię i nazwisko; Godzina\n"
                val body = attendees.joinToString("\n"){ "${it.studentName}; ${it.currentTime.format(formatter)} " }
                csvOutput = header + body
                val dataPlik = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd-MM-yyyy"))
                saveCsv.launch("DNS_obecnosc_$dataPlik.csv")
            },
            modifier = Modifier.fillMaxWidth().height(80.dp),
            enabled = attendees.isNotEmpty()
        )
        Spacer(modifier = Modifier.height(20.dp))
        if(csvOutput.isNotEmpty()){
            Text(text = csvOutput)
            }
    }
}

@Composable
fun ButtonStyle(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    val context = LocalContext.current
    val cardColor = remember {
        val drawable =
            ContextCompat.getDrawable(context, R.drawable.rounded_background) as? GradientDrawable
        drawable?.color?.defaultColor?.let { Color(it) } ?: Color.Unspecified
    }

    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = cardColor,
            contentColor = Color.White
        )

    ) {
        Text(text = text, fontSize = 18.sp, fontWeight = FontWeight.Bold)
    }
}