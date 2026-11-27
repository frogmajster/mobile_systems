package com.example.mobile_project.ui.student

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.mobile_project.ui.admin.ButtonStyle
import com.example.mobile_project.viewmodel.AttendanceViewModel


@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun ScanStudentAttendance(viewModel: AttendanceViewModel) {
    var studentName by remember { mutableStateOf("") }
    var enteredPIN by remember { mutableStateOf("") }
    var statusMessage by remember {mutableStateOf("")}

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)){
        Text(text = "Podaj dane")
        OutlinedTextField(
            value = studentName,
            onValueChange = {studentName = it},
            label = {Text("Imię i nazwisko")},
            modifier =  Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = enteredPIN,
            onValueChange = {enteredPIN = it},
            label = { Text("Podaj PIN")},
            modifier = Modifier.fillMaxWidth()
        )

        ButtonStyle(
            text = "Potwierdź obecność",
            onClick = {
                if (studentName.isBlank()){
                    statusMessage = "Podaj imię i nazwsiko"
                } else {
                    val success = viewModel.registerAttendance(enteredPIN,studentName)
                    if (success){
                        statusMessage = "Obecność zapisana"
                        studentName = ""
                        enteredPIN = ""
                    } else {
                        statusMessage = "PIN jest nieprawidłowy"
                    }
                }
            }, modifier = Modifier.fillMaxWidth().height(100.dp).padding(16.dp)
        )
        if (statusMessage.isNotEmpty()){
            Text( text = statusMessage, modifier = Modifier.padding(16.dp))
        }
    }
}
