package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.viewmodel.PgtpqViewModel
import com.example.ui.viewmodel.UserRole
import kotlinx.coroutines.flow.collectLatest
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    viewModel: PgtpqViewModel,
    onNavigateToMain: () -> Unit
) {
    val context = LocalContext.current
    val lecturersList by viewModel.lecturers.collectAsState()
    var selectedTab by remember { mutableStateOf(0) } // 0: Akademik (Mhs/Dosen), 1: Publik (Alumni/Tamu), 2: Admin
    
    // Admin Login Fields
    var adminPassword by remember { mutableStateOf("Assalamualaikum") }
    var passwordVisible by remember { mutableStateOf(false) }
    var adminPasswordError by remember { mutableStateOf(false) }
    
    // Mahasiswa Fields
    var mhsNim by remember { mutableStateOf("20241001") } // Pre-filled example NIM
    
    // Dosen Fields
    var dosenName by remember { mutableStateOf("Ust. H. Abdul Hamid, Lc") }
    var isLecturer by remember { mutableStateOf(false) } // Toggle inside academic tab
    
    // Guest Fields
    var isAlumni by remember { mutableStateOf(false) } // Toggle inside alumni/tamu tab
    
    val snackbarHostState = remember { SnackbarHostState() }
    
    LaunchedEffect(key1 = true) {
        viewModel.statusMessage.collectLatest { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }
    
    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.background,
                            MaterialTheme.colorScheme.surface.copy(alpha = 0.6f)
                        )
                    )
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Top
            ) {
                Spacer(modifier = Modifier.height(20.dp))
                
                // Display Official PGTPQ Logo Image uploaded by user
                Image(
                    painter = painterResource(id = R.drawable.ic_logo_pgtpq),
                    contentDescription = "Logo PGTPQ",
                    modifier = Modifier.size(120.dp)
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Text(
                    text = "PGTPQ LANGITAN",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        letterSpacing = 1.5.sp
                    ),
                    textAlign = TextAlign.Center
                )
                
                Text(
                    text = "Pendidikan Guru Taman Pendidikan Al-Qur'an",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.tertiary
                    ),
                    textAlign = TextAlign.Center
                )
                
                Spacer(modifier = Modifier.height(32.dp))
                
                // Segmented Tab Selector for 3 Portals
                SingleSelectionPortalTabs(
                    selectedIndex = selectedTab,
                    onTabSelected = { selectedTab = it }
                )
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // Selected Portal Card Container
                ElevatedCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(12.dp, RoundedCornerShape(16.dp))
                        .clip(RoundedCornerShape(16.dp))
                        .testTag("login_card_container"),
                    colors = CardDefaults.elevatedCardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        when (selectedTab) {
                            0 -> { // --- PORTAL AKADEMIK (MAHASISWA & DOSEN) ---
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(MaterialTheme.colorScheme.background)
                                        .padding(4.dp)
                                ) {
                                    // Sub tab toggle: Mahasiswa / Dosen
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(if (!isLecturer) MaterialTheme.colorScheme.primary else Color.Transparent)
                                            .clickable { isLecturer = false }
                                            .padding(8.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            "Mahasiswa",
                                            fontWeight = FontWeight.Bold,
                                            color = if (!isLecturer) Color.White else MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(if (isLecturer) MaterialTheme.colorScheme.primary else Color.Transparent)
                                            .clickable { isLecturer = true }
                                            .padding(8.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            "Dosen / Pengajar",
                                            fontWeight = FontWeight.Bold,
                                            color = if (isLecturer) Color.White else MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                                
                                Spacer(modifier = Modifier.height(20.dp))
                                
                                if (!isLecturer) { // Mahasiswa View
                                    Text(
                                        text = "Portal Mahasiswa",
                                        style = MaterialTheme.typography.titleLarge.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        ),
                                        modifier = Modifier.fillMaxWidth(),
                                        textAlign = TextAlign.Center
                                    )
                                    Text(
                                        text = "Lihat kartu mahasiswa digital, cek nilai semester, dan rekap kehadiran harian Anda.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                                        modifier = Modifier.padding(top = 4.dp, bottom = 16.dp).fillMaxWidth(),
                                        textAlign = TextAlign.Center
                                    )
                                    
                                    OutlinedTextField(
                                        value = mhsNim,
                                        onValueChange = { mhsNim = it },
                                        label = { Text("Nomor Induk Mahasiswa (NIM)") },
                                        leadingIcon = { Icon(Icons.Default.School, contentDescription = "NIM") },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        singleLine = true,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("student_nim_input")
                                    )
                                    
                                    Spacer(modifier = Modifier.height(12.dp))
                                    
                                    // Info box for sample NIMs
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(MaterialTheme.colorScheme.tertiary.copy(alpha = 0.15f))
                                            .padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            Icons.Default.Info,
                                            contentDescription = "Tips",
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            "NIM Terdaftar: 20241001, 20241002, 20241003, 20241004",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                    
                                    Spacer(modifier = Modifier.height(20.dp))
                                    
                                    Button(
                                        onClick = {
                                            viewModel.selectRole(UserRole.MAHASISWA, studentNim = mhsNim)
                                            onNavigateToMain()
                                        },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(50.dp)
                                            .testTag("student_login_button"),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Text("Masuk Portal Mahasiswa", fontWeight = FontWeight.Bold)
                                    }
                                } else { // Dosen View
                                    Text(
                                        text = "Portal Dosen / Ustadz",
                                        style = MaterialTheme.typography.titleLarge.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        ),
                                        modifier = Modifier.fillMaxWidth(),
                                        textAlign = TextAlign.Center
                                    )
                                    Text(
                                        text = "Input nilai makhraj, tajwid, adab, ghorib serta presensi perkuliahan praktis.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                                        modifier = Modifier.padding(top = 4.dp, bottom = 16.dp).fillMaxWidth(),
                                        textAlign = TextAlign.Center
                                    )
                                    
                                    var dosenDropdownExpanded by remember { mutableStateOf(false) }
                                    Box(modifier = Modifier.fillMaxWidth()) {
                                        OutlinedTextField(
                                            value = dosenName,
                                            onValueChange = { dosenName = it },
                                            label = { Text("Pilih Nama Pengajar / Ustadz") },
                                            leadingIcon = { Icon(Icons.Default.Person, contentDescription = "Lecturer") },
                                            trailingIcon = {
                                                IconButton(onClick = { dosenDropdownExpanded = true }) {
                                                    Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                                                }
                                            },
                                            readOnly = true,
                                            singleLine = true,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable { dosenDropdownExpanded = true }
                                                .testTag("lecturer_name_input")
                                        )
                                        DropdownMenu(
                                            expanded = dosenDropdownExpanded,
                                            onDismissRequest = { dosenDropdownExpanded = false },
                                            modifier = Modifier.fillMaxWidth().heightIn(max = 240.dp)
                                        ) {
                                            if (lecturersList.isEmpty()) {
                                                listOf(
                                                    "Ust. H. Abdul Hamid, Lc",
                                                    "Ustd. Hj. Shofiah, S.Ag",
                                                    "Ust. M. Ilyas, M.Pd"
                                                ).forEach { name ->
                                                    DropdownMenuItem(
                                                        text = { Text(name) },
                                                        onClick = {
                                                            dosenName = name
                                                            dosenDropdownExpanded = false
                                                        }
                                                    )
                                                }
                                            } else {
                                                lecturersList.forEach { lecturer ->
                                                    DropdownMenuItem(
                                                        text = { Text(lecturer.name) },
                                                        onClick = {
                                                            dosenName = lecturer.name
                                                            dosenDropdownExpanded = false
                                                        }
                                                    )
                                                }
                                            }
                                        }
                                    }
                                    
                                    Spacer(modifier = Modifier.height(24.dp))
                                    
                                    Button(
                                        onClick = {
                                            viewModel.selectRole(UserRole.DOSEN, lecturerName = dosenName)
                                            onNavigateToMain()
                                        },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(50.dp)
                                            .testTag("lecturer_login_button"),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Text("Masuk Portal Dosen", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                            
                            1 -> { // --- PORTAL ALUMNI & TAMU (PUBLIK) ---
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(MaterialTheme.colorScheme.background)
                                        .padding(4.dp)
                                ) {
                                    // Sub tab toggle: Alumni / Tamu
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(if (!isAlumni) MaterialTheme.colorScheme.primary else Color.Transparent)
                                            .clickable { isAlumni = false }
                                            .padding(8.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            "Tamu / Publik",
                                            fontWeight = FontWeight.Bold,
                                            color = if (!isAlumni) Color.White else MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(if (isAlumni) MaterialTheme.colorScheme.primary else Color.Transparent)
                                            .clickable { isAlumni = true }
                                            .padding(8.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            "Alumni",
                                            fontWeight = FontWeight.Bold,
                                            color = if (isAlumni) Color.White else MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                                
                                Spacer(modifier = Modifier.height(20.dp))
                                
                                if (!isAlumni) { // Tamu View
                                    Text(
                                        text = "Informasi Institusi (Tamu)",
                                        style = MaterialTheme.typography.titleLarge.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        ),
                                        modifier = Modifier.fillMaxWidth(),
                                        textAlign = TextAlign.Center
                                    )
                                    Text(
                                        text = "Pelajari kurikulum bersanad, program pengajaran Al-Qur'an (Qiraati), syarat pendaftaran, dan fasilitas PGTPQ.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                                        modifier = Modifier.padding(top = 4.dp, bottom = 16.dp).fillMaxWidth(),
                                        textAlign = TextAlign.Center
                                    )
                                    
                                    Button(
                                        onClick = {
                                            viewModel.selectRole(UserRole.TAMU)
                                            onNavigateToMain()
                                        },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(50.dp)
                                            .testTag("guest_portal_button"),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Icon(Icons.Default.Explore, contentDescription = "Explore")
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Jelajahi Profil PGTPQ", fontWeight = FontWeight.Bold)
                                    }
                                } else { // Alumni View
                                    Text(
                                        text = "Portal Temu Alumni",
                                        style = MaterialTheme.typography.titleLarge.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        ),
                                        modifier = Modifier.fillMaxWidth(),
                                        textAlign = TextAlign.Center
                                    )
                                    Text(
                                        text = "Kumpulan alumni guru Al-Qur'an berprestasi, sumbangkan data kiprah guru, testimoni, dan masukan akademik.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                                        modifier = Modifier.padding(top = 4.dp, bottom = 16.dp).fillMaxWidth(),
                                        textAlign = TextAlign.Center
                                    )
                                    
                                    Button(
                                        onClick = {
                                            viewModel.selectRole(UserRole.ALUMNI)
                                            onNavigateToMain()
                                        },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(50.dp)
                                            .testTag("alumni_portal_button"),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Icon(Icons.Default.Group, contentDescription = "Alumni")
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Masuk Portal Alumni", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                            
                            2 -> { // --- PORTAL ADMIN ---
                                Text(
                                    text = "Portal Administrasi",
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    ),
                                    modifier = Modifier.fillMaxWidth(),
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = "Kelola database mahasiswa, rekap nilai, absensi dan sinkronisasi ke Google Sheets.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                                    modifier = Modifier.padding(top = 4.dp, bottom = 16.dp).fillMaxWidth(),
                                    textAlign = TextAlign.Center
                                )
                                
                                OutlinedTextField(
                                    value = adminPassword,
                                    onValueChange = { 
                                        adminPassword = it
                                        adminPasswordError = false
                                    },
                                    label = { Text("Password Admin") },
                                    isError = adminPasswordError,
                                    leadingIcon = { Icon(Icons.Default.Lock, contentDescription = "Lock") },
                                    trailingIcon = {
                                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                            Icon(
                                                imageVector = if (passwordVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                                                contentDescription = "Toggle password visibility"
                                            )
                                        }
                                    },
                                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                                    singleLine = true,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("admin_password_input")
                                )
                                
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = if (adminPasswordError) "*Password salah! Masukkan \"Assalamualaikum\"" else "*Password default admin: Assalamualaikum",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (adminPasswordError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.tertiary,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                
                                Spacer(modifier = Modifier.height(24.dp))
                                
                                Button(
                                    onClick = {
                                        if (adminPassword.trim().equals("Assalamualaikum", ignoreCase = true)) {
                                            adminPasswordError = false
                                            viewModel.selectRole(UserRole.ADMIN)
                                            onNavigateToMain()
                                        } else {
                                            adminPasswordError = true
                                            Toast.makeText(context, "Password admin salah! Silakan gunakan \"Assalamualaikum\"", Toast.LENGTH_SHORT).show()
                                        }
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp)
                                        .testTag("admin_login_button"),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.primary
                                    )
                                ) {
                                    Icon(Icons.Default.Login, contentDescription = "Login")
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Masuk Sebagai Admin", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Link Masuk sebagai Admin / Kembali
                if (selectedTab != 2) {
                    TextButton(
                        onClick = { selectedTab = 2 },
                        modifier = Modifier.testTag("masuk_sebagai_admin_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.AdminPanelSettings,
                            contentDescription = "Admin",
                            tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.55f),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "(masuk sebagai admin)",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.65f)
                            )
                        )
                    }
                } else {
                    TextButton(
                        onClick = { selectedTab = 0 },
                        modifier = Modifier.testTag("kembali_ke_portal_akademik_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Kembali",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Kembali ke Portal Akademik / Publik",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // Footer
                Text(
                    text = "© 2026 Pendidikan Guru TPQ (PGTPQ). All Rights Reserved.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
fun IslamicLogoBadge(modifier: Modifier = Modifier) {
    val starColor = MaterialTheme.colorScheme.tertiary
    val emeraldColor = MaterialTheme.colorScheme.primary
    val ringColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)
    
    // Draw an elegant 8-pointed star (Rub el Hizb) with glowing borders
    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height
        val cx = width / 2f
        val cy = height / 2f
        val radius = width * 0.42f
        
        // Draw Outer Decorative Ring
        drawCircle(
            color = ringColor,
            radius = radius + 4.dp.toPx(),
            center = Offset(cx, cy),
            style = Stroke(width = 1.dp.toPx())
        )
        
        // Draw primary 8-pointed Islamic Star (Rub el Hizb)
        val pathSquare1 = Path().apply {
            val sizeSq = radius * 0.95f
            moveTo(cx - sizeSq, cy - sizeSq)
            lineTo(cx + sizeSq, cy - sizeSq)
            lineTo(cx + sizeSq, cy + sizeSq)
            lineTo(cx - sizeSq, cy + sizeSq)
            close()
        }
        
        // Draw the overlapping square rotated 45 degrees
        val pathSquare2 = Path().apply {
            val sizeSq = radius * 0.95f
            val rad45 = 45f * PI / 180f
            
            // Corner 1
            val x1 = cx + sizeSq * cos(rad45 - PI/2).toFloat()
            val y1 = cy + sizeSq * sin(rad45 - PI/2).toFloat()
            moveTo(x1, y1)
            
            // Corner 2
            val x2 = cx + sizeSq * cos(rad45).toFloat()
            val y2 = cy + sizeSq * sin(rad45).toFloat()
            lineTo(x2, y2)
            
            // Corner 3
            val x3 = cx + sizeSq * cos(rad45 + PI/2).toFloat()
            val y3 = cy + sizeSq * sin(rad45 + PI/2).toFloat()
            lineTo(x3, y3)
            
            // Corner 4
            val x4 = cx + sizeSq * cos(rad45 + PI).toFloat()
            val y4 = cy + sizeSq * sin(rad45 + PI).toFloat()
            lineTo(x4, y4)
            close()
        }
        
        // Standard polygon calculation
        val points = 8
        val pathStar = Path()
        val outerRadius = radius * 0.9f
        val innerRadius = radius * 0.65f
        
        for (i in 0 until 2 * points) {
            val r = if (i % 2 == 0) outerRadius else innerRadius
            val angle = i * PI / points
            val x = cx + r * cos(angle).toFloat()
            val y = cy + r * sin(angle).toFloat()
            if (i == 0) {
                pathStar.moveTo(x, y)
            } else {
                pathStar.lineTo(x, y)
            }
        }
        pathStar.close()
        
        // Fill the Star with Emerald Gradient
        drawPath(
            path = pathStar,
            brush = Brush.radialGradient(
                colors = listOf(emeraldColor.copy(alpha = 0.9f), emeraldColor),
                center = Offset(cx, cy),
                radius = radius
            )
        )
        
        // Gold Borders
        drawPath(
            path = pathStar,
            color = starColor,
            style = Stroke(width = 2.5.dp.toPx())
        )
        
        // Inner Circle for Al-Qur'an placeholder
        drawCircle(
            color = starColor.copy(alpha = 0.2f),
            radius = radius * 0.5f,
            center = Offset(cx, cy)
        )
        drawCircle(
            color = starColor,
            radius = radius * 0.5f,
            center = Offset(cx, cy),
            style = Stroke(width = 1.dp.toPx())
        )
        
        // Draw abstract Holy Book Lines in gold
        val bookPath = Path().apply {
            // Book Left Page
            moveTo(cx - 14.dp.toPx(), cy + 2.dp.toPx())
            quadraticTo(cx - 8.dp.toPx(), cy - 6.dp.toPx(), cx - 2.dp.toPx(), cy - 2.dp.toPx())
            lineTo(cx - 2.dp.toPx(), cy + 6.dp.toPx())
            quadraticTo(cx - 8.dp.toPx(), cy + 2.dp.toPx(), cx - 14.dp.toPx(), cy + 10.dp.toPx())
            close()
            
            // Book Right Page
            moveTo(cx + 14.dp.toPx(), cy + 2.dp.toPx())
            quadraticTo(cx + 8.dp.toPx(), cy - 6.dp.toPx(), cx + 2.dp.toPx(), cy - 2.dp.toPx())
            lineTo(cx + 2.dp.toPx(), cy + 6.dp.toPx())
            quadraticTo(cx + 8.dp.toPx(), cy + 2.dp.toPx(), cx + 14.dp.toPx(), cy + 10.dp.toPx())
            close()
            
            // Stand (Rehal)
            moveTo(cx - 10.dp.toPx(), cy + 12.dp.toPx())
            lineTo(cx + 10.dp.toPx(), cy + 16.dp.toPx())
            moveTo(cx + 10.dp.toPx(), cy + 12.dp.toPx())
            lineTo(cx - 10.dp.toPx(), cy + 16.dp.toPx())
        }
        
        drawPath(
            path = bookPath,
            color = starColor,
            style = Stroke(width = 1.5.dp.toPx())
        )
    }
}

@Composable
fun SingleSelectionPortalTabs(
    selectedIndex: Int,
    onTabSelected: (Int) -> Unit
) {
    val items = listOf(
        Triple("Akademik", Icons.Default.School, "Mahasiswa & Dosen"),
        Triple("Publik", Icons.Default.Public, "Alumni & Tamu")
    )
    
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.5f))
            .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
            .padding(4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        items.forEachIndexed { index, item ->
            val isSelected = index == selectedIndex
            val bgTint by animateColorAsState(
                targetValue = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                label = "bg_color"
            )
            val contentColor by animateColorAsState(
                targetValue = if (isSelected) Color.White else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                label = "text_color"
            )
            
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(8.dp))
                    .background(bgTint)
                    .clickable { onTabSelected(index) }
                    .padding(vertical = 12.dp, horizontal = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = item.second,
                        contentDescription = item.third,
                        tint = contentColor,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = item.first,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        ),
                        color = contentColor,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}
