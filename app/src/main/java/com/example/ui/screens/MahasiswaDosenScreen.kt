package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.widget.Toast
import androidx.compose.ui.platform.LocalContext
import com.example.data.model.*
import com.example.ui.viewmodel.PgtpqViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MahasiswaDosenScreen(
    viewModel: PgtpqViewModel,
    onLogout: () -> Unit
) {
    val loggedInStudent by viewModel.loggedInStudent.collectAsState()
    val loggedInLecturerName by viewModel.loggedInLecturerName.collectAsState()
    
    val students by viewModel.students.collectAsState()
    val grades by viewModel.grades.collectAsState()
    val attendance by viewModel.attendance.collectAsState()
    val webAppUrl by viewModel.webAppUrl.collectAsState()
    
    // Check if Lecturer or Student
    val isLecturer = loggedInStudent == null
    
    var showAddGradeDialog by remember { mutableStateOf(false) }
    var showDosenNilaiDialog by remember { mutableStateOf(false) }
    var showAddAttendanceDialog by remember { mutableStateOf(false) }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (isLecturer) "Portal Dosen PGTPQ" else "Portal Mahasiswa PGTPQ",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onLogout) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = onLogout) {
                        Icon(Icons.Default.Logout, contentDescription = "Logout", tint = MaterialTheme.colorScheme.tertiary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White,
                    actionIconContentColor = Color.White
                )
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            if (isLecturer) {
                // --- DOSEN DASHBOARD ---
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(20.dp)
                ) {
                    // Welcome Banner
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                    ) {
                        Row(modifier = Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Person, contentDescription = "Lecturer Avatar", tint = Color.White, modifier = Modifier.size(28.dp))
                            }
                            Spacer(modifier = Modifier.width(16.dp))
                            Column {
                                Text("Ahlan wa Sahlan,", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                                Text(
                                    loggedInLecturerName.ifBlank { "Ust. H. Abdul Hamid, Lc" },
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text("Dosen Pembina Kajian Al-Qur'an", fontSize = 11.sp, color = MaterialTheme.colorScheme.tertiary, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(20.dp))
                    
                    Text("Kelola Perkuliahan & Penilaian", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    // Quick Action Buttons
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { showDosenNilaiDialog = true }
                                .testTag("lecturer_add_grade_btn"),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.15f))
                        ) {
                            Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Default.AddCard, contentDescription = "Nilai", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(32.dp))
                                Spacer(modifier = Modifier.height(8.dp))
                                Text("Input Nilai", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text("Berikan nilai ujian", style = MaterialTheme.typography.labelSmall, color = Color.Gray, textAlign = TextAlign.Center)
                            }
                        }
                        
                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { showAddAttendanceDialog = true }
                                .testTag("lecturer_add_attendance_btn"),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.15f))
                        ) {
                            Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Default.PostAdd, contentDescription = "Absen", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(32.dp))
                                Spacer(modifier = Modifier.height(8.dp))
                                Text("Catat Absen", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text("Ambil presensi kelas", style = MaterialTheme.typography.labelSmall, color = Color.Gray, textAlign = TextAlign.Center)
                            }
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    Text("Statistik Kelas Bimbingan", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.height(10.dp))
                    
                    // Summary counts cards
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Column {
                                    Text("Jumlah Siswa Aktif", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                                    Text("${students.size} Mahasiswa", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text("Presensi Hari Ini", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                                    Text("92.5% Hadir", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.tertiary)
                                }
                            }
                            
                            Spacer(modifier = Modifier.height(16.dp))
                            Divider(color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f))
                            Spacer(modifier = Modifier.height(12.dp))
                            
                            Text("Daftar Kelas:", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("• Kelas A (Reguler) - 24 Pertemuan Terjadwal", style = MaterialTheme.typography.bodySmall)
                            Text("• Kelas B (Karyawan) - Sesi Malam, Akhir Pekan", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    Text("Kehadiran Siswa Terakhir", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.height(10.dp))
                    
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(modifier = Modifier.padding(8.dp)) {
                            attendance.take(5).forEach { att ->
                                val s = students.find { it.nim == att.studentNim }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column {
                                        Text(s?.name ?: "Siswa NIM: ${att.studentNim}", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                        Text(att.sessionName, fontSize = 11.sp, color = Color.Gray)
                                    }
                                    
                                    val chipBg = if (att.status == "Hadir") Color(0xFFD1E7DD) else Color(0xFFFFF3CD)
                                    val chipFg = if (att.status == "Hadir") Color(0xFF0F5132) else Color(0xFF664D03)
                                    
                                    Box(modifier = Modifier.clip(RoundedCornerShape(4.dp)).background(chipBg).padding(horizontal = 8.dp, vertical = 4.dp)) {
                                        Text(att.status, color = chipFg, fontWeight = FontWeight.Bold, fontSize = 10.sp)
                                    }
                                }
                                Divider(color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.05f))
                            }
                        }
                    }
                }
            } else {
                // --- MAHASISWA PORTAL (INCLUDES STUDENT ID CARD, GRADES LIST & ATTENDANCE SUMMARY) ---
                val student = loggedInStudent!!
                val studentGrades = grades.filter { it.studentNim == student.nim }
                val studentAttendance = attendance.filter { it.studentNim == student.nim }
                
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(20.dp)
                ) {
                    // --- 1. DIGITAL STUDENT ID CARD ---
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(12.dp, RoundedCornerShape(16.dp))
                            .clip(RoundedCornerShape(16.dp))
                            .testTag("digital_student_id_card"),
                        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.tertiary)
                    ) {
                        Box(
                            modifier = Modifier
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(
                                            MaterialTheme.colorScheme.primary,
                                            MaterialTheme.colorScheme.secondary
                                        )
                                    )
                                )
                                .padding(24.dp)
                        ) {
                            Column {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            "KARTU MAHASISWA DIGITAL",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.tertiary,
                                            letterSpacing = 1.sp
                                        )
                                        Text(
                                            "PGTPQ LANGITAN",
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 16.sp,
                                            color = Color.White
                                        )
                                    }
                                    
                                    // Small custom logo rendering
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(CircleShape)
                                            .background(Color.White.copy(alpha = 0.2f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Default.School, contentDescription = "Logo", tint = MaterialTheme.colorScheme.tertiary, modifier = Modifier.size(20.dp))
                                    }
                                }
                                
                                Spacer(modifier = Modifier.height(24.dp))
                                
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    // Avatar Frame
                                    Box(
                                        modifier = Modifier
                                            .size(60.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(Color.White.copy(alpha = 0.15f))
                                            .border(1.dp, Color.White.copy(alpha = 0.5f), RoundedCornerShape(8.dp)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Default.Person, contentDescription = "Student Photo", tint = Color.White, modifier = Modifier.size(32.dp))
                                    }
                                    
                                    Spacer(modifier = Modifier.width(16.dp))
                                    
                                    Column {
                                        Text(
                                            student.name,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 18.sp,
                                            color = Color.White,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            "NIM: ${student.nim}",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.tertiary,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Text(
                                            student.classGroup,
                                            fontSize = 12.sp,
                                            color = Color.White.copy(alpha = 0.8f)
                                        )
                                    }
                                }
                                
                                Spacer(modifier = Modifier.height(20.dp))
                                
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text("STATUS", fontSize = 9.sp, color = Color.White.copy(alpha = 0.6f))
                                        Text(student.status, fontWeight = FontWeight.Bold, color = Color.Green, fontSize = 12.sp)
                                    }
                                    
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text("ANGKATAN", fontSize = 9.sp, color = Color.White.copy(alpha = 0.6f))
                                        Text(student.entryYear, fontWeight = FontWeight.Bold, color = Color.White, fontSize = 12.sp)
                                    }
                                    
                                    // Simulated barcode
                                    Row(
                                        modifier = Modifier
                                            .height(24.dp)
                                            .background(Color.White)
                                            .padding(horizontal = 8.dp, vertical = 2.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        for (i in 0..12) {
                                            val w = if (i % 3 == 0) 3.dp else if (i % 2 == 0) 1.dp else 2.dp
                                            Box(modifier = Modifier.width(w).fillMaxHeight().background(Color.Black))
                                            Spacer(modifier = Modifier.width(1.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    // --- 2. ACADEMIC GRADES SECTION ---
                    Text("Hasil Nilai & Transkrip Akademik", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                    Text("Lihat hasil evaluasi kompetensi makhraj dan nilai per-semester Anda.", style = MaterialTheme.typography.bodySmall)
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    SemesterGradeTableView(
                        students = students,
                        gradesList = grades,
                        initialNim = loggedInStudent?.nim ?: "25463",
                        isEditable = isLecturer,
                        onSaveGradesBulk = if (isLecturer) { newGrades ->
                            viewModel.saveGradesBulk(newGrades)
                        } else null,
                        webAppUrl = webAppUrl
                    )
                    
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    // --- 3. ATTENDANCE HISTORY SECTION (2 SLET: Presensi Kehadiran & Riwayat) ---
                    var mhsAttendanceSubTab by remember { mutableStateOf(0) }
                    var mhsSelectedSession by remember { mutableStateOf("Pekan Ke-1 (Hari Minggu - Kajian Tajwid & Gharib)") }
                    var mhsSelectedStatus by remember { mutableStateOf("Hadir") }
                    var mhsNotesText by remember { mutableStateOf("") }
                    var mhsPinText by remember { mutableStateOf("") }
                    var mhsIsSubmitted by remember { mutableStateOf(false) }

                    val mhsContext = LocalContext.current
                    val mhsTodayFormatted = remember {
                        try {
                            java.text.SimpleDateFormat("EEEE, dd MMMM yyyy", java.util.Locale("id", "ID")).format(java.util.Date())
                        } catch (e: Exception) {
                            "Hari Ini"
                        }
                    }
                    val mhsTodayDateOnly = remember {
                        try {
                            java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(java.util.Date())
                        } catch (e: Exception) {
                            "2026-08-04"
                        }
                    }

                    val totalHadir = studentAttendance.count { it.status == "Hadir" }
                    val totalIzin = studentAttendance.count { it.status == "Izin" || it.status == "Sakit" }
                    val totalClass = studentAttendance.size
                    val percent = if (totalClass > 0) (totalHadir.toFloat() / totalClass * 100).toInt() else 100
                    val mhsTodayRecorded = studentAttendance.firstOrNull { it.date == mhsTodayDateOnly || (it.sessionName == mhsSelectedSession && it.date == mhsTodayDateOnly) }

                    Text("Absensi Mahasiswa", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                    Text("Presensi mingguan (setiap hari Minggu) & rekapitulasi riwayat perkuliahan PGTPQ.", style = MaterialTheme.typography.bodySmall)

                    Spacer(modifier = Modifier.height(8.dp))

                    TabRow(
                        selectedTabIndex = mhsAttendanceSubTab,
                        containerColor = Color.Transparent,
                        contentColor = MaterialTheme.colorScheme.primary,
                        divider = { HorizontalDivider(color = Color.LightGray.copy(alpha = 0.3f)) }
                    ) {
                        Tab(
                            selected = mhsAttendanceSubTab == 0,
                            onClick = { mhsAttendanceSubTab = 0 },
                            text = {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(imageVector = Icons.Default.TouchApp, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Text("Presensi Kehadiran", fontWeight = FontWeight.Bold)
                                }
                            }
                        )
                        Tab(
                            selected = mhsAttendanceSubTab == 1,
                            onClick = { mhsAttendanceSubTab = 1 },
                            text = {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(imageVector = Icons.Default.History, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Text("Riwayat", fontWeight = FontWeight.Bold)
                                }
                            }
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    when (mhsAttendanceSubTab) {
                        0 -> {
                            // === SLET 1: PRESENSI KEHADIRAN ===
                            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF8E1)),
                                    border = BorderStroke(1.dp, Color(0xFFFFB300))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Event,
                                            contentDescription = "Jadwal Minggu",
                                            tint = Color(0xFFE65100),
                                            modifier = Modifier.size(26.dp)
                                        )
                                        Column {
                                            Text(
                                                "Jadwal Perkuliahan: Rutin Setiap Hari Minggu",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.sp,
                                                color = Color(0xFFE65100)
                                            )
                                            Text(
                                                "Presensi dilakukan 1 kali setiap pekan pada hari Minggu perkuliahan.",
                                                fontSize = 11.sp,
                                                color = Color(0xFFBF360C)
                                            )
                                        }
                                    }
                                }

                                if (mhsTodayRecorded != null || mhsIsSubmitted) {
                                    Card(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(14.dp),
                                        colors = CardDefaults.cardColors(containerColor = Color(0xFFD1E7DD))
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(16.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Icon(imageVector = Icons.Default.CheckCircle, contentDescription = "Success", tint = Color(0xFF0F5132), modifier = Modifier.size(40.dp))
                                            Text("Presensi Hari Ini Berhasil Terekam!", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color(0xFF0F5132))
                                            Text("Status: ${mhsTodayRecorded?.status ?: mhsSelectedStatus} • ${mhsTodayRecorded?.sessionName ?: mhsSelectedSession}", fontSize = 12.sp, color = Color(0xFF146C43))
                                            Button(
                                                onClick = { mhsAttendanceSubTab = 1 },
                                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0F5132)),
                                                shape = RoundedCornerShape(8.dp)
                                            ) {
                                                Text("Lihat Riwayat Presensi", fontSize = 12.sp)
                                            }
                                        }
                                    }
                                }

                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = CardDefaults.cardColors(containerColor = Color.White),
                                    border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.4f))
                                ) {
                                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                        Text("Form Presensi Perkuliahan Mandiri (Hari Minggu)", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MaterialTheme.colorScheme.primary)

                                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Text("Pilih Pekan / Sesi Perkuliahan Minggu:", fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                                            listOf(
                                                "Pekan Ke-1 (Hari Minggu - Kajian Tajwid & Gharib)",
                                                "Pekan Ke-2 (Hari Minggu - Setoran Hafalan & Mabin)",
                                                "Pekan Ke-3 (Hari Minggu - Praktikum Qira'ah & Makhraj)",
                                                "Pekan Ke-4 (Hari Minggu - Kuliah Umum & Evaluasi)"
                                            ).forEach { opt ->
                                                Card(
                                                    modifier = Modifier.fillMaxWidth().clickable { mhsSelectedSession = opt },
                                                    shape = RoundedCornerShape(8.dp),
                                                    colors = CardDefaults.cardColors(containerColor = if (mhsSelectedSession == opt) MaterialTheme.colorScheme.primaryContainer else Color(0xFFF8FAFC)),
                                                    border = BorderStroke(1.dp, if (mhsSelectedSession == opt) MaterialTheme.colorScheme.primary else Color.LightGray.copy(alpha = 0.5f))
                                                ) {
                                                    Row(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                                                        RadioButton(selected = (mhsSelectedSession == opt), onClick = { mhsSelectedSession = opt })
                                                        Text(opt, fontSize = 12.sp, fontWeight = if (mhsSelectedSession == opt) FontWeight.Bold else FontWeight.Normal)
                                                    }
                                                }
                                            }
                                        }

                                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Text("Status Kehadiran:", fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                listOf("Hadir", "Izin", "Sakit").forEach { st ->
                                                    val isSel = mhsSelectedStatus == st
                                                    val (cBg, cFg) = when (st) {
                                                        "Hadir" -> Color(0xFFD1E7DD) to Color(0xFF0F5132)
                                                        "Izin" -> Color(0xFFFFF3CD) to Color(0xFF664D03)
                                                        else -> Color(0xFFCFE2FF) to Color(0xFF084298)
                                                    }
                                                    Card(
                                                        modifier = Modifier.weight(1f).clickable { mhsSelectedStatus = st },
                                                        shape = RoundedCornerShape(8.dp),
                                                        colors = CardDefaults.cardColors(containerColor = if (isSel) cBg else Color(0xFFF1F5F9)),
                                                        border = BorderStroke(if (isSel) 2.dp else 1.dp, if (isSel) cFg else Color.Transparent)
                                                    ) {
                                                        Box(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
                                                            Text(st, fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium, color = if (isSel) cFg else Color.DarkGray, fontSize = 12.sp)
                                                        }
                                                    }
                                                }
                                            }
                                        }

                                        Button(
                                            onClick = {
                                                val studentToSave = loggedInStudent ?: students.firstOrNull()
                                                if (studentToSave != null) {
                                                    viewModel.saveAttendance(
                                                        Attendance(
                                                            studentNim = studentToSave.nim,
                                                            date = mhsTodayDateOnly,
                                                            status = mhsSelectedStatus,
                                                            sessionName = mhsSelectedSession
                                                        )
                                                    )
                                                    mhsIsSubmitted = true
                                                    Toast.makeText(mhsContext, "Presensi $mhsSelectedStatus berhasil dikirim!", Toast.LENGTH_SHORT).show()
                                                }
                                            },
                                            modifier = Modifier.fillMaxWidth().height(44.dp),
                                            shape = RoundedCornerShape(10.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                                        ) {
                                            Icon(Icons.Default.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Kirim Presensi Kehadiran", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                        }
                                    }
                                }
                            }
                        }
                        1 -> {
                            // === SLET 2: RIWAYAT ===
                            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                                ) {
                                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier.size(60.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                Text("$percent%", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 15.sp)
                                                Text("Rasio", fontSize = 8.sp, color = Color.White.copy(alpha = 0.8f))
                                            }
                                        }
                                        Spacer(modifier = Modifier.width(16.dp))
                                        Column {
                                            Text("Ringkasan Presensi:", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MaterialTheme.colorScheme.primary)
                                            Text("• Hadir: $totalHadir Pertemuan", style = MaterialTheme.typography.bodySmall)
                                            Text("• Sakit / Izin: $totalIzin Pertemuan", style = MaterialTheme.typography.bodySmall)
                                            Text("• Total Sesi Tercatat: $totalClass Kali", style = MaterialTheme.typography.bodySmall)
                                        }
                                    }
                                }

                                if (studentAttendance.isEmpty()) {
                                    Text("Belum ada data absensi terekam.", style = MaterialTheme.typography.bodySmall, color = Color.Gray, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(16.dp))
                                } else {
                                    Card(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Column(modifier = Modifier.padding(8.dp)) {
                                            studentAttendance.forEach { att ->
                                                Row(
                                                    modifier = Modifier.fillMaxWidth().padding(10.dp),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Column {
                                                        Text(att.sessionName, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                                        Text(att.date, fontSize = 11.sp, color = Color.Gray)
                                                    }
                                                    val cBg = if (att.status == "Hadir") Color(0xFFD1E7DD) else Color(0xFFFFF3CD)
                                                    val cFg = if (att.status == "Hadir") Color(0xFF0F5132) else Color(0xFF664D03)
                                                    Box(modifier = Modifier.clip(RoundedCornerShape(4.dp)).background(cBg).padding(horizontal = 8.dp, vertical = 4.dp)) {
                                                        Text(att.status, color = cFg, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                                    }
                                                }
                                                HorizontalDivider(color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.05f))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        
        // Popup Dialogs if Dosen
        if (showDosenNilaiDialog) {
            val context = LocalContext.current
            AlertDialog(
                onDismissRequest = { showDosenNilaiDialog = false },
                shape = RoundedCornerShape(20.dp),
                containerColor = Color.White,
                title = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Default.Assignment, contentDescription = null, tint = Color(0xFF04AA6D))
                            Column {
                                Text("Kelola & Input Nilai Mahasiswa", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                Text("Model Tabel Nilai Per-Semester", fontSize = 11.sp, color = Color.Gray)
                            }
                        }
                        IconButton(onClick = { showDosenNilaiDialog = false }, modifier = Modifier.size(28.dp)) {
                            Icon(Icons.Default.Close, contentDescription = "Tutup", tint = Color.Gray)
                        }
                    }
                },
                text = {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                showAddGradeDialog = true
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Form Input Nilai Kustom", fontSize = 12.sp)
                        }

                        SemesterGradeTableView(
                            students = students,
                            gradesList = grades,
                            initialNim = "25463",
                            isEditable = true,
                            onSaveGradesBulk = { newGrades ->
                                viewModel.saveGradesBulk(newGrades)
                                Toast.makeText(context, "Nilai berhasil disimpan!", Toast.LENGTH_SHORT).show()
                                showDosenNilaiDialog = false
                            },
                            webAppUrl = webAppUrl
                        )
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showDosenNilaiDialog = false }) {
                        Text("Tutup", fontWeight = FontWeight.Bold)
                    }
                }
            )
        }

        if (showAddGradeDialog) {
            AddGradeDialog(
                students = students,
                onDismiss = { showAddGradeDialog = false },
                onSave = { grade ->
                    viewModel.saveGrade(grade)
                    showAddGradeDialog = false
                },
                onSaveMultiple = { grades ->
                    viewModel.saveGradesBulk(grades)
                    showAddGradeDialog = false
                }
            )
        }
        
        if (showAddAttendanceDialog) {
            AddAttendanceDialog(
                students = students,
                onDismiss = { showAddAttendanceDialog = false },
                onSave = { attendanceItem ->
                    viewModel.saveAttendance(attendanceItem)
                    showAddAttendanceDialog = false
                }
            )
        }
    }
}
