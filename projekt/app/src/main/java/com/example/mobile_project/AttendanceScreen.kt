package com.example.mobile_project
import android.graphics.drawable.GradientDrawable
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.mobile_project.ui.admin.AdminAttendanceScreen
import com.example.mobile_project.ui.admin.ButtonStyle
import com.example.mobile_project.ui.student.ScanStudentAttendance
import com.example.mobile_project.viewmodel.AttendanceViewModel

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun AttendanceScreen(attendanceViewModel: AttendanceViewModel) {
    //true jak admin false jak student
    var isAdmin by remember { mutableStateOf(true)}
    Column(modifier = Modifier.fillMaxSize()){
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(20.dp, Alignment.CenterHorizontally)){
            ButtonStyle(text = "Admin", onClick = { isAdmin = true},modifier = Modifier.width(120.dp))
            ButtonStyle(text = "Student",onClick = {isAdmin = false},modifier = Modifier.width(120.dp))
        }

        if(isAdmin){
            AdminAttendanceScreen(viewModel = attendanceViewModel)
        } else {
            ScanStudentAttendance(viewModel = attendanceViewModel)
        }



    }

}
