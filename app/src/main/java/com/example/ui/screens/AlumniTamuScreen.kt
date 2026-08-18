package com.example.ui.screens

import java.util.Calendar
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.Date
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.ui.text.TextStyle
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.horizontalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.border
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Alumni
import com.example.data.model.Student
import com.example.data.model.Grade
import com.example.data.model.Attendance
import com.example.data.model.AcademicSchedule
import com.example.data.model.Lecturer
import com.example.data.model.NewsItem
import com.example.data.model.BannerItem
import com.example.data.model.CurriculumItem
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.style.TextOverflow
import com.example.ui.viewmodel.PgtpqViewModel
import com.example.ui.viewmodel.UserRole
import com.example.ui.viewmodel.SyncState
import androidx.compose.ui.platform.LocalContext
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import coil.compose.AsyncImage
import coil.request.ImageRequest
import androidx.compose.ui.layout.ContentScale
import androidx.compose.foundation.Image
import androidx.compose.ui.graphics.asImageBitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.path

data class CommunityPost(
    val id: String,
    val authorName: String,
    val authorRole: String,
    val authorAvatarText: String,
    val avatarBgColor: Color,
    val content: String,
    val timestamp: String,
    val likesCount: Int,
    val isLiked: Boolean,
    val comments: List<CommunityComment> = emptyList(),
    val attachedImage: String? = null
)

data class CommunityComment(
    val id: String,
    val authorName: String,
    val authorRole: String,
    val authorAvatarText: String,
    val content: String,
    val timestamp: String
)

data class AppNotification(
    val id: String,
    val title: String,
    val body: String,
    val date: String,
    val category: String, // "Kabar Terkini" or "Komunitas"
    val originalNews: NewsItem? = null,
    val originalPost: CommunityPost? = null
)

data class SessionDetailItem(
    val id: String = java.util.UUID.randomUUID().toString(),
    val title: String,
    val description: String = "Ringkasan Kehadiran Mahasiswa",
    val dateText: String = "Kamis, 06 Agustus 2026",
    val timeText: String = "08.00 - 09.30",
    val status: String = "Aktif"
)

fun serializeSessionItems(list: List<SessionDetailItem>): String {
    val array = org.json.JSONArray()
    list.forEach { item ->
        val obj = org.json.JSONObject()
        obj.put("id", item.id)
        obj.put("title", item.title)
        obj.put("description", item.description)
        obj.put("dateText", item.dateText)
        obj.put("timeText", item.timeText)
        obj.put("status", item.status)
        array.put(obj)
    }
    return array.toString()
}

fun parseSessionItems(jsonStr: String?, fallbackListStr: String?): List<SessionDetailItem> {
    if (!jsonStr.isNullOrBlank()) {
        try {
            val array = org.json.JSONArray(jsonStr)
            val list = mutableListOf<SessionDetailItem>()
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                list.add(
                    SessionDetailItem(
                        id = obj.optString("id", java.util.UUID.randomUUID().toString()),
                        title = obj.optString("title", "Pekan Ke-${i + 1}"),
                        description = obj.optString("description", "Ringkasan Kehadiran Mahasiswa"),
                        dateText = obj.optString("dateText", "Kamis, 06 Agustus 2026"),
                        timeText = obj.optString("timeText", "08.00 - 09.30"),
                        status = obj.optString("status", "Aktif")
                    )
                )
            }
            if (list.isNotEmpty()) return list
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    if (!fallbackListStr.isNullOrBlank()) {
        val lines = fallbackListStr.split("\n").map { it.trim() }.filter { it.isNotEmpty() }
        if (lines.isNotEmpty()) {
            return lines.mapIndexed { idx, line ->
                val isAkanDatang = idx >= 4
                SessionDetailItem(
                    title = line,
                    description = "Ringkasan Kehadiran Mahasiswa",
                    dateText = "Kamis, 06 Agustus 2026",
                    timeText = "08.00 - 09.30",
                    status = if (isAkanDatang) "Akan Datang" else "Aktif"
                )
            }
        }
    }

    return listOf(
        SessionDetailItem(title = "Pekan Ke-1", description = "Ringkasan Kehadiran Mahasiswa", dateText = "Kamis, 06 Agustus 2026", timeText = "08.00 - 09.30", status = "Aktif"),
        SessionDetailItem(title = "Pekan Ke-2", description = "Ringkasan Kehadiran Mahasiswa", dateText = "Kamis, 13 Agustus 2026", timeText = "08.00 - 09.30", status = "Aktif"),
        SessionDetailItem(title = "Pekan Ke-3", description = "Ringkasan Kehadiran Mahasiswa", dateText = "Kamis, 20 Agustus 2026", timeText = "08.00 - 09.30", status = "Aktif"),
        SessionDetailItem(title = "Pekan Ke-4 (Hari Ini)", description = "Ringkasan Kehadiran Mahasiswa", dateText = "Kamis, 06 Agustus 2026", timeText = "08.00 - 09.30", status = "Aktif"),
        SessionDetailItem(title = "Pekan Ke-5", description = "Ringkasan Kehadiran Mahasiswa", dateText = "Kamis, 27 Agustus 2026", timeText = "08.00 - 09.30", status = "Akan Datang"),
        SessionDetailItem(title = "Pekan Ke-6", description = "Ringkasan Kehadiran Mahasiswa", dateText = "Kamis, 03 September 2026", timeText = "08.00 - 09.30", status = "Akan Datang")
    )
}

data class MahasiswaTask(
    val id: String,
    val subject: String,
    val title: String,
    val deadline: String,
    val instructor: String,
    val status: String = "Belum Dikumpulkan",
    val score: String? = null,
    val description: String,
    val targetType: String = "Umum", // "Umum" or "Khusus"
    val targetStudentNim: String? = null,
    val targetStudentName: String? = null,
    val taskState: String = "Aktif", // "Aktif", "Selesai", "Draft"
    val taskNumber: Int = 1,
    val submittedCount: Int = 0,
    val totalStudents: Int = 35
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlumniTamuScreen(
    viewModel: PgtpqViewModel,
    onLogout: () -> Unit
) {
    val currentRole by viewModel.currentRole.collectAsState()
    val alumniList by viewModel.alumni.collectAsState()
    val settings by viewModel.settings.collectAsState()
    
    val isAlumniPortal = currentRole == UserRole.ALUMNI
    val isDosenPortal = currentRole == UserRole.DOSEN
    val isMahasiswaPortal = currentRole == UserRole.MAHASISWA
    val isAdminPortal = currentRole == UserRole.ADMIN
    val canEditStudents = currentRole == UserRole.ADMIN || currentRole == UserRole.DOSEN
    
    val loggedInStudent by viewModel.loggedInStudent.collectAsState()
    val students by viewModel.students.collectAsState()
    val grades by viewModel.grades.collectAsState()
    val attendance by viewModel.attendance.collectAsState()
    val loggedInLecturerName by viewModel.loggedInLecturerName.collectAsState()
    val schedulesList by viewModel.schedules.collectAsState()
    val lecturersList by viewModel.lecturers.collectAsState()
    val newsItems by viewModel.newsItems.collectAsState()
    val bannersList by viewModel.banners.collectAsState()
    val curriculumItems by viewModel.curriculumItems.collectAsState()

    var showAddEditNewsDialog by remember { mutableStateOf(false) }
    var newsToEdit by remember { mutableStateOf<NewsItem?>(null) }
    var selectedNewsDetail by remember { mutableStateOf<NewsItem?>(null) }
    var newsToDeleteId by remember { mutableStateOf<Int?>(null) }

    var showManageBannersDialog by remember { mutableStateOf(false) }
    var showAddEditBannerDialog by remember { mutableStateOf(false) }
    var bannerToEdit by remember { mutableStateOf<BannerItem?>(null) }

    var showAddEditCurriculumDialog by remember { mutableStateOf(false) }
    var curriculumToEdit by remember { mutableStateOf<CurriculumItem?>(null) }
    var curriculumToDeleteId by remember { mutableStateOf<Int?>(null) }
    var selectedStatType by remember { mutableStateOf<String?>(null) }


    // Community Post State
    var communityPosts by remember {
        mutableStateOf(
            listOf(
                CommunityPost(
                    id = "post_1",
                    authorName = "Ust. Ahmad Fauzi",
                    authorRole = "Alumni - Angkatan 2022",
                    authorAvatarText = "AF",
                    avatarBgColor = Color(0xFF10B981), // Emerald
                    content = "Alhamdulillah, berbekal sanad Al-Qur'an dan metode pengajaran yang dipelajari selama di PGTPQ, sekarang saya dipercaya menjadi koordinator pengajar TPQ di masjid raya daerah kami. Untuk adik-adik mahasiswa aktif, jangan lelah menghadiri bimbingan makharijul huruf ya! Setiap peluh insyaAllah bernilai berkah kebaikan.",
                    timestamp = "2 jam yang lalu",
                    likesCount = 24,
                    isLiked = false,
                    comments = listOf(
                        CommunityComment(
                            id = "c_1_1",
                            authorName = "Siti Aminah",
                            authorRole = "Mahasiswa Aktif",
                            authorAvatarText = "SA",
                            content = "MasyaAllah tabarakallah, sangat memotivasi kami Ust. Ahmad! Mohon doanya agar kami bisa menyusul jejak ustadz.",
                            timestamp = "1 jam yang lalu"
                        )
                    )
                ),
                CommunityPost(
                    id = "post_2",
                    authorName = "Siti Aminah",
                    authorRole = "Mahasiswa Aktif",
                    authorAvatarText = "SA",
                    avatarBgColor = Color(0xFF3B82F6), // Blue
                    content = "Menghadiri halaqah setoran hafalan pagi ini di serambi masjid utama PGTPQ bersama rekan-rekan seangkatan terasa begitu menyejukkan hati. Mengingat nasehat guru kami bahwa proses menghafal dan mengamalkan adalah amanah kehidupan sepanjang hayat. Tetap istiqomah semuanya! 📖✨",
                    timestamp = "5 jam yang lalu",
                    likesCount = 18,
                    isLiked = true,
                    comments = emptyList()
                ),
                CommunityPost(
                    id = "post_3",
                    authorName = "Ustadzah Fatimah",
                    authorRole = "Alumni - Angkatan 2023",
                    authorAvatarText = "FT",
                    avatarBgColor = Color(0xFFEC4899), // Pink
                    content = "Dulu paling gerogi saat sesi ujian microteaching di depan para asatidzah sepuh. Tapi masyaAllah, hasil bimbingan intensif itu sekarang terasa sekali manfaatnya saat menghadapi puluhan karakter murid cilik di TPQ binaan. Metode pengajaran PGTPQ memang sangat aplikatif dan sistematis!",
                    timestamp = "1 hari yang lalu",
                    likesCount = 35,
                    isLiked = false,
                    comments = listOf(
                        CommunityComment(
                            id = "c_3_1",
                            authorName = "Rian Hidayat",
                            authorRole = "Mahasiswa Aktif",
                            authorAvatarText = "RH",
                            content = "Betul sekali ustadzah! Saya sekarang juga sedang berjuang di kelas microteaching. Deg-degan tapi seru sekali.",
                            timestamp = "20 jam yang lalu"
                        )
                    )
                ),
                CommunityPost(
                    id = "post_4",
                    authorName = "Rian Hidayat",
                    authorRole = "Mahasiswa Aktif",
                    authorAvatarText = "RH",
                    avatarBgColor = Color(0xFFF59E0B), // Amber
                    content = "Sesi bimbingan makhroj dan tajwid pagi hari ini bersama Ust. H. Abdul Hamid benar-benar membuka mata kita semua. Ternyata pelafalan huruf yang selama ini dianggap sepele masih memiliki detail-detail makhroj yang sangat krusial agar sesuai sanad. Semangat talaqqi kembali!",
                    timestamp = "2 hari yang lalu",
                    likesCount = 12,
                    isLiked = false,
                    comments = emptyList()
                )
            )
        )
    }

    var showAdminNilaiDialog by remember { mutableStateOf(false) }
    var showAdminSyncDialog by remember { mutableStateOf(false) }
    var showAdminJadwalDialog by remember { mutableStateOf(false) }
    var showAdminUsersDialog by remember { mutableStateOf(false) }
    var showAdminPendaftaranDialog by remember { mutableStateOf(false) }
    var showAddScheduleDialog by remember { mutableStateOf(false) }
    
    val syncState by viewModel.syncState.collectAsState()
    val lastSyncTime by viewModel.lastSyncTime.collectAsState()
    val sheetId by viewModel.sheetId.collectAsState()
    val webAppUrl by viewModel.webAppUrl.collectAsState()
    val inquiries by viewModel.inquiries.collectAsState()

    var showAddGradeDialog by remember { mutableStateOf(false) }
    var gradeToEdit by remember { mutableStateOf<Grade?>(null) }
    var showAddAttendanceDialog by remember { mutableStateOf(false) }
    var selectedAttendanceToEdit by remember { mutableStateOf<Attendance?>(null) }
    var quickAddAttendanceForStudent by remember { mutableStateOf<Student?>(null) }
    
    var expandedAccordionIndex by remember { mutableStateOf<Int?>(null) }
    
    // Guest Inquiry Form States
    var guestName by remember { mutableStateOf("") }
    var guestContact by remember { mutableStateOf("") }
    var guestInterest by remember { mutableStateOf("Pendaftaran Baru") }
    var guestMessage by remember { mutableStateOf("") }
    var showInquirySubmittedDialog by remember { mutableStateOf(false) }

    var guestDocUri by remember { mutableStateOf<String?>(null) }
    var regDocUri by remember { mutableStateOf<String?>(null) }
    val guestDocPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri -> if (uri != null) guestDocUri = uri.toString() }
    val regDocPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri -> if (uri != null) regDocUri = uri.toString() }

    // Registration Form States (11 Fields)
    var regNamaLengkap by remember { mutableStateOf("") }
    var regTempatLahir by remember { mutableStateOf("") }
    var regTanggalLahir by remember { mutableStateOf("") }
    var regJenisKelamin by remember { mutableStateOf("Laki-laki") }
    var regAlamat by remember { mutableStateOf("") }
    var regKortanKecamatan by remember { mutableStateOf("") }
    var regPendidikanTerakhir by remember { mutableStateOf("SMA/SMK/MA") }
    var regNomorWa by remember { mutableStateOf("") }
    var regNamaAyah by remember { mutableStateOf("") }
    var regNamaIbu by remember { mutableStateOf("") }
    var regAlasanMotivasi by remember { mutableStateOf("") }
    
    // WhatsApp Student Screen States
    var showWadhifahDialog by remember { mutableStateOf(false) }
    var showKhizibKhofiDialog by remember { mutableStateOf(false) }
    var showSuratPilihanDialog by remember { mutableStateOf(false) }
    var showJuzAmmaDialog by remember { mutableStateOf(false) }
    var showTranskripNilaiDialog by remember { mutableStateOf(false) }
    var showTugasMahasiswaDialog by remember { mutableStateOf(false) }
    var showCatatTugasDosenDialog by remember { mutableStateOf(false) }
    var showNotificationsDialog by remember { mutableStateOf(false) }
    var readNotificationIds by remember { mutableStateOf(setOf<String>()) }

    val initialTasks = remember {
        listOf(
            MahasiswaTask(
                id = "t1",
                taskNumber = 1,
                subject = "Metode An Nahdliyah",
                title = "Makharijul Huruf",
                deadline = "30 Juli 2026",
                instructor = "Ust. Damanhuri",
                status = "Belum Dikumpulkan",
                score = null,
                description = "Jelaskan makharijul huruf lengkap dengan contoh dan analisisnya.",
                targetType = "Umum",
                taskState = "Aktif",
                submittedCount = 28,
                totalStudents = 35
            ),
            MahasiswaTask(
                id = "t2",
                taskNumber = 2,
                subject = "Tajwid",
                title = "Hukum Tajwid",
                deadline = "5 Agustus 2026",
                instructor = "Ust. Muhaimin",
                status = "Belum Dikumpulkan",
                score = null,
                description = "Penjelasan hukum nun mati, tanwin, dan mim mati.",
                targetType = "Umum",
                taskState = "Aktif",
                submittedCount = 15,
                totalStudents = 28
            ),
            MahasiswaTask(
                id = "t3",
                taskNumber = 3,
                subject = "PPL",
                title = "Observasi PPL",
                deadline = "10 Agustus 2026",
                instructor = "Ust. Irhamni Masyhadi",
                status = "Belum Dikumpulkan",
                score = null,
                description = "Laporan observasi lapangan dan praktik mengajar.",
                targetType = "Umum",
                taskState = "Aktif",
                submittedCount = 5,
                totalStudents = 22
            )
        )
    }
    var customTaskList by remember { mutableStateOf(initialTasks) }

    val allNotifications = remember(newsItems, communityPosts) {
        val newsNotifications = newsItems.map { news ->
            AppNotification(
                id = "news_${news.id}",
                title = news.title,
                body = news.description,
                date = news.date,
                category = "Kabar Terkini",
                originalNews = news
            )
        }
        val communityNotifications = communityPosts.map { post ->
            AppNotification(
                id = "post_${post.id}",
                title = "Postingan dari ${post.authorName}",
                body = post.content,
                date = post.timestamp,
                category = "Komunitas",
                originalPost = post
            )
        }
        (newsNotifications + communityNotifications)
    }

    val unreadNotifications = remember(allNotifications, readNotificationIds) {
        allNotifications.filter { it.id !in readNotificationIds }
    }
    var showAddEditStudentDialog by remember { mutableStateOf(false) }
    var studentToEdit by remember { mutableStateOf<Student?>(null) }
    var selectedStudentMarhalahTab by remember { mutableStateOf(0) }
    var studentSearchQuery by remember { mutableStateOf("") }
    var selectedAngkatanGroup by remember { mutableStateOf<String?>(null) }

    // Student Group Management States (Khusus Admin)
    var customAddedGroups by remember { mutableStateOf(listOf<String>()) }
    var customGroupDisplayNames by remember { mutableStateOf(mapOf<String, String>()) }
    var showAddStudentGroupDialog by remember { mutableStateOf(false) }
    var groupToRename by remember { mutableStateOf<String?>(null) }
    var renameGroupNameInput by remember { mutableStateOf("") }
    var newGroupNameInput by remember { mutableStateOf("") }

    // Admin Users Sub-dialog States
    var showAddEditLecturerDialog by remember { mutableStateOf(false) }
    var selectedLecturerToEdit by remember { mutableStateOf<Lecturer?>(null) }
    var showAddEditAlumniDialog by remember { mutableStateOf(false) }
    var selectedAlumniToEdit by remember { mutableStateOf<Alumni?>(null) }
    
    // Alumni Form States
    var showRegisterAlumniDialog by remember { mutableStateOf(false) }
    var showEditProfileDialog by remember { mutableStateOf(false) }
    
    // Calendar & Google Calendar Integration States
    val calendarContext = LocalContext.current
    val todayLocalDate = remember { java.time.LocalDate.now() }
    var selectedCalendarDate by remember { mutableStateOf(todayLocalDate) }
    
    // Check initial permission state
    var hasCalendarPermission by remember {
        mutableStateOf(
            androidx.core.content.ContextCompat.checkSelfPermission(
                calendarContext,
                android.Manifest.permission.READ_CALENDAR
            ) == android.content.pm.PackageManager.PERMISSION_GRANTED
        )
    }
    
    // Permission request launcher
    val requestCalendarPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasCalendarPermission = isGranted
    }
    
    // Dynamic Google Calendar events for the selected day
    val googleCalendarEvents = remember(selectedCalendarDate, hasCalendarPermission) {
        if (hasCalendarPermission) {
            getCalendarEvents(calendarContext, selectedCalendarDate)
        } else {
            emptyList()
        }
    }
    
    // Tamu Navigation states
    var selectedTamuTab by remember { mutableStateOf(0) }
    val tamuTabs = remember(isMahasiswaPortal, isDosenPortal, isAdminPortal, isAlumniPortal) {
        val showAbsen = isMahasiswaPortal || isDosenPortal || isAdminPortal
        val isTamuRole = !isMahasiswaPortal && !isDosenPortal && !isAdminPortal && !isAlumniPortal
        val middleTabLabel = when {
            isAlumniPortal -> "Alumni"
            isTamuRole -> "Pendaftaran"
            else -> "Mahasiswa"
        }
        val middleTabIcon = when {
            isTamuRole -> Icons.Default.HowToReg
            isAlumniPortal -> Icons.Default.School
            else -> Icons.Default.School
        }
        listOfNotNull(
            "Beranda" to Icons.Default.Home,
            "Komunitas" to Icons.Default.People,
            if (showAbsen) "Absen" to Icons.Default.Fingerprint else null,
            middleTabLabel to middleTabIcon,
            "Profil" to Icons.Default.Person
        )
    }
    
    val profileName = remember(settings, currentRole, loggedInStudent, loggedInLecturerName, isAdminPortal, isDosenPortal, isMahasiswaPortal, isAlumniPortal) {
        settings.find { it.key == "user_profile_name" }?.value ?: when {
            isAdminPortal -> "Administrator"
            isDosenPortal -> loggedInLecturerName.ifBlank { "Ust. H. Abdul Hamid, Lc" }
            isMahasiswaPortal -> loggedInStudent?.name ?: "Mahasiswa"
            isAlumniPortal -> "Alumni PGTPQ"
            else -> "Tamu / Calon Mahasiswa"
        }
    }
    val profileRole = remember(settings, currentRole, isAdminPortal, isDosenPortal, isMahasiswaPortal, isAlumniPortal) {
        settings.find { it.key == "user_profile_role" }?.value ?: when {
            isAdminPortal -> "Admin"
            isDosenPortal -> "Dosen"
            isMahasiswaPortal -> "Mahasiswa"
            isAlumniPortal -> "Alumni"
            else -> "Tamu"
        }
    }
    val profileAvatar = remember(settings, currentRole, loggedInStudent, isAdminPortal, isDosenPortal, isMahasiswaPortal, isAlumniPortal) {
        settings.find { it.key == "user_profile_avatar" }?.value ?: when {
            isAdminPortal -> "AD"
            isDosenPortal -> "DS"
            isMahasiswaPortal -> loggedInStudent?.name?.take(2)?.uppercase() ?: "MH"
            isAlumniPortal -> "AL"
            else -> "TM"
        }
    }
    val profilePhotoUri = remember(settings) {
        settings.find { it.key == "user_profile_photo_uri" }?.value
    }

    val currentTabLabel = tamuTabs.getOrNull(selectedTamuTab)?.first ?: "Beranda"
    val isBeranda = currentTabLabel == "Beranda"
    val topBarContainerColor = if (isBeranda) Color.White else MaterialTheme.colorScheme.primary
    val topBarContentColor = if (isBeranda) MaterialTheme.colorScheme.onSurface else Color.White
    
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    if (isBeranda) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f))
                                    .border(1.5.dp, MaterialTheme.colorScheme.primary, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                if (!profilePhotoUri.isNullOrBlank()) {
                                    AsyncImage(
                                        model = ImageRequest.Builder(LocalContext.current)
                                            .data(profilePhotoUri)
                                            .crossfade(true)
                                            .build(),
                                        contentDescription = "Foto Profil",
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop
                                    )
                                } else {
                                    Text(
                                        text = profileAvatar,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(
                                verticalArrangement = Arrangement.spacedBy((-5).dp)
                            ) {
                                Text(
                                    text = "Assalamualaikum,",
                                    fontWeight = FontWeight.Normal,
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f)
                                )
                                Text(
                                    text = profileName,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    } else {
                        Text(
                            text = when (currentTabLabel) {
                                "Telusuri" -> when {
                                    isAlumniPortal -> "Direktori Alumni"
                                    else -> "Pencarian Alumni"
                                }
                                "Absensi" -> when {
                                    isDosenPortal -> "Kelola Presensi"
                                    else -> "Presensi Kehadiran"
                                }
                                "Mahasiswa" -> "Portal Mahasiswa"
                                "Pendaftaran" -> "Pendaftaran Mahasiswa Baru"
                                "Alumni" -> "Portal Alumni"
                                "Riwayat" -> "Riwayat Presensi"
                                "Komunitas" -> "Komunitas Alumni & Mahasiswa"
                                "Profil" -> when {
                                    isAlumniPortal -> "Profil Alumni"
                                    isDosenPortal -> "Profil Dosen"
                                    isMahasiswaPortal -> "Profil Mahasiswa"
                                    else -> "Profil"
                                }
                                else -> "PGTPQ"
                            },
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp
                        )
                    }
                },
                navigationIcon = {
                    if (!isBeranda) {
                        IconButton(onClick = onLogout) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    }
                },
                actions = {
                    val unreadCount = unreadNotifications.size
                    IconButton(
                        onClick = { showNotificationsDialog = true },
                        modifier = Modifier.testTag("notification_bell_icon")
                    ) {
                        BadgedBox(
                            badge = {
                                if (unreadCount > 0) {
                                    Badge(
                                        containerColor = Color(0xFFEF4444),
                                        contentColor = Color.White,
                                        modifier = Modifier.shadow(2.dp, CircleShape)
                                    ) {
                                        Text(
                                            text = if (unreadCount > 99) "99+" else "$unreadCount",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        ) {
                            Icon(
                                imageVector = if (unreadCount > 0) Icons.Default.NotificationsActive else Icons.Default.Notifications,
                                contentDescription = "Notifikasi",
                                tint = if (isBeranda) MaterialTheme.colorScheme.primary else Color.White,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = topBarContainerColor,
                    titleContentColor = topBarContentColor,
                    navigationIconContentColor = topBarContentColor,
                    actionIconContentColor = topBarContentColor
                )
            )
        },
        bottomBar = {
            if (isMahasiswaPortal || isDosenPortal || isAdminPortal) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .wrapContentHeight(),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    // 1. The background bar
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(68.dp),
                        color = MaterialTheme.colorScheme.surface,
                        tonalElevation = 8.dp,
                        shadowElevation = 16.dp
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            tamuTabs.forEachIndexed { index, (label, icon) ->
                                val isSelected = selectedTamuTab == index
                                val itemColor = if (isSelected) MaterialTheme.colorScheme.primary else Color(0xFF7F8C8D)
                                
                                if (index == 2) {
                                    // Empty placeholder Box so the center prominent button can overlap neatly
                                    Box(modifier = Modifier.weight(1f).fillMaxHeight())
                                } else {
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxHeight()
                                            .clickable { selectedTamuTab = index }
                                            .padding(vertical = 2.dp)
                                            .testTag("tamu_tab_$index"),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Icon(
                                            imageVector = icon,
                                            contentDescription = label,
                                            tint = itemColor,
                                            modifier = Modifier.size(24.dp)
                                        )
                                        Text(
                                            text = label,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = itemColor,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            }
                        }
                    }
                    
                    // 2. The prominent floating/overlapping center button (fingerprint style)
                    val isAbsensiSelected = selectedTamuTab == 2
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .offset(y = (-12).dp)
                            .size(width = 62.dp, height = 62.dp)
                            .shadow(elevation = 6.dp, shape = RoundedCornerShape(14.dp))
                            .background(
                                color = if (isAbsensiSelected) MaterialTheme.colorScheme.primary else Color(0xFF04AA6D),
                                shape = RoundedCornerShape(14.dp)
                            )
                            .border(
                                border = BorderStroke(
                                    2.dp, 
                                    if (isAbsensiSelected) Color.White else Color.White.copy(alpha = 0.6f)
                                ),
                                shape = RoundedCornerShape(14.dp)
                            )
                            .clickable { selectedTamuTab = 2 }
                            .testTag("tamu_tab_prominent_absensi"),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            Icon(
                                imageVector = Icons.Default.Fingerprint,
                                contentDescription = "Absensi",
                                tint = Color.White,
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(modifier = Modifier.height(1.dp))
                            Text(
                                text = "ABSENSI",
                                color = Color.White,
                                fontSize = 8.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.5.sp
                            )
                        }
                    }
                }
            } else {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 8.dp
                ) {
                    tamuTabs.forEachIndexed { index, (label, icon) ->
                        NavigationBarItem(
                            selected = selectedTamuTab == index,
                            onClick = { selectedTamuTab = index },
                            icon = { Icon(icon, contentDescription = label) },
                            label = { Text(label, fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                unselectedIconColor = Color.Gray,
                                unselectedTextColor = Color.Gray,
                                indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                            ),
                            modifier = Modifier.testTag("tamu_tab_$index")
                        )
                    }
                }
            }
        },
        floatingActionButton = {
            val currentTabLabel = tamuTabs.getOrNull(selectedTamuTab)?.first ?: "Beranda"
            if (isAlumniPortal && currentTabLabel == "Telusuri") {
                ExtendedFloatingActionButton(
                    onClick = { showRegisterAlumniDialog = true },
                    icon = { Icon(Icons.Default.GroupAdd, contentDescription = "Daftar") },
                    text = { Text("Daftar Alumni", fontWeight = FontWeight.Bold) },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = Color.White,
                    modifier = Modifier.testTag("alumni_register_fab")
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            if (isAlumniPortal && false) {
                // --- ALUMNI DIRECTORY PORTAL ---
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                ) {
                    Text(
                        "Direktori Kiprah Alumni PGTPQ",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        "Kumpulan ustadz & ustadzah lulusan PGTPQ yang berjuang membumikan Al-Qur'an di berbagai daerah.",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )
                    
                    if (alumniList.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize().weight(1f), contentAlignment = Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Default.Group, contentDescription = "No Alumni", modifier = Modifier.size(64.dp), tint = MaterialTheme.colorScheme.tertiary)
                                Spacer(modifier = Modifier.height(12.dp))
                                Text("Alumni Belum Terdaftar", fontWeight = FontWeight.Bold)
                                Text("Daftarkan diri Anda sebagai alumni menggunakan tombol di kanan bawah.", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(bottom = 80.dp)
                        ) {
                            items(alumniList) { alum ->
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 6.dp),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.15f))
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Box(
                                                modifier = Modifier
                                                    .size(40.dp)
                                                    .clip(CircleShape)
                                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(Icons.Default.School, contentDescription = "Alumni", tint = MaterialTheme.colorScheme.primary)
                                            }
                                            Spacer(modifier = Modifier.width(12.dp))
                                            Column {
                                                Text(alum.name, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = MaterialTheme.colorScheme.primary)
                                                Text("NIM: ${alum.nim} • Angkatan: ${alum.entryYear.ifBlank { "-" }} • Lulus: ${alum.graduationYear}", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                                            }
                                        }
                                        
                                        Spacer(modifier = Modifier.height(10.dp))
                                        Text("Kiprah Saat Ini:", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.secondary)
                                        Text(alum.currentProfession, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                                        
                                        if (alum.achievement.isNotBlank()) {
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Text("Prestasi / Kontribusi:", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.tertiary)
                                            Text(alum.achievement, style = MaterialTheme.typography.bodySmall)
                                        }
                                        
                                        if (alum.testimony.isNotBlank()) {
                                            Spacer(modifier = Modifier.height(10.dp))
                                            Divider(color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f))
                                            Spacer(modifier = Modifier.height(8.dp))
                                            Text(
                                                "\"${alum.testimony}\"",
                                                style = MaterialTheme.typography.bodySmall,
                                                fontWeight = FontWeight.Normal,
                                                color = Color.DarkGray
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                // --- TAMU PORTAL WITH 4 OR 5 NAVIGATION TABS ---
                val currentTabLabel = tamuTabs.getOrNull(selectedTamuTab)?.first ?: "Beranda"
                when (currentTabLabel) {
                    "Beranda" -> {
                        // --- TAB 1: BERANDA ---
                        if (true) {
                            // Helper structure for daily routines to avoid typing complex tuple
                            class RoutineItem(
                                val title: String,
                                val icon: androidx.compose.ui.graphics.vector.ImageVector,
                                val bgColor: Color,
                                val iconColor: Color
                            )

                            val routinesList = listOf(
                                RoutineItem(
                                    "Wadhifah Yaumiyah",
                                    Icons.Default.FilterVintage,
                                    Color(0xFFFFFDF0), // Very light warm yellow
                                    Color(0xFFFFB300)
                                ),
                                RoutineItem(
                                    "Khizib Khofi",
                                    Icons.Default.AutoStories,
                                    Color(0xFFE0F2F1), // Very light teal
                                    Color(0xFF009688)
                                ),
                                RoutineItem(
                                    "Juz Amma",
                                    Icons.Default.MenuBook,
                                    Color(0xFFE8F5E9), // Very light green
                                    Color(0xFF4CAF50)
                                ),
                                RoutineItem(
                                    "Surat Pilihan",
                                    Icons.Default.LibraryBooks,
                                    Color(0xFFF9FBE7), // Very light lime
                                    Color(0xFF8BC34A)
                                )
                            )

                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .verticalScroll(rememberScrollState())
                                    .background(Color(0xFFF8FAFC)) // Match original screenshot light background
                                    .padding(bottom = 80.dp)
                            ) {
                                // --- SLIDER BANNER UTAMA (1200 x 630 px, Rasio 1.9:1) ---
                                MainSliderBanner(
                                    banners = bannersList,
                                    isAdmin = isAdminPortal,
                                    onManageClick = { showManageBannersDialog = true }
                                )

                                 // --- MENU UTAMA MAHASISWA & DOSEN (Dynamic Cards) ---
                                val showMahasiswaMenu = isMahasiswaPortal || isDosenPortal
                                if (showMahasiswaMenu) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp, vertical = 8.dp),
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        // 1. First Card: Input Nilai (Dosen) or Transkrip Nilai (Mahasiswa/Admin)
                                        Card(
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(50.dp)
                                                .clip(RoundedCornerShape(14.dp))
                                                .clickable {
                                                    if (isDosenPortal) {
                                                        showAddGradeDialog = true
                                                    } else {
                                                        showTranskripNilaiDialog = true
                                                    }
                                                }
                                                .testTag(if (isDosenPortal) "btn_input_nilai_dosen" else "btn_transkrip_nilai"),
                                            shape = RoundedCornerShape(14.dp),
                                            colors = CardDefaults.cardColors(containerColor = Color(0xFF2EA972)),
                                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .padding(horizontal = 12.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Icon(
                                                    imageVector = if (isDosenPortal) Icons.Default.AddCard else Icons.Default.Analytics,
                                                    contentDescription = if (isDosenPortal) "Input Nilai" else "Transkrip Nilai",
                                                    tint = Color.White,
                                                    modifier = Modifier.size(22.dp)
                                                )
                                                Text(
                                                    text = if (isDosenPortal) "Input Nilai" else "Transkrip Nilai",
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 14.sp,
                                                    color = Color.White
                                                )
                                            }
                                        }

                                        // 2. Second Card: Catat Tugas (Dosen) or Tugas (Mahasiswa/Admin)
                                        Card(
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(50.dp)
                                                .clip(RoundedCornerShape(14.dp))
                                                .clickable {
                                                    if (isDosenPortal || isAdminPortal) {
                                                        showCatatTugasDosenDialog = true
                                                    } else {
                                                        showTugasMahasiswaDialog = true
                                                    }
                                                }
                                                .testTag(if (isDosenPortal) "btn_catat_tugas_dosen" else "btn_tugas_mahasiswa"),
                                            shape = RoundedCornerShape(14.dp),
                                            colors = CardDefaults.cardColors(containerColor = Color(0xFF1B7A4E)),
                                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .padding(horizontal = 12.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Icon(
                                                    imageVector = if (isDosenPortal) Icons.Default.NoteAdd else Icons.Default.Assignment,
                                                    contentDescription = if (isDosenPortal || isAdminPortal) "Tugas" else "Tugas Saya",
                                                    tint = Color.White,
                                                    modifier = Modifier.size(22.dp)
                                                )
                                                Text(
                                                    text = if (isDosenPortal || isAdminPortal) "Tugas" else "Tugas Saya",
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 14.sp,
                                                    color = Color.White
                                                )
                                            }
                                        }
                                    }
                                }



                                 if (isAdminPortal) {
                                     Column(
                                         modifier = Modifier
                                             .fillMaxWidth()
                                             .padding(horizontal = 20.dp, vertical = 6.dp)
                                     ) {
                                         Text(
                                             text = "Menu Administrasi",
                                             fontWeight = FontWeight.Bold,
                                             fontSize = 15.sp,
                                             color = MaterialTheme.colorScheme.primary,
                                             modifier = Modifier.padding(bottom = 8.dp)
                                         )
                                         
                                         Card(
                                             modifier = Modifier.fillMaxWidth(),
                                             shape = RoundedCornerShape(16.dp),
                                             colors = CardDefaults.cardColors(containerColor = Color.White),
                                             border = BorderStroke(1.dp, Color(0xFFE2E8F0))
                                         ) {
                                             Column(
                                                 modifier = Modifier
                                                     .fillMaxWidth()
                                                     .padding(16.dp),
                                                 verticalArrangement = Arrangement.spacedBy(16.dp)
                                             ) {
                                                 // Baris 1: Nilai, Tugas, Sinkronisasi, Jadwal
                                                 Row(
                                                     modifier = Modifier.fillMaxWidth(),
                                                     horizontalArrangement = Arrangement.SpaceBetween,
                                                     verticalAlignment = Alignment.CenterVertically
                                                 ) {
                                                     // 1. Nilai Button
                                                     Column(
                                                         horizontalAlignment = Alignment.CenterHorizontally,
                                                         modifier = Modifier
                                                             .weight(1f)
                                                             .clickable { showAdminNilaiDialog = true }
                                                             .padding(4.dp)
                                                     ) {
                                                         Box(
                                                             modifier = Modifier
                                                                 .size(48.dp)
                                                                 .clip(CircleShape)
                                                                 .background(Color(0xFFE3F2FD)),
                                                             contentAlignment = Alignment.Center
                                                         ) {
                                                             Icon(
                                                                 imageVector = Icons.Default.Assignment,
                                                                 contentDescription = "Nilai",
                                                                 tint = Color(0xFF1E88E5),
                                                                 modifier = Modifier.size(24.dp)
                                                             )
                                                         }
                                                         Spacer(modifier = Modifier.height(6.dp))
                                                         Text(
                                                             text = "Nilai",
                                                             fontSize = 11.sp,
                                                             fontWeight = FontWeight.Bold,
                                                             color = Color(0xFF334155),
                                                             textAlign = TextAlign.Center
                                                         )
                                                     }

                                                     // 2. Tugas Button
                                                     Column(
                                                         horizontalAlignment = Alignment.CenterHorizontally,
                                                         modifier = Modifier
                                                             .weight(1f)
                                                             .clickable { showCatatTugasDosenDialog = true }
                                                             .padding(4.dp)
                                                             .testTag("admin_menu_tugas")
                                                     ) {
                                                         Box(
                                                             modifier = Modifier
                                                                 .size(48.dp)
                                                                 .clip(CircleShape)
                                                                 .background(Color(0xFFFCE4EC)),
                                                             contentAlignment = Alignment.Center
                                                         ) {
                                                             Icon(
                                                                 imageVector = Icons.Default.NoteAdd,
                                                                 contentDescription = "Tugas",
                                                                 tint = Color(0xFFD81B60),
                                                                 modifier = Modifier.size(24.dp)
                                                             )
                                                         }
                                                         Spacer(modifier = Modifier.height(6.dp))
                                                         Text(
                                                             text = "Tugas",
                                                             fontSize = 11.sp,
                                                             fontWeight = FontWeight.Bold,
                                                             color = Color(0xFF334155),
                                                             textAlign = TextAlign.Center
                                                         )
                                                     }
                                                     
                                                     // 3. Singkronisasi Button
                                                     Column(
                                                         horizontalAlignment = Alignment.CenterHorizontally,
                                                         modifier = Modifier
                                                             .weight(1f)
                                                             .clickable { showAdminSyncDialog = true }
                                                             .padding(4.dp)
                                                     ) {
                                                         Box(
                                                             modifier = Modifier
                                                                 .size(48.dp)
                                                                 .clip(CircleShape)
                                                                 .background(Color(0xFFE8F5E9)),
                                                             contentAlignment = Alignment.Center
                                                         ) {
                                                             Icon(
                                                                 imageVector = Icons.Default.Sync,
                                                                 contentDescription = "Sinkronisasi",
                                                                 tint = Color(0xFF43A047),
                                                                 modifier = Modifier.size(24.dp)
                                                             )
                                                         }
                                                         Spacer(modifier = Modifier.height(6.dp))
                                                         Text(
                                                             text = "Sinkronisasi",
                                                             fontSize = 11.sp,
                                                             fontWeight = FontWeight.Bold,
                                                             color = Color(0xFF334155),
                                                             textAlign = TextAlign.Center
                                                         )
                                                     }
                                                     
                                                     // 4. Jadwal Button
                                                     Column(
                                                         horizontalAlignment = Alignment.CenterHorizontally,
                                                         modifier = Modifier
                                                             .weight(1f)
                                                             .clickable { showAdminJadwalDialog = true }
                                                             .padding(4.dp)
                                                     ) {
                                                         Box(
                                                             modifier = Modifier
                                                                 .size(48.dp)
                                                                 .clip(CircleShape)
                                                                 .background(Color(0xFFFFF3E0)),
                                                             contentAlignment = Alignment.Center
                                                         ) {
                                                             Icon(
                                                                 imageVector = Icons.Default.CalendarToday,
                                                                 contentDescription = "Jadwal",
                                                                 tint = Color(0xFFFB8C00),
                                                                 modifier = Modifier.size(24.dp)
                                                             )
                                                         }
                                                         Spacer(modifier = Modifier.height(6.dp))
                                                         Text(
                                                             text = "Jadwal",
                                                             fontSize = 11.sp,
                                                             fontWeight = FontWeight.Bold,
                                                             color = Color(0xFF334155),
                                                             textAlign = TextAlign.Center
                                                         )
                                                     }
                                                 }

                                                 // Baris 2: Users, Pendaftaran, Kabar, Banner
                                                 Row(
                                                     modifier = Modifier.fillMaxWidth(),
                                                     horizontalArrangement = Arrangement.SpaceBetween,
                                                     verticalAlignment = Alignment.CenterVertically
                                                 ) {
                                                     // 5. Users Button
                                                     Column(
                                                         horizontalAlignment = Alignment.CenterHorizontally,
                                                         modifier = Modifier
                                                             .weight(1f)
                                                             .clickable { showAdminUsersDialog = true }
                                                             .padding(4.dp)
                                                     ) {
                                                         Box(
                                                             modifier = Modifier
                                                                 .size(48.dp)
                                                                 .clip(CircleShape)
                                                                 .background(Color(0xFFEDE7F6)),
                                                             contentAlignment = Alignment.Center
                                                         ) {
                                                             Icon(
                                                                 imageVector = Icons.Default.People,
                                                                 contentDescription = "Users",
                                                                 tint = Color(0xFF5E35B1),
                                                                 modifier = Modifier.size(24.dp)
                                                             )
                                                         }
                                                         Spacer(modifier = Modifier.height(6.dp))
                                                         Text(
                                                             text = "Users",
                                                             fontSize = 11.sp,
                                                             fontWeight = FontWeight.Bold,
                                                             color = Color(0xFF334155),
                                                             textAlign = TextAlign.Center
                                                         )
                                                     }

                                                     // 6. Pendaftaran Button
                                                     Column(
                                                         horizontalAlignment = Alignment.CenterHorizontally,
                                                         modifier = Modifier
                                                             .weight(1f)
                                                             .clickable { showAdminPendaftaranDialog = true }
                                                             .padding(4.dp)
                                                     ) {
                                                         Box(
                                                             modifier = Modifier
                                                                 .size(48.dp)
                                                                 .clip(CircleShape)
                                                                 .background(Color(0xFFE0F2F1)),
                                                             contentAlignment = Alignment.Center
                                                         ) {
                                                             Icon(
                                                                 imageVector = Icons.Default.HowToReg,
                                                                 contentDescription = "Pendaftaran",
                                                                 tint = Color(0xFF00897B),
                                                                 modifier = Modifier.size(24.dp)
                                                             )
                                                         }
                                                         Spacer(modifier = Modifier.height(6.dp))
                                                         Text(
                                                             text = "Pendaftaran",
                                                             fontSize = 11.sp,
                                                             fontWeight = FontWeight.Bold,
                                                             color = Color(0xFF334155),
                                                             textAlign = TextAlign.Center
                                                         )
                                                     }

                                                     // 7. Kabar Button
                                                     Column(
                                                         horizontalAlignment = Alignment.CenterHorizontally,
                                                         modifier = Modifier
                                                             .weight(1f)
                                                             .clickable {
                                                                 newsToEdit = null
                                                                 showAddEditNewsDialog = true
                                                             }
                                                             .padding(4.dp)
                                                     ) {
                                                         Box(
                                                             modifier = Modifier
                                                                 .size(48.dp)
                                                                 .clip(CircleShape)
                                                                 .background(Color(0xFFE8F5E9)),
                                                             contentAlignment = Alignment.Center
                                                         ) {
                                                             Icon(
                                                                 imageVector = Icons.Default.Campaign,
                                                                 contentDescription = "Kabar Terkini",
                                                                 tint = Color(0xFF04AA6D),
                                                                 modifier = Modifier.size(24.dp)
                                                             )
                                                         }
                                                         Spacer(modifier = Modifier.height(6.dp))
                                                         Text(
                                                             text = "Kabar",
                                                             fontSize = 11.sp,
                                                             fontWeight = FontWeight.Bold,
                                                             color = Color(0xFF334155),
                                                             textAlign = TextAlign.Center
                                                         )
                                                     }

                                                     // 8. Banner Slider Button
                                                     Column(
                                                         horizontalAlignment = Alignment.CenterHorizontally,
                                                         modifier = Modifier
                                                             .weight(1f)
                                                             .clickable {
                                                                 showManageBannersDialog = true
                                                             }
                                                             .padding(4.dp)
                                                     ) {
                                                         Box(
                                                             modifier = Modifier
                                                                 .size(48.dp)
                                                                 .clip(CircleShape)
                                                                 .background(Color(0xFFFFF8E1)),
                                                             contentAlignment = Alignment.Center
                                                         ) {
                                                             Icon(
                                                                 imageVector = Icons.Default.ViewCarousel,
                                                                 contentDescription = "Banner Slider",
                                                                 tint = Color(0xFFFF8F00),
                                                                 modifier = Modifier.size(24.dp)
                                                             )
                                                         }
                                                         Spacer(modifier = Modifier.height(6.dp))
                                                         Text(
                                                             text = "Banner",
                                                             fontSize = 11.sp,
                                                             fontWeight = FontWeight.Bold,
                                                             color = Color(0xFF334155),
                                                             textAlign = TextAlign.Center
                                                         )
                                                     }
                                                 }
                                             }
                                         }
                                     }
                                 }

                                // 3. Rekap Database Mahasiswa Section (Geografi / Stat Rekap)
                                val activeMahasiswaCalc = students.count { it.status.equals("aktif", ignoreCase = true) }
                                val alumniMahasiswaCalc = alumniList.size + students.count { it.status.equals("lulus", ignoreCase = true) || it.status.equals("alumni", ignoreCase = true) }
                                val totalMahasiswaCalc = activeMahasiswaCalc + alumniMahasiswaCalc

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 20.dp, vertical = 12.dp),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    // 1. Total Mahasiswa Card
                                    Card(
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("card_total_mahasiswa")
                                            .clickable { selectedStatType = "total" },
                                        shape = RoundedCornerShape(16.dp),
                                        colors = CardDefaults.cardColors(containerColor = Color.White),
                                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 18.dp, horizontal = 4.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.Center
                                        ) {
                                            Text(
                                                text = "$totalMahasiswaCalc",
                                                fontSize = 30.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = Color(0xFFFE5A24)
                                            )
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = "Total Mahasiswa",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Medium,
                                                color = Color(0xFF64748B),
                                                textAlign = TextAlign.Center
                                            )
                                        }
                                    }

                                    // 2. Aktif Card
                                    Card(
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("card_aktif_mahasiswa")
                                            .clickable { selectedStatType = "aktif" },
                                        shape = RoundedCornerShape(16.dp),
                                        colors = CardDefaults.cardColors(containerColor = Color.White),
                                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 18.dp, horizontal = 4.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.Center
                                        ) {
                                            Text(
                                                text = "$activeMahasiswaCalc",
                                                fontSize = 30.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = Color(0xFFFE5A24)
                                            )
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = "Aktif",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Medium,
                                                color = Color(0xFF64748B),
                                                textAlign = TextAlign.Center
                                            )
                                        }
                                    }

                                    // 3. Alumni Card
                                    Card(
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("card_alumni_mahasiswa")
                                            .clickable { selectedStatType = "alumni" },
                                        shape = RoundedCornerShape(16.dp),
                                        colors = CardDefaults.cardColors(containerColor = Color.White),
                                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 18.dp, horizontal = 4.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.Center
                                        ) {
                                            Text(
                                                text = "$alumniMahasiswaCalc",
                                                fontSize = 30.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = Color(0xFFFE5A24)
                                            )
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = "Alumni",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Medium,
                                                color = Color(0xFF64748B),
                                                textAlign = TextAlign.Center
                                            )
                                        }
                                    }
                                }

                                // 4. Quick Menu Status (Wadhifah Yaumiyah, Khizib Khofi, Surat Pilihan, Juz Amma) - Khusus Admin, Mahasiswa, Dosen
                                if (isAdminPortal || isMahasiswaPortal || isDosenPortal) {
                                    val statusMenuItems = listOf(
                                        Triple("Wadhifah Yaumiyah", Icons.Default.MenuBook, Color(0xFF1D4ED8)),
                                        Triple("Khizib Khofi", Icons.Default.AutoStories, Color(0xFF16A34A)),
                                        Triple("Surat Pilihan", Icons.Default.Bookmark, Color(0xFFEAB308)),
                                        Triple("Juz Amma", Icons.Default.ImportContacts, Color(0xFFDC2626))
                                    )
                                    val quickMenuContext = LocalContext.current
                                    val yaumIconBitmap = remember(quickMenuContext) {
                                        try {
                                            quickMenuContext.assets.open("yaum.PNG").use { inputStream ->
                                                android.graphics.BitmapFactory.decodeStream(inputStream)?.asImageBitmap()
                                            }
                                        } catch (e: Exception) {
                                            try {
                                                quickMenuContext.assets.open("yaum.png").use { inputStream ->
                                                    android.graphics.BitmapFactory.decodeStream(inputStream)?.asImageBitmap()
                                                }
                                            } catch (e2: Exception) {
                                                null
                                            }
                                        }
                                    }
                                    val khizibIconBitmap = remember(quickMenuContext) {
                                        try {
                                            quickMenuContext.assets.open("khizib.PNG").use { inputStream ->
                                                android.graphics.BitmapFactory.decodeStream(inputStream)?.asImageBitmap()
                                            }
                                        } catch (e: Exception) {
                                            try {
                                                quickMenuContext.assets.open("khizib.png").use { inputStream ->
                                                    android.graphics.BitmapFactory.decodeStream(inputStream)?.asImageBitmap()
                                                }
                                            } catch (e2: Exception) {
                                                null
                                            }
                                        }
                                    }
                                    val suratIconBitmap = remember(quickMenuContext) {
                                        try {
                                            quickMenuContext.assets.open("surat.PNG").use { inputStream ->
                                                android.graphics.BitmapFactory.decodeStream(inputStream)?.asImageBitmap()
                                            }
                                        } catch (e: Exception) {
                                            try {
                                                quickMenuContext.assets.open("surat.png").use { inputStream ->
                                                    android.graphics.BitmapFactory.decodeStream(inputStream)?.asImageBitmap()
                                                }
                                            } catch (e2: Exception) {
                                                null
                                            }
                                        }
                                    }
                                    val juzIconBitmap = remember(quickMenuContext) {
                                        try {
                                            quickMenuContext.assets.open("juz.PNG").use { inputStream ->
                                                android.graphics.BitmapFactory.decodeStream(inputStream)?.asImageBitmap()
                                            }
                                        } catch (e: Exception) {
                                            try {
                                                quickMenuContext.assets.open("juz.png").use { inputStream ->
                                                    android.graphics.BitmapFactory.decodeStream(inputStream)?.asImageBitmap()
                                                }
                                            } catch (e2: Exception) {
                                                null
                                            }
                                        }
                                    }

                                    Card(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 20.dp, vertical = 6.dp),
                                        shape = RoundedCornerShape(16.dp),
                                        colors = CardDefaults.cardColors(containerColor = Color.White),
                                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 14.dp, horizontal = 6.dp),
                                            horizontalArrangement = Arrangement.SpaceEvenly,
                                            verticalAlignment = Alignment.Top
                                        ) {
                                            statusMenuItems.forEach { (title, icon, bgColor) ->
                                                Column(
                                                    horizontalAlignment = Alignment.CenterHorizontally,
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .clickable {
                                                            if (title == "Wadhifah Yaumiyah") {
                                                                showWadhifahDialog = true
                                                            } else if (title == "Khizib Khofi") {
                                                                showKhizibKhofiDialog = true
                                                            } else if (title == "Surat Pilihan") {
                                                                showSuratPilihanDialog = true
                                                            } else if (title == "Juz Amma") {
                                                                showJuzAmmaDialog = true
                                                            } else {
                                                                Toast.makeText(quickMenuContext, "Menu $title diklik", Toast.LENGTH_SHORT).show()
                                                            }
                                                        }
                                                        .padding(horizontal = 2.dp)
                                                ) {
                                                    val isCustomImage = (title == "Wadhifah Yaumiyah" && yaumIconBitmap != null) || (title == "Khizib Khofi" && khizibIconBitmap != null) || (title == "Surat Pilihan" && suratIconBitmap != null) || (title == "Juz Amma" && juzIconBitmap != null)
                                                    Box(
                                                        modifier = Modifier
                                                            .size(if (isCustomImage) 54.dp else 48.dp)
                                                            .clip(RoundedCornerShape(14.dp))
                                                            .background(if (isCustomImage) Color.Transparent else bgColor),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        if (title == "Wadhifah Yaumiyah" && yaumIconBitmap != null) {
                                                            Image(
                                                                bitmap = yaumIconBitmap,
                                                                contentDescription = title,
                                                                contentScale = ContentScale.Fit,
                                                                modifier = Modifier.size(52.dp)
                                                            )
                                                        } else if (title == "Khizib Khofi" && khizibIconBitmap != null) {
                                                            Image(
                                                                bitmap = khizibIconBitmap,
                                                                contentDescription = title,
                                                                contentScale = ContentScale.Fit,
                                                                modifier = Modifier.size(52.dp)
                                                            )
                                                        } else if (title == "Surat Pilihan" && suratIconBitmap != null) {
                                                            Image(
                                                                bitmap = suratIconBitmap,
                                                                contentDescription = title,
                                                                contentScale = ContentScale.Fit,
                                                                modifier = Modifier.size(52.dp)
                                                            )
                                                        } else if (title == "Juz Amma" && juzIconBitmap != null) {
                                                            Image(
                                                                bitmap = juzIconBitmap,
                                                                contentDescription = title,
                                                                contentScale = ContentScale.Fit,
                                                                modifier = Modifier.size(52.dp)
                                                            )
                                                        } else {
                                                            Icon(
                                                                imageVector = icon,
                                                                contentDescription = title,
                                                                tint = Color.White,
                                                                modifier = Modifier.size(24.dp)
                                                            )
                                                        }
                                                    }
                                                    Spacer(modifier = Modifier.height(6.dp))
                                                    Text(
                                                        text = title,
                                                        fontSize = 11.sp,
                                                        lineHeight = 14.sp,
                                                        fontWeight = FontWeight.Medium,
                                                        color = Color(0xFF64748B),
                                                        textAlign = TextAlign.Center,
                                                        maxLines = 2
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }



                                // 5. "Kalender Pendidikan" Card Section
                                val showKalenderPendidikan = isAlumniPortal || (!isMahasiswaPortal && !isDosenPortal)
                                if (showKalenderPendidikan) {
                                    Card(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 20.dp, vertical = 12.dp)
                                            .shadow(elevation = 2.dp, shape = RoundedCornerShape(16.dp)),
                                        shape = RoundedCornerShape(16.dp),
                                        colors = CardDefaults.cardColors(containerColor = Color.White),
                                        border = BorderStroke(1.dp, Color(0xFFE2E8F0))
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(16.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.EventNote,
                                                        contentDescription = null,
                                                        tint = Color(0xFF04AA6D),
                                                        modifier = Modifier.size(22.dp)
                                                    )
                                                    Text(
                                                        text = "Kalender Pendidikan",
                                                        fontWeight = FontWeight.ExtraBold,
                                                        fontSize = 18.sp,
                                                        color = Color(0xFF04AA6D)
                                                    )
                                                }

                                                if (isAdminPortal) {
                                                    Button(
                                                        onClick = {
                                                            curriculumToEdit = null
                                                            showAddEditCurriculumDialog = true
                                                        },
                                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF04AA6D)),
                                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                                        shape = RoundedCornerShape(20.dp)
                                                    ) {
                                                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(14.dp), tint = Color.White)
                                                        Spacer(modifier = Modifier.width(4.dp))
                                                        Text("Matpel", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                                    }
                                                }
                                            }

                                            Spacer(modifier = Modifier.height(14.dp))

                                            var selectedMarhalahTab by remember { mutableStateOf(0) }
                                            val marhalahTabs = listOf("Marhalah 1", "Marhalah 2", "Marhalah 3")

                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .background(Color(0xFFE2E8F0), CircleShape)
                                                    .padding(4.dp),
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                marhalahTabs.forEachIndexed { idx, tabTitle ->
                                                    val isTabSelected = selectedMarhalahTab == idx
                                                    Surface(
                                                        modifier = Modifier
                                                            .weight(1f)
                                                            .clickable { selectedMarhalahTab = idx },
                                                        shape = CircleShape,
                                                        color = if (isTabSelected) Color(0xFFFE5A24) else Color.Transparent,
                                                        shadowElevation = if (isTabSelected) 3.dp else 0.dp
                                                    ) {
                                                        Box(
                                                            modifier = Modifier
                                                                .fillMaxWidth()
                                                                .padding(vertical = 7.dp),
                                                            contentAlignment = Alignment.Center
                                                        ) {
                                                            Text(
                                                                text = tabTitle,
                                                                fontWeight = if (isTabSelected) FontWeight.Bold else FontWeight.SemiBold,
                                                                fontSize = 12.sp,
                                                                color = if (isTabSelected) Color.White else Color(0xFF64748B)
                                                            )
                                                        }
                                                    }
                                                }
                                            }

                                            Spacer(modifier = Modifier.height(16.dp))

                                            val currentMarhalahName = marhalahTabs[selectedMarhalahTab]
                                            val activeCurriculumItems = remember(curriculumItems, selectedMarhalahTab) {
                                                curriculumItems.filter { it.marhalah == currentMarhalahName }
                                            }

                                            if (activeCurriculumItems.isEmpty()) {
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(vertical = 24.dp),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                        Icon(
                                                            imageVector = Icons.Default.MenuBook,
                                                            contentDescription = null,
                                                            tint = Color(0xFF94A3B8),
                                                            modifier = Modifier.size(40.dp)
                                                        )
                                                        Spacer(modifier = Modifier.height(8.dp))
                                                        Text(
                                                            text = "Belum Ada Mata Pelajaran",
                                                            fontWeight = FontWeight.Bold,
                                                            fontSize = 14.sp,
                                                            color = Color(0xFF64748B)
                                                        )
                                                        Text(
                                                            text = "Mata pelajaran untuk $currentMarhalahName belum ditambahkan.",
                                                            fontSize = 12.sp,
                                                            color = Color(0xFF94A3B8)
                                                        )
                                                    }
                                                }
                                            } else {
                                                activeCurriculumItems.forEachIndexed { idx, item ->
                                                    Column(
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .padding(vertical = 8.dp)
                                                    ) {
                                                        Row(
                                                            modifier = Modifier.fillMaxWidth(),
                                                            verticalAlignment = Alignment.Top,
                                                            horizontalArrangement = Arrangement.SpaceBetween
                                                        ) {
                                                            Row(
                                                                modifier = Modifier.weight(1f),
                                                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                                                verticalAlignment = Alignment.Top
                                                            ) {
                                                                Box(
                                                                    modifier = Modifier
                                                                        .size(26.dp)
                                                                        .background(Color(0xFFE6F4EA), CircleShape),
                                                                    contentAlignment = Alignment.Center
                                                                ) {
                                                                    Text(
                                                                        text = "${idx + 1}",
                                                                        fontWeight = FontWeight.ExtraBold,
                                                                        fontSize = 12.sp,
                                                                        color = Color(0xFF04AA6D)
                                                                    )
                                                                }

                                                                Column(
                                                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                                                ) {
                                                                    Text(
                                                                        text = item.subjectName,
                                                                        fontWeight = FontWeight.Bold,
                                                                        fontSize = 14.sp,
                                                                        color = Color(0xFF1E293B)
                                                                    )

                                                                    if (item.description.isNotBlank()) {
                                                                        Text(
                                                                            text = item.description,
                                                                            fontSize = 12.sp,
                                                                            color = Color(0xFF64748B),
                                                                            lineHeight = 16.sp
                                                                        )
                                                                    }

                                                                    Row(
                                                                        verticalAlignment = Alignment.CenterVertically,
                                                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                                                        modifier = Modifier.padding(top = 2.dp)
                                                                    ) {
                                                                        if (item.instructorName.isNotBlank()) {
                                                                            Row(
                                                                                verticalAlignment = Alignment.CenterVertically,
                                                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                                            ) {
                                                                                Icon(
                                                                                    imageVector = Icons.Default.Person,
                                                                                    contentDescription = null,
                                                                                    tint = Color(0xFF04AA6D),
                                                                                    modifier = Modifier.size(13.dp)
                                                                                )
                                                                                Text(
                                                                                    text = item.instructorName,
                                                                                    fontSize = 11.sp,
                                                                                    fontWeight = FontWeight.Medium,
                                                                                    color = Color(0xFF475569)
                                                                                )
                                                                            }
                                                                        }

                                                                        if (item.scheduleInfo.isNotBlank()) {
                                                                            val displayPertemuan = remember(item.scheduleInfo) {
                                                                                if (item.scheduleInfo.contains("Pertemuan", ignoreCase = true)) {
                                                                                    item.scheduleInfo
                                                                                } else if (item.scheduleInfo.contains("Ahad") || item.scheduleInfo.contains(":")) {
                                                                                    "14 Pertemuan"
                                                                                } else {
                                                                                    "${item.scheduleInfo} Pertemuan"
                                                                                }
                                                                            }
                                                                            Row(
                                                                                verticalAlignment = Alignment.CenterVertically,
                                                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                                            ) {
                                                                                Icon(
                                                                                    imageVector = Icons.Default.EventRepeat,
                                                                                    contentDescription = null,
                                                                                    tint = Color(0xFFFE5A24),
                                                                                    modifier = Modifier.size(13.dp)
                                                                                )
                                                                                Text(
                                                                                    text = displayPertemuan,
                                                                                    fontSize = 11.sp,
                                                                                    fontWeight = FontWeight.SemiBold,
                                                                                    color = Color(0xFFFE5A24)
                                                                                )
                                                                            }
                                                                        }
                                                                    }
                                                                }
                                                            }

                                                            if (isAdminPortal) {
                                                                Row(
                                                                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                                                                    verticalAlignment = Alignment.CenterVertically
                                                                ) {
                                                                    IconButton(
                                                                        onClick = {
                                                                            curriculumToEdit = item
                                                                            showAddEditCurriculumDialog = true
                                                                        },
                                                                        modifier = Modifier.size(28.dp)
                                                                    ) {
                                                                        Icon(
                                                                            imageVector = Icons.Default.Edit,
                                                                            contentDescription = "Edit Matpel",
                                                                            tint = Color(0xFF0066CC),
                                                                            modifier = Modifier.size(16.dp)
                                                                        )
                                                                    }
                                                                    IconButton(
                                                                        onClick = {
                                                                            curriculumToDeleteId = item.id
                                                                        },
                                                                        modifier = Modifier.size(28.dp)
                                                                    ) {
                                                                        Icon(
                                                                            imageVector = Icons.Default.Delete,
                                                                            contentDescription = "Hapus Matpel",
                                                                            tint = Color(0xFFE53935),
                                                                            modifier = Modifier.size(16.dp)
                                                                        )
                                                                    }
                                                                }
                                                            }
                                                        }

                                                        if (idx < activeCurriculumItems.lastIndex) {
                                                            Spacer(modifier = Modifier.height(6.dp))
                                                            Divider(color = Color(0xFFF1F5F9), thickness = 0.8.dp)
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }

                                // 6. "Jadwal Kuliah" Card Section with 7-Day Kalender Selector (Khusus Admin, Mahasiswa, Dosen)
                                val showJadwalKuliah = isAdminPortal || isMahasiswaPortal || isDosenPortal
                                if (showJadwalKuliah) {
                                    Card(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 20.dp, vertical = 12.dp)
                                            .shadow(elevation = 2.dp, shape = RoundedCornerShape(16.dp)),
                                        shape = RoundedCornerShape(16.dp),
                                        colors = CardDefaults.cardColors(containerColor = Color.White),
                                        border = BorderStroke(1.dp, Color(0xFFE2E8F0))
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(16.dp)
                                        ) {
                                            val selectedDateName = remember(selectedCalendarDate) {
                                                val dayLong = when (selectedCalendarDate.dayOfWeek) {
                                                    java.time.DayOfWeek.SUNDAY -> "Ahad"
                                                    java.time.DayOfWeek.MONDAY -> "Senin"
                                                    java.time.DayOfWeek.TUESDAY -> "Selasa"
                                                    java.time.DayOfWeek.WEDNESDAY -> "Rabu"
                                                    java.time.DayOfWeek.THURSDAY -> "Kamis"
                                                    java.time.DayOfWeek.FRIDAY -> "Jumat"
                                                    java.time.DayOfWeek.SATURDAY -> "Sabtu"
                                                }
                                                val monthName = try {
                                                    val names = listOf("Januari", "Februari", "Maret", "April", "Mei", "Juni", "Juli", "Agustus", "September", "Oktober", "November", "Desember")
                                                    names[selectedCalendarDate.monthValue - 1]
                                                } catch (e: Exception) {
                                                    "Juli"
                                                }
                                                "$dayLong, ${selectedCalendarDate.dayOfMonth} $monthName ${selectedCalendarDate.year}"
                                            }

                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = "Jadwal Kuliah",
                                                    fontWeight = FontWeight.ExtraBold,
                                                    fontSize = 18.sp,
                                                    color = Color(0xFF04AA6D)
                                                )
                                                Text(
                                                    text = selectedDateName,
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color(0xFF7F8C8D)
                                                )
                                            }
                                            
                                            Spacer(modifier = Modifier.height(10.dp))

                                            // 7-Day Kalender Selector Bar
                                            val weekStart = remember(todayLocalDate) {
                                                todayLocalDate
                                            }
                                            val weekDates = remember(weekStart) {
                                                (0..6).map { weekStart.plusDays(it.toLong()) }
                                            }

                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(vertical = 4.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                weekDates.forEach { date ->
                                                    val isSelected = date == selectedCalendarDate
                                                    val isToday = date == todayLocalDate
                                                    val dayName = when (date.dayOfWeek) {
                                                        java.time.DayOfWeek.SUNDAY -> "Ahd"
                                                        java.time.DayOfWeek.MONDAY -> "Sen"
                                                        java.time.DayOfWeek.TUESDAY -> "Sel"
                                                        java.time.DayOfWeek.WEDNESDAY -> "Rab"
                                                        java.time.DayOfWeek.THURSDAY -> "Kam"
                                                        java.time.DayOfWeek.FRIDAY -> "Jum"
                                                        java.time.DayOfWeek.SATURDAY -> "Sab"
                                                    }

                                                    Column(
                                                        horizontalAlignment = Alignment.CenterHorizontally,
                                                        modifier = Modifier
                                                            .weight(1f)
                                                            .clip(RoundedCornerShape(10.dp))
                                                            .background(
                                                                if (isSelected) Color(0xFF04AA6D)
                                                                else if (isToday) Color(0xFFE6F4EA)
                                                                else Color(0xFFF1F5F9)
                                                            )
                                                            .clickable {
                                                                selectedCalendarDate = date
                                                            }
                                                            .padding(vertical = 8.dp)
                                                    ) {
                                                        Text(
                                                            text = dayName,
                                                            fontSize = 11.sp,
                                                            fontWeight = if (isSelected || isToday) FontWeight.Bold else FontWeight.Medium,
                                                            color = if (isSelected) Color.White else if (isToday) Color(0xFF04AA6D) else Color(0xFF64748B)
                                                        )
                                                        Spacer(modifier = Modifier.height(2.dp))
                                                        Text(
                                                            text = "${date.dayOfMonth}",
                                                            fontSize = 14.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = if (isSelected) Color.White else if (isToday) Color(0xFF04AA6D) else Color(0xFF1E293B)
                                                        )
                                                        if (isToday && !isSelected) {
                                                            Spacer(modifier = Modifier.height(2.dp))
                                                            Box(
                                                                modifier = Modifier
                                                                    .size(4.dp)
                                                                    .clip(CircleShape)
                                                                    .background(Color(0xFF04AA6D))
                                                            )
                                                        }
                                                    }
                                                }
                                            }

                                            Spacer(modifier = Modifier.height(14.dp))
                                            
                                            var selectedMarhalahTab by remember { mutableStateOf(0) }
                                            val marhalahTabs = listOf("Marhalah 1", "Marhalah 2", "Marhalah 3")
                                            
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .background(Color(0xFFE2E8F0), CircleShape)
                                                    .padding(4.dp),
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                marhalahTabs.forEachIndexed { idx, tabTitle ->
                                                    val isTabSelected = selectedMarhalahTab == idx
                                                    Surface(
                                                        modifier = Modifier
                                                            .weight(1f)
                                                            .clickable { selectedMarhalahTab = idx },
                                                        shape = CircleShape,
                                                        color = if (isTabSelected) Color(0xFFFE5A24) else Color.Transparent,
                                                        shadowElevation = if (isTabSelected) 3.dp else 0.dp
                                                    ) {
                                                        Box(
                                                            modifier = Modifier
                                                                .fillMaxWidth()
                                                                .padding(vertical = 7.dp),
                                                            contentAlignment = Alignment.Center
                                                        ) {
                                                            Text(
                                                                text = tabTitle,
                                                                fontWeight = if (isTabSelected) FontWeight.Bold else FontWeight.SemiBold,
                                                                fontSize = 12.sp,
                                                                color = if (isTabSelected) Color.White else Color(0xFF64748B)
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                            
                                            Spacer(modifier = Modifier.height(16.dp))
                                            
                                            val formatter = remember { java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd") }
                                            val dateString = remember(selectedCalendarDate) { selectedCalendarDate.format(formatter) }
                                            val activeSchedules = remember(schedulesList, dateString, selectedMarhalahTab) {
                                                val filtered = schedulesList.filter {
                                                    it.executionDate == dateString && it.classGroup == marhalahTabs[selectedMarhalahTab]
                                                }.map {
                                                    Triple(it.subjectName, it.instructorName, it.timeRange)
                                                }
                                                if (filtered.isNotEmpty()) {
                                                    filtered
                                                } else {
                                                    getScheduleForDay(selectedCalendarDate.dayOfWeek, marhalahTabs[selectedMarhalahTab])
                                                }
                                            }
                                            var showAllJadwalKuliah by remember { mutableStateOf(false) }
                                            val displayedSchedules = if (showAllJadwalKuliah || activeSchedules.size <= 3) {
                                                activeSchedules
                                            } else {
                                                activeSchedules.takeLast(3)
                                            }
                                            
                                            if (activeSchedules.isEmpty()) {
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(vertical = 24.dp),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                        Icon(
                                                            imageVector = Icons.Default.Weekend,
                                                            contentDescription = null,
                                                            tint = Color(0xFF94A3B8),
                                                            modifier = Modifier.size(40.dp)
                                                        )
                                                        Spacer(modifier = Modifier.height(8.dp))
                                                        Text(
                                                            text = "Libur Akademik",
                                                            fontWeight = FontWeight.Bold,
                                                            fontSize = 14.sp,
                                                            color = Color(0xFF64748B)
                                                        )
                                                        Text(
                                                            text = "Tidak ada kelas kuliah bimbingan hari ini.",
                                                            fontSize = 12.sp,
                                                            color = Color(0xFF94A3B8)
                                                        )
                                                    }
                                                }
                                            } else {
                                                displayedSchedules.forEachIndexed { idx, (subj, tcher, timeRange) ->
                                                    Row(
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .padding(vertical = 10.dp),
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.SpaceBetween
                                                    ) {
                                                        Column(
                                                            modifier = Modifier.weight(1f),
                                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                                        ) {
                                                            Text(
                                                                text = subj,
                                                                fontWeight = FontWeight.Bold,
                                                                fontSize = 14.sp,
                                                                color = Color(0xFF1E293B)
                                                            )
                                                            Row(
                                                                verticalAlignment = Alignment.CenterVertically,
                                                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                                                            ) {
                                                                Row(
                                                                    verticalAlignment = Alignment.CenterVertically,
                                                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                                ) {
                                                                    Icon(
                                                                        imageVector = Icons.Default.Person,
                                                                        contentDescription = null,
                                                                        tint = Color(0xFF7F8C8D),
                                                                        modifier = Modifier.size(14.dp)
                                                                    )
                                                                    Text(
                                                                        text = tcher,
                                                                        fontSize = 11.sp,
                                                                        color = Color(0xFF7F8C8D)
                                                                    )
                                                                }
                                                            }
                                                        }
                                                        
                                                        Box(
                                                            modifier = Modifier
                                                                .background(Color(0xFFFE5A24), RoundedCornerShape(12.dp))
                                                                .padding(horizontal = 10.dp, vertical = 4.dp),
                                                            contentAlignment = Alignment.Center
                                                        ) {
                                                            Text(
                                                                text = timeRange,
                                                                color = Color.White,
                                                                fontSize = 11.sp,
                                                                fontWeight = FontWeight.Bold
                                                            )
                                                        }
                                                    }
                                                    
                                                    if (idx < displayedSchedules.lastIndex) {
                                                        Divider(color = Color(0xFFE2E8F0), thickness = 0.8.dp)
                                                    }
                                                }

                                                if (activeSchedules.size > 3) {
                                                    Spacer(modifier = Modifier.height(4.dp))
                                                    if (!showAllJadwalKuliah) {
                                                        Row(
                                                            modifier = Modifier
                                                                .fillMaxWidth()
                                                                .clickable { showAllJadwalKuliah = true }
                                                                .padding(vertical = 8.dp),
                                                            horizontalArrangement = Arrangement.Center,
                                                            verticalAlignment = Alignment.CenterVertically
                                                        ) {
                                                            Text(
                                                                text = "Lihat semua (${activeSchedules.size} jadwal)",
                                                                color = Color(0xFF04AA6D),
                                                                fontSize = 12.sp,
                                                                fontWeight = FontWeight.Bold
                                                            )
                                                            Spacer(modifier = Modifier.width(4.dp))
                                                            Icon(
                                                                imageVector = Icons.Default.KeyboardArrowDown,
                                                                contentDescription = null,
                                                                tint = Color(0xFF04AA6D),
                                                                modifier = Modifier.size(16.dp)
                                                            )
                                                        }
                                                    } else {
                                                        Row(
                                                            modifier = Modifier
                                                                .fillMaxWidth()
                                                                .clickable { showAllJadwalKuliah = false }
                                                                .padding(vertical = 8.dp),
                                                            horizontalArrangement = Arrangement.Center,
                                                            verticalAlignment = Alignment.CenterVertically
                                                        ) {
                                                            Text(
                                                                text = "Sembunyikan",
                                                                color = Color(0xFF64748B),
                                                                fontSize = 12.sp,
                                                                fontWeight = FontWeight.Medium
                                                            )
                                                            Spacer(modifier = Modifier.width(4.dp))
                                                            Icon(
                                                                imageVector = Icons.Default.KeyboardArrowUp,
                                                                contentDescription = null,
                                                                tint = Color(0xFF64748B),
                                                                modifier = Modifier.size(16.dp)
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }



                                // Green Banner Card (Raih Ilmu, Sanad, dan Keberkahan bersama PGTPQ)
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 20.dp, vertical = 6.dp)
                                        .shadow(elevation = 3.dp, shape = RoundedCornerShape(16.dp)),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = Color(0xFF04AA6D))
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(
                                                Brush.linearGradient(
                                                    colors = listOf(
                                                        Color(0xFF14C783),
                                                        Color(0xFF039861)
                                                    )
                                                )
                                            )
                                            .padding(14.dp)
                                    ) {
                                        Column(
                                            verticalArrangement = Arrangement.spacedBy(6.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text(
                                                text = "Raih Ilmu, Sanad, dan Keberkahan",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 18.sp,
                                                color = Color.White
                                            )
                                            Text(
                                                text = "Yuk, ambil bagian dalam perjuangan ini bersama PGTPQ.",
                                                fontSize = 12.sp,
                                                color = Color.White.copy(alpha = 0.95f)
                                            )
                                                val currentContext = LocalContext.current
                                                Button(
                                                    onClick = {
                                                        try {
                                                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://forms.gle/b1x56L2FkvFuGNgc9"))
                                                            currentContext.startActivity(intent)
                                                        } catch (e: Exception) {
                                                            Toast.makeText(currentContext, "Gagal membuka tautan pendaftaran", Toast.LENGTH_SHORT).show()
                                                        }
                                                    },
                                                    colors = ButtonDefaults.buttonColors(
                                                        containerColor = Color(0xFFFE5A24)
                                                    ),
                                                    shape = RoundedCornerShape(20.dp),
                                                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 6.dp),
                                                    modifier = Modifier.padding(top = 4.dp)
                                                ) {
                                                    Text(
                                                        text = "Daftar Sekarang",
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 14.sp,
                                                        color = Color.White
                                                    )
                                                }
                                        }
                                    }
                                }

                                 // 6. "Kabar Terkini" Card Section (Dibawah Jadwal Kuliah)
                                 KabarTerkiniSection(
                                     newsItems = newsItems,
                                     isAdminPortal = isAdminPortal,
                                     onAddClick = {
                                         newsToEdit = null
                                         showAddEditNewsDialog = true
                                     },
                                     onEditClick = { news ->
                                         newsToEdit = news
                                         showAddEditNewsDialog = true
                                     },
                                     onDeleteClick = { id ->
                                         newsToDeleteId = id
                                     },
                                     onDetailClick = { news ->
                                         selectedNewsDetail = news
                                     }
                                 )


                            }
                        } else {
                            // --- SHOW GUEST / TAMU STANDARD HOMEPAGE ---
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .verticalScroll(rememberScrollState())
                                    .background(Color(0xFFF8FAFC))
                            ) {
                                Spacer(modifier = Modifier.height(16.dp))

                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(16.dp)
                                ) {
                                    Card(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(16.dp),
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary)
                                    ) {
                                        Column(modifier = Modifier.padding(24.dp)) {
                                            Text(
                                                "Pendidikan Guru TPQ (PGTPQ)",
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 20.sp,
                                                color = Color.White
                                            )
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Text(
                                                "Lembaga pendidikan formal bersanad tinggi untuk mencetak guru-guru Taman Pendidikan Al-Qur'an (TPQ) yang ahli tajwid, fasih, tartil, dan menguasai metodologi pengajaran praktis.",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = Color.White.copy(alpha = 0.85f)
                                            )
                                        }
                                    }

                                    Card(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(12.dp),
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.15f))
                                    ) {
                                        Column(modifier = Modifier.padding(16.dp)) {
                                            Text("Selamat Datang, Calon Guru TPQ!", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, fontSize = 15.sp)
                                            Spacer(modifier = Modifier.height(8.dp))
                                            Text(
                                                "Masuk ke portal akademik menggunakan kredensial Mahasiswa atau Dosen untuk mencatat kehadiran bimbingan, melakukan penilaian kompetensi membaca, dan melihat perkembangan akademik secara real-time.",
                                                style = MaterialTheme.typography.bodySmall,
                                                lineHeight = 18.sp
                                            )
                                        }
                                    }

                                    Card(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(16.dp),
                                        colors = CardDefaults.cardColors(containerColor = Color.White),
                                        border = BorderStroke(1.dp, Color(0xFFE2E8F0))
                                    ) {
                                        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                            Text("Kirim Pertanyaan / Konsultasi", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, fontSize = 15.sp)
                                            Text("Isi formulir berikut untuk berdiskusi dengan Admin Pendaftaran PGTPQ.", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                                            
                                     KabarTerkiniSection(
                                         newsItems = newsItems,
                                         isAdminPortal = isAdminPortal,
                                         onAddClick = {
                                             newsToEdit = null
                                             showAddEditNewsDialog = true
                                         },
                                         onEditClick = { news ->
                                             newsToEdit = news
                                             showAddEditNewsDialog = true
                                         },
                                         onDeleteClick = { id ->
                                             newsToDeleteId = id
                                         },
                                         onDetailClick = { news ->
                                             selectedNewsDetail = news
                                         }
                                     )

                                     Card(
                                         modifier = Modifier.fillMaxWidth(),
                                         shape = RoundedCornerShape(16.dp),
                                         colors = CardDefaults.cardColors(containerColor = Color.White),
                                         border = BorderStroke(1.dp, Color(0xFFE2E8F0))
                                     ) {
                                         Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                             Text("Kirim Pertanyaan / Konsultasi", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, fontSize = 15.sp)
                                             Text("Isi formulir berikut untuk berdiskusi dengan Admin Pendaftaran PGTPQ.", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                                             
                                             OutlinedTextField(
                                                 value = guestName,
                                                 onValueChange = { guestName = it },
                                                 label = { Text("Nama Lengkap") },
                                                 singleLine = true,
                                                 modifier = Modifier.fillMaxWidth().testTag("guest_form_name")
                                             )
                                            OutlinedTextField(
                                                value = guestContact,
                                                onValueChange = { guestContact = it },
                                                label = { Text("Nomor WhatsApp / HP") },
                                                singleLine = true,
                                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                                modifier = Modifier.fillMaxWidth().testTag("guest_form_contact")
                                            )
                                            
                                            var expandedInterest by remember { mutableStateOf(false) }
                                            val interestOptions = listOf("Pendaftaran Baru", "Biaya Pendidikan", "Kurikulum Belajar", "Metode Pengajaran")
                                            Box(modifier = Modifier.fillMaxWidth()) {
                                                OutlinedTextField(
                                                    value = guestInterest,
                                                    onValueChange = {},
                                                    readOnly = true,
                                                    label = { Text("Topik Konsultasi") },
                                                    trailingIcon = {
                                                        Icon(
                                                            imageVector = if (expandedInterest) Icons.Default.ArrowDropUp else Icons.Default.ArrowDropDown,
                                                            contentDescription = "Pilih Topik"
                                                        )
                                                    },
                                                    modifier = Modifier.fillMaxWidth().testTag("guest_form_topic")
                                                )
                                                Box(
                                                    modifier = Modifier
                                                        .matchParentSize()
                                                        .clickable { expandedInterest = !expandedInterest }
                                                )
                                            }
                                            DropdownMenu(
                                                expanded = expandedInterest,
                                                onDismissRequest = { expandedInterest = false },
                                                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp)
                                            ) {
                                                interestOptions.forEach { option ->
                                                    DropdownMenuItem(
                                                        text = { Text(option) },
                                                        onClick = {
                                                            guestInterest = option
                                                            expandedInterest = false
                                                        }
                                                    )
                                                }
                                            }
                                            
                                            OutlinedTextField(
                                                value = guestMessage,
                                                onValueChange = { guestMessage = it },
                                                label = { Text("Pesan Pertanyaan") },
                                                minLines = 3,
                                                modifier = Modifier.fillMaxWidth().testTag("guest_form_message")
                                            )
                                            
                                            val currentContext = LocalContext.current
                                            Button(
                                                onClick = {
                                                    if (guestName.isNotBlank() && guestContact.isNotBlank() && guestMessage.isNotBlank()) {
                                                        showInquirySubmittedDialog = true
                                                    } else {
                                                        Toast.makeText(currentContext, "Mohon lengkapi seluruh isian formulir", Toast.LENGTH_SHORT).show()
                                                    }
                                                },
                                                modifier = Modifier.fillMaxWidth().testTag("guest_form_submit"),
                                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                                            ) {
                                                Text("Kirim via WhatsApp Admin", fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(100.dp))
                            }
                        }
                    }
                        }
                    }

                    "Mahasiswa", "Alumni" -> {
                        // --- WHATSAPP-STYLED STUDENT DIRECTORY GROUPED BY ANGKATAN ---
                        val availableAngkatans = remember(students, customAddedGroups) {
                            val yearsFromStudents = students.map { it.entryYear }.filter { it.isNotBlank() }.distinct()
                            val defaultYears = listOf("2026", "2025", "2024", "2023", "2022", "2021")
                            (customAddedGroups + yearsFromStudents + defaultYears).distinct().sortedDescending()
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color(0xFFF0F2F5))
                        ) {
                            if (selectedAngkatanGroup == null) {
                                // === VIEW 1: WHATSAPP GROUPS LIST BY ANGKATAN ===
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(Color(0xFF04AA6D))
                                        .padding(horizontal = 16.dp, vertical = 12.dp)
                                ) {
                                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(38.dp)
                                                    .clip(CircleShape)
                                                    .background(Color.White.copy(alpha = 0.2f)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Groups,
                                                    contentDescription = "Grup Icon",
                                                    tint = Color.White,
                                                    modifier = Modifier.size(22.dp)
                                                )
                                            }
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = if (currentTabLabel == "Alumni") "Grup Alumni PGTPQ" else "Grup Mahasiswa PGTPQ",
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 17.sp,
                                                    color = Color.White
                                                )
                                                Text(
                                                    text = "Kategori Berdasarkan Angkatan / Grup",
                                                    fontSize = 12.sp,
                                                    color = Color.White.copy(alpha = 0.85f)
                                                )
                                            }
                                            if (isAdminPortal) {
                                                IconButton(
                                                    onClick = {
                                                        newGroupNameInput = ""
                                                        showAddStudentGroupDialog = true
                                                    },
                                                    modifier = Modifier
                                                        .clip(CircleShape)
                                                        .background(Color.White.copy(alpha = 0.25f))
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.GroupAdd,
                                                        contentDescription = "Tambah Grup",
                                                        tint = Color.White
                                                    )
                                                }
                                            }
                                        }

                                        // Search Capsule Bar
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(40.dp)
                                                .background(Color.White, RoundedCornerShape(20.dp))
                                                .padding(horizontal = 14.dp),
                                            contentAlignment = Alignment.CenterStart
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Search,
                                                    contentDescription = "Search",
                                                    tint = Color(0xFF04AA6D),
                                                    modifier = Modifier.size(18.dp)
                                                )
                                                Box(modifier = Modifier.weight(1f)) {
                                                    if (studentSearchQuery.isEmpty()) {
                                                        Text(
                                                            text = "Cari angkatan atau nama...",
                                                            color = Color(0xFF8696A0),
                                                            fontSize = 13.sp
                                                        )
                                                    }
                                                    BasicTextField(
                                                        value = studentSearchQuery,
                                                        onValueChange = { studentSearchQuery = it },
                                                        textStyle = TextStyle(
                                                            color = Color(0xFF111B21),
                                                            fontSize = 13.sp
                                                        ),
                                                        singleLine = true,
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .testTag("student_search_input")
                                                    )
                                                }
                                                if (studentSearchQuery.isNotEmpty()) {
                                                    IconButton(
                                                        onClick = { studentSearchQuery = "" },
                                                        modifier = Modifier.size(18.dp)
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Default.Close,
                                                            contentDescription = "Clear",
                                                            tint = Color.Gray,
                                                            modifier = Modifier.size(16.dp)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }

                                // List of Angkatan WhatsApp Groups
                                Box(modifier = Modifier.fillMaxSize()) {
                                    val filteredAngkatans = availableAngkatans.filter { year ->
                                        studentSearchQuery.isBlank() ||
                                        year.contains(studentSearchQuery, ignoreCase = true) ||
                                        students.any { s -> s.entryYear == year && (s.name.contains(studentSearchQuery, ignoreCase = true) || s.nim.contains(studentSearchQuery, ignoreCase = true)) }
                                    }

                                    if (filteredAngkatans.isEmpty()) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .padding(24.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Column(
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.SearchOff,
                                                    contentDescription = "Tidak ditemukan",
                                                    tint = Color.Gray,
                                                    modifier = Modifier.size(48.dp)
                                                )
                                                Text(
                                                    text = "Grup Tidak Ditemukan",
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color.Gray,
                                                    fontSize = 16.sp
                                                )
                                                Text(
                                                    text = "Tidak ada angkatan atau mahasiswa yang cocok dengan \"$studentSearchQuery\"",
                                                    color = Color.Gray.copy(alpha = 0.7f),
                                                    fontSize = 13.sp,
                                                    textAlign = TextAlign.Center
                                                )
                                            }
                                        }
                                    } else {
                                        LazyColumn(
                                            modifier = Modifier.fillMaxSize(),
                                            contentPadding = PaddingValues(bottom = 100.dp)
                                        ) {
                                            item {
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(horizontal = 16.dp, vertical = 10.dp),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text(
                                                        text = if (currentTabLabel == "Alumni") "GRUP ANGKATAN ALUMNI" else "GRUP ANGKATAN MAHASISWA",
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 12.sp,
                                                        color = Color(0xFF667781)
                                                    )
                                                    if (isAdminPortal) {
                                                        OutlinedButton(
                                                            onClick = {
                                                                newGroupNameInput = ""
                                                                showAddStudentGroupDialog = true
                                                            },
                                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                                            modifier = Modifier.height(30.dp),
                                                            border = BorderStroke(1.dp, Color(0xFF04AA6D)),
                                                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF04AA6D))
                                                        ) {
                                                            Icon(Icons.Default.GroupAdd, contentDescription = null, modifier = Modifier.size(14.dp))
                                                            Spacer(modifier = Modifier.width(4.dp))
                                                            Text("+ Tambah Grup", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                                        }
                                                    }
                                                }
                                            }

                                            items(filteredAngkatans) { angkatan ->
                                                val groupStudents = students.filter { it.entryYear == angkatan }
                                                val groupDisplayName = customGroupDisplayNames[angkatan] ?: if (angkatan.all { it.isDigit() }) "Grup Angkatan $angkatan" else if (angkatan.startsWith("Grup")) angkatan else "Grup $angkatan"

                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .background(Color.White)
                                                        .clickable {
                                                            selectedAngkatanGroup = angkatan
                                                            studentSearchQuery = ""
                                                        }
                                                        .padding(horizontal = 16.dp, vertical = 14.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    // WhatsApp Group Avatar Icon
                                                    Box(
                                                        modifier = Modifier
                                                            .size(52.dp)
                                                            .clip(CircleShape)
                                                            .background(Color(0xFF075E54)),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Default.Groups,
                                                            contentDescription = groupDisplayName,
                                                            tint = Color.White,
                                                            modifier = Modifier.size(28.dp)
                                                        )
                                                    }

                                                    Spacer(modifier = Modifier.width(14.dp))

                                                    Column(modifier = Modifier.weight(1f)) {
                                                        Row(
                                                            modifier = Modifier.fillMaxWidth(),
                                                            horizontalArrangement = Arrangement.SpaceBetween,
                                                            verticalAlignment = Alignment.CenterVertically
                                                        ) {
                                                            Text(
                                                                text = groupDisplayName,
                                                                fontWeight = FontWeight.Bold,
                                                                fontSize = 16.sp,
                                                                color = Color(0xFF111B21),
                                                                maxLines = 1,
                                                                overflow = TextOverflow.Ellipsis,
                                                                modifier = Modifier.weight(1f)
                                                            )

                                                            if (isAdminPortal) {
                                                                Spacer(modifier = Modifier.width(4.dp))
                                                                IconButton(
                                                                    onClick = {
                                                                        groupToRename = angkatan
                                                                        renameGroupNameInput = groupDisplayName
                                                                    },
                                                                    modifier = Modifier.size(32.dp)
                                                                ) {
                                                                    Icon(
                                                                        imageVector = Icons.Default.Edit,
                                                                        contentDescription = "Ubah Nama Grup",
                                                                        tint = Color(0xFF04AA6D),
                                                                        modifier = Modifier.size(18.dp)
                                                                    )
                                                                }
                                                            }

                                                            Spacer(modifier = Modifier.width(6.dp))

                                                            Box(
                                                                modifier = Modifier
                                                                    .clip(RoundedCornerShape(12.dp))
                                                                    .background(Color(0xFF04AA6D).copy(alpha = 0.15f))
                                                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                                                            ) {
                                                                Text(
                                                                    text = "${groupStudents.size} Mhs",
                                                                    fontSize = 11.sp,
                                                                    color = Color(0xFF04AA6D),
                                                                    fontWeight = FontWeight.Bold
                                                                )
                                                            }
                                                        }

                                                        Spacer(modifier = Modifier.height(4.dp))

                                                        Text(
                                                            text = if (groupStudents.isNotEmpty()) {
                                                                groupStudents.take(3).joinToString(", ") { it.name } + if (groupStudents.size > 3) "..." else ""
                                                            } else {
                                                                "Belum ada mahasiswa terdaftar"
                                                            },
                                                            fontSize = 13.sp,
                                                            color = Color(0xFF667781),
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                    }

                                                    Spacer(modifier = Modifier.width(8.dp))

                                                    Icon(
                                                        imageVector = Icons.Default.ChevronRight,
                                                        contentDescription = "Buka grup",
                                                        tint = Color(0xFF8696A0),
                                                        modifier = Modifier.size(20.dp)
                                                    )
                                                }

                                                HorizontalDivider(
                                                    modifier = Modifier.padding(start = 82.dp),
                                                    thickness = 0.5.dp,
                                                    color = Color(0xFFE9EDEF)
                                                )
                                            }
                                        }
                                    }

                                    if (canEditStudents) {
                                        FloatingActionButton(
                                            onClick = {
                                                studentToEdit = null
                                                showAddEditStudentDialog = true
                                            },
                                            containerColor = Color(0xFF04AA6D),
                                            contentColor = Color.White,
                                            shape = CircleShape,
                                            modifier = Modifier
                                                .align(Alignment.BottomEnd)
                                                .padding(bottom = 24.dp, end = 20.dp)
                                                .size(56.dp)
                                                .testTag("whatsapp_fab_add_student")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.PersonAdd,
                                                contentDescription = "Tambah Mahasiswa",
                                                modifier = Modifier.size(24.dp)
                                            )
                                        }
                                    }
                                }
                            } else {
                                // === VIEW 2: SELECTED ANGKATAN GROUP STUDENT MEMBERS LIST ===
                                val groupAngkatan = selectedAngkatanGroup!!
                                val groupStudents = students.filter { s ->
                                    s.entryYear == groupAngkatan && (
                                        studentSearchQuery.isBlank() ||
                                        s.name.contains(studentSearchQuery, ignoreCase = true) ||
                                        s.nim.contains(studentSearchQuery, ignoreCase = true)
                                    )
                                }

                                // WhatsApp Group Detail Header Bar
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(Color(0xFF04AA6D))
                                        .padding(horizontal = 8.dp, vertical = 10.dp)
                                ) {
                                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            IconButton(
                                                onClick = {
                                                    selectedAngkatanGroup = null
                                                    studentSearchQuery = ""
                                                }
                                            ) {
                                                Icon(
                                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                                    contentDescription = "Kembali ke daftar grup",
                                                    tint = Color.White
                                                )
                                            }

                                            Box(
                                                modifier = Modifier
                                                    .size(40.dp)
                                                    .clip(CircleShape)
                                                    .background(Color(0xFF075E54)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Groups,
                                                    contentDescription = "Grup Avatar",
                                                    tint = Color.White,
                                                    modifier = Modifier.size(24.dp)
                                                )
                                            }

                                            val groupTitle = customGroupDisplayNames[groupAngkatan] ?: if (groupAngkatan.all { it.isDigit() }) "Grup Angkatan $groupAngkatan" else if (groupAngkatan.startsWith("Grup")) groupAngkatan else "Grup $groupAngkatan"
                                            Column(modifier = Modifier.weight(1f)) {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Text(
                                                        text = groupTitle,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 16.sp,
                                                        color = Color.White,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis,
                                                        modifier = Modifier.weight(1f, fill = false)
                                                    )
                                                    if (isAdminPortal) {
                                                        Spacer(modifier = Modifier.width(4.dp))
                                                        IconButton(
                                                            onClick = {
                                                                groupToRename = groupAngkatan
                                                                renameGroupNameInput = groupTitle
                                                            },
                                                            modifier = Modifier.size(28.dp)
                                                        ) {
                                                            Icon(
                                                                imageVector = Icons.Default.Edit,
                                                                contentDescription = "Ubah Nama Grup",
                                                                tint = Color.White,
                                                                modifier = Modifier.size(16.dp)
                                                            )
                                                        }
                                                    }
                                                }
                                                Text(
                                                    text = "${groupStudents.size} Anggota • PGTPQ",
                                                    fontSize = 12.sp,
                                                    color = Color.White.copy(alpha = 0.85f)
                                                )
                                            }
                                        }

                                        // Capsule Search Bar inside Group
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(40.dp)
                                                .background(Color.White, RoundedCornerShape(20.dp))
                                                .padding(horizontal = 14.dp),
                                            contentAlignment = Alignment.CenterStart
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Search,
                                                    contentDescription = "Cari",
                                                    tint = Color(0xFF04AA6D),
                                                    modifier = Modifier.size(18.dp)
                                                )
                                                Box(modifier = Modifier.weight(1f)) {
                                                    if (studentSearchQuery.isEmpty()) {
                                                        Text(
                                                            text = "Cari nama/NIM di Angkatan $groupAngkatan...",
                                                            color = Color(0xFF8696A0),
                                                            fontSize = 13.sp
                                                        )
                                                    }
                                                    BasicTextField(
                                                        value = studentSearchQuery,
                                                        onValueChange = { studentSearchQuery = it },
                                                        textStyle = TextStyle(
                                                            color = Color(0xFF111B21),
                                                            fontSize = 13.sp
                                                        ),
                                                        singleLine = true,
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .testTag("group_student_search_input")
                                                    )
                                                }
                                                if (studentSearchQuery.isNotEmpty()) {
                                                    IconButton(
                                                        onClick = { studentSearchQuery = "" },
                                                        modifier = Modifier.size(18.dp)
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Default.Close,
                                                            contentDescription = "Hapus pencarian",
                                                            tint = Color.Gray,
                                                            modifier = Modifier.size(16.dp)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }

                                // Student Members List
                                Box(modifier = Modifier.fillMaxSize()) {
                                    if (groupStudents.isEmpty()) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .padding(24.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Column(
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.SearchOff,
                                                    contentDescription = "Kosong",
                                                    tint = Color.Gray,
                                                    modifier = Modifier.size(48.dp)
                                                )
                                                val emptyTitle = if (studentSearchQuery.isNotBlank()) "Mahasiswa Tidak Ditemukan" else "Belum Ada Mahasiswa"
                                                val emptyText = if (studentSearchQuery.isNotBlank()) {
                                                    "Tidak ada mahasiswa dengan nama/NIM \"$studentSearchQuery\" di Angkatan $groupAngkatan"
                                                } else {
                                                    "Belum ada mahasiswa terdaftar di Angkatan $groupAngkatan"
                                                }
                                                Text(
                                                    text = emptyTitle,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 16.sp,
                                                    color = Color.Gray
                                                )
                                                Text(
                                                    text = emptyText,
                                                    fontSize = 13.sp,
                                                    color = Color.Gray.copy(alpha = 0.7f),
                                                    textAlign = TextAlign.Center
                                                )
                                            }
                                        }
                                    } else {
                                        LazyColumn(
                                            modifier = Modifier.fillMaxSize(),
                                            contentPadding = PaddingValues(bottom = 100.dp)
                                        ) {
                                            item {
                                                Text(
                                                    text = "DAFTAR ANGGOTA ANGKATAN $groupAngkatan (${groupStudents.size})",
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 12.sp,
                                                    color = Color(0xFF667781),
                                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                                                )
                                            }

                                            items(groupStudents) { student ->
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .background(Color.White)
                                                        .clickable {
                                                            studentToEdit = student
                                                            showAddEditStudentDialog = true
                                                        }
                                                        .padding(horizontal = 16.dp, vertical = 12.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    val avatarBgColor = remember(student.nim) {
                                                        val colors = listOf(
                                                            Color(0xFF128C7E), Color(0xFF075E54), Color(0xFF34B7F1),
                                                            Color(0xFF25D366), Color(0xFFD84B37), Color(0xFFF1C40F),
                                                            Color(0xFF9B59B6), Color(0xFF34495E)
                                                        )
                                                        colors[student.nim.hashCode().coerceAtLeast(0) % colors.size]
                                                    }

                                                    Box(
                                                        modifier = Modifier
                                                            .size(48.dp)
                                                            .clip(CircleShape)
                                                            .background(avatarBgColor),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        if (student.avatarUrl.isNotBlank()) {
                                                            AsyncImage(
                                                                model = ImageRequest.Builder(LocalContext.current)
                                                                    .data(student.avatarUrl)
                                                                    .crossfade(true)
                                                                    .build(),
                                                                contentDescription = "Avatar",
                                                                contentScale = ContentScale.Crop,
                                                                modifier = Modifier.fillMaxSize()
                                                            )
                                                        } else {
                                                            val initials = if (student.name.isNotBlank()) {
                                                                student.name.trim().split(" ")
                                                                    .take(2)
                                                                    .mapNotNull { it.firstOrNull()?.toString() }
                                                                    .joinToString("")
                                                                    .uppercase()
                                                            } else "M"

                                                            Text(
                                                                text = initials,
                                                                fontWeight = FontWeight.Bold,
                                                                fontSize = 16.sp,
                                                                color = Color.White
                                                            )
                                                        }
                                                    }

                                                    Spacer(modifier = Modifier.width(14.dp))

                                                    Column(modifier = Modifier.weight(1f)) {
                                                        Row(
                                                            modifier = Modifier.fillMaxWidth(),
                                                            horizontalArrangement = Arrangement.SpaceBetween,
                                                            verticalAlignment = Alignment.CenterVertically
                                                        ) {
                                                            Text(
                                                                text = student.name,
                                                                fontWeight = FontWeight.Bold,
                                                                fontSize = 15.sp,
                                                                color = Color(0xFF111B21),
                                                                maxLines = 1,
                                                                overflow = TextOverflow.Ellipsis,
                                                                modifier = Modifier.weight(1f)
                                                            )

                                                            Spacer(modifier = Modifier.width(8.dp))

                                                            val rawStatus = student.status.ifBlank { "Aktif" }
                                                            val statusText = when (rawStatus.lowercase()) {
                                                                "aktif" -> "Aktif"
                                                                "lulus" -> "Lulus"
                                                                else -> "Non-Aktif"
                                                            }
                                                            val statusColor = when (statusText) {
                                                                "Aktif" -> Color(0xFF04AA6D)
                                                                "Lulus" -> Color(0xFF2563EB)
                                                                else -> Color.Gray
                                                            }
                                                            Box(
                                                                modifier = Modifier
                                                                    .clip(RoundedCornerShape(4.dp))
                                                                    .background(statusColor.copy(alpha = 0.15f))
                                                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                                                            ) {
                                                                Text(
                                                                    text = statusText,
                                                                    fontSize = 11.sp,
                                                                    fontWeight = FontWeight.Bold,
                                                                    color = statusColor
                                                                )
                                                            }
                                                        }

                                                        Spacer(modifier = Modifier.height(3.dp))

                                                        Row(
                                                            verticalAlignment = Alignment.CenterVertically,
                                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                        ) {
                                                            Icon(
                                                                imageVector = Icons.Default.DoneAll,
                                                                contentDescription = "Terkirim",
                                                                tint = Color(0xFF53BDEB),
                                                                modifier = Modifier.size(15.dp)
                                                            )
                                                            Text(
                                                                text = "NIM: ${student.nim} • ${student.classGroup}",
                                                                fontSize = 13.sp,
                                                                color = Color(0xFF667781),
                                                                maxLines = 1,
                                                                overflow = TextOverflow.Ellipsis
                                                            )
                                                        }
                                                    }
                                                }

                                                HorizontalDivider(
                                                    modifier = Modifier.padding(start = 78.dp),
                                                    thickness = 0.5.dp,
                                                    color = Color(0xFFE9EDEF)
                                                )
                                            }
                                        }
                                    }

                                    if (canEditStudents) {
                                        FloatingActionButton(
                                            onClick = {
                                                studentToEdit = null
                                                showAddEditStudentDialog = true
                                            },
                                            containerColor = Color(0xFF04AA6D),
                                            contentColor = Color.White,
                                            shape = CircleShape,
                                            modifier = Modifier
                                                .align(Alignment.BottomEnd)
                                                .padding(bottom = 24.dp, end = 20.dp)
                                                .size(56.dp)
                                                .testTag("whatsapp_fab_add_student")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.PersonAdd,
                                                contentDescription = "Tambah Mahasiswa",
                                                modifier = Modifier.size(24.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    "Pendaftaran" -> {
                        val pendaftaranTa = settings.find { it.key == "pendaftaran_ta" }?.value.orEmpty().ifBlank { "TA 2024 / 2025" }
                        val pendaftaranStatus = settings.find { it.key == "pendaftaran_status" }?.value.orEmpty().ifBlank { "Gelombang 2 DIBUKA" }
                        val pendaftaranTitle = settings.find { it.key == "pendaftaran_title" }?.value.orEmpty().ifBlank { "Pendaftaran Mahasiswa Baru PGTPQ" }
                        val pendaftaranDesc = settings.find { it.key == "pendaftaran_desc" }?.value.orEmpty().ifBlank { "Pendidikan Guru Taman Pendidikan Al-Qur'an dengan Kurikulum Bersanad Qiraati & Metodologi Pengajaran Modern." }
                        val pendaftaranSyaratStr = settings.find { it.key == "pendaftaran_syarat" }?.value.orEmpty().ifBlank {
                            "Fotokopi Ijazah Terakhir / KTP / Kartu Identitas\nPas foto terbaru ukuran 3x4 (2 lembar)\nMengisi Formulir Pendaftaran Online / Luring\nMengikuti Tes Pemetaan Kemampuan Baca Al-Qur'an\nBersedia mengikuti seluruh rangkaian perkuliahan PGTPQ"
                        }
                        val pendaftaranWa = settings.find { it.key == "pendaftaran_wa" }?.value.orEmpty().ifBlank { "6281234567890" }

                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color(0xFFF8FAFC))
                                .verticalScroll(rememberScrollState())
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            if (isAdminPortal) {
                                Card(
                                    modifier = Modifier.fillMaxWidth().testTag("admin_pendaftaran_banner"),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp).fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Icon(Icons.Default.AdminPanelSettings, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer)
                                            Text("Mode Admin: Kontrol Menu Pendaftaran", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MaterialTheme.colorScheme.onPrimaryContainer)
                                        }
                                        Button(
                                            onClick = { showAdminPendaftaranDialog = true },
                                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                        ) {
                                            Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(14.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Edit Info", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }

                            // Header Banner Card
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFF04AA6D))
                            ) {
                                Column(
                                    modifier = Modifier.padding(20.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(Color.White.copy(alpha = 0.2f))
                                                .padding(horizontal = 10.dp, vertical = 4.dp)
                                        ) {
                                            Text(
                                                text = pendaftaranTa,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 11.sp,
                                                color = Color.White
                                            )
                                        }

                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(Color(0xFFFFD700))
                                                .padding(horizontal = 10.dp, vertical = 4.dp)
                                        ) {
                                            Text(
                                                text = pendaftaranStatus,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 11.sp,
                                                color = Color(0xFF111B21)
                                            )
                                        }
                                    }

                                    Text(
                                        text = pendaftaranTitle,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 20.sp,
                                        color = Color.White
                                    )

                                    Text(
                                        text = pendaftaranDesc,
                                        fontSize = 13.sp,
                                        color = Color.White.copy(alpha = 0.9f),
                                        lineHeight = 18.sp
                                    )
                                }
                            }

                            // Info Program & Syarat Card
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                border = BorderStroke(1.dp, Color(0xFFE2E8F0))
                            ) {
                                Column(
                                    modifier = Modifier.padding(18.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.CheckCircle,
                                            contentDescription = "Persyaratan",
                                            tint = Color(0xFF04AA6D),
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Text(
                                            text = "Syarat & Ketentuan Pendaftaran",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.sp,
                                            color = Color(0xFF0F172A)
                                        )
                                    }

                                    val requirements = pendaftaranSyaratStr.lines().filter { it.isNotBlank() }

                                    requirements.forEach { req ->
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalAlignment = Alignment.Top
                                        ) {
                                            Text(
                                                text = "•",
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFF04AA6D)
                                            )
                                            Text(
                                                text = req,
                                                fontSize = 13.sp,
                                                color = Color(0xFF334155),
                                                lineHeight = 18.sp
                                            )
                                        }
                                    }
                                }
                            }

                            // Interactive Registration Form (11 Fields Connected to Google Sheets)
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                border = BorderStroke(1.dp, Color(0xFFE2E8F0))
                            ) {
                                Column(
                                    modifier = Modifier.padding(20.dp),
                                    verticalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.AssignmentInd,
                                            contentDescription = "Formulir Pendaftaran",
                                            tint = Color(0xFF04AA6D),
                                            modifier = Modifier.size(24.dp)
                                        )
                                        Column {
                                            Text(
                                                text = "Formulir Pendaftaran PGTPQ",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 16.sp,
                                                color = Color(0xFF0F172A)
                                            )
                                            Text(
                                                text = "Tersambung langsung ke Database & Google Sheets",
                                                fontSize = 11.sp,
                                                color = Color(0xFF04AA6D),
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                    }

                                    Text(
                                        text = "Isi seluruh data calon mahasiswa secara akurat. Data yang Anda kirim akan otomatis tersimpan dan terhubung ke spreadsheet Google Sheets PGTPQ.",
                                        fontSize = 12.sp,
                                        color = Color.Gray,
                                        lineHeight = 16.sp
                                    )

                                    Divider(color = Color(0xFFF1F5F9))

                                    // 1. Nama Lengkap (Sesuai KTP)
                                    OutlinedTextField(
                                        value = regNamaLengkap,
                                        onValueChange = { regNamaLengkap = it },
                                        label = { Text("1. Nama Lengkap (Sesuai KTP)") },
                                        singleLine = true,
                                        shape = RoundedCornerShape(14.dp),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = Color(0xFF04AA6D),
                                            unfocusedBorderColor = Color(0xFFCBD5E1)
                                        ),
                                        modifier = Modifier.fillMaxWidth().testTag("pendaftaran_nama_lengkap")
                                    )

                                    // Row for Tempat Lahir & Tanggal Lahir
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        // 2. Tempat Lahir
                                        OutlinedTextField(
                                            value = regTempatLahir,
                                            onValueChange = { regTempatLahir = it },
                                            label = { Text("2. Tempat Lahir") },
                                            singleLine = true,
                                            shape = RoundedCornerShape(14.dp),
                                            colors = OutlinedTextFieldDefaults.colors(
                                                focusedBorderColor = Color(0xFF04AA6D),
                                                unfocusedBorderColor = Color(0xFFCBD5E1)
                                            ),
                                            modifier = Modifier.weight(1f).testTag("pendaftaran_tempat_lahir")
                                        )

                                        // 3. Tanggal Lahir
                                        OutlinedTextField(
                                            value = regTanggalLahir,
                                            onValueChange = { regTanggalLahir = it },
                                            label = { Text("3. Tgl Lahir (TGL/BLN/THN)") },
                                            placeholder = { Text("DD/MM/YYYY") },
                                            singleLine = true,
                                            shape = RoundedCornerShape(14.dp),
                                            colors = OutlinedTextFieldDefaults.colors(
                                                focusedBorderColor = Color(0xFF04AA6D),
                                                unfocusedBorderColor = Color(0xFFCBD5E1)
                                            ),
                                            modifier = Modifier.weight(1f).testTag("pendaftaran_tanggal_lahir")
                                        )
                                    }

                                    // 4. Jenis Kelamin
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text(
                                            text = "4. Jenis Kelamin",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = Color(0xFF475569)
                                        )
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            FilterChip(
                                                selected = regJenisKelamin == "Laki-laki",
                                                onClick = { regJenisKelamin = "Laki-laki" },
                                                label = { Text("Laki-laki") },
                                                shape = RoundedCornerShape(14.dp),
                                                leadingIcon = {
                                                    if (regJenisKelamin == "Laki-laki") {
                                                        Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                                                    }
                                                },
                                                modifier = Modifier.weight(1f)
                                            )
                                            FilterChip(
                                                selected = regJenisKelamin == "Perempuan",
                                                onClick = { regJenisKelamin = "Perempuan" },
                                                label = { Text("Perempuan") },
                                                shape = RoundedCornerShape(14.dp),
                                                leadingIcon = {
                                                    if (regJenisKelamin == "Perempuan") {
                                                        Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                                                    }
                                                },
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                    }

                                    // 5. Alamat Lengkap
                                    OutlinedTextField(
                                        value = regAlamat,
                                        onValueChange = { regAlamat = it },
                                        label = { Text("5. Alamat Lengkap") },
                                        minLines = 2,
                                        shape = RoundedCornerShape(14.dp),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = Color(0xFF04AA6D),
                                            unfocusedBorderColor = Color(0xFFCBD5E1)
                                        ),
                                        modifier = Modifier.fillMaxWidth().testTag("pendaftaran_alamat")
                                    )

                                    // Row for Kortan (Kecamatan) & Pendidikan Terakhir
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        // 6. Kortan (Kecamatan)
                                        OutlinedTextField(
                                            value = regKortanKecamatan,
                                            onValueChange = { regKortanKecamatan = it },
                                            label = { Text("6. Kortan (Kecamatan)") },
                                            singleLine = true,
                                            shape = RoundedCornerShape(14.dp),
                                            colors = OutlinedTextFieldDefaults.colors(
                                                focusedBorderColor = Color(0xFF04AA6D),
                                                unfocusedBorderColor = Color(0xFFCBD5E1)
                                            ),
                                            modifier = Modifier.weight(1f).testTag("pendaftaran_kortan")
                                        )

                                        // 7. Pendidikan Terakhir
                                        var expandedEdu by remember { mutableStateOf(false) }
                                        val eduOptions = listOf("SMA/SMK/MA", "D3", "S1", "S2", "Lainnya")
                                        Box(modifier = Modifier.weight(1f)) {
                                            OutlinedTextField(
                                                value = regPendidikanTerakhir,
                                                onValueChange = {},
                                                readOnly = true,
                                                label = { Text("7. Pendidikan Terakhir") },
                                                shape = RoundedCornerShape(14.dp),
                                                colors = OutlinedTextFieldDefaults.colors(
                                                    focusedBorderColor = Color(0xFF04AA6D),
                                                    unfocusedBorderColor = Color(0xFFCBD5E1)
                                                ),
                                                trailingIcon = {
                                                    Icon(
                                                        imageVector = if (expandedEdu) Icons.Default.ArrowDropUp else Icons.Default.ArrowDropDown,
                                                        contentDescription = null
                                                    )
                                                },
                                                modifier = Modifier.fillMaxWidth().testTag("pendaftaran_pendidikan")
                                            )
                                            Box(
                                                modifier = Modifier
                                                    .matchParentSize()
                                                    .clickable { expandedEdu = !expandedEdu }
                                            )
                                            DropdownMenu(
                                                expanded = expandedEdu,
                                                onDismissRequest = { expandedEdu = false }
                                            ) {
                                                eduOptions.forEach { edu ->
                                                    DropdownMenuItem(
                                                        text = { Text(edu) },
                                                        onClick = {
                                                            regPendidikanTerakhir = edu
                                                            expandedEdu = false
                                                        }
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    // 8. Nomor WhatsApp
                                    OutlinedTextField(
                                        value = regNomorWa,
                                        onValueChange = { regNomorWa = it },
                                        label = { Text("8. Nomor WhatsApp (HP Aktif)") },
                                        singleLine = true,
                                        shape = RoundedCornerShape(14.dp),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = Color(0xFF04AA6D),
                                            unfocusedBorderColor = Color(0xFFCBD5E1)
                                        ),
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                        modifier = Modifier.fillMaxWidth().testTag("pendaftaran_nomor_wa")
                                    )

                                    // Row for Nama Ayah & Nama Ibu
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        // 9. Nama Ayah
                                        OutlinedTextField(
                                            value = regNamaAyah,
                                            onValueChange = { regNamaAyah = it },
                                            label = { Text("9. Nama Ayah") },
                                            singleLine = true,
                                            shape = RoundedCornerShape(14.dp),
                                            colors = OutlinedTextFieldDefaults.colors(
                                                focusedBorderColor = Color(0xFF04AA6D),
                                                unfocusedBorderColor = Color(0xFFCBD5E1)
                                            ),
                                            modifier = Modifier.weight(1f).testTag("pendaftaran_nama_ayah")
                                        )

                                        // 10. Nama Ibu
                                        OutlinedTextField(
                                            value = regNamaIbu,
                                            onValueChange = { regNamaIbu = it },
                                            label = { Text("10. Nama Ibu") },
                                            singleLine = true,
                                            shape = RoundedCornerShape(14.dp),
                                            colors = OutlinedTextFieldDefaults.colors(
                                                focusedBorderColor = Color(0xFF04AA6D),
                                                unfocusedBorderColor = Color(0xFFCBD5E1)
                                            ),
                                            modifier = Modifier.weight(1f).testTag("pendaftaran_nama_ibu")
                                        )
                                    }

                                    // 11. Alasan/Motivasi Mengikuti PGTPQ
                                    OutlinedTextField(
                                        value = regAlasanMotivasi,
                                        onValueChange = { regAlasanMotivasi = it },
                                        label = { Text("11. Alasan / Motivasi Mengikuti PGTPQ") },
                                        minLines = 3,
                                        shape = RoundedCornerShape(14.dp),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = Color(0xFF04AA6D),
                                            unfocusedBorderColor = Color(0xFFCBD5E1)
                                        ),
                                        modifier = Modifier.fillMaxWidth().testTag("pendaftaran_alasan_motivasi")
                                    )

                                    // 12. Lampiran Pas Foto / Berkas Identitas (Galeri / File)
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text(
                                            text = "12. Lampiran Pas Foto / Berkas Identitas (Galeri / File)",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = Color(0xFF475569)
                                        )
                                        OutlinedButton(
                                            onClick = { regDocPicker.launch("image/*") },
                                            modifier = Modifier.fillMaxWidth().testTag("pendaftaran_pick_doc_button"),
                                            shape = RoundedCornerShape(14.dp),
                                            border = BorderStroke(1.dp, Color(0xFF04AA6D))
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Folder,
                                                contentDescription = "Pilih Berkas dari Galeri/File",
                                                tint = Color(0xFF04AA6D),
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = if (regDocUri == null) "Pilih Pas Foto / Berkas Identitas dari Galeri/File" else "Berkas Terlampir (Klik untuk Ganti)",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.sp,
                                                color = Color(0xFF04AA6D)
                                            )
                                        }
                                        if (regDocUri != null) {
                                            Card(
                                                modifier = Modifier.fillMaxWidth().height(90.dp),
                                                shape = RoundedCornerShape(8.dp),
                                                colors = CardDefaults.cardColors(containerColor = Color(0xFFECFDF5))
                                            ) {
                                                Box(modifier = Modifier.fillMaxSize().padding(8.dp)) {
                                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                                        AsyncImage(
                                                            model = ImageRequest.Builder(LocalContext.current)
                                                                .data(regDocUri)
                                                                .crossfade(true)
                                                                .build(),
                                                            contentDescription = "Lampiran Foto",
                                                            modifier = Modifier.size(70.dp).clip(RoundedCornerShape(6.dp)),
                                                            contentScale = ContentScale.Crop
                                                        )
                                                        Column {
                                                            Text("Foto / Dokumen Disisipkan", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color(0xFF065F46))
                                                            Text("Siap dikirim dari galeri/file lokal", fontSize = 11.sp, color = Color(0xFF047857))
                                                        }
                                                    }
                                                    IconButton(
                                                        onClick = { regDocUri = null },
                                                        modifier = Modifier.align(Alignment.TopEnd)
                                                    ) {
                                                        Icon(Icons.Default.Close, contentDescription = "Batal", tint = Color.Gray, modifier = Modifier.size(16.dp))
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    val currentContext = LocalContext.current
                                    Button(
                                        onClick = {
                                            if (regNamaLengkap.isNotBlank() && regNomorWa.isNotBlank()) {
                                                viewModel.submitRegistration(
                                                    namaLengkap = regNamaLengkap,
                                                    tempatLahir = regTempatLahir,
                                                    tanggalLahir = regTanggalLahir,
                                                    jenisKelamin = regJenisKelamin,
                                                    alamat = regAlamat,
                                                    kortanKecamatan = regKortanKecamatan,
                                                    pendidikanTerakhir = regPendidikanTerakhir,
                                                    nomorWa = regNomorWa,
                                                    namaAyah = regNamaAyah,
                                                    namaIbu = regNamaIbu,
                                                    alasanMotivasi = regAlasanMotivasi
                                                )
                                                showInquirySubmittedDialog = true
                                                // Clear form after submission
                                                regNamaLengkap = ""
                                                regTempatLahir = ""
                                                regTanggalLahir = ""
                                                regAlamat = ""
                                                regKortanKecamatan = ""
                                                regNomorWa = ""
                                                regNamaAyah = ""
                                                regNamaIbu = ""
                                                regAlasanMotivasi = ""
                                            } else {
                                                Toast.makeText(currentContext, "Mohon lengkapi Nama Lengkap dan Nomor WhatsApp", Toast.LENGTH_SHORT).show()
                                            }
                                        },
                                        modifier = Modifier.fillMaxWidth().testTag("pendaftaran_form_submit"),
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF04AA6D))
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Send,
                                            contentDescription = "Kirim",
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Kirim Formulir Pendaftaran", fontWeight = FontWeight.Bold)
                                    }

                                    // WhatsApp Direct Contact Button
                                    Button(
                                        onClick = {
                                            val cleanWa = pendaftaranWa.replace(Regex("[^0-9]"), "")
                                            val formattedWa = if (cleanWa.startsWith("0")) "62" + cleanWa.substring(1) else cleanWa
                                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/$formattedWa?text=Assalamu'alaikum,%20saya%20ingin%20bertanya%20mengenai%20Pendaftaran%20Mahasiswa%20Baru%20PGTPQ"))
                                            currentContext.startActivity(intent)
                                        },
                                        modifier = Modifier.fillMaxWidth().testTag("pendaftaran_wa_button"),
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF25D366))
                                    ) {
                                        Icon(
                                            imageVector = WhatsAppIconVector,
                                            contentDescription = "WhatsApp Admin",
                                            tint = Color.White,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Hubungi Admin via WA", color = Color.White, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(100.dp))
                        }
                    }

                    "Absensi", "Absen" -> {
                        if (isDosenPortal || isAdminPortal) {
                            AdminDosenAbsensiSection(
                                students = students,
                                attendance = attendance,
                                viewModel = viewModel
                            )
                        } else {
                            // --- TAB: ABSENSI (MAHASISWA & PUBLIK) --- 2 SLET: Presensi Kehadiran & Riwayat
                            val student = loggedInStudent ?: students.firstOrNull()
                            if (student != null) {
                                var selectedMahasiswaSubTab by remember { mutableStateOf(0) } // 0: Slet 1 (Presensi Kehadiran), 1: Slet 2 (Riwayat)
                                var selectedSessionName by remember { mutableStateOf("Pekan Ke-1 (Hari Minggu - Kajian Tajwid & Gharib)") }
                                var selectedStatus by remember { mutableStateOf("Hadir") }
                                var notesText by remember { mutableStateOf("") }
                                var sessionPin by remember { mutableStateOf("") }
                                var riwayatSearchQuery by remember { mutableStateOf("") }
                                var isPresensiSubmitted by remember { mutableStateOf(false) }

                                val context = LocalContext.current
                                val todayFormatted = remember {
                                    try {
                                        java.text.SimpleDateFormat("EEEE, dd MMMM yyyy", java.util.Locale("id", "ID")).format(java.util.Date())
                                    } catch (e: Exception) {
                                        "Hari Ini"
                                    }
                                }
                                val todayDateOnly = remember {
                                    try {
                                        java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(java.util.Date())
                                    } catch (e: Exception) {
                                        "2026-08-04"
                                    }
                                }

                                val studentAttendance = attendance.filter { it.studentNim == student.nim }
                                val totalHadir = studentAttendance.count { it.status == "Hadir" }
                                val totalIzin = studentAttendance.count { it.status == "Izin" || it.status == "Sakit" }
                                val totalClass = studentAttendance.size
                                val percent = if (totalClass > 0) (totalHadir.toFloat() / totalClass * 100).toInt() else 100

                                val todayRecorded = studentAttendance.firstOrNull { it.date == todayDateOnly || (it.sessionName == selectedSessionName && it.date == todayDateOnly) }

                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    // Header Title
                                    Column(modifier = Modifier.fillMaxWidth()) {
                                        Text(
                                            "Absensi Mahasiswa",
                                            fontWeight = FontWeight.Bold,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            "Fitur presensi mingguan (setiap hari Minggu) & rekapitulasi riwayat perkuliahan.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color.Gray
                                        )
                                    }

                                    // --- 2 SLET SUB-TABS (Slet 1: Presensi Kehadiran, Slet 2: Riwayat) ---
                                    TabRow(
                                        selectedTabIndex = selectedMahasiswaSubTab,
                                        containerColor = Color.Transparent,
                                        contentColor = MaterialTheme.colorScheme.primary,
                                        divider = { HorizontalDivider(color = Color.LightGray.copy(alpha = 0.3f)) }
                                    ) {
                                        Tab(
                                            selected = selectedMahasiswaSubTab == 0,
                                            onClick = { selectedMahasiswaSubTab = 0 },
                                            text = {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.TouchApp,
                                                        contentDescription = null,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                    Text("Presensi Kehadiran", fontWeight = FontWeight.Bold)
                                                }
                                            }
                                        )
                                        Tab(
                                            selected = selectedMahasiswaSubTab == 1,
                                            onClick = { selectedMahasiswaSubTab = 1 },
                                            text = {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.History,
                                                        contentDescription = null,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                    Text("Riwayat", fontWeight = FontWeight.Bold)
                                                }
                                            }
                                        )
                                    }

                                    when (selectedMahasiswaSubTab) {
                                        0 -> {
                                            // ==================== SLET 1: PRESENSI KEHADIRAN ====================
                                            Column(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .verticalScroll(rememberScrollState()),
                                                verticalArrangement = Arrangement.spacedBy(16.dp)
                                            ) {
                                                // Card Profile & Tanggal Sesi
                                                Card(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    shape = RoundedCornerShape(16.dp),
                                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f))
                                                ) {
                                                    Row(
                                                        modifier = Modifier.padding(16.dp),
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.SpaceBetween
                                                    ) {
                                                        Column {
                                                            Text(
                                                                student.name,
                                                                fontWeight = FontWeight.Bold,
                                                                fontSize = 16.sp,
                                                                color = MaterialTheme.colorScheme.primary
                                                            )
                                                            Text(
                                                                "NIM: ${student.nim} • Kelas: ${student.classGroup}",
                                                                fontSize = 12.sp,
                                                                color = Color.DarkGray
                                                            )
                                                        }
                                                        Box(
                                                            modifier = Modifier
                                                                .clip(RoundedCornerShape(8.dp))
                                                                .background(MaterialTheme.colorScheme.primary)
                                                                .padding(horizontal = 10.dp, vertical = 6.dp)
                                                        ) {
                                                            Text(
                                                                todayFormatted,
                                                                color = Color.White,
                                                                fontWeight = FontWeight.SemiBold,
                                                                fontSize = 11.sp
                                                            )
                                                        }
                                                    }
                                                }

                                                if (todayRecorded != null || isPresensiSubmitted) {
                                                    Card(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        shape = RoundedCornerShape(16.dp),
                                                        colors = CardDefaults.cardColors(containerColor = Color(0xFFD1E7DD))
                                                    ) {
                                                        Column(
                                                            modifier = Modifier.padding(20.dp),
                                                            horizontalAlignment = Alignment.CenterHorizontally,
                                                            verticalArrangement = Arrangement.spacedBy(10.dp)
                                                        ) {
                                                            Icon(
                                                                imageVector = Icons.Default.CheckCircle,
                                                                contentDescription = "Success",
                                                                tint = Color(0xFF0F5132),
                                                                modifier = Modifier.size(48.dp)
                                                            )
                                                            Text(
                                                                "Presensi Hari Ini Berhasil Terekam!",
                                                                fontWeight = FontWeight.Bold,
                                                                fontSize = 16.sp,
                                                                color = Color(0xFF0F5132),
                                                                textAlign = TextAlign.Center
                                                            )
                                                            Text(
                                                                "Status Kehadiran: ${todayRecorded?.status ?: selectedStatus}\nSesi: ${todayRecorded?.sessionName ?: selectedSessionName}",
                                                                fontSize = 13.sp,
                                                                color = Color(0xFF146C43),
                                                                textAlign = TextAlign.Center
                                                            )
                                                            Button(
                                                                onClick = { selectedMahasiswaSubTab = 1 },
                                                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0F5132)),
                                                                shape = RoundedCornerShape(10.dp)
                                                            ) {
                                                                Icon(Icons.Default.ListAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                                                                Spacer(modifier = Modifier.width(6.dp))
                                                                Text("Lihat Riwayat Presensi")
                                                            }
                                                        }
                                                    }
                                                }

                                                // Form Presensi Mandiri
                                                Card(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    shape = RoundedCornerShape(16.dp),
                                                    colors = CardDefaults.cardColors(containerColor = Color.White),
                                                    elevation = CardDefaults.cardElevation(2.dp)
                                                ) {
                                                    Column(
                                                        modifier = Modifier.padding(16.dp),
                                                        verticalArrangement = Arrangement.spacedBy(14.dp)
                                                    ) {
                                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                                            Icon(
                                                                Icons.Default.EditNote,
                                                                contentDescription = null,
                                                                tint = MaterialTheme.colorScheme.primary,
                                                                modifier = Modifier.size(24.dp)
                                                            )
                                                            Spacer(modifier = Modifier.width(8.dp))
                                                            Text(
                                                                "Form Presensi Perkuliahan Mandiri",
                                                                fontWeight = FontWeight.Bold,
                                                                fontSize = 15.sp,
                                                                color = MaterialTheme.colorScheme.primary
                                                            )
                                                        }

                                                        // Dropdown / Selection Sesi Perkuliahan
                                                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                                            Text("Pilih Pekan / Sesi Perkuliahan Minggu:", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                                            val rawSessionsSetting = settings.find { it.key == "sesi_perkuliahan_list" }?.value
                                                            val sessionOptions = remember(rawSessionsSetting) {
                                                                if (!rawSessionsSetting.isNullOrBlank()) {
                                                                    rawSessionsSetting.split("\n").map { it.trim() }.filter { it.isNotEmpty() }
                                                                } else {
                                                                    listOf(
                                                                        "Pekan Ke-1 (Hari Minggu - Kajian Tajwid & Gharib)",
                                                                        "Pekan Ke-2 (Hari Minggu - Setoran Hafalan & Mabin)",
                                                                        "Pekan Ke-3 (Hari Minggu - Praktikum Qira'ah & Makhraj)",
                                                                        "Pekan Ke-4 (Hari Minggu - Kuliah Umum & Evaluasi)"
                                                                    )
                                                                }
                                                            }
                                                            sessionOptions.forEach { opt ->
                                                                Card(
                                                                    modifier = Modifier
                                                                        .fillMaxWidth()
                                                                        .clickable { selectedSessionName = opt },
                                                                    shape = RoundedCornerShape(8.dp),
                                                                    colors = CardDefaults.cardColors(
                                                                        containerColor = if (selectedSessionName == opt)
                                                                            MaterialTheme.colorScheme.primaryContainer
                                                                        else Color(0xFFF8FAFC)
                                                                    ),
                                                                    border = BorderStroke(
                                                                        1.dp,
                                                                        if (selectedSessionName == opt) MaterialTheme.colorScheme.primary else Color.LightGray.copy(alpha = 0.5f)
                                                                    )
                                                                ) {
                                                                    Row(
                                                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                                                        verticalAlignment = Alignment.CenterVertically
                                                                    ) {
                                                                        RadioButton(
                                                                            selected = (selectedSessionName == opt),
                                                                            onClick = { selectedSessionName = opt }
                                                                        )
                                                                        Spacer(modifier = Modifier.width(6.dp))
                                                                        Text(
                                                                            opt,
                                                                            fontSize = 13.sp,
                                                                            fontWeight = if (selectedSessionName == opt) FontWeight.Bold else FontWeight.Normal
                                                                        )
                                                                    }
                                                                }
                                                            }
                                                        }

                                                        // Status Kehadiran Selector (Hadir, Izin, Sakit)
                                                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                                            Text("Status Kehadiran Anda:", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                                            Row(
                                                                modifier = Modifier.fillMaxWidth(),
                                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                            ) {
                                                                listOf("Hadir", "Izin", "Sakit").forEach { st ->
                                                                    val isSelected = selectedStatus == st
                                                                    val (chipBg, chipFg) = when (st) {
                                                                        "Hadir" -> Color(0xFFD1E7DD) to Color(0xFF0F5132)
                                                                        "Izin" -> Color(0xFFFFF3CD) to Color(0xFF664D03)
                                                                        else -> Color(0xFFCFE2FF) to Color(0xFF084298)
                                                                    }
                                                                    Card(
                                                                        modifier = Modifier
                                                                            .weight(1f)
                                                                            .clickable { selectedStatus = st },
                                                                        shape = RoundedCornerShape(10.dp),
                                                                        colors = CardDefaults.cardColors(
                                                                            containerColor = if (isSelected) chipBg else Color(0xFFF1F5F9)
                                                                        ),
                                                                        border = BorderStroke(
                                                                            if (isSelected) 2.dp else 1.dp,
                                                                            if (isSelected) chipFg else Color.Transparent
                                                                        )
                                                                    ) {
                                                                        Box(
                                                                            modifier = Modifier
                                                                                .fillMaxWidth()
                                                                                .padding(vertical = 10.dp),
                                                                            contentAlignment = Alignment.Center
                                                                        ) {
                                                                            Text(
                                                                                st,
                                                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                                                color = if (isSelected) chipFg else Color.DarkGray,
                                                                                fontSize = 13.sp
                                                                            )
                                                                        }
                                                                    }
                                                                }
                                                            }
                                                        }

                                                        // Optional Notes
                                                        if (selectedStatus != "Hadir") {
                                                            OutlinedTextField(
                                                                value = notesText,
                                                                onValueChange = { notesText = it },
                                                                label = { Text("Keterangan / Alasan ($selectedStatus)") },
                                                                placeholder = { Text("Contoh: Keperluan keluarga / Demam") },
                                                                modifier = Modifier.fillMaxWidth(),
                                                                shape = RoundedCornerShape(10.dp),
                                                                singleLine = true
                                                            )
                                                        }

                                                        // Validation PIN
                                                        val activeDosenPin = settings.find { it.key == "absen_dosen_pin" }?.value.orEmpty().ifBlank { "1234" }
                                                        OutlinedTextField(
                                                            value = sessionPin,
                                                            onValueChange = { sessionPin = it },
                                                            label = { Text("PIN / Kode Absen Dosen") },
                                                            placeholder = { Text("Kode PIN Dosen (PIN Aktif: $activeDosenPin)") },
                                                            leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(20.dp)) },
                                                            modifier = Modifier.fillMaxWidth(),
                                                            shape = RoundedCornerShape(10.dp),
                                                            singleLine = true
                                                        )

                                                        // Submit Button
                                                        Button(
                                                            onClick = {
                                                                if (sessionPin.isNotBlank() && sessionPin.trim() != activeDosenPin.trim()) {
                                                                    Toast.makeText(context, "PIN / Kode Absen Dosen tidak sesuai! Kode PIN aktif Dosen: $activeDosenPin", Toast.LENGTH_LONG).show()
                                                                    return@Button
                                                                }
                                                                val existingAtt = attendance.find { it.studentNim == student.nim && (it.date == todayDateOnly || it.sessionName == selectedSessionName) }
                                                                val newAtt = com.example.data.model.Attendance(
                                                                    id = existingAtt?.id ?: 0,
                                                                    studentNim = student.nim,
                                                                    date = todayDateOnly,
                                                                    status = selectedStatus,
                                                                    sessionName = selectedSessionName
                                                                )
                                                                viewModel.saveAttendance(newAtt)
                                                                isPresensiSubmitted = true
                                                                Toast.makeText(context, "Presensi $selectedStatus berhasil dikirim!", Toast.LENGTH_SHORT).show()
                                                            },
                                                            modifier = Modifier
                                                                .fillMaxWidth()
                                                                .height(50.dp),
                                                            shape = RoundedCornerShape(12.dp),
                                                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                                                        ) {
                                                            Icon(Icons.Default.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                                                            Spacer(modifier = Modifier.width(8.dp))
                                                            Text("Kirim Presensi Kehadiran", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                                        }
                                                    }
                                                }

                                                Spacer(modifier = Modifier.height(80.dp))
                                            }
                                        }
                                        1 -> {
                                            // ==================== SLET 2: RIWAYAT ====================
                                            Column(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .verticalScroll(rememberScrollState()),
                                                verticalArrangement = Arrangement.spacedBy(16.dp)
                                            ) {
                                                // Prepare display history data (use studentAttendance if available, or default sample matching design)
                                                data class StudentHistoryItem(
                                                    val sessionNumber: Int,
                                                    val title: String,
                                                    val status: String,
                                                    val dateText: String,
                                                    val timeText: String
                                                )

                                                val historyItems = if (studentAttendance.isNotEmpty()) {
                                                    studentAttendance.mapIndexed { index, att ->
                                                        val num = studentAttendance.size - index
                                                        val sTitle = if (att.sessionName.isNotBlank()) att.sessionName else "Pertemuan $num"
                                                        val dText = if (att.date.isNotBlank()) att.date else "15 Juli 2026"
                                                        StudentHistoryItem(
                                                            sessionNumber = num,
                                                            title = sTitle,
                                                            status = att.status.ifBlank { "Hadir" },
                                                            dateText = dText,
                                                            timeText = "08.00 – 09.30"
                                                        )
                                                    }
                                                } else {
                                                    listOf(
                                                        StudentHistoryItem(3, "Pertemuan 3 – Sifatul Huruf", "Hadir", "15 Juli 2026", "08.00 – 09.30"),
                                                        StudentHistoryItem(2, "Pertemuan 2 – Makharijul Huruf", "Hadir", "08 Juli 2026", "08.00 – 09.30"),
                                                        StudentHistoryItem(1, "Pertemuan 1 – Pengantar Tajwid", "Hadir", "01 Juli 2026", "08.00 – 09.30")
                                                    )
                                                }

                                                val displayHadir = historyItems.count { it.status == "Hadir" }
                                                val displayIzin = historyItems.count { it.status == "Izin" || it.status == "Sakit" }
                                                val displayTotal = historyItems.size
                                                val displayRatio = if (displayTotal > 0) (displayHadir.toFloat() / displayTotal * 100).toInt() else 100

                                                val filteredHistory = historyItems.filter { item ->
                                                    item.title.contains(riwayatSearchQuery, ignoreCase = true) ||
                                                            item.dateText.contains(riwayatSearchQuery, ignoreCase = true) ||
                                                            item.status.contains(riwayatSearchQuery, ignoreCase = true)
                                                }

                                                // Top Rekapitulasi Kehadiran Card
                                                Card(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    shape = RoundedCornerShape(16.dp),
                                                    colors = CardDefaults.cardColors(containerColor = Color.White),
                                                    border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                                                    elevation = CardDefaults.cardElevation(0.5.dp)
                                                ) {
                                                    Row(
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .padding(16.dp),
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        // Donut Chart Progress Ring
                                                        Box(
                                                            modifier = Modifier.size(80.dp),
                                                            contentAlignment = Alignment.Center
                                                        ) {
                                                            androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize().padding(4.dp)) {
                                                                val strokeWidth = 9.dp.toPx()
                                                                // Track ring
                                                                drawArc(
                                                                    color = Color(0xFFDCFCE7),
                                                                    startAngle = 0f,
                                                                    sweepAngle = 360f,
                                                                    useCenter = false,
                                                                    style = androidx.compose.ui.graphics.drawscope.Stroke(
                                                                        width = strokeWidth,
                                                                        cap = androidx.compose.ui.graphics.StrokeCap.Round
                                                                    )
                                                                )
                                                                // Progress ring
                                                                val sweep = (displayRatio / 100f) * 360f
                                                                drawArc(
                                                                    color = Color(0xFF04AA6D),
                                                                    startAngle = -90f,
                                                                    sweepAngle = sweep,
                                                                    useCenter = false,
                                                                    style = androidx.compose.ui.graphics.drawscope.Stroke(
                                                                        width = strokeWidth,
                                                                        cap = androidx.compose.ui.graphics.StrokeCap.Round
                                                                    )
                                                                )
                                                            }
                                                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                                Text(
                                                                    text = "$displayRatio%",
                                                                    fontWeight = FontWeight.Bold,
                                                                    color = Color(0xFF0F172A),
                                                                    fontSize = 18.sp
                                                                )
                                                                Text(
                                                                    text = "Rasio",
                                                                    fontSize = 10.sp,
                                                                    fontWeight = FontWeight.Bold,
                                                                    color = Color(0xFF04AA6D)
                                                                )
                                                            }
                                                        }

                                                        Spacer(modifier = Modifier.width(16.dp))

                                                        // Rekapitulasi Text Details
                                                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                                            Text(
                                                                text = "Rekapitulasi Kehadiran",
                                                                fontWeight = FontWeight.Bold,
                                                                fontSize = 14.sp,
                                                                color = Color(0xFF04AA6D)
                                                            )
                                                            Text(
                                                                text = "• Hadir : $displayHadir Pertemuan",
                                                                fontSize = 12.sp,
                                                                fontWeight = FontWeight.Medium,
                                                                color = Color(0xFF1E293B)
                                                            )
                                                            Text(
                                                                text = "• Sakit / Izin : $displayIzin Pertemuan",
                                                                fontSize = 12.sp,
                                                                fontWeight = FontWeight.Medium,
                                                                color = Color(0xFF1E293B)
                                                            )
                                                            Text(
                                                                text = "• Total Sesi Tercatat : $displayTotal Sesi",
                                                                fontSize = 12.sp,
                                                                fontWeight = FontWeight.Medium,
                                                                color = Color(0xFF1E293B)
                                                            )
                                                        }
                                                    }
                                                }

                                                // Search and Filter Bar
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    OutlinedTextField(
                                                        value = riwayatSearchQuery,
                                                        onValueChange = { riwayatSearchQuery = it },
                                                        placeholder = { Text("Cari riwayat sesi atau tanggal...", fontSize = 12.sp, color = Color(0xFF94A3B8)) },
                                                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Color(0xFF94A3B8), modifier = Modifier.size(18.dp)) },
                                                        trailingIcon = {
                                                            if (riwayatSearchQuery.isNotEmpty()) {
                                                                IconButton(onClick = { riwayatSearchQuery = "" }) {
                                                                    Icon(Icons.Default.Close, contentDescription = "Clear", modifier = Modifier.size(16.dp))
                                                                }
                                                            }
                                                        },
                                                        modifier = Modifier.weight(1f),
                                                        shape = RoundedCornerShape(10.dp),
                                                        colors = OutlinedTextFieldDefaults.colors(
                                                            unfocusedContainerColor = Color.White,
                                                            focusedContainerColor = Color.White,
                                                            unfocusedBorderColor = Color(0xFFE2E8F0),
                                                            focusedBorderColor = Color(0xFF04AA6D)
                                                        ),
                                                        singleLine = true
                                                    )

                                                    Surface(
                                                        onClick = { /* Filter option */ },
                                                        shape = RoundedCornerShape(10.dp),
                                                        color = Color.White,
                                                        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                                                        shadowElevation = 0.dp
                                                    ) {
                                                        Row(
                                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 13.dp),
                                                            verticalAlignment = Alignment.CenterVertically,
                                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                        ) {
                                                            Icon(
                                                                imageVector = Icons.Default.FilterList,
                                                                contentDescription = null,
                                                                tint = Color(0xFF04AA6D),
                                                                modifier = Modifier.size(18.dp)
                                                            )
                                                            Text(
                                                                text = "Filter",
                                                                fontSize = 12.sp,
                                                                fontWeight = FontWeight.Bold,
                                                                color = Color(0xFF04AA6D)
                                                            )
                                                        }
                                                    }
                                                }

                                                // List of Attendance Session Cards
                                                if (filteredHistory.isEmpty()) {
                                                    Card(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        shape = RoundedCornerShape(12.dp),
                                                        colors = CardDefaults.cardColors(containerColor = Color.White),
                                                        border = BorderStroke(1.dp, Color(0xFFE2E8F0))
                                                    ) {
                                                        Box(
                                                            modifier = Modifier
                                                                .fillMaxWidth()
                                                                .padding(32.dp),
                                                            contentAlignment = Alignment.Center
                                                        ) {
                                                            Text(
                                                                "Belum ada data riwayat presensi terekam.",
                                                                style = MaterialTheme.typography.bodyMedium,
                                                                color = Color.Gray,
                                                                textAlign = TextAlign.Center
                                                            )
                                                        }
                                                    }
                                                } else {
                                                    Column(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                                    ) {
                                                        filteredHistory.forEach { item ->
                                                            Card(
                                                                modifier = Modifier.fillMaxWidth(),
                                                                shape = RoundedCornerShape(12.dp),
                                                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                                                border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                                                                elevation = CardDefaults.cardElevation(0.dp)
                                                            ) {
                                                                Row(
                                                                    modifier = Modifier
                                                                        .fillMaxWidth()
                                                                        .padding(14.dp),
                                                                    verticalAlignment = Alignment.Top,
                                                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                                                ) {
                                                                    // Left: Number Badge
                                                                    Box(
                                                                        modifier = Modifier
                                                                            .size(38.dp)
                                                                            .clip(RoundedCornerShape(8.dp))
                                                                            .background(Color(0xFFE8F5E9)),
                                                                        contentAlignment = Alignment.Center
                                                                    ) {
                                                                        Text(
                                                                            text = "${item.sessionNumber}",
                                                                            fontWeight = FontWeight.Bold,
                                                                            fontSize = 16.sp,
                                                                            color = Color(0xFF04AA6D)
                                                                        )
                                                                    }

                                                                    // Main Info Content
                                                                    Column(
                                                                        modifier = Modifier.weight(1f),
                                                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                                                    ) {
                                                                        // Header: Session Title + Status Badge
                                                                        Row(
                                                                            modifier = Modifier.fillMaxWidth(),
                                                                            horizontalArrangement = Arrangement.SpaceBetween,
                                                                            verticalAlignment = Alignment.CenterVertically
                                                                        ) {
                                                                            Text(
                                                                                text = item.title,
                                                                                fontWeight = FontWeight.Bold,
                                                                                fontSize = 13.sp,
                                                                                color = Color(0xFF0F172A),
                                                                                modifier = Modifier.weight(1f)
                                                                            )

                                                                            Spacer(modifier = Modifier.width(8.dp))

                                                                            val (badgeBg, badgeFg) = when (item.status) {
                                                                                "Hadir" -> Color(0xFFDCFCE7) to Color(0xFF15803D)
                                                                                "Izin" -> Color(0xFFFEF3C7) to Color(0xFFB45309)
                                                                                "Sakit" -> Color(0xFFDBEAFE) to Color(0xFF1D4ED8)
                                                                                else -> Color(0xFFFEE2E2) to Color(0xFFB91C1C)
                                                                            }

                                                                            Box(
                                                                                modifier = Modifier
                                                                                    .clip(CircleShape)
                                                                                    .background(badgeBg)
                                                                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                                                                            ) {
                                                                                Row(
                                                                                    verticalAlignment = Alignment.CenterVertically,
                                                                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                                                ) {
                                                                                    if (item.status == "Hadir") {
                                                                                        Icon(
                                                                                            imageVector = Icons.Default.CheckCircle,
                                                                                            contentDescription = null,
                                                                                            tint = badgeFg,
                                                                                            modifier = Modifier.size(13.dp)
                                                                                        )
                                                                                    }
                                                                                    Text(
                                                                                        text = item.status,
                                                                                        fontSize = 11.sp,
                                                                                        fontWeight = FontWeight.Bold,
                                                                                        color = badgeFg
                                                                                    )
                                                                                }
                                                                            }
                                                                        }

                                                                        // Date Row
                                                                        Row(
                                                                            verticalAlignment = Alignment.CenterVertically,
                                                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                                        ) {
                                                                            Icon(
                                                                                imageVector = Icons.Default.CalendarToday,
                                                                                contentDescription = null,
                                                                                tint = Color(0xFF64748B),
                                                                                modifier = Modifier.size(14.dp)
                                                                            )
                                                                            Text(
                                                                                text = "Tanggal: ${item.dateText}",
                                                                                fontSize = 11.sp,
                                                                                color = Color(0xFF475569)
                                                                            )
                                                                        }

                                                                        // Time Row with Chevron
                                                                        Row(
                                                                            modifier = Modifier.fillMaxWidth(),
                                                                            horizontalArrangement = Arrangement.SpaceBetween,
                                                                            verticalAlignment = Alignment.CenterVertically
                                                                        ) {
                                                                            Row(
                                                                                verticalAlignment = Alignment.CenterVertically,
                                                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                                            ) {
                                                                                Icon(
                                                                                    imageVector = Icons.Default.AccessTime,
                                                                                    contentDescription = null,
                                                                                    tint = Color(0xFF64748B),
                                                                                    modifier = Modifier.size(14.dp)
                                                                                )
                                                                                Text(
                                                                                    text = item.timeText,
                                                                                    fontSize = 11.sp,
                                                                                    color = Color(0xFF475569)
                                                                                )
                                                                            }

                                                                            Icon(
                                                                                imageVector = Icons.Default.ChevronRight,
                                                                                contentDescription = "Detail",
                                                                                tint = Color(0xFF64748B),
                                                                                modifier = Modifier.size(18.dp)
                                                                            )
                                                                        }
                                                                    }
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                                Spacer(modifier = Modifier.height(80.dp))
                                            }
                                        }
                                    }
                                }
                            } else {
                                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                    Text("Data Mahasiswa tidak ditemukan.")
                                }
                            }
                        }
                    }

                    "Riwayat", "Komunitas" -> {
                        val context = LocalContext.current
                        var newPostContent by remember { mutableStateOf("") }
                        var attachedImageUri by remember { mutableStateOf<String?>(null) }
                        val communityPhotoLauncher = rememberLauncherForActivityResult(
                            contract = ActivityResultContracts.GetContent()
                        ) { uri ->
                            if (uri != null) {
                                attachedImageUri = uri.toString()
                                Toast.makeText(context, "Foto berhasil dipilih dari galeri/file!", Toast.LENGTH_SHORT).show()
                            }
                        }
                        var selectedFeedFilter by remember { mutableStateOf("Semua Cerita") }
                        var expandedPostComments by remember { mutableStateOf<Set<String>>(emptySet()) }
                        var newCommentInputs by remember { mutableStateOf<Map<String, String>>(emptyMap()) }

                        val myRole = when {
                            isAdminPortal -> "Admin"
                            isDosenPortal -> "Dosen Pengajar"
                            isMahasiswaPortal -> "Mahasiswa Aktif"
                            isAlumniPortal -> "Alumni"
                            else -> "Tamu"
                        }
                        val isGuestRole = myRole == "Tamu"

                        val filteredPosts = when (selectedFeedFilter) {
                            "Kisah Alumni" -> communityPosts.filter { it.authorRole.contains("Alumni", ignoreCase = true) }
                            "Prestasi Mahasiswa" -> communityPosts.filter { it.authorRole.contains("Mahasiswa", ignoreCase = true) }
                            else -> communityPosts
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            // --- TOP AREA: BUAT POSTINGAN / BANNER MODE BACA TAMU ---
                            if (isGuestRole) {
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF0FDF4)),
                                    border = BorderStroke(1.dp, Color(0xFFBBF7D0))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(16.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Info,
                                            contentDescription = "Info Mode Tamu",
                                            tint = Color(0xFF04AA6D),
                                            modifier = Modifier.size(28.dp)
                                        )
                                        Column {
                                            Text(
                                                text = "Mode Baca Tamu - Komunitas PGTPQ",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.sp,
                                                color = Color(0xFF14532D)
                                            )
                                            Text(
                                                text = "Sebagai Tamu, Anda dapat membaca cerita sukses alumni dan prestasi mahasiswa aktif. Fitur membuat postingan, menyukai, dan memberi komentar khusus civitas terdaftar.",
                                                fontSize = 11.sp,
                                                color = Color(0xFF166534),
                                                lineHeight = 15.sp
                                            )
                                        }
                                    }
                                }
                            } else {
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                                ) {
                                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            // Mini Profile Photo
                                            Box(
                                                modifier = Modifier
                                                    .size(40.dp)
                                                    .clip(CircleShape)
                                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = profileAvatar,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.primary,
                                                    fontSize = 14.sp
                                                )
                                            }

                                            // Text Field Input
                                            OutlinedTextField(
                                                value = newPostContent,
                                                onValueChange = { newPostContent = it },
                                                placeholder = { Text("Bagikan ceritamu hari ini...", fontSize = 13.sp, color = Color.Gray) },
                                                modifier = Modifier.weight(1f),
                                                textStyle = TextStyle(fontSize = 13.sp),
                                                shape = RoundedCornerShape(24.dp),
                                                colors = OutlinedTextFieldDefaults.colors(
                                                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                                                    unfocusedBorderColor = Color.LightGray.copy(alpha = 0.5f),
                                                    focusedContainerColor = Color.Transparent,
                                                    unfocusedContainerColor = Color.Transparent
                                                ),
                                                maxLines = 3
                                            )
                                        }

                                        // Image Attachment Indicator (if selected)
                                        if (attachedImageUri != null) {
                                            Card(
                                                modifier = Modifier.fillMaxWidth().height(160.dp),
                                                shape = RoundedCornerShape(10.dp),
                                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                                            ) {
                                                Box(modifier = Modifier.fillMaxSize()) {
                                                    AsyncImage(
                                                        model = ImageRequest.Builder(LocalContext.current)
                                                            .data(attachedImageUri)
                                                            .crossfade(true)
                                                            .build(),
                                                        contentDescription = "Foto Terlampir dari Galeri/File",
                                                        modifier = Modifier.fillMaxSize(),
                                                        contentScale = ContentScale.Crop
                                                    )
                                                    Surface(
                                                        color = Color.Black.copy(alpha = 0.6f),
                                                        shape = CircleShape,
                                                        modifier = Modifier.align(Alignment.TopEnd).padding(6.dp)
                                                    ) {
                                                        IconButton(
                                                            onClick = { attachedImageUri = null },
                                                            modifier = Modifier.size(26.dp)
                                                        ) {
                                                            Icon(Icons.Default.Close, contentDescription = "Batal", tint = Color.White, modifier = Modifier.size(14.dp))
                                                        }
                                                    }
                                                }
                                            }
                                        }

                                        Divider(color = Color.LightGray.copy(alpha = 0.3f))

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            // Attachment Button
                                            Button(
                                                onClick = {
                                                    communityPhotoLauncher.launch("image/*")
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)),
                                                contentPadding = PaddingValues(horizontal = 10.dp),
                                                modifier = Modifier.height(36.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.PhotoLibrary,
                                                    contentDescription = "Pilih Foto dari Galeri / File",
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = if (attachedImageUri != null) "Foto Terpilih (Ganti)" else "Foto dari Galeri/File",
                                                    color = MaterialTheme.colorScheme.primary,
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }

                                            // Kirim Button
                                            Button(
                                                onClick = {
                                                    if (newPostContent.isNotBlank()) {
                                                        val newPost = CommunityPost(
                                                            id = "post_${System.currentTimeMillis()}",
                                                            authorName = profileName,
                                                            authorRole = myRole,
                                                            authorAvatarText = profileAvatar,
                                                            avatarBgColor = Color(0xFF10B981), // Emerald/Mint
                                                            content = newPostContent,
                                                            timestamp = "Baru saja",
                                                            likesCount = 0,
                                                            isLiked = false,
                                                            comments = emptyList(),
                                                            attachedImage = attachedImageUri
                                                        )
                                                        communityPosts = listOf(newPost) + communityPosts
                                                        newPostContent = ""
                                                        attachedImageUri = null
                                                        Toast.makeText(context, "Cerita berhasil dibagikan ke linimasa!", Toast.LENGTH_SHORT).show()
                                                    } else {
                                                        Toast.makeText(context, "Tulislah sesuatu terlebih dahulu!", Toast.LENGTH_SHORT).show()
                                                    }
                                                },
                                                shape = RoundedCornerShape(20.dp),
                                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                                                modifier = Modifier.height(36.dp)
                                            ) {
                                                Icon(Icons.Default.Send, contentDescription = "Kirim", modifier = Modifier.size(14.dp))
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text("Kirim", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }
                            }

                            // --- FILTER TAB (PENYARING KONTEN) ---
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf("Semua Cerita", "Kisah Alumni", "Prestasi Mahasiswa").forEach { tabLabel ->
                                    val isSelected = selectedFeedFilter == tabLabel
                                    val bgCol = if (isSelected) MaterialTheme.colorScheme.primary else Color.White
                                    val textCol = if (isSelected) MaterialTheme.colorScheme.onPrimary else Color.Gray
                                    val border = if (isSelected) null else BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.5f))

                                    Surface(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable { selectedFeedFilter = tabLabel },
                                        color = bgCol,
                                        border = border,
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text(
                                            text = tabLabel,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp,
                                            color = textCol,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.padding(vertical = 10.dp)
                                        )
                                    }
                                }
                            }

                            // --- POST CARD COMPONENT LIST ---
                            if (filteredPosts.isEmpty()) {
                                Box(
                                    modifier = Modifier.fillMaxWidth().height(150.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("Belum ada cerita dalam kategori ini.", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                                }
                            } else {
                                filteredPosts.forEach { post ->
                                    val isCommentsExpanded = expandedPostComments.contains(post.id)
                                    Card(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(12.dp),
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                                    ) {
                                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                            // 1. Header Kartu
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                                ) {
                                                    // Author Avatar
                                                    Box(
                                                        modifier = Modifier
                                                            .size(38.dp)
                                                            .clip(CircleShape)
                                                            .background(post.avatarBgColor),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Text(
                                                            text = post.authorAvatarText,
                                                            fontWeight = FontWeight.Bold,
                                                            color = Color.White,
                                                            fontSize = 13.sp
                                                        )
                                                    }

                                                    // Author Info
                                                    Column {
                                                        Text(
                                                            text = post.authorName,
                                                            fontWeight = FontWeight.Bold,
                                                            fontSize = 13.sp,
                                                            color = MaterialTheme.colorScheme.onSurface
                                                        )
                                                        Row(
                                                            verticalAlignment = Alignment.CenterVertically,
                                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                        ) {
                                                            // Badge Status Hijau
                                                            val isAlumni = post.authorRole.contains("Alumni", ignoreCase = true)
                                                            val badgeBg = if (isAlumni) Color(0xFFD1E7DD) else Color(0xFFE2F0D9)
                                                            val badgeText = if (isAlumni) Color(0xFF0F5132) else Color(0xFF385723)

                                                            Box(
                                                                modifier = Modifier
                                                                    .clip(RoundedCornerShape(4.dp))
                                                                    .background(badgeBg)
                                                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                                                            ) {
                                                                Text(
                                                                    text = post.authorRole,
                                                                    fontSize = 9.sp,
                                                                    fontWeight = FontWeight.Bold,
                                                                    color = badgeText
                                                                )
                                                            }

                                                            Text(
                                                                text = "• " + post.timestamp,
                                                                fontSize = 10.sp,
                                                                color = Color.Gray
                                                            )
                                                        }
                                                    }
                                                }
                                            }

                                            // 2. Body Kartu (Teks & Foto Pendukung)
                                            Text(
                                                text = post.content,
                                                fontSize = 12.sp,
                                                lineHeight = 18.sp,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )

                                            if (!post.attachedImage.isNullOrBlank()) {
                                                if (post.attachedImage != "simulated") {
                                                    Card(
                                                        modifier = Modifier.fillMaxWidth().height(200.dp),
                                                        shape = RoundedCornerShape(10.dp)
                                                    ) {
                                                        AsyncImage(
                                                            model = ImageRequest.Builder(LocalContext.current)
                                                                .data(post.attachedImage)
                                                                .crossfade(true)
                                                                .build(),
                                                            contentDescription = "Foto Lampiran Linimasa",
                                                            modifier = Modifier.fillMaxSize(),
                                                            contentScale = ContentScale.Crop
                                                        )
                                                    }
                                                } else {
                                                    // Beautiful custom visual card representation of active routine/activities
                                                Card(
                                                    modifier = Modifier.fillMaxWidth().height(160.dp),
                                                    shape = RoundedCornerShape(8.dp)
                                                ) {
                                                    Box(
                                                        modifier = Modifier
                                                            .fillMaxSize()
                                                            .background(
                                                                Brush.verticalGradient(
                                                                    colors = listOf(
                                                                        MaterialTheme.colorScheme.primary.copy(alpha = 0.6f),
                                                                        MaterialTheme.colorScheme.primary
                                                                    )
                                                                )
                                                            )
                                                            .padding(16.dp),
                                                        contentAlignment = Alignment.BottomStart
                                                    ) {
                                                        Column {
                                                            Icon(
                                                                imageVector = Icons.Default.MenuBook,
                                                                contentDescription = null,
                                                                tint = Color.White,
                                                                modifier = Modifier.size(32.dp)
                                                            )
                                                            Spacer(modifier = Modifier.height(8.dp))
                                                            Text(
                                                                "Dokumentasi Kegiatan Halaqah",
                                                                fontWeight = FontWeight.Bold,
                                                                color = Color.White,
                                                                fontSize = 14.sp
                                                            )
                                                            Text(
                                                                "PGTPQ Bersanad Al-Qur'an",
                                                                color = Color.White.copy(alpha = 0.8f),
                                                                fontSize = 11.sp
                                                            )
                                                        }
                                                    }
                                                }
                                                }
                                            }

                                            Divider(color = Color.LightGray.copy(alpha = 0.2f))

                                            // 3. Footer Kartu (Tombol Suka & Komentar)
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                // Tombol Suka
                                                val heartColor = if (post.isLiked) Color.Red else Color.Gray
                                                val likeTextColor = if (post.isLiked) MaterialTheme.colorScheme.primary else Color.Gray
                                                Row(
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(8.dp))
                                                        .clickable {
                                                            if (isGuestRole) {
                                                                Toast.makeText(context, "Role Tamu terbatas: Hanya dapat membaca cerita & tidak dapat menyukai.", Toast.LENGTH_SHORT).show()
                                                            } else {
                                                                // Toggle Like State
                                                                communityPosts = communityPosts.map { p ->
                                                                    if (p.id == post.id) {
                                                                        p.copy(
                                                                            isLiked = !p.isLiked,
                                                                            likesCount = if (p.isLiked) p.likesCount - 1 else p.likesCount + 1
                                                                        )
                                                                    } else p
                                                                }
                                                            }
                                                        }
                                                        .padding(horizontal = 12.dp, vertical = 6.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = if (post.isLiked) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                                        contentDescription = "Suka",
                                                        tint = heartColor,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                    Text(
                                                        text = "Suka (${post.likesCount})",
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = likeTextColor
                                                    )
                                                }

                                                // Tombol Komentar
                                                Row(
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(8.dp))
                                                        .clickable {
                                                            expandedPostComments = if (isCommentsExpanded) {
                                                                expandedPostComments - post.id
                                                            } else {
                                                                expandedPostComments + post.id
                                                            }
                                                        }
                                                        .padding(horizontal = 12.dp, vertical = 6.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.Comment,
                                                        contentDescription = "Komentar",
                                                        tint = Color.Gray,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                    Text(
                                                        text = "Komentar (${post.comments.size})",
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = Color.Gray
                                                    )
                                                }
                                            }

                                            // 4. Expanded Comment Section
                                            if (isCommentsExpanded) {
                                                Column(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f))
                                                        .padding(8.dp),
                                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    // Comments List
                                                    post.comments.forEach { comment ->
                                                        Row(
                                                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                        ) {
                                                            Box(
                                                                modifier = Modifier
                                                                    .size(28.dp)
                                                                    .clip(CircleShape)
                                                                    .background(Color.LightGray),
                                                                contentAlignment = Alignment.Center
                                                            ) {
                                                                Text(
                                                                    text = comment.authorAvatarText,
                                                                    fontSize = 10.sp,
                                                                    fontWeight = FontWeight.Bold,
                                                                    color = Color.White
                                                                )
                                                            }
                                                            Column(modifier = Modifier.weight(1f)) {
                                                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                                    Text(comment.authorName, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                                                    Text(comment.authorRole, fontSize = 8.sp, color = Color.Gray, fontWeight = FontWeight.SemiBold)
                                                                    Spacer(modifier = Modifier.weight(1f))
                                                                    Text(comment.timestamp, fontSize = 8.sp, color = Color.Gray)
                                                                }
                                                                Text(comment.content, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.padding(top = 2.dp))
                                                            }
                                                        }
                                                        Divider(color = Color.LightGray.copy(alpha = 0.1f))
                                                    }

                                                    // Write a Comment Input Row
                                                    if (isGuestRole) {
                                                        Surface(
                                                            color = Color(0xFFF8FAFC),
                                                            shape = RoundedCornerShape(8.dp),
                                                            border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                                                            modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
                                                        ) {
                                                            Row(
                                                                modifier = Modifier.padding(10.dp),
                                                                verticalAlignment = Alignment.CenterVertically,
                                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                            ) {
                                                                Icon(Icons.Default.Lock, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(14.dp))
                                                                Text(
                                                                    text = "Mode Tamu: Hanya dapat membaca komentar (tidak dapat mengirim komentar).",
                                                                    fontSize = 10.sp,
                                                                    color = Color.Gray,
                                                                    fontWeight = FontWeight.Medium
                                                                )
                                                            }
                                                        }
                                                    } else {
                                                        val commentText = newCommentInputs[post.id] ?: ""
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                    ) {
                                                        OutlinedTextField(
                                                            value = commentText,
                                                            onValueChange = { text ->
                                                                newCommentInputs = newCommentInputs + (post.id to text)
                                                            },
                                                            placeholder = { Text("Tulis komentar...", fontSize = 11.sp, color = Color.Gray) },
                                                            modifier = Modifier.weight(1f),
                                                            textStyle = TextStyle(fontSize = 11.sp),
                                                            shape = RoundedCornerShape(20.dp),
                                                            colors = OutlinedTextFieldDefaults.colors(
                                                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                                                unfocusedBorderColor = Color.LightGray.copy(alpha = 0.5f),
                                                                focusedContainerColor = Color.White,
                                                                unfocusedContainerColor = Color.White
                                                            ),
                                                            maxLines = 2
                                                        )

                                                        IconButton(
                                                            onClick = {
                                                                if (commentText.isNotBlank()) {
                                                                    val newComment = CommunityComment(
                                                                        id = "c_${post.id}_${System.currentTimeMillis()}",
                                                                        authorName = profileName,
                                                                        authorRole = myRole,
                                                                        authorAvatarText = profileAvatar,
                                                                        content = commentText,
                                                                        timestamp = "Baru saja"
                                                                    )
                                                                    communityPosts = communityPosts.map { p ->
                                                                        if (p.id == post.id) {
                                                                            p.copy(comments = p.comments + newComment)
                                                                        } else p
                                                                    }
                                                                    newCommentInputs = newCommentInputs + (post.id to "")
                                                                }
                                                            },
                                                            modifier = Modifier.size(36.dp)
                                                        ) {
                                                            Icon(
                                                                imageVector = Icons.Default.Send,
                                                                contentDescription = "Kirim Komentar",
                                                                tint = MaterialTheme.colorScheme.primary,
                                                                modifier = Modifier.size(16.dp)
                                                            )
                                                        }
                                                    }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(80.dp))
                        }
                    }
                    "Profil" -> {
                        // --- TAB 4: PROFIL MENU CUSTOM ---
                        val defaultInstitusiData = mapOf(
                            "inst_profil" to "Pendidikan Guru TPQ (PGTPQ) adalah lembaga pendidikan formal bersanad tinggi untuk mencetak guru-guru Taman Pendidikan Al-Qur'an (TPQ) yang profesional, amanah, dan berakhlakul karimah.",
                            "inst_sejarah" to "Didirikan pada tahun 2010 untuk memenuhi kebutuhan mendesak akan standarisasi guru Al-Qur'an bersertifikasi Qiraati.",
                            "inst_visimisi" to "Visi:\nMenjadi lembaga rujukan pencetak pendidik Al-Qur'an terpercaya.\n\nMisi:\n• Menyelenggarakan kuliah tajwid komparatif.\n• Melatih microteaching intensif.\n• Menguji kelayakan sertifikasi pengajar.",
                            "inst_dosen" to "Dibimbing oleh ustadz dan ustadzah senior bersertifikat sanad tahfidz & Qiraati nasional:\n1. Ust. H. Abdul Hamid, Lc\n2. Ustd. Hj. Shofiah, S.Ag\n3. Ust. M. Ilyas, M.Pd",
                            "inst_matakuliah" to "Mata Kuliah Inti:\n• Tajwid Teori & Praktik\n• Gharib wal Musykilat\n• Fasholah & Adab\n• Microteaching & Magang\n• Metodologi Klasikal Qiraati",
                            "inst_lokasi" to "Kampus Utama PGTPQ:\nJl. Syeikh Muhammad No. 99, Wonocolo, Surabaya, Jawa Timur.\n\nLink Google Maps: https://maps.google.com/?q=-7.3123,112.7231",
                            "inst_kontak" to "Hubungi Sekretariat PGTPQ:\n• WhatsApp: +62 812-3456-7890\n• Email: info@pgtpq.sch.id\n• Jam Pelayanan: Senin - Sabtu (08.00 - 15.00 WIB)"
                        )

                        val getSettingContent = { key: String ->
                            settings.find { it.key == key }?.value ?: defaultInstitusiData[key] ?: ""
                        }

                        val sections = listOf(
                            "Profil PGTPQ" to "inst_profil",
                            "Sejarah" to "inst_sejarah",
                            "Visi Misi" to "inst_visimisi",
                            "Dosen" to "inst_dosen",
                            "Mata Kuliah" to "inst_matakuliah",
                            "Lokasi" to "inst_lokasi",
                            "Kontak" to "inst_kontak"
                        )

                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                                .background(Color(0xFFF8FAFC)) // Light background
                        ) {
                            // Header Overlapping Layout
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(260.dp),
                                contentAlignment = Alignment.TopCenter
                            ) {
                                // Green Curved Banner
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(130.dp)
                                        .background(
                                            color = MaterialTheme.colorScheme.primary,
                                            shape = RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp)
                                        )
                                )

                                // Overlapping Card
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 65.dp, start = 20.dp, end = 20.dp)
                                        .shadow(4.dp, RoundedCornerShape(16.dp)),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = Color.White)
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(top = 55.dp, bottom = 20.dp, start = 16.dp, end = 16.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            text = profileName,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 20.sp,
                                            color = Color(0xFF1E293B)
                                        )

                                        Spacer(modifier = Modifier.height(4.dp))

                                        Text(
                                            text = "Role: $profileRole",
                                            fontSize = 13.sp,
                                            color = Color(0xFF64748B)
                                        )

                                        Spacer(modifier = Modifier.height(16.dp))

                                        OutlinedButton(
                                            onClick = { showEditProfileDialog = true },
                                            modifier = Modifier.height(38.dp).testTag("edit_profile_button"),
                                            shape = RoundedCornerShape(20.dp),
                                            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary),
                                            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.primary)
                                        ) {
                                            Text("Edit Profil", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                        }
                                    }
                                }

                                // Centered Overlapping Avatar (GU)
                                Box(
                                    modifier = Modifier
                                        .padding(top = 15.dp)
                                        .size(96.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    // Rounded Avatar Circle
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .clip(CircleShape)
                                            .background(Color(0xFFE2E8F0))
                                            .border(3.dp, MaterialTheme.colorScheme.primary, CircleShape)
                                            .clickable { showEditProfileDialog = true },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (!profilePhotoUri.isNullOrBlank()) {
                                             AsyncImage(
                                                 model = ImageRequest.Builder(LocalContext.current)
                                                     .data(profilePhotoUri)
                                                     .crossfade(true)
                                                     .build(),
                                                 contentDescription = "Foto Profil",
                                                 modifier = Modifier.fillMaxSize(),
                                                 contentScale = ContentScale.Crop
                                             )
                                        } else {
                                             Text(
                                                 text = profileAvatar,
                                                 fontWeight = FontWeight.Bold,
                                                 fontSize = 34.sp,
                                                 color = Color(0xFF1E293B)
                                             )
                                        }
                                    }
                                }
                            }

                            // Tentang Institusi Section
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp)
                            ) {
                                Text(
                                    text = "Tentang Institusi",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(bottom = 12.dp)
                                )

                                // Accordion List
                                sections.forEachIndexed { index, (title, key) ->
                                    val isExpanded = expandedAccordionIndex == index
                                    Card(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 5.dp)
                                            .shadow(1.dp, RoundedCornerShape(10.dp)),
                                        shape = RoundedCornerShape(10.dp),
                                        colors = CardDefaults.cardColors(containerColor = Color.White),
                                        border = BorderStroke(1.dp, Color(0xFFE2E8F0))
                                    ) {
                                        Column(modifier = Modifier.fillMaxWidth()) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clickable {
                                                        expandedAccordionIndex = if (isExpanded) null else index
                                                    }
                                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Bookmark,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(20.dp)
                                                )

                                                Spacer(modifier = Modifier.width(12.dp))

                                                Text(
                                                    text = title,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 15.sp,
                                                    color = Color(0xFF1E293B),
                                                    modifier = Modifier.weight(1f)
                                                )

                                                Icon(
                                                    imageVector = if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                                    contentDescription = if (isExpanded) "Collapse" else "Expand",
                                                    tint = Color(0xFF64748B),
                                                    modifier = Modifier.size(24.dp)
                                                )
                                            }

                                            if (isExpanded) {
                                                Divider(color = Color(0xFFF1F5F9))
                                                val content = getSettingContent(key)
                                                Column(modifier = Modifier.padding(16.dp)) {
                                                    Text(
                                                        text = content,
                                                        fontSize = 13.sp,
                                                        color = Color(0xFF475569),
                                                        lineHeight = 18.sp
                                                    )
                                                    
                                                    if (key == "inst_kontak") {
                                                        Spacer(modifier = Modifier.height(14.dp))
                                                        val context = LocalContext.current
                                                        
                                                        // Extract WhatsApp digits
                                                        val waNumber = remember(content) {
                                                            val lines = content.lines()
                                                            val waLine = lines.find { it.contains("WhatsApp", ignoreCase = true) || it.contains("WA", ignoreCase = true) }
                                                            var result: String? = null
                                                            if (waLine != null) {
                                                                val cleaned = waLine.replace(Regex("[^0-9+]"), "")
                                                                if (cleaned.isNotEmpty()) {
                                                                    var digits = cleaned.replace("+", "")
                                                                    if (digits.startsWith("0")) {
                                                                        digits = "62" + digits.substring(1)
                                                                    }
                                                                    result = digits
                                                                }
                                                            }
                                                            if (result == null) {
                                                                val match = Regex("""(\+62|62|0)8[0-9\- ]{8,15}""").find(content)
                                                                if (match != null) {
                                                                    var digits = match.value.replace(Regex("[^0-9]"), "")
                                                                    if (digits.startsWith("0")) {
                                                                        digits = "62" + digits.substring(1)
                                                                    }
                                                                    result = digits
                                                                }
                                                            }
                                                            result
                                                        }

                                                        // Extract Email
                                                        val emailAddress = remember(content) {
                                                            val match = Regex("""[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}""").find(content)
                                                            match?.value
                                                        }

                                                        Row(
                                                            modifier = Modifier.fillMaxWidth(),
                                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                        ) {
                                                            if (waNumber != null) {
                                                                Button(
                                                                    onClick = {
                                                                        try {
                                                                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/$waNumber"))
                                                                            context.startActivity(intent)
                                                                        } catch (e: Exception) {
                                                                            Toast.makeText(context, "Tidak dapat membuka WhatsApp", Toast.LENGTH_SHORT).show()
                                                                        }
                                                                    },
                                                                    modifier = Modifier.weight(1f).height(40.dp).testTag("wa_button"),
                                                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF25D366)), // WhatsApp Green
                                                                    shape = RoundedCornerShape(8.dp),
                                                                    contentPadding = PaddingValues(horizontal = 8.dp)
                                                                ) {
                                                                    Icon(
                                                                        imageVector = WhatsAppIconVector,
                                                                        contentDescription = "WhatsApp",
                                                                        tint = Color.White,
                                                                        modifier = Modifier.size(16.dp)
                                                                    )
                                                                    Spacer(modifier = Modifier.width(6.dp))
                                                                    Text("WhatsApp", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                                                }
                                                            }
                                                            
                                                            if (emailAddress != null) {
                                                                Button(
                                                                    onClick = {
                                                                        try {
                                                                            val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:$emailAddress"))
                                                                            context.startActivity(intent)
                                                                        } catch (e: Exception) {
                                                                            Toast.makeText(context, "Tidak dapat membuka aplikasi email", Toast.LENGTH_SHORT).show()
                                                                        }
                                                                    },
                                                                    modifier = Modifier.weight(1f).height(40.dp).testTag("email_button"),
                                                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                                                    shape = RoundedCornerShape(8.dp),
                                                                    contentPadding = PaddingValues(horizontal = 8.dp)
                                                                ) {
                                                                    Icon(
                                                                        imageVector = Icons.Default.Email,
                                                                        contentDescription = "Email",
                                                                        tint = Color.White,
                                                                        modifier = Modifier.size(16.dp)
                                                                    )
                                                                    Spacer(modifier = Modifier.width(6.dp))
                                                                    Text("Kirim Email", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                                                }
                                                            }
                                                        }
                                                    }
                                                    
                                                    if (key == "inst_lokasi") {
                                                        val gpsUrl = remember(content) {
                                                            val match = Regex("""https?://[^\s\n]+""").find(content)
                                                            match?.value
                                                        }
                                                        
                                                        if (gpsUrl != null) {
                                                            Spacer(modifier = Modifier.height(14.dp))
                                                            val context = LocalContext.current
                                                            Button(
                                                                onClick = {
                                                                    try {
                                                                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(gpsUrl))
                                                                        context.startActivity(intent)
                                                                    } catch (e: Exception) {
                                                                        Toast.makeText(context, "Tidak dapat membuka peta", Toast.LENGTH_SHORT).show()
                                                                    }
                                                                },
                                                                modifier = Modifier.fillMaxWidth().height(40.dp).testTag("gps_button"),
                                                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                                                shape = RoundedCornerShape(8.dp),
                                                                contentPadding = PaddingValues(horizontal = 8.dp)
                                                            ) {
                                                                Icon(
                                                                    imageVector = Icons.Default.LocationOn,
                                                                    contentDescription = "Buka GPS",
                                                                    tint = Color.White,
                                                                    modifier = Modifier.size(16.dp)
                                                                )
                                                                Spacer(modifier = Modifier.width(6.dp))
                                                                Text("Buka Lokasi di Google Maps", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(16.dp))

                                // Orange Exit Button (Keluar)
                                Button(
                                    onClick = onLogout,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .shadow(2.dp, RoundedCornerShape(24.dp)),
                                    shape = RoundedCornerShape(24.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFE5A24))
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Logout,
                                        contentDescription = "Keluar",
                                        tint = Color.White
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Keluar", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 15.sp)
                                }

                                Spacer(modifier = Modifier.height(100.dp)) // Floating Bottom Navigation spacer
                            }
                        }
                    }
                }
            }
        }
        
        // Modal Form for Alumni registration
        if (showRegisterAlumniDialog) {
            RegisterAlumniDialog(
                onDismiss = { showRegisterAlumniDialog = false },
                onSave = { alumni ->
                    viewModel.saveAlumni(alumni)
                    showRegisterAlumniDialog = false
                }
            )
        }

        if (showEditProfileDialog) {
            EditProfileDialog(
                initialName = profileName,
                initialRole = profileRole,
                initialPhotoUri = profilePhotoUri,
                onDismiss = { showEditProfileDialog = false },
                onSave = { name, role, avatar, photoUri ->
                    viewModel.saveSettingValue("user_profile_name", name)
                    viewModel.saveSettingValue("user_profile_role", role)
                    viewModel.saveSettingValue("user_profile_avatar", avatar)
                    viewModel.saveSettingValue("user_profile_photo_uri", photoUri ?: "")
                    showEditProfileDialog = false
                }
            )
        }
        
        if (showInquirySubmittedDialog) {
            AlertDialog(
                onDismissRequest = { showInquirySubmittedDialog = false },
                icon = { Icon(Icons.Default.CheckCircle, contentDescription = "Success", tint = Color(0xFF04AA6D), modifier = Modifier.size(56.dp)) },
                title = { Text("Pendaftaran Berhasil Terkirim!", fontWeight = FontWeight.Bold, textAlign = TextAlign.Center) },
                text = {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Terima kasih! Formulir pendaftaran Anda telah tersimpan dan terhubung langsung dengan Google Sheet PGTPQ.",
                            textAlign = TextAlign.Center,
                            fontSize = 13.sp,
                            color = Color(0xFF334155)
                        )
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0xFFE8F5E9),
                            modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
                        ) {
                            Text(
                                text = "✓ Tersimpan di Database Lokal App\n✓ Sinkronasi dengan Google Sheet Web App\n✓ Tim Admisi akan menghubungi via WhatsApp",
                                fontSize = 11.sp,
                                color = Color(0xFF2E7D32),
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = { showInquirySubmittedDialog = false },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF04AA6D))
                    ) {
                        Text("Selesai & Tutup", fontWeight = FontWeight.Bold)
                    }
                }
            )
        }

        if (showAddGradeDialog) {
            AddGradeDialog(
                students = students,
                gradeToEdit = gradeToEdit,
                onDismiss = {
                    showAddGradeDialog = false
                    gradeToEdit = null
                },
                onSave = { grade ->
                    viewModel.saveGrade(grade)
                    showAddGradeDialog = false
                    gradeToEdit = null
                },
                onSaveMultiple = { grades ->
                    viewModel.saveGradesBulk(grades)
                    showAddGradeDialog = false
                    gradeToEdit = null
                }
            )
        }

        if (showAdminNilaiDialog) {
            val context = LocalContext.current
            AlertDialog(
                onDismissRequest = { showAdminNilaiDialog = false },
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
                        IconButton(onClick = { showAdminNilaiDialog = false }, modifier = Modifier.size(28.dp)) {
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
                                gradeToEdit = null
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
                                showAdminNilaiDialog = false
                            },
                            webAppUrl = webAppUrl
                        )
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showAdminNilaiDialog = false }) {
                        Text("Tutup", fontWeight = FontWeight.Bold)
                    }
                }
            )
        }

        if (showAdminSyncDialog) {
            var editSheetId by remember { mutableStateOf(sheetId) }
            var editWebAppUrl by remember { mutableStateOf(webAppUrl) }
            
            val defaultInstitusiData = mapOf(
                "inst_profil" to "Pendidikan Guru TPQ (PGTPQ) adalah lembaga pendidikan formal bersanad tinggi untuk mencetak guru-guru Taman Pendidikan Al-Qur'an (TPQ) yang profesional, amanah, dan berakhlakul karimah.",
                "inst_sejarah" to "Didirikan pada tahun 2010 untuk memenuhi kebutuhan mendesak akan standarisasi guru Al-Qur'an bersertifikasi Qiraati.",
                "inst_visimisi" to "Visi:\nMenjadi lembaga rujukan pencetak pendidik Al-Qur'an terpercaya.\n\nMisi:\n• Menyelenggarakan kuliah tajwid komparatif.\n• Melatih microteaching intensif.\n• Menguji kelayakan sertifikasi pengajar.",
                "inst_dosen" to "Dibimbing oleh ustadz dan ustadzah senior bersertifikat sanad tahfidz & Qiraati nasional:\n1. Ust. H. Abdul Hamid, Lc\n2. Ustd. Hj. Shofiah, S.Ag\n3. Ust. M. Ilyas, M.Pd",
                "inst_matakuliah" to "Mata Kuliah Inti:\n• Tajwid Teori & Praktik\n• Gharib wal Musykilat\n• Fasholah & Adab\n• Microteaching & Magang\n• Metodologi Klasikal Qiraati",
                "inst_lokasi" to "Kampus Utama PGTPQ:\nJl. Syeikh Muhammad No. 99, Wonocolo, Surabaya, Jawa Timur.\n\nLink Google Maps: https://maps.google.com/?q=-7.3123,112.7231",
                "inst_kontak" to "Hubungi Sekretariat PGTPQ:\n• WhatsApp: +62 812-3456-7890\n• Email: info@pgtpq.sch.id\n• Jam Pelayanan: Senin - Sabtu (08.00 - 15.00 WIB)"
            )

            val sections = listOf(
                "Profil PGTPQ" to "inst_profil",
                "Sejarah" to "inst_sejarah",
                "Visi Misi" to "inst_visimisi",
                "Dosen" to "inst_dosen",
                "Mata Kuliah" to "inst_matakuliah",
                "Lokasi" to "inst_lokasi",
                "Kontak" to "inst_kontak"
            )
            
            var selectedSectionIndex by remember { mutableStateOf(0) }
            var editContent by remember { mutableStateOf("") }
            var dropdownExpanded by remember { mutableStateOf(false) }
            val currentKey = sections[selectedSectionIndex].second

            LaunchedEffect(selectedSectionIndex, settings) {
                val dbValue = settings.find { it.key == currentKey }?.value
                editContent = dbValue ?: defaultInstitusiData[currentKey] ?: ""
            }

            LaunchedEffect(sheetId, webAppUrl) {
                editSheetId = sheetId
                editWebAppUrl = webAppUrl
            }

            AlertDialog(
                onDismissRequest = { 
                    showAdminSyncDialog = false
                    viewModel.clearSyncState()
                },
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Sync, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Sinkronisasi & Informasi", fontWeight = FontWeight.Bold)
                    }
                },
                text = {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 400.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // --- GOOGLE SHEETS CARD ---
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)),
                            border = BorderStroke(1.dp, Color(0xFFE2E8F0))
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("1. Sinkronisasi Google Sheets", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MaterialTheme.colorScheme.primary)
                                
                                OutlinedTextField(
                                    value = editSheetId,
                                    onValueChange = { editSheetId = it },
                                    label = { Text("Google Spreadsheet ID", fontSize = 11.sp) },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                OutlinedTextField(
                                    value = editWebAppUrl,
                                    onValueChange = { editWebAppUrl = it },
                                    label = { Text("Web App URL", fontSize = 11.sp) },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                
                                Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                                    Button(
                                        onClick = { viewModel.saveSettings(editSheetId, editWebAppUrl) },
                                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Simpan", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                                
                                Divider(color = Color(0xFFE2E8F0))
                                
                                Text("Terakhir disinkronkan: $lastSyncTime", fontSize = 10.sp, fontWeight = FontWeight.Medium, color = Color.Gray)
                                
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                    Button(
                                        onClick = { viewModel.triggerSimulatedSync() },
                                        modifier = Modifier.weight(1f),
                                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Icon(Icons.Default.OfflineShare, contentDescription = null, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Simulasi", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                    Button(
                                        onClick = { viewModel.triggerLiveSync() },
                                        modifier = Modifier.weight(1f),
                                        enabled = editWebAppUrl.isNotBlank(),
                                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Icon(Icons.Default.CloudUpload, contentDescription = null, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Live Sync", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                        
                        // --- FIREBASE SYNC CARD ---
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)),
                            border = BorderStroke(1.dp, Color(0xFFE2E8F0))
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Backup, contentDescription = null, tint = Color(0xFFF58220), modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("2. Firebase Cloud Firestore", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFFF58220))
                                }
                                Text("Sinkronkan seluruh profil, nilai, presensi, & alumni ke Firebase.", fontSize = 11.sp, color = Color.Gray)
                                Button(
                                    onClick = { viewModel.triggerFirebaseSync() },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF58220)),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Icon(Icons.Default.CloudUpload, contentDescription = null, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Sinkronkan Firebase", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        // --- GOOGLE CALENDAR SYNC CARD ---
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)),
                            border = BorderStroke(1.dp, Color(0xFFE2E8F0))
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = Color(0xFF0066CC), modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("3. Sinkronisasi Google Kalender", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF0066CC))
                                    }
                                    
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(if (hasCalendarPermission) Color(0xFFE8F5E9) else Color(0xFFFFEBEE))
                                            .padding(horizontal = 10.dp, vertical = 6.dp)
                                    ) {
                                        Text(
                                            text = if (hasCalendarPermission) "Terhubung" else "Belum Terhubung",
                                            color = if (hasCalendarPermission) Color(0xFF2E7D32) else Color(0xFFC62828),
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                                
                                Spacer(modifier = Modifier.height(4.dp))
                                
                                if (hasCalendarPermission) {
                                    if (googleCalendarEvents.isEmpty()) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 8.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Text(
                                                text = "Agenda Kosong",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.sp,
                                                color = Color(0xFF64748B)
                                            )
                                            Text(
                                                text = "Tidak ada acara di Google Kalender hari ini.",
                                                fontSize = 11.sp,
                                                color = Color(0xFF94A3B8)
                                            )
                                        }
                                    } else {
                                        googleCalendarEvents.forEachIndexed { idx, eventText ->
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(vertical = 4.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Event,
                                                    contentDescription = null,
                                                    tint = Color(0xFF1E88E5),
                                                    modifier = Modifier.size(14.dp)
                                                )
                                                Text(
                                                    text = eventText,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 11.sp,
                                                    color = Color(0xFF334155)
                                                )
                                            }
                                        }
                                    }
                                    
                                    Spacer(modifier = Modifier.height(6.dp))
                                    
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        OutlinedButton(
                                            onClick = {
                                                try {
                                                    val epochMs = selectedCalendarDate.atStartOfDay(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli()
                                                    val calendarIntent = Intent(Intent.ACTION_VIEW).apply {
                                                        data = Uri.parse("content://com.android.calendar/time/$epochMs")
                                                        flags = Intent.FLAG_ACTIVITY_NEW_TASK
                                                    }
                                                    calendarContext.startActivity(calendarIntent)
                                                } catch (e: Exception) {
                                                    Toast.makeText(calendarContext, "Membuka Google Kalender...", Toast.LENGTH_SHORT).show()
                                                }
                                            },
                                            modifier = Modifier.weight(1f),
                                            shape = RoundedCornerShape(8.dp),
                                            border = BorderStroke(1.dp, Color(0xFF0066CC)),
                                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF0066CC))
                                        ) {
                                            Icon(imageVector = Icons.Default.CalendarMonth, contentDescription = null, modifier = Modifier.size(12.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Buka Kalender", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                        }
                                        
                                        Button(
                                            onClick = {
                                                try {
                                                    val intent = Intent(Intent.ACTION_INSERT).apply {
                                                        data = android.provider.CalendarContract.Events.CONTENT_URI
                                                        val epochMs = selectedCalendarDate.atStartOfDay(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli()
                                                        putExtra(android.provider.CalendarContract.EXTRA_EVENT_BEGIN_TIME, epochMs)
                                                        putExtra(android.provider.CalendarContract.EXTRA_EVENT_END_TIME, epochMs + 60*60*1000)
                                                        putExtra(android.provider.CalendarContract.Events.TITLE, "Kegiatan PGTPQ")
                                                        putExtra(android.provider.CalendarContract.Events.DESCRIPTION, "Belajar/Bimbingan di Lembaga PGTPQ")
                                                        flags = Intent.FLAG_ACTIVITY_NEW_TASK
                                                    }
                                                    calendarContext.startActivity(intent)
                                                } catch (e: Exception) {
                                                    Toast.makeText(calendarContext, "Membuat acara...", Toast.LENGTH_SHORT).show()
                                                }
                                            },
                                            modifier = Modifier.weight(1f),
                                            shape = RoundedCornerShape(8.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0066CC))
                                        ) {
                                            Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(12.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Tambah Acara", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                } else {
                                    Column(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = "Tampilkan dan atur jadwal bimbingan, ujian, serta kegiatan akademik Anda langsung terhubung ke Google Calendar.",
                                            fontSize = 11.sp,
                                            color = Color.Gray,
                                            lineHeight = 15.sp
                                        )
                                        
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Button(
                                                onClick = {
                                                    requestCalendarPermissionLauncher.launch(android.Manifest.permission.READ_CALENDAR)
                                                },
                                                modifier = Modifier.weight(1f),
                                                shape = RoundedCornerShape(8.dp),
                                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0066CC))
                                            ) {
                                                Icon(imageVector = Icons.Default.LockOpen, contentDescription = null, modifier = Modifier.size(12.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("Beri Izin", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                            }
                                            
                                            OutlinedButton(
                                                onClick = {
                                                    try {
                                                        val calendarIntent = Intent(Intent.ACTION_VIEW).apply {
                                                            data = Uri.parse("content://com.android.calendar/time/")
                                                            flags = Intent.FLAG_ACTIVITY_NEW_TASK
                                                        }
                                                        calendarContext.startActivity(calendarIntent)
                                                    } catch (e: Exception) {
                                                        Toast.makeText(calendarContext, "Membuka Google Kalender...", Toast.LENGTH_SHORT).show()
                                                    }
                                                },
                                                modifier = Modifier.weight(1f),
                                                shape = RoundedCornerShape(8.dp),
                                                border = BorderStroke(1.dp, Color(0xFF0066CC)),
                                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF0066CC))
                                            ) {
                                                Icon(imageVector = Icons.Default.OpenInNew, contentDescription = null, modifier = Modifier.size(12.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("Buka App", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // --- INSTITUSI INFO EDITING CARD ---
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)),
                            border = BorderStroke(1.dp, Color(0xFFE2E8F0))
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("4. Kelola Informasi Institusi", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MaterialTheme.colorScheme.primary)
                                
                                Box(modifier = Modifier.fillMaxWidth()) {
                                    OutlinedTextField(
                                        value = sections[selectedSectionIndex].first,
                                        onValueChange = {},
                                        readOnly = true,
                                        label = { Text("Pilih Bagian", fontSize = 11.sp) },
                                        trailingIcon = {
                                            IconButton(onClick = { dropdownExpanded = true }) {
                                                Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                                            }
                                        },
                                        modifier = Modifier.fillMaxWidth().clickable { dropdownExpanded = true }
                                    )
                                    DropdownMenu(
                                        expanded = dropdownExpanded,
                                        onDismissRequest = { dropdownExpanded = false }
                                    ) {
                                        sections.forEachIndexed { idx, sec ->
                                            DropdownMenuItem(
                                                text = { Text(sec.first, fontSize = 12.sp) },
                                                onClick = {
                                                    selectedSectionIndex = idx
                                                    dropdownExpanded = false
                                                }
                                            )
                                        }
                                    }
                                }
                                
                                OutlinedTextField(
                                    value = editContent,
                                    onValueChange = { editContent = it },
                                    label = { Text("Isi Informasi", fontSize = 11.sp) },
                                    minLines = 3,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                
                                Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                                    Button(
                                        onClick = { 
                                            viewModel.saveSettingValue(currentKey, editContent) 
                                            Toast.makeText(calendarContext, "Informasi disimpan!", Toast.LENGTH_SHORT).show()
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Simpan", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                        
                        // Show sync status text if active
                        when (val state = syncState) {
                            is SyncState.Syncing -> {
                                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                                    CircularProgressIndicator(modifier = Modifier.size(24.dp))
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(state.step, fontSize = 11.sp, color = MaterialTheme.colorScheme.primary, textAlign = TextAlign.Center)
                                    LinearProgressIndicator(progress = state.progress, modifier = Modifier.fillMaxWidth().padding(top = 4.dp))
                                }
                            }
                            is SyncState.Success -> {
                                Text(state.message, fontSize = 11.sp, color = Color(0xFF2E7D32), fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                            }
                            is SyncState.Error -> {
                                Text(state.error, fontSize = 11.sp, color = Color(0xFFC62828), fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                            }
                            else -> {}
                        }
                    }
                },
                confirmButton = {
                    TextButton(
                        onClick = { 
                            showAdminSyncDialog = false 
                            viewModel.clearSyncState()
                        }
                    ) {
                        Text("Tutup", fontWeight = FontWeight.Bold)
                    }
                }
            )
        }

        if (showAdminPendaftaranDialog) {
            var selectedDialogTab by remember { mutableStateOf(0) }
            var editTa by remember { mutableStateOf(settings.find { it.key == "pendaftaran_ta" }?.value ?: "TA 2024 / 2025") }
            var editStatus by remember { mutableStateOf(settings.find { it.key == "pendaftaran_status" }?.value ?: "Gelombang 2 DIBUKA") }
            var editTitle by remember { mutableStateOf(settings.find { it.key == "pendaftaran_title" }?.value ?: "Pendaftaran Mahasiswa Baru PGTPQ") }
            var editDesc by remember { mutableStateOf(settings.find { it.key == "pendaftaran_desc" }?.value ?: "Pendidikan Guru Taman Pendidikan Al-Qur'an dengan Kurikulum Bersanad Qiraati & Metodologi Pengajaran Modern.") }
            var editSyarat by remember { mutableStateOf(settings.find { it.key == "pendaftaran_syarat" }?.value ?: "Fotokopi Ijazah Terakhir / KTP / Kartu Identitas\nPas foto terbaru ukuran 3x4 (2 lembar)\nMengisi Formulir Pendaftaran Online / Luring\nMengikuti Tes Pemetaan Kemampuan Baca Al-Qur'an\nBersedia mengikuti seluruh rangkaian perkuliahan PGTPQ") }
            var editWa by remember { mutableStateOf(settings.find { it.key == "pendaftaran_wa" }?.value ?: "6281234567890") }
            val dialogContext = LocalContext.current

            AlertDialog(
                onDismissRequest = { showAdminPendaftaranDialog = false },
                title = {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.HowToReg, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Kelola Pendaftaran & Data Masuk", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        TabRow(selectedTabIndex = selectedDialogTab, modifier = Modifier.fillMaxWidth()) {
                            Tab(
                                selected = selectedDialogTab == 0,
                                onClick = { selectedDialogTab = 0 },
                                text = { Text("Pengaturan Info", fontSize = 12.sp, fontWeight = FontWeight.Bold) }
                            )
                            Tab(
                                selected = selectedDialogTab == 1,
                                onClick = { selectedDialogTab = 1 },
                                text = { Text("Data Pendaftar (${inquiries.size})", fontSize = 12.sp, fontWeight = FontWeight.Bold) }
                            )
                        }
                    }
                },
                text = {
                    Box(modifier = Modifier.fillMaxWidth().height(380.dp)) {
                        if (selectedDialogTab == 0) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .verticalScroll(rememberScrollState()),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    text = "Perubahan informasi pendaftaran di bawah ini akan langsung tampil secara riil pada menu Pendaftaran di role Tamu.",
                                    fontSize = 12.sp,
                                    color = Color.Gray,
                                    lineHeight = 16.sp
                                )

                                OutlinedTextField(
                                    value = editTa,
                                    onValueChange = { editTa = it },
                                    label = { Text("Tahun Akademik") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth().testTag("admin_edit_pendaftaran_ta")
                                )

                                OutlinedTextField(
                                    value = editStatus,
                                    onValueChange = { editStatus = it },
                                    label = { Text("Status / Gelombang Pendaftaran") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth().testTag("admin_edit_pendaftaran_status")
                                )

                                OutlinedTextField(
                                    value = editTitle,
                                    onValueChange = { editTitle = it },
                                    label = { Text("Judul Pendaftaran") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth().testTag("admin_edit_pendaftaran_title")
                                )

                                OutlinedTextField(
                                    value = editDesc,
                                    onValueChange = { editDesc = it },
                                    label = { Text("Deskripsi Singkat Program") },
                                    minLines = 2,
                                    modifier = Modifier.fillMaxWidth().testTag("admin_edit_pendaftaran_desc")
                                )

                                OutlinedTextField(
                                    value = editSyarat,
                                    onValueChange = { editSyarat = it },
                                    label = { Text("Persyaratan (1 baris = 1 poin)") },
                                    minLines = 4,
                                    modifier = Modifier.fillMaxWidth().testTag("admin_edit_pendaftaran_syarat")
                                )

                                OutlinedTextField(
                                    value = editWa,
                                    onValueChange = { editWa = it },
                                    label = { Text("Nomor WhatsApp Admisi (contoh: 6281234567890)") },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                    modifier = Modifier.fillMaxWidth().testTag("admin_edit_pendaftaran_wa")
                                )
                            }
                        } else {
                            Column(modifier = Modifier.fillMaxSize()) {
                                Button(
                                    onClick = {
                                        viewModel.triggerLiveSync()
                                        Toast.makeText(dialogContext, "Menyingkronkan data pendaftar ke Google Sheet...", Toast.LENGTH_SHORT).show()
                                    },
                                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF04AA6D))
                                ) {
                                    Icon(Icons.Default.Sync, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Sinkronkan Ke Google Sheets Now", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }

                                if (inquiries.isEmpty()) {
                                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                        Text("Belum ada formulir pendaftaran yang masuk.", color = Color.Gray, fontSize = 13.sp)
                                    }
                                } else {
                                    LazyColumn(
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.fillMaxSize()
                                    ) {
                                        items(inquiries) { inq ->
                                            Card(
                                                modifier = Modifier.fillMaxWidth(),
                                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                                                border = BorderStroke(1.dp, Color(0xFFE2E8F0))
                                            ) {
                                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                                    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                                        Text(inq.name, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MaterialTheme.colorScheme.primary)
                                                        Text(
                                                            java.text.SimpleDateFormat("dd/MM/yy HH:mm", java.util.Locale.getDefault()).format(java.util.Date(inq.timestamp)),
                                                            fontSize = 10.sp,
                                                            color = Color.Gray
                                                        )
                                                    }
                                                    Text("• WA: ${inq.emailOrPhone}", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                                    if (inq.tempatLahir.isNotBlank() || inq.tanggalLahir.isNotBlank()) {
                                                        Text("• TTL: ${inq.tempatLahir}, ${inq.tanggalLahir}", fontSize = 11.sp)
                                                    }
                                                    if (inq.jenisKelamin.isNotBlank()) {
                                                        Text("• Jenis Kelamin: ${inq.jenisKelamin}", fontSize = 11.sp)
                                                    }
                                                    if (inq.alamat.isNotBlank() || inq.kortanKecamatan.isNotBlank()) {
                                                        Text("• Alamat: ${inq.alamat} (Kortan/Kec: ${inq.kortanKecamatan})", fontSize = 11.sp)
                                                    }
                                                    if (inq.pendidikanTerakhir.isNotBlank()) {
                                                        Text("• Pendidikan Terakhir: ${inq.pendidikanTerakhir}", fontSize = 11.sp)
                                                    }
                                                    if (inq.namaAyah.isNotBlank() || inq.namaIbu.isNotBlank()) {
                                                        Text("• Orang Tua: Ayah (${inq.namaAyah}) / Ibu (${inq.namaIbu})", fontSize = 11.sp)
                                                    }
                                                    if (inq.alasanMotivasi.isNotBlank()) {
                                                        Text("• Motivasi: ${inq.alasanMotivasi}", fontSize = 11.sp, fontStyle = FontStyle.Italic, color = Color(0xFF334155))
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    if (selectedDialogTab == 0) {
                        Button(
                            onClick = {
                                viewModel.saveSettingValue("pendaftaran_ta", editTa)
                                viewModel.saveSettingValue("pendaftaran_status", editStatus)
                                viewModel.saveSettingValue("pendaftaran_title", editTitle)
                                viewModel.saveSettingValue("pendaftaran_desc", editDesc)
                                viewModel.saveSettingValue("pendaftaran_syarat", editSyarat)
                                viewModel.saveSettingValue("pendaftaran_wa", editWa)
                                Toast.makeText(dialogContext, "Pengaturan pendaftaran berhasil disimpan!", Toast.LENGTH_SHORT).show()
                                showAdminPendaftaranDialog = false
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                        ) {
                            Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Simpan Perubahan", fontWeight = FontWeight.Bold)
                        }
                    } else {
                        Button(
                            onClick = { showAdminPendaftaranDialog = false },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                        ) {
                            Text("Tutup", fontWeight = FontWeight.Bold)
                        }
                    }
                },
                dismissButton = {
                    if (selectedDialogTab == 0) {
                        TextButton(onClick = { showAdminPendaftaranDialog = false }) {
                            Text("Batal")
                        }
                    }
                }
            )
        }

        if (showAdminJadwalDialog) {
            AlertDialog(
                onDismissRequest = { showAdminJadwalDialog = false },
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Jadwal Kuliah Ahad", fontWeight = FontWeight.Bold)
                    }
                },
                text = {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 400.dp)
                    ) {
                        Button(
                            onClick = {
                                showAddScheduleDialog = true
                            },
                            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Tambah Jadwal Baru", fontWeight = FontWeight.Bold)
                        }
                        
                        if (schedulesList.isEmpty()) {
                            Box(modifier = Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                                Text("Belum ada jadwal kuliah terdaftar.", color = Color.Gray, fontSize = 13.sp)
                            }
                        } else {
                            LazyColumn(modifier = Modifier.weight(1f)) {
                                items(schedulesList) { schedule ->
                                    Card(
                                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(12.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(schedule.subjectName, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                                Text("Pengampu: ${schedule.instructorName}", fontSize = 11.sp, color = MaterialTheme.colorScheme.tertiary, fontWeight = FontWeight.SemiBold)
                                                Text("Kelas: ${schedule.classGroup}", fontSize = 11.sp, color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.Bold)
                                                Text("Waktu: ${schedule.timeRange} • ${schedule.executionDate}", fontSize = 11.sp, color = Color.Gray)
                                            }
                                            IconButton(onClick = { viewModel.deleteSchedule(schedule) }) {
                                                Icon(Icons.Default.Delete, contentDescription = "Hapus", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showAdminJadwalDialog = false }) {
                        Text("Tutup", fontWeight = FontWeight.Bold)
                    }
                }
            )
        }

        if (showAddScheduleDialog) {
            AddScheduleDialog(
                onDismiss = { showAddScheduleDialog = false },
                onSave = { schedule ->
                    viewModel.saveSchedule(schedule)
                    showAddScheduleDialog = false
                }
            )
        }

        if (showAdminUsersDialog) {
            AdminUsersDialog(
                students = students,
                lecturers = lecturersList,
                alumni = alumniList,
                onDismiss = { showAdminUsersDialog = false },
                onAddStudent = {
                    studentToEdit = null
                    showAddEditStudentDialog = true
                },
                onEditStudent = { student ->
                    studentToEdit = student
                    showAddEditStudentDialog = true
                },
                onDeleteStudent = { student ->
                    viewModel.deleteStudent(student)
                },
                onAddLecturer = {
                    selectedLecturerToEdit = null
                    showAddEditLecturerDialog = true
                },
                onEditLecturer = { lecturer ->
                    selectedLecturerToEdit = lecturer
                    showAddEditLecturerDialog = true
                },
                onDeleteLecturer = { lecturer ->
                    viewModel.deleteLecturer(lecturer)
                },
                onAddAlumni = {
                    selectedAlumniToEdit = null
                    showAddEditAlumniDialog = true
                },
                onEditAlumni = { alum ->
                    selectedAlumniToEdit = alum
                    showAddEditAlumniDialog = true
                },
                onDeleteAlumni = { alum ->
                    viewModel.deleteAlumni(alum)
                }
            )
        }

        if (showAddEditLecturerDialog) {
            AddEditLecturerDialog(
                lecturer = selectedLecturerToEdit,
                onDismiss = { showAddEditLecturerDialog = false },
                onSave = { lecturer ->
                    viewModel.saveLecturer(lecturer)
                    showAddEditLecturerDialog = false
                }
            )
        }

        if (showAddEditAlumniDialog) {
            RegisterAlumniDialog(
                alumni = selectedAlumniToEdit,
                onDismiss = { showAddEditAlumniDialog = false },
                onSave = { alum ->
                    viewModel.saveAlumni(alum)
                    showAddEditAlumniDialog = false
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

        selectedAttendanceToEdit?.let { att ->
            val studentName = students.find { it.nim == att.studentNim }?.name ?: att.studentNim
            EditAttendanceDialog(
                attendanceItem = att,
                studentName = studentName,
                onDismiss = { selectedAttendanceToEdit = null },
                onSave = { updatedItem ->
                    viewModel.saveAttendance(updatedItem)
                    selectedAttendanceToEdit = null
                }
            )
        }

        quickAddAttendanceForStudent?.let { student ->
            QuickAddAttendanceForStudentDialog(
                student = student,
                onDismiss = { quickAddAttendanceForStudent = null },
                onSave = { newAttendance ->
                    viewModel.saveAttendance(newAttendance)
                    quickAddAttendanceForStudent = null
                }
            )
        }

        // --- News Management Dialogs ---
        if (showAddEditNewsDialog) {
            var title by remember { mutableStateOf(newsToEdit?.title ?: "") }
            var description by remember { mutableStateOf(newsToEdit?.description ?: "") }
            var imageUrl by remember { mutableStateOf(newsToEdit?.imageUrl ?: "") }
            var dateStr by remember { mutableStateOf(newsToEdit?.date ?: "") }
            val newsPhotoLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.GetContent()
            ) { uri -> if (uri != null) imageUrl = uri.toString() }

            AlertDialog(
                onDismissRequest = {
                    showAddEditNewsDialog = false
                    newsToEdit = null
                },
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(imageVector = Icons.Default.Campaign, contentDescription = null, tint = Color(0xFF04AA6D))
                        Text(
                            text = if (newsToEdit == null) "Tambah Kabar Terkini" else "Edit Kabar Terkini",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                    }
                },
                text = {
                    Column(
                        modifier = Modifier.verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Unggah kabar atau pengumuman terbaru yang akan dikelola oleh Admin.",
                            fontSize = 12.sp,
                            color = Color(0xFF64748B)
                        )

                        OutlinedTextField(
                            value = title,
                            onValueChange = { title = it },
                            label = { Text("Judul Kabar") },
                            placeholder = { Text("misal: Penerimaan Mahasiswa Baru PGTPQ") },
                            modifier = Modifier.fillMaxWidth().testTag("news_title_input"),
                            singleLine = true
                        )

                        OutlinedTextField(
                            value = description,
                            onValueChange = { description = it },
                            label = { Text("Deskripsi / Keterangan Kabar") },
                            placeholder = { Text("Tuliskan deskripsi lengkap...") },
                            modifier = Modifier.fillMaxWidth().testTag("news_desc_input"),
                            minLines = 4,
                            maxLines = 8
                        )

                        OutlinedTextField(
                            value = imageUrl,
                            onValueChange = { imageUrl = it },
                            label = { Text("URL / URI Gambar Header") },
                            placeholder = { Text("https://... atau pilih dari galeri di bawah") },
                            modifier = Modifier.fillMaxWidth().testTag("news_image_input"),
                            singleLine = true
                        )

                        OutlinedButton(
                            onClick = { newsPhotoLauncher.launch("image/*") },
                            modifier = Modifier.fillMaxWidth().testTag("news_pick_gallery_button"),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, Color(0xFF04AA6D))
                        ) {
                            Icon(
                                imageVector = Icons.Default.PhotoLibrary,
                                contentDescription = "Pilih Foto dari Galeri / File",
                                tint = Color(0xFF04AA6D),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (imageUrl.isBlank()) "Pilih Foto dari Galeri / File" else "Ganti Foto dari Galeri / File",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = Color(0xFF04AA6D)
                            )
                        }

                        if (imageUrl.isNotBlank()) {
                            Card(
                                modifier = Modifier.fillMaxWidth().height(120.dp),
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, Color(0xFFCBD5E1))
                            ) {
                                Box(modifier = Modifier.fillMaxSize()) {
                                    AsyncImage(
                                        model = ImageRequest.Builder(LocalContext.current)
                                            .data(imageUrl)
                                            .crossfade(true)
                                            .build(),
                                        contentDescription = "Preview Gambar Header",
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop
                                    )
                                    Surface(
                                        color = Color.Black.copy(alpha = 0.6f),
                                        shape = CircleShape,
                                        modifier = Modifier.align(Alignment.TopEnd).padding(6.dp)
                                    ) {
                                        IconButton(
                                            onClick = { imageUrl = "" },
                                            modifier = Modifier.size(26.dp)
                                        ) {
                                            Icon(Icons.Default.Close, contentDescription = "Hapus Gambar", tint = Color.White, modifier = Modifier.size(14.dp))
                                        }
                                    }
                                }
                            }
                        }

                        Text("Pilihan Preset Gambar:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF475569))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.horizontalScroll(rememberScrollState())
                        ) {
                            val presets = listOf(
                                "Penerimaan" to "https://images.unsplash.com/photo-1577896851231-70ef18881754?auto=format&fit=crop&w=800&q=80",
                                "Pelatihan" to "https://images.unsplash.com/photo-1524178232363-1fb2b075b655?auto=format&fit=crop&w=800&q=80",
                                "Perkuliahan" to "https://images.unsplash.com/photo-1427504494785-3a9ca7044f45?auto=format&fit=crop&w=800&q=80",
                                "Wisuda" to "https://images.unsplash.com/photo-1523050854058-8df90110c9f1?auto=format&fit=crop&w=800&q=80"
                            )
                            presets.forEach { (label, url) ->
                                FilterChip(
                                    selected = imageUrl == url,
                                    onClick = { imageUrl = url },
                                    label = { Text(label, fontSize = 11.sp) }
                                )
                            }
                        }

                        OutlinedTextField(
                            value = dateStr,
                            onValueChange = { dateStr = it },
                            label = { Text("Tanggal Terbit") },
                            modifier = Modifier.fillMaxWidth().testTag("news_date_input"),
                            singleLine = true
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (title.isNotBlank() && description.isNotBlank()) {
                                val item = NewsItem(
                                    id = newsToEdit?.id ?: 0,
                                    title = title.trim(),
                                    description = description.trim(),
                                    imageUrl = imageUrl.trim(),
                                    date = dateStr.ifBlank { "23 Juli 2026" }.trim(),
                                    author = "Admin PGTPQ"
                                )
                                viewModel.saveNews(item)
                                showAddEditNewsDialog = false
                                newsToEdit = null
                            }
                        },
                        enabled = title.isNotBlank() && description.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF04AA6D)),
                        modifier = Modifier.testTag("news_save_button")
                    ) {
                        Text("Simpan Kabar", color = Color.White)
                    }
                },
                dismissButton = {
                    OutlinedButton(
                        onClick = {
                            showAddEditNewsDialog = false
                            newsToEdit = null
                        }
                    ) {
                        Text("Batal")
                    }
                },
                shape = RoundedCornerShape(16.dp),
                containerColor = Color.White
            )
        }

        if (selectedNewsDetail != null) {
            val news = selectedNewsDetail!!
            AlertDialog(
                onDismissRequest = { selectedNewsDetail = null },
                confirmButton = {
                    Button(
                        onClick = { selectedNewsDetail = null },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF04AA6D))
                    ) {
                        Text("Tutup", color = Color.White)
                    }
                },
                title = null,
                text = {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (news.imageUrl.isNotBlank()) {
                            AsyncImage(
                                model = news.imageUrl,
                                contentDescription = news.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(180.dp)
                                    .clip(RoundedCornerShape(12.dp))
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CalendarToday,
                                    contentDescription = null,
                                    tint = Color(0xFF64748B),
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = news.date.ifBlank { "Terbaru" },
                                    fontSize = 12.sp,
                                    color = Color(0xFF64748B)
                                )
                            }
                            Text(
                                text = news.author,
                                fontSize = 11.sp,
                                color = Color(0xFF04AA6D),
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .background(Color(0xFFE8F5E9), RoundedCornerShape(6.dp))
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }

                        Text(
                            text = news.title,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = Color(0xFF1E293B)
                        )

                        Divider(color = Color(0xFFE2E8F0))

                        Text(
                            text = news.description,
                            fontSize = 14.sp,
                            color = Color(0xFF334155),
                            lineHeight = 22.sp
                        )
                    }
                },
                shape = RoundedCornerShape(16.dp),
                containerColor = Color.White
            )
        }

        if (newsToDeleteId != null) {
            AlertDialog(
                onDismissRequest = { newsToDeleteId = null },
                title = { Text("Hapus Kabar Terkini?", fontWeight = FontWeight.Bold) },
                text = { Text("Apakah Anda yakin ingin menghapus kabar terkini ini dari Beranda?") },
                confirmButton = {
                    Button(
                        onClick = {
                            newsToDeleteId?.let { viewModel.deleteNews(it) }
                            newsToDeleteId = null
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE53935))
                    ) {
                        Text("Hapus", color = Color.White)
                    }
                },
                dismissButton = {
                    OutlinedButton(onClick = { newsToDeleteId = null }) {
                        Text("Batal")
                    }
                },
                shape = RoundedCornerShape(16.dp),
                containerColor = Color.White
            )
        }

        if (showAddEditStudentDialog) {
            AddEditStudentDialog(
                student = studentToEdit,
                canEdit = canEditStudents,
                onDismiss = { showAddEditStudentDialog = false },
                onSave = { student ->
                    viewModel.saveStudent(student)
                    showAddEditStudentDialog = false
                },
                onDelete = { student ->
                    viewModel.deleteStudent(student)
                    showAddEditStudentDialog = false
                }
            )
        }

        if (showAddStudentGroupDialog) {
            val context = LocalContext.current
            AlertDialog(
                onDismissRequest = { showAddStudentGroupDialog = false },
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.GroupAdd, contentDescription = null, tint = Color(0xFF04AA6D))
                        Text("Tambah Grup Mahasiswa", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    }
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            "Masukkan nama atau angkatan grup mahasiswa baru (khusus Admin).",
                            fontSize = 13.sp,
                            color = Color.Gray
                        )
                        OutlinedTextField(
                            value = newGroupNameInput,
                            onValueChange = { newGroupNameInput = it },
                            label = { Text("Nama / Angkatan Grup") },
                            placeholder = { Text("Contoh: 2025 / Kelas Khusus") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFF04AA6D),
                                focusedLabelColor = Color(0xFF04AA6D)
                            )
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            val trimmed = newGroupNameInput.trim()
                            if (trimmed.isNotEmpty()) {
                                if (!customAddedGroups.contains(trimmed)) {
                                    customAddedGroups = customAddedGroups + trimmed
                                }
                                val formattedName = if (trimmed.startsWith("Grup")) trimmed else if (trimmed.all { it.isDigit() }) "Grup Angkatan $trimmed" else "Grup $trimmed"
                                customGroupDisplayNames = customGroupDisplayNames + (trimmed to formattedName)
                                Toast.makeText(context, "Grup '$formattedName' berhasil ditambahkan", Toast.LENGTH_SHORT).show()
                            }
                            showAddStudentGroupDialog = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF04AA6D)),
                        enabled = newGroupNameInput.isNotBlank()
                    ) {
                        Text("Tambah", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    OutlinedButton(
                        onClick = { showAddStudentGroupDialog = false }
                    ) {
                        Text("Batal")
                    }
                },
                shape = RoundedCornerShape(16.dp),
                containerColor = Color.White
            )
        }

        if (groupToRename != null) {
            val context = LocalContext.current
            val currentKey = groupToRename!!
            AlertDialog(
                onDismissRequest = { groupToRename = null },
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.Edit, contentDescription = null, tint = Color(0xFF04AA6D))
                        Text("Ubah Nama Grup", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    }
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            "Ubah nama tampilan grup mahasiswa untuk angkatan/kategori ini.",
                            fontSize = 13.sp,
                            color = Color.Gray
                        )
                        OutlinedTextField(
                            value = renameGroupNameInput,
                            onValueChange = { renameGroupNameInput = it },
                            label = { Text("Nama Grup Baru") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFF04AA6D),
                                focusedLabelColor = Color(0xFF04AA6D)
                            )
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            val trimmed = renameGroupNameInput.trim()
                            if (trimmed.isNotEmpty()) {
                                customGroupDisplayNames = customGroupDisplayNames + (currentKey to trimmed)
                                Toast.makeText(context, "Nama grup berhasil diperbarui", Toast.LENGTH_SHORT).show()
                            }
                            groupToRename = null
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF04AA6D)),
                        enabled = renameGroupNameInput.isNotBlank()
                    ) {
                        Text("Simpan", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    OutlinedButton(
                        onClick = { groupToRename = null }
                    ) {
                        Text("Batal")
                    }
                },
                shape = RoundedCornerShape(16.dp),
                containerColor = Color.White
            )
        }

        if (showManageBannersDialog) {
            ManageBannersDialog(
                banners = bannersList,
                onDismiss = { showManageBannersDialog = false },
                onAddBannerClick = {
                    bannerToEdit = null
                    showAddEditBannerDialog = true
                },
                onEditBannerClick = { banner ->
                    bannerToEdit = banner
                    showAddEditBannerDialog = true
                },
                onDeleteBannerClick = { banner ->
                    viewModel.deleteBanner(banner)
                }
            )
        }

        if (showAddEditBannerDialog) {
            AddEditBannerDialog(
                bannerToEdit = bannerToEdit,
                onDismiss = {
                    showAddEditBannerDialog = false
                    bannerToEdit = null
                },
                onSave = { banner ->
                    viewModel.saveBanner(banner)
                    showAddEditBannerDialog = false
                    bannerToEdit = null
                }
            )
        }

        if (showAddEditCurriculumDialog) {
            AddEditCurriculumDialog(
                curriculumToEdit = curriculumToEdit,
                onDismiss = {
                    showAddEditCurriculumDialog = false
                    curriculumToEdit = null
                },
                onSave = { item ->
                    viewModel.addOrUpdateCurriculumItem(item)
                    showAddEditCurriculumDialog = false
                    curriculumToEdit = null
                }
            )
        }

        if (curriculumToDeleteId != null) {
            AlertDialog(
                onDismissRequest = { curriculumToDeleteId = null },
                title = { Text("Hapus Mata Pelajaran?", fontWeight = FontWeight.Bold) },
                text = { Text("Apakah Anda yakin ingin menghapus mata pelajaran ini dari Kalender Pendidikan?") },
                confirmButton = {
                    Button(
                        onClick = {
                            curriculumToDeleteId?.let { viewModel.deleteCurriculumItem(it) }
                            curriculumToDeleteId = null
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE53935))
                    ) {
                        Text("Hapus", color = Color.White)
                    }
                },
                dismissButton = {
                    OutlinedButton(onClick = { curriculumToDeleteId = null }) {
                        Text("Batal")
                    }
                },
                shape = RoundedCornerShape(16.dp),
                containerColor = Color.White
            )
        }

        if (selectedStatType != null) {
            StatDetailDialog(
                statType = selectedStatType!!,
                students = students,
                alumniList = alumniList,
                onDismiss = { selectedStatType = null }
            )
        }

        if (showTranskripNilaiDialog) {
            TranskripNilaiDialog(
                student = loggedInStudent,
                gradesList = grades,
                webAppUrl = webAppUrl,
                onDismiss = { showTranskripNilaiDialog = false }
            )
        }

        if (showTugasMahasiswaDialog) {
            TugasMahasiswaDialog(
                student = loggedInStudent,
                tasksList = customTaskList,
                onDismiss = { showTugasMahasiswaDialog = false }
            )
        }

        if (showCatatTugasDosenDialog) {
            CatatTugasDosenDialog(
                students = students,
                tasksList = customTaskList,
                onAddTask = { newTask ->
                    customTaskList = listOf(newTask) + customTaskList
                },
                onDeleteTask = { taskId ->
                    customTaskList = customTaskList.filterNot { it.id == taskId }
                },
                onDismiss = { showCatatTugasDosenDialog = false }
            )
        }

        if (showNotificationsDialog) {
            val notifContext = LocalContext.current
            NotificationsDialog(
                notifications = allNotifications,
                readIds = readNotificationIds,
                onMarkAllRead = {
                    readNotificationIds = readNotificationIds + allNotifications.map { it.id }.toSet()
                    Toast.makeText(notifContext, "Semua notifikasi telah ditandai dibaca", Toast.LENGTH_SHORT).show()
                },
                onNotificationClick = { notif ->
                    readNotificationIds = readNotificationIds + notif.id
                    if (notif.originalNews != null) {
                        selectedNewsDetail = notif.originalNews
                        showNotificationsDialog = false
                    } else if (notif.originalPost != null) {
                        showNotificationsDialog = false
                        val komIdx = tamuTabs.indexOfFirst { it.first == "Komunitas" }
                        if (komIdx != -1) {
                            selectedTamuTab = komIdx
                        }
                        Toast.makeText(notifContext, "Membuka postingan komunitas ${notif.originalPost.authorName}", Toast.LENGTH_SHORT).show()
                    }
                },
                onDismiss = { showNotificationsDialog = false }
            )
        }

        if (showWadhifahDialog) {
            WadhifahYaumiyahDialog(
                onDismiss = { showWadhifahDialog = false }
            )
        }

        if (showKhizibKhofiDialog) {
            KhizibKhofiDialog(
                onDismiss = { showKhizibKhofiDialog = false }
            )
        }

        if (showSuratPilihanDialog) {
            SuratPilihanDialog(
                onDismiss = { showSuratPilihanDialog = false }
            )
        }

        if (showJuzAmmaDialog) {
            JuzAmmaDialog(
                onDismiss = { showJuzAmmaDialog = false }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsDialog(
    notifications: List<AppNotification>,
    readIds: Set<String>,
    onMarkAllRead: () -> Unit,
    onNotificationClick: (AppNotification) -> Unit,
    onDismiss: () -> Unit
) {
    val unreadCount = notifications.count { it.id !in readIds }

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.fillMaxWidth().padding(8.dp),
        shape = RoundedCornerShape(20.dp),
        containerColor = Color.White,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFFEF3C7)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.NotificationsActive,
                            contentDescription = null,
                            tint = Color(0xFFD97706)
                        )
                    }
                    Column {
                        Text("Notifikasi Terbaru", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFF1E293B))
                        Text(
                            if (unreadCount > 0) "$unreadCount postingan belum dibaca" else "Semua notifikasi telah dibaca",
                            fontSize = 11.sp,
                            color = if (unreadCount > 0) Color(0xFFD97706) else Color(0xFF64748B)
                        )
                    }
                }
                IconButton(onClick = onDismiss, modifier = Modifier.size(28.dp)) {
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
                if (unreadCount > 0) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(
                            onClick = onMarkAllRead,
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Icon(Icons.Default.DoneAll, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Tandai Semua Dibaca", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                if (notifications.isEmpty()) {
                    Box(modifier = Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                        Text("Belum ada notifikasi postingan.", fontSize = 12.sp, color = Color.Gray)
                    }
                } else {
                    notifications.forEach { notif ->
                        val isRead = notif.id in readIds
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onNotificationClick(notif) },
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isRead) Color(0xFFF8FAFC) else Color(0xFFEFF6FF)
                            ),
                            border = BorderStroke(1.dp, if (isRead) Color(0xFFE2E8F0) else Color(0xFFBFDBFE))
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Surface(
                                            color = if (notif.category == "Kabar Terkini") Color(0xFFDCFCE7) else Color(0xFFE0E7FF),
                                            shape = RoundedCornerShape(6.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Icon(
                                                    imageVector = if (notif.category == "Kabar Terkini") Icons.Default.Newspaper else Icons.Default.Forum,
                                                    contentDescription = null,
                                                    tint = if (notif.category == "Kabar Terkini") Color(0xFF15803D) else Color(0xFF4338CA),
                                                    modifier = Modifier.size(12.dp)
                                                )
                                                Text(
                                                    text = notif.category,
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (notif.category == "Kabar Terkini") Color(0xFF15803D) else Color(0xFF4338CA)
                                                )
                                            }
                                        }

                                        if (!isRead) {
                                            Box(
                                                modifier = Modifier
                                                    .size(8.dp)
                                                    .background(Color(0xFFFE5A24), CircleShape)
                                            )
                                        }
                                    }

                                    Text(notif.date, fontSize = 10.sp, color = Color(0xFF64748B))
                                }

                                Text(
                                    text = notif.title,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = Color(0xFF0F172A),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )

                                Text(
                                    text = notif.body,
                                    fontSize = 11.sp,
                                    color = Color(0xFF475569),
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
                                    horizontalArrangement = Arrangement.End,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (notif.category == "Kabar Terkini") "Lihat Berita →" else "Lihat Komunitas →",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            OutlinedButton(
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Tutup")
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TranskripNilaiDialog(
    student: Student?,
    studentsList: List<Student> = emptyList(),
    gradesList: List<Grade>,
    webAppUrl: String = "",
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val studentNim = student?.nim ?: "25463"
    val allStudents = if (studentsList.isNotEmpty()) studentsList else listOf(
        student ?: Student(
            nim = "25463",
            name = "Siti Aminah",
            gender = "Perempuan",
            entryYear = "2024",
            classGroup = "Marhalah 1",
            status = "Aktif",
            phone = "08123456789",
            address = "Surabaya"
        )
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.fillMaxWidth().padding(4.dp),
        shape = RoundedCornerShape(20.dp),
        containerColor = Color.White,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFE6F4EA)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Analytics,
                            contentDescription = null,
                            tint = Color(0xFF04AA6D)
                        )
                    }
                    Column {
                        Text("Hasil Nilai & Transkrip", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFF1E293B))
                        Text("Portal Mahasiswa PGTPQ", fontSize = 11.sp, color = Color(0xFF64748B))
                    }
                }
                IconButton(onClick = onDismiss, modifier = Modifier.size(28.dp)) {
                    Icon(Icons.Default.Close, contentDescription = "Tutup", tint = Color.Gray)
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                SemesterGradeTableView(
                    students = allStudents,
                    gradesList = gradesList,
                    initialNim = studentNim,
                    isEditable = false,
                    webAppUrl = webAppUrl
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF64748B)),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("Tutup", fontWeight = FontWeight.Bold)
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TugasMahasiswaDialog(
    student: Student?,
    tasksList: List<MahasiswaTask>,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var selectedFilterTab by remember { mutableStateOf(0) }
    var selectedTaskDetail by remember { mutableStateOf<MahasiswaTask?>(null) }
    var showSubmitTaskDialog by remember { mutableStateOf<String?>(null) }
    var taskLinkInput by remember { mutableStateOf("") }
    var submittedTaskIds by remember { mutableStateOf(setOf<String>()) }

    val availableTasks = remember(tasksList, student) {
        tasksList.filter { task ->
            if (task.taskState.equals("Draft", ignoreCase = true)) return@filter false
            if (student == null) {
                true
            } else {
                task.targetType == "Umum" ||
                (task.targetStudentNim != null && task.targetStudentNim == student.nim) ||
                (task.targetStudentName != null && task.targetStudentName.equals(student.name, ignoreCase = true))
            }
        }
    }

    val filteredTasks = availableTasks.map { task ->
        if (submittedTaskIds.contains(task.id) && task.status == "Belum Dikumpulkan") {
            task.copy(status = "Sudah Dikumpulkan")
        } else task
    }.filter { task ->
        when (selectedFilterTab) {
            1 -> task.status == "Belum Dikumpulkan"
            2 -> task.status != "Belum Dikumpulkan"
            else -> true
        }
    }

    val currentSelectedTaskDetail = selectedTaskDetail?.let { activeDetail ->
        if (submittedTaskIds.contains(activeDetail.id)) {
            activeDetail.copy(status = "Sudah Dikumpulkan")
        } else activeDetail
    }

    var noteInput by remember { mutableStateOf("Sudah saya kerjakan ustadz, mohon koreksinya.") }
    var selectedFileName by remember { mutableStateOf<String?>("Tugas_Makharijul_Huruf.pdf") }
    var selectedFileSize by remember { mutableStateOf("2.1 MB") }

    val taskFilePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            val (fileName, fileSize) = try {
                var name: String? = null
                var sizeStr = "2.1 MB"
                val cursor = context.contentResolver.query(uri, null, null, null, null)
                cursor?.use {
                    if (it.moveToFirst()) {
                        val nameIndex = it.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
                        if (nameIndex != -1) {
                            name = it.getString(nameIndex)
                        }
                        val sizeIndex = it.getColumnIndex(android.provider.OpenableColumns.SIZE)
                        if (sizeIndex != -1) {
                            val bytes = it.getLong(sizeIndex)
                            if (bytes > 0) {
                                sizeStr = if (bytes < 1024 * 1024) "${bytes / 1024} KB" else String.format("%.1f MB", bytes / (1024.0 * 1024.0))
                            }
                        }
                    }
                }
                (name ?: uri.lastPathSegment ?: "Tugas_Makharijul_Huruf.pdf") to sizeStr
            } catch (e: Exception) {
                (uri.lastPathSegment ?: "Tugas_Makharijul_Huruf.pdf") to "2.1 MB"
            }
            selectedFileName = fileName
            selectedFileSize = fileSize
            Toast.makeText(context, "File dipilih: $fileName", Toast.LENGTH_SHORT).show()
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 8.dp),
        shape = RoundedCornerShape(20.dp),
        containerColor = Color.White,
        title = {
            if (showSubmitTaskDialog != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { showSubmitTaskDialog = null },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali",
                            tint = Color(0xFF0F172A)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Kumpulkan Tugas",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = Color(0xFF0F172A)
                    )
                }
            } else if (currentSelectedTaskDetail == null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFE8F5E9)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Assignment,
                                contentDescription = null,
                                tint = Color(0xFF1B7A4E)
                            )
                        }
                        Column {
                            Text("Daftar Tugas Mahasiswa", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFF1E293B))
                            Text("Tugas & Penugasan Bimbingan", fontSize = 11.sp, color = Color(0xFF64748B))
                        }
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.Default.Close, contentDescription = "Tutup", tint = Color.Gray)
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { selectedTaskDetail = null },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali",
                            tint = Color(0xFF0F172A)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = currentSelectedTaskDetail.title,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = Color(0xFF0F172A),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        },
        text = {
            if (showSubmitTaskDialog != null) {
                val activeTaskId = showSubmitTaskDialog!!
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Divider(color = Color(0xFFF1F5F9), thickness = 1.dp)

                    // Section: Pilih File
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Pilih File",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = Color(0xFF0F172A)
                        )

                        if (selectedFileName == null) {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        try {
                                            taskFilePickerLauncher.launch("*/*")
                                        } catch (e: Exception) {
                                            Toast.makeText(context, "Membuka pengelola file...", Toast.LENGTH_SHORT).show()
                                        }
                                    },
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
                                border = BorderStroke(1.5.dp, Color(0xFF2563EB))
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.UploadFile,
                                        contentDescription = null,
                                        tint = Color(0xFF2563EB),
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Pilih File",
                                        color = Color(0xFF2563EB),
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        } else {
                            val ext = selectedFileName?.substringAfterLast('.', "pdf")?.lowercase() ?: "pdf"
                            val (extBg, extLabel) = when (ext) {
                                "pdf" -> Color(0xFFEF4444) to "pdf"
                                "doc", "docx" -> Color(0xFF2563EB) to "doc"
                                "zip", "rar" -> Color(0xFFD97706) to "zip"
                                "png", "jpg", "jpeg" -> Color(0xFF16A34A) to "img"
                                else -> Color(0xFF64748B) to ext.take(3)
                            }

                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
                                border = BorderStroke(1.dp, Color(0xFFF1F5F9))
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(38.dp)
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(extBg),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = extLabel,
                                                color = Color.White,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 11.sp
                                            )
                                        }
                                        Column {
                                            Text(
                                                text = selectedFileName!!,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.sp,
                                                color = Color(0xFF0F172A),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = selectedFileSize,
                                                fontSize = 11.sp,
                                                color = Color(0xFF64748B)
                                            )
                                        }
                                    }

                                    IconButton(
                                        onClick = { selectedFileName = null },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = "Hapus File",
                                            tint = Color(0xFF0F172A)
                                        )
                                    }
                                }
                            }

                            Text(
                                text = "Pilih File Lain",
                                color = Color(0xFF2563EB),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .clickable {
                                        try {
                                            taskFilePickerLauncher.launch("*/*")
                                        } catch (e: Exception) {
                                            Toast.makeText(context, "Membuka pengelola file...", Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                    .padding(vertical = 4.dp)
                            )
                        }
                    }

                    // Section: Catatan untuk Dosen (Opsional)
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Catatan untuk Dosen (Opsional)",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = Color(0xFF0F172A)
                        )

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            border = BorderStroke(1.dp, Color(0xFFCBD5E1))
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp)
                            ) {
                                androidx.compose.foundation.text.BasicTextField(
                                    value = noteInput,
                                    onValueChange = { if (it.length <= 300) noteInput = it },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 90.dp),
                                    textStyle = androidx.compose.ui.text.TextStyle(
                                        fontSize = 13.sp,
                                        color = Color(0xFF0F172A),
                                        lineHeight = 18.sp
                                    )
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    Text(
                                        text = "${noteInput.length}/300",
                                        fontSize = 11.sp,
                                        color = Color(0xFF64748B)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Green "Kirim Tugas" Button
                    Button(
                        onClick = {
                            submittedTaskIds = submittedTaskIds + activeTaskId
                            Toast.makeText(context, "Tugas berhasil dikumpulkan!", Toast.LENGTH_SHORT).show()
                            showSubmitTaskDialog = null
                            selectedTaskDetail = null
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16A34A)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = "Kirim Tugas",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = Color.White
                        )
                    }
                }
            } else if (currentSelectedTaskDetail == null) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Tab Filters
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        listOf("Semua", "Perlu Dikerjakan", "Selesai / Dinilai").forEachIndexed { idx, label ->
                            val isSelected = selectedFilterTab == idx
                            if (isSelected) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(20.dp))
                                        .background(Color(0xFF1B7A4E))
                                        .clickable { selectedFilterTab = idx }
                                        .padding(horizontal = 16.dp, vertical = 7.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = label,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        color = Color.White
                                    )
                                }
                            } else {
                                Text(
                                    text = label,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = Color(0xFF64748B),
                                    modifier = Modifier
                                        .clickable { selectedFilterTab = idx }
                                        .padding(horizontal = 6.dp, vertical = 7.dp)
                                )
                            }
                        }
                    }

                    if (filteredTasks.isEmpty()) {
                        Box(modifier = Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                            Text("Tidak ada tugas pada kategori ini.", fontSize = 12.sp, color = Color.Gray)
                        }
                    } else {
                        filteredTasks.forEach { task ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { selectedTaskDetail = task },
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                border = BorderStroke(1.dp, Color(0xFFE2E8F0))
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                                            Surface(
                                                color = Color(0xFFE2E8F0),
                                                shape = RoundedCornerShape(6.dp)
                                            ) {
                                                Text(
                                                    text = task.subject,
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color(0xFF334155),
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
                                            }

                                            Surface(
                                                color = if (task.targetType == "Khusus") Color(0xFFEDE9FE) else Color(0xFFDCFCE7),
                                                shape = RoundedCornerShape(6.dp)
                                            ) {
                                                Text(
                                                    text = if (task.targetType == "Khusus") "Khusus: ${task.targetStudentName ?: "Mahasiswa"}" else "Umum",
                                                    fontSize = 9.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (task.targetType == "Khusus") Color(0xFF6D28D9) else Color(0xFF15803D),
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
                                            }
                                        }

                                        Surface(
                                            color = when (task.status) {
                                                "Dinilai" -> Color(0xFFDCFCE7)
                                                "Sudah Dikumpulkan" -> Color(0xFFDBEAFE)
                                                else -> Color(0xFFFEE2E2)
                                            },
                                            shape = RoundedCornerShape(6.dp)
                                        ) {
                                            Text(
                                                text = if (task.score != null) "Nilai: ${task.score}" else task.status,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = when (task.status) {
                                                    "Dinilai" -> Color(0xFF15803D)
                                                    "Sudah Dikumpulkan" -> Color(0xFF1D4ED8)
                                                    else -> Color(0xFFB91C1C)
                                                },
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }

                                    Text(task.title, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF0F172A))
                                    Text(task.description, fontSize = 11.sp, color = Color(0xFF475569), maxLines = 2, overflow = TextOverflow.Ellipsis)

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("Pengampu: ${task.instructor}", fontSize = 11.sp, color = Color(0xFF64748B))
                                        Text("Deadline: ${task.deadline}", fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFFD97706))
                                    }

                                    if (task.status == "Belum Dikumpulkan") {
                                        Button(
                                            onClick = {
                                                taskLinkInput = ""
                                                showSubmitTaskDialog = task.id
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1B7A4E)),
                                            modifier = Modifier.fillMaxWidth().height(34.dp),
                                            shape = RoundedCornerShape(8.dp),
                                            contentPadding = PaddingValues(2.dp)
                                        ) {
                                            Icon(Icons.Default.UploadFile, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Kumpulkan Tugas", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Divider(color = Color(0xFFF1F5F9), thickness = 1.dp)

                    // Deskripsi
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Deskripsi",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = Color(0xFF0F172A)
                        )
                        Text(
                            text = currentSelectedTaskDetail.description.ifBlank { "Jelaskan makharijul huruf lengkap dengan contoh dan analisisnya." },
                            fontSize = 13.sp,
                            color = Color(0xFF1E293B),
                            lineHeight = 18.sp
                        )
                    }

                    // Lampiran
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Lampiran",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = Color(0xFF0F172A)
                        )

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
                            border = BorderStroke(1.dp, Color(0xFFF1F5F9))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(Color(0xFFEF4444)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "pdf",
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp
                                        )
                                    }
                                    Column {
                                        Text(
                                            text = "Tugeri ${currentSelectedTaskDetail.title}.pdf",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp,
                                            color = Color(0xFF0F172A),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = "2.4 MB",
                                            fontSize = 11.sp,
                                            color = Color(0xFF64748B)
                                        )
                                    }
                                }

                                IconButton(
                                    onClick = {
                                        Toast.makeText(context, "Mengunduh Tugeri ${currentSelectedTaskDetail.title}.pdf...", Toast.LENGTH_SHORT).show()
                                    },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Download,
                                        contentDescription = "Unduh Lampiran",
                                        tint = Color(0xFF1E293B)
                                    )
                                }
                            }
                        }
                    }

                    Divider(color = Color(0xFFF1F5F9), thickness = 1.dp)

                    // Deadline
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Deadline",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = Color(0xFF0F172A)
                        )
                        Text(
                            text = "${currentSelectedTaskDetail.deadline} - 23:59",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            color = Color(0xFF1E293B)
                        )
                    }

                    Divider(color = Color(0xFFF1F5F9), thickness = 1.dp)

                    // Instruksi
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Instruksi",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = Color(0xFF0F172A)
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(verticalAlignment = Alignment.Top) {
                                Text("• ", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF334155))
                                Text("Kerjakan secara individu", fontSize = 13.sp, color = Color(0xFF334155))
                            }
                            Row(verticalAlignment = Alignment.Top) {
                                Text("• ", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF334155))
                                Text("Dilarang menyalin jawaban", fontSize = 13.sp, color = Color(0xFF334155))
                            }
                            Row(verticalAlignment = Alignment.Top) {
                                Text("• ", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF334155))
                                Text("Format PDF", fontSize = 13.sp, color = Color(0xFF334155))
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Green "Kumpulkan Tugas" Button
                    Button(
                        onClick = {
                            taskLinkInput = ""
                            showSubmitTaskDialog = currentSelectedTaskDetail.id
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (currentSelectedTaskDetail.status == "Belum Dikumpulkan") Color(0xFF15803D) else Color(0xFF166534)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = if (currentSelectedTaskDetail.status == "Belum Dikumpulkan") "Kumpulkan Tugas" else "Sudah Dikumpulkan (Kirim Ulang)",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = Color.White
                        )
                    }
                }
            }
        },
        confirmButton = {
            if (currentSelectedTaskDetail == null && showSubmitTaskDialog == null) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Tutup")
                }
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CatatTugasDosenDialog(
    students: List<Student>,
    tasksList: List<MahasiswaTask>,
    onAddTask: (MahasiswaTask) -> Unit,
    onDeleteTask: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var selectedFilterTab by remember { mutableStateOf(0) } // 0: Aktif, 1: Selesai, 2: Draft
    var showCreateForm by remember { mutableStateOf(false) }

    // Form inputs
    var subjectInput by remember { mutableStateOf("Metode An Nahdliyah") }
    var customSubjectInput by remember { mutableStateOf("") }
    var titleInput by remember { mutableStateOf("") }
    var descriptionInput by remember { mutableStateOf("") }
    var deadlineInput by remember { mutableStateOf("30 Juli 2026") }
    var instructorInput by remember { mutableStateOf("Ust. Damanhuri / Dosen PGTPQ") }
    var targetType by remember { mutableStateOf("Umum") }
    var selectedStudent by remember { mutableStateOf<Student?>(null) }
    var showStudentDropdown by remember { mutableStateOf(false) }
    var statusChoice by remember { mutableStateOf("Aktif") }

    val commonSubjects = listOf("Metode An Nahdliyah", "Tajwid", "PPL", "Tahsin & Tajwid", "Metodologi Pengajaran", "Ubudiyah Praktis", "Fiqih Ibadah", "Lainnya")

    val currentTabName = when (selectedFilterTab) {
        0 -> "Aktif"
        1 -> "Selesai"
        2 -> "Draft"
        else -> "Aktif"
    }

    val filteredTasks = tasksList.filter { task ->
        task.taskState.equals(currentTabName, ignoreCase = true)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp, horizontal = 4.dp),
        shape = RoundedCornerShape(24.dp),
        containerColor = Color.White,
        title = null,
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp)
            ) {
                if (!showCreateForm) {
                    // MAIN OVERVIEW MATCHING UPLOADED SCREENSHOT
                    // Top Header Row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Tugas",
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp,
                            color = Color(0xFF0F172A)
                        )

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            // Circular blue "+" Button
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF1D4ED8))
                                    .clickable { showCreateForm = true },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = "Buat Tugas Baru",
                                    tint = Color.White,
                                    modifier = Modifier.size(24.dp)
                                )
                            }

                            IconButton(onClick = onDismiss, modifier = Modifier.size(32.dp)) {
                                Icon(Icons.Default.Close, contentDescription = "Tutup", tint = Color(0xFF64748B))
                            }
                        }
                    }

                    // Filter Pills Row ("Aktif", "Selesai", "Draft")
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        listOf("Aktif", "Selesai", "Draft").forEachIndexed { index, tabName ->
                            val isSelected = selectedFilterTab == index
                            if (isSelected) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(20.dp))
                                        .background(Color(0xFF5B8DEF))
                                        .clickable { selectedFilterTab = index }
                                        .padding(horizontal = 22.dp, vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = tabName,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = Color.White
                                    )
                                }
                            } else {
                                Text(
                                    text = tabName,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = Color(0xFF0F172A),
                                    modifier = Modifier
                                        .clickable { selectedFilterTab = index }
                                        .padding(horizontal = 6.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }

                    // Task Items List
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 480.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        if (filteredTasks.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 36.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.AssignmentLate,
                                        contentDescription = null,
                                        tint = Color.LightGray,
                                        modifier = Modifier.size(44.dp)
                                    )
                                    Text(
                                        text = "Belum ada tugas pada kategori $currentTabName",
                                        color = Color.Gray,
                                        fontSize = 13.sp
                                    )
                                    TextButton(onClick = { showCreateForm = true }) {
                                        Text("+ Buat Tugas Baru", color = Color(0xFF1D4ED8), fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        } else {
                            filteredTasks.forEachIndexed { idx, task ->
                                val taskNum = if (task.taskNumber > 0) task.taskNumber else (idx + 1)

                                val (boxBg, progressColor) = when (taskNum % 3) {
                                    1 -> Pair(Color(0xFF86EFAC), Color(0xFF16A34A))
                                    2 -> Pair(Color(0xFFFDBA74), Color(0xFFEA580C))
                                    else -> Pair(Color(0xFFFCA5A5), Color(0xFFDC2626))
                                }

                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = Color.White),
                                    border = BorderStroke(1.2.dp, Color(0xFFE2E8F0)),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        // Header row: Icon Box + "Tugas X"
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(28.dp)
                                                    .clip(RoundedCornerShape(6.dp))
                                                    .background(boxBg),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.MenuBook,
                                                    contentDescription = null,
                                                    tint = Color.White,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }

                                            Text(
                                                text = "Tugas $taskNum",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 15.sp,
                                                color = Color(0xFF0F172A)
                                            )

                                            Spacer(modifier = Modifier.weight(1f))

                                            if (task.targetType == "Khusus") {
                                                Surface(
                                                    color = Color(0xFFEDE9FE),
                                                    shape = RoundedCornerShape(6.dp)
                                                ) {
                                                    Text(
                                                        text = "Khusus: ${task.targetStudentName ?: "Mahasiswa"}",
                                                        fontSize = 10.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = Color(0xFF6D28D9),
                                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                    )
                                                }
                                            }
                                        }

                                        // Title
                                        Text(
                                            text = task.title,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 16.sp,
                                            color = Color(0xFF0F172A)
                                        )

                                        // Subject
                                        Text(
                                            text = task.subject,
                                            fontSize = 13.sp,
                                            color = Color(0xFF64748B)
                                        )

                                        Spacer(modifier = Modifier.height(2.dp))

                                        // Deadline row
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Lock,
                                                contentDescription = null,
                                                tint = progressColor,
                                                modifier = Modifier.size(15.dp)
                                            )
                                            Text(
                                                text = "Deadline: ${task.deadline}",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Medium,
                                                color = Color(0xFF475569)
                                            )
                                        }

                                        Spacer(modifier = Modifier.height(2.dp))

                                        // Submission progress
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "${task.submittedCount} ",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 15.sp,
                                                color = progressColor
                                            )
                                            Text(
                                                text = "/ ${task.totalStudents} Mengumpulkan",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 15.sp,
                                                color = Color(0xFF0F172A)
                                            )
                                        }

                                        // Progress Bar
                                        val progressFraction = if (task.totalStudents > 0) {
                                            (task.submittedCount.toFloat() / task.totalStudents.toFloat()).coerceIn(0f, 1f)
                                        } else 0f

                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(8.dp)
                                                .clip(RoundedCornerShape(4.dp))
                                                .background(Color(0xFFE2E8F0))
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxHeight()
                                                    .fillMaxWidth(progressFraction)
                                                    .clip(RoundedCornerShape(4.dp))
                                                    .background(progressColor)
                                            )
                                        }

                                        // Footer actions
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = task.description,
                                                fontSize = 11.sp,
                                                color = Color.Gray,
                                                maxLines = 1,
                                                modifier = Modifier.weight(1f)
                                            )
                                            IconButton(
                                                onClick = {
                                                    onDeleteTask(task.id)
                                                    Toast.makeText(context, "Tugas telah dihapus", Toast.LENGTH_SHORT).show()
                                                },
                                                modifier = Modifier.size(24.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.DeleteOutline,
                                                    contentDescription = "Hapus",
                                                    tint = Color.Red,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                } else {
                    // CREATE NEW TASK FORM
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 520.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Buat Tugas Baru", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color(0xFF0F172A))
                            IconButton(onClick = { showCreateForm = false }, modifier = Modifier.size(28.dp)) {
                                Icon(Icons.Default.Close, contentDescription = "Kembali", tint = Color.Gray)
                            }
                        }

                        Text("Mata Kuliah / Subjek Bimbingan", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color(0xFF334155))
                        Row(
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            commonSubjects.forEach { subj ->
                                FilterChip(
                                    selected = subjectInput == subj,
                                    onClick = { subjectInput = subj },
                                    label = { Text(subj, fontSize = 11.sp) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = Color(0xFF1D4ED8),
                                        selectedLabelColor = Color.White
                                    )
                                )
                            }
                        }
                        if (subjectInput == "Lainnya") {
                            OutlinedTextField(
                                value = customSubjectInput,
                                onValueChange = { customSubjectInput = it },
                                label = { Text("Mata Kuliah Custom") },
                                modifier = Modifier.fillMaxWidth(),
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color(0xFF1D4ED8))
                            )
                        }

                        OutlinedTextField(
                            value = titleInput,
                            onValueChange = { titleInput = it },
                            label = { Text("Judul Tugas Mahasiswa *") },
                            placeholder = { Text("misal: Makharijul Huruf") },
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color(0xFF1D4ED8))
                        )

                        Text("Target Penerima Tugas", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color(0xFF334155))
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            FilterChip(
                                selected = targetType == "Umum",
                                onClick = {
                                    targetType = "Umum"
                                    selectedStudent = null
                                },
                                label = { Text("Umum (Semua Mahasiswa)", fontSize = 12.sp) },
                                leadingIcon = {
                                    Icon(Icons.Default.Group, contentDescription = null, modifier = Modifier.size(18.dp))
                                },
                                modifier = Modifier.fillMaxWidth(),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = Color(0xFF1D4ED8),
                                    selectedLabelColor = Color.White
                                )
                            )
                            FilterChip(
                                selected = targetType == "Khusus",
                                onClick = { targetType = "Khusus" },
                                label = { Text("Khusus (Per Mahasiswa)", fontSize = 12.sp) },
                                leadingIcon = {
                                    Icon(Icons.Default.Person, contentDescription = null, modifier = Modifier.size(18.dp))
                                },
                                modifier = Modifier.fillMaxWidth(),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = Color(0xFF6D28D9),
                                    selectedLabelColor = Color.White
                                )
                            )
                        }

                        if (targetType == "Khusus") {
                            Box(modifier = Modifier.fillMaxWidth()) {
                                OutlinedTextField(
                                    value = if (selectedStudent != null) "${selectedStudent!!.name} (${selectedStudent!!.nim})" else "Pilih Mahasiswa Target...",
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text("Pilih Mahasiswa *") },
                                    trailingIcon = {
                                        IconButton(onClick = { showStudentDropdown = !showStudentDropdown }) {
                                            Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth().clickable { showStudentDropdown = true },
                                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color(0xFF6D28D9))
                                )
                                DropdownMenu(
                                    expanded = showStudentDropdown,
                                    onDismissRequest = { showStudentDropdown = false },
                                    modifier = Modifier.heightIn(max = 240.dp)
                                ) {
                                    students.forEach { st ->
                                        DropdownMenuItem(
                                            text = {
                                                Column {
                                                    Text(st.name, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                                    Text("NIM: ${st.nim} • Kelas: ${st.classGroup}", fontSize = 10.sp, color = Color.Gray)
                                                }
                                            },
                                            onClick = {
                                                selectedStudent = st
                                                showStudentDropdown = false
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        OutlinedTextField(
                            value = descriptionInput,
                            onValueChange = { descriptionInput = it },
                            label = { Text("Deskripsi & Instruksi Tugas *") },
                            placeholder = { Text("Detail instruksi tugas...") },
                            modifier = Modifier.fillMaxWidth(),
                            minLines = 2,
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color(0xFF1D4ED8))
                        )

                        OutlinedTextField(
                            value = deadlineInput,
                            onValueChange = { deadlineInput = it },
                            label = { Text("Tenggat Waktu / Deadline *") },
                            placeholder = { Text("misal: 30 Juli 2026") },
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color(0xFF1D4ED8))
                        )

                        Text("Status Publikasi", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color(0xFF334155))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("Aktif", "Draft").forEach { st ->
                                FilterChip(
                                    selected = statusChoice == st,
                                    onClick = { statusChoice = st },
                                    label = { Text(st, fontSize = 12.sp) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = if (st == "Aktif") Color(0xFF1D4ED8) else Color(0xFF64748B),
                                        selectedLabelColor = Color.White
                                    )
                                )
                            }
                        }

                        val finalSubject = if (subjectInput == "Lainnya") customSubjectInput else subjectInput
                        val isFormValid = finalSubject.isNotBlank() && titleInput.isNotBlank() && descriptionInput.isNotBlank() && (targetType == "Umum" || selectedStudent != null)

                        Row(
                            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = { showCreateForm = false },
                                modifier = Modifier.weight(1f).height(48.dp),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Batal")
                            }

                            Button(
                                onClick = {
                                    val nextTaskNum = tasksList.size + 1
                                    val newTask = MahasiswaTask(
                                        id = "task_${System.currentTimeMillis()}",
                                        subject = finalSubject,
                                        title = titleInput,
                                        deadline = deadlineInput,
                                        instructor = instructorInput,
                                        status = "Belum Dikumpulkan",
                                        score = null,
                                        description = descriptionInput,
                                        targetType = targetType,
                                        targetStudentNim = selectedStudent?.nim,
                                        targetStudentName = selectedStudent?.name,
                                        taskState = statusChoice,
                                        taskNumber = nextTaskNum,
                                        submittedCount = 0,
                                        totalStudents = if (targetType == "Khusus") 1 else (students.size.takeIf { it > 0 } ?: 35)
                                    )
                                    onAddTask(newTask)
                                    Toast.makeText(context, "Tugas berhasil dikirim ke mahasiswa!", Toast.LENGTH_SHORT).show()
                                    showCreateForm = false
                                    selectedFilterTab = if (statusChoice == "Draft") 2 else 0
                                },
                                enabled = isFormValid,
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1D4ED8)),
                                modifier = Modifier.weight(1.5f).height(48.dp),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Default.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Kirim & Publikasikan", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {}
    )
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditStudentDialog(
    student: Student?,
    canEdit: Boolean = true,
    onDismiss: () -> Unit,
    onSave: (Student) -> Unit,
    onDelete: ((Student) -> Unit)? = null
) {
    val isEdit = student != null
    var nim by remember { mutableStateOf(student?.nim ?: "") }
    var name by remember { mutableStateOf(student?.name ?: "") }
    var gender by remember { mutableStateOf(student?.gender ?: "Laki-laki") }
    var phone by remember { mutableStateOf(student?.phone ?: "") }
    var address by remember { mutableStateOf(student?.address ?: "") }
    var classGroup by remember { mutableStateOf(student?.classGroup ?: "Marhalah 1") }
    var status by remember {
        mutableStateOf(
            when (student?.status?.lowercase()) {
                "aktif" -> "Aktif"
                "lulus" -> "Lulus"
                else -> if (student == null) "Aktif" else "Non-Aktif"
            }
        )
    }
    var entryYear by remember { mutableStateOf(student?.entryYear ?: "2024") }
    var avatarUrl by remember { mutableStateOf(student?.avatarUrl ?: "") }
    val studentPhotoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri -> if (uri != null) avatarUrl = uri.toString() }
    
    LaunchedEffect(student) {
        if (student != null) {
            val cg = student.classGroup.lowercase()
            classGroup = when {
                cg.contains("alumni") -> "Alumni"
                cg.contains("marhalah 1") || cg.contains("kelas a") -> "Marhalah 1"
                cg.contains("marhalah 2") || cg.contains("kelas b") -> "Marhalah 2"
                cg.contains("marhalah 3") -> "Marhalah 3"
                else -> student.classGroup.ifBlank { "Marhalah 1" }
            }
            status = when (student.status.lowercase()) {
                "aktif" -> "Aktif"
                "lulus" -> "Lulus"
                else -> "Non-Aktif"
            }
            entryYear = student.entryYear
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { 
            Text(
                text = if (canEdit) {
                    if (isEdit) "Ubah Data Mahasiswa" else "Tambah Mahasiswa Baru"
                } else {
                    "Detail Mahasiswa"
                },
                fontWeight = FontWeight.Bold,
                color = Color(0xFF04AA6D)
            ) 
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (canEdit) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFE2E8F0))
                                .border(1.5.dp, Color(0xFF04AA6D), CircleShape)
                                .clickable { studentPhotoLauncher.launch("image/*") },
                            contentAlignment = Alignment.Center
                        ) {
                            if (avatarUrl.isNotBlank()) {
                                AsyncImage(
                                    model = ImageRequest.Builder(LocalContext.current)
                                        .data(avatarUrl)
                                        .crossfade(true)
                                        .build(),
                                    contentDescription = "Foto Mahasiswa",
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                            } else {
                                Icon(Icons.Default.Person, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(32.dp))
                            }
                        }
                        OutlinedButton(
                            onClick = { studentPhotoLauncher.launch("image/*") },
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, Color(0xFF04AA6D))
                        ) {
                            Icon(Icons.Default.PhotoLibrary, contentDescription = "Pilih Foto", tint = Color(0xFF04AA6D), modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (avatarUrl.isBlank()) "Pilih Foto (Galeri/File)" else "Ganti Foto Mahasiswa", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF04AA6D))
                        }
                    }
                }
                if (!canEdit) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(72.dp)
                                .background(Color(0xFF04AA6D).copy(alpha = 0.1f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            val initial = if (name.isNotBlank()) name.first().uppercase() else "M"
                            Text(
                                text = initial,
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color(0xFF04AA6D),
                                fontWeight = FontWeight.Bold
                            )
                        }
                        
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(bottom = 8.dp)
                        ) {
                            Text(
                                text = name,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Surface(
                                color = Color.Gray.copy(alpha = 0.1f),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(
                                    text = "NIM: $nim",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Medium,
                                    color = Color.DarkGray,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                )
                            }
                        }
                        
                        HorizontalDivider(color = Color.LightGray.copy(alpha = 0.5f))
                        
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = "Jenis Kelamin",
                                tint = Color(0xFF04AA6D),
                                modifier = Modifier.size(24.dp)
                            )
                            Column {
                                Text(
                                    text = "Jenis Kelamin",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.Gray
                                )
                                Text(
                                    text = if (gender == "Laki-laki") "Ikhwan (Laki-laki)" else "Akhwat (Perempuan)",
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                        
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.School,
                                contentDescription = "Marhalah / Kelas",
                                tint = Color(0xFF04AA6D),
                                modifier = Modifier.size(24.dp)
                            )
                            Column {
                                Text(
                                    text = "Marhalah / Kelas",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.Gray
                                )
                                Text(
                                    text = classGroup,
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                        
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Phone,
                                contentDescription = "No. HP / WhatsApp",
                                tint = Color(0xFF04AA6D),
                                modifier = Modifier.size(24.dp)
                            )
                            Column {
                                Text(
                                    text = "No. HP / WhatsApp",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.Gray
                                )
                                Text(
                                    text = phone.ifBlank { "-" },
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                        
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.LocationOn,
                                contentDescription = "Alamat Tinggal",
                                tint = Color(0xFF04AA6D),
                                modifier = Modifier.size(24.dp)
                            )
                            Column {
                                Text(
                                    text = "Alamat Tinggal",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.Gray
                                )
                                Text(
                                    text = address.ifBlank { "-" },
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CalendarToday,
                                contentDescription = "Angkatan",
                                tint = Color(0xFF04AA6D),
                                modifier = Modifier.size(24.dp)
                            )
                            Column {
                                Text(
                                    text = "Angkatan",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.Gray
                                )
                                Text(
                                    text = entryYear.ifBlank { "-" },
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                        
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = "Status",
                                    tint = Color(0xFF04AA6D),
                                    modifier = Modifier.size(24.dp)
                                )
                                Text(
                                    text = "Status Keaktifan",
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                            
                            val statusColor = when (status) {
                                "Aktif" -> Color(0xFF04AA6D)
                                "Lulus" -> Color(0xFF2563EB)
                                else -> Color.Red
                            }
                            Surface(
                                color = statusColor.copy(alpha = 0.1f),
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.dp, statusColor.copy(alpha = 0.3f))
                            ) {
                                Text(
                                    text = status,
                                    color = statusColor,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                } else {
                    OutlinedTextField(
                        value = nim,
                        onValueChange = { if (!isEdit && canEdit) nim = it },
                        label = { Text("NIM (Nomor Induk)") },
                        enabled = !isEdit && canEdit,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFF04AA6D),
                            focusedLabelColor = Color(0xFF04AA6D)
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("form_student_nim")
                    )
                    
                    OutlinedTextField(
                        value = name,
                        onValueChange = { if (canEdit) name = it },
                        label = { Text("Nama Lengkap") },
                        enabled = canEdit,
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFF04AA6D),
                            focusedLabelColor = Color(0xFF04AA6D)
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("form_student_name")
                    )
                    
                    Column {
                        Text("Jenis Kelamin:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = Color.Gray)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable(enabled = canEdit) { gender = "Laki-laki" }) {
                                RadioButton(
                                    selected = gender == "Laki-laki", 
                                    onClick = { if (canEdit) gender = "Laki-laki" },
                                    enabled = canEdit,
                                    colors = RadioButtonDefaults.colors(selectedColor = Color(0xFF04AA6D))
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Ikhwan (Laki-laki)", fontSize = 13.sp)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable(enabled = canEdit) { gender = "Perempuan" }) {
                                RadioButton(
                                    selected = gender == "Perempuan", 
                                    onClick = { if (canEdit) gender = "Perempuan" },
                                    enabled = canEdit,
                                    colors = RadioButtonDefaults.colors(selectedColor = Color(0xFF04AA6D))
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Akhwat (Perempuan)", fontSize = 13.sp)
                            }
                        }
                    }
                    
                    OutlinedTextField(
                        value = phone,
                        onValueChange = { if (canEdit) phone = it },
                        label = { Text("Nomor HP / WhatsApp") },
                        enabled = canEdit,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFF04AA6D),
                            focusedLabelColor = Color(0xFF04AA6D)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    
                    OutlinedTextField(
                        value = address,
                        onValueChange = { if (canEdit) address = it },
                        label = { Text("Alamat Tinggal") },
                        enabled = canEdit,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFF04AA6D),
                            focusedLabelColor = Color(0xFF04AA6D)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    
                    OutlinedTextField(
                        value = entryYear,
                        onValueChange = { if (canEdit) entryYear = it },
                        label = { Text("Angkatan (Tahun Masuk)") },
                        enabled = canEdit,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFF04AA6D),
                            focusedLabelColor = Color(0xFF04AA6D)
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("form_student_entry_year")
                    )
                    
                    Column {
                        Text("Marhalah / Tingkatan Kelas:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = Color.Gray)
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().clickable(enabled = canEdit) { classGroup = "Marhalah 1" }) {
                                RadioButton(
                                    selected = classGroup == "Marhalah 1", 
                                    onClick = { if (canEdit) { classGroup = "Marhalah 1"; if (status == "Lulus") status = "Aktif" } },
                                    enabled = canEdit,
                                    colors = RadioButtonDefaults.colors(selectedColor = Color(0xFF04AA6D))
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Marhalah 1", fontSize = 13.sp)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().clickable(enabled = canEdit) { classGroup = "Marhalah 2" }) {
                                RadioButton(
                                    selected = classGroup == "Marhalah 2", 
                                    onClick = { if (canEdit) { classGroup = "Marhalah 2"; if (status == "Lulus") status = "Aktif" } },
                                    enabled = canEdit,
                                    colors = RadioButtonDefaults.colors(selectedColor = Color(0xFF04AA6D))
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Marhalah 2", fontSize = 13.sp)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().clickable(enabled = canEdit) { classGroup = "Marhalah 3" }) {
                                RadioButton(
                                    selected = classGroup == "Marhalah 3", 
                                    onClick = { if (canEdit) { classGroup = "Marhalah 3"; if (status == "Lulus") status = "Aktif" } },
                                    enabled = canEdit,
                                    colors = RadioButtonDefaults.colors(selectedColor = Color(0xFF04AA6D))
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Marhalah 3", fontSize = 13.sp)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().clickable(enabled = canEdit) { classGroup = "Alumni" }) {
                                RadioButton(
                                    selected = classGroup == "Alumni", 
                                    onClick = { if (canEdit) { classGroup = "Alumni"; status = "Lulus" } },
                                    enabled = canEdit,
                                    colors = RadioButtonDefaults.colors(selectedColor = Color(0xFF04AA6D))
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Alumni", fontSize = 13.sp)
                            }
                        }
                    }
                    
                    Column {
                        Text("Status Keaktifan:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = Color.Gray)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable(enabled = canEdit) { status = "Aktif" }) {
                                RadioButton(
                                    selected = status == "Aktif", 
                                    onClick = { if (canEdit) status = "Aktif" },
                                    enabled = canEdit,
                                    colors = RadioButtonDefaults.colors(selectedColor = Color(0xFF04AA6D))
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Aktif", fontSize = 13.sp)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable(enabled = canEdit) { status = "Non-Aktif" }) {
                                RadioButton(
                                    selected = status == "Non-Aktif", 
                                    onClick = { if (canEdit) status = "Non-Aktif" },
                                    enabled = canEdit,
                                    colors = RadioButtonDefaults.colors(selectedColor = Color(0xFF04AA6D))
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Non-Aktif", fontSize = 13.sp)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable(enabled = canEdit) { status = "Lulus" }) {
                                RadioButton(
                                    selected = status == "Lulus", 
                                    onClick = { if (canEdit) { status = "Lulus"; classGroup = "Alumni" } },
                                    enabled = canEdit,
                                    colors = RadioButtonDefaults.colors(selectedColor = Color(0xFF04AA6D))
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Lulus", fontSize = 13.sp)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            if (canEdit) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (isEdit && onDelete != null && student != null) {
                        TextButton(
                            onClick = { onDelete(student) },
                            colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                        ) {
                            Text("Hapus")
                        }
                    }
                    
                    Button(
                        onClick = {
                            if (nim.isNotBlank() && name.isNotBlank()) {
                                onSave(Student(nim, name, gender, phone, address, classGroup, status, avatarUrl, entryYear))
                            }
                        },
                        enabled = nim.isNotBlank() && name.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF04AA6D)),
                        modifier = Modifier.testTag("form_student_save")
                    ) {
                        Text("Simpan")
                    }
                }
            } else {
                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF04AA6D))
                ) {
                    Text("Tutup")
                }
            }
        },
        dismissButton = {
            if (canEdit) {
                TextButton(
                    onClick = onDismiss,
                    colors = ButtonDefaults.textButtonColors(contentColor = Color.Gray)
                ) {
                    Text("Batal")
                }
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterAlumniDialog(
    alumni: Alumni? = null,
    onDismiss: () -> Unit,
    onSave: (Alumni) -> Unit
) {
    var nim by remember { mutableStateOf(alumni?.nim ?: "") }
    var name by remember { mutableStateOf(alumni?.name ?: "") }
    var yearStr by remember { mutableStateOf(alumni?.graduationYear?.toString() ?: "") }
    var entryYear by remember { mutableStateOf(alumni?.entryYear ?: "") }
    var profession by remember { mutableStateOf(alumni?.currentProfession ?: "") }
    var achievement by remember { mutableStateOf(alumni?.achievement ?: "") }
    var testimony by remember { mutableStateOf(alumni?.testimony ?: "") }
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (alumni != null) "Ubah Data Alumni" else "Daftar Alumni PGTPQ", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = nim,
                    onValueChange = { nim = it },
                    label = { Text("NIM Saat Belajar") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("alumni_form_nim")
                )
                
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nama Lengkap & Gelar") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("alumni_form_name")
                )
                
                OutlinedTextField(
                    value = yearStr,
                    onValueChange = { yearStr = it },
                    label = { Text("Tahun Lulus") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("alumni_form_year")
                )

                OutlinedTextField(
                    value = entryYear,
                    onValueChange = { entryYear = it },
                    label = { Text("Angkatan (Tahun Masuk)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("alumni_form_entry_year")
                )
                
                OutlinedTextField(
                    value = profession,
                    onValueChange = { profession = it },
                    label = { Text("Kiprah Mengajar / Pekerjaan Sekarang") },
                    placeholder = { Text("Ustadz utama di TPQ Al-Ikhlas...") },
                    modifier = Modifier.fillMaxWidth()
                )
                
                OutlinedTextField(
                    value = achievement,
                    onValueChange = { achievement = it },
                    label = { Text("Prestasi / Penghargaan Selama Ini") },
                    modifier = Modifier.fillMaxWidth()
                )
                
                OutlinedTextField(
                    value = testimony,
                    onValueChange = { testimony = it },
                    label = { Text("Testimoni Belajar di PGTPQ") },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 4
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val year = yearStr.toIntOrNull() ?: Calendar.getInstance().get(Calendar.YEAR)
                    if (nim.isNotBlank() && name.isNotBlank()) {
                        onSave(Alumni(alumni?.id ?: 0, nim, name, year, profession, achievement, testimony, entryYear))
                    }
                },
                enabled = nim.isNotBlank() && name.isNotBlank(),
                modifier = Modifier.testTag("alumni_form_save")
            ) {
                Text(if (alumni != null) "Simpan Data Alumni" else "Kirim Data Alumni")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileDialog(
    initialName: String,
    initialRole: String,
    initialPhotoUri: String?,
    onDismiss: () -> Unit,
    onSave: (name: String, role: String, avatar: String, photoUri: String?) -> Unit
) {
    var name by remember { mutableStateOf(initialName) }
    var role by remember { 
        val cleanedRole = initialRole.replace("Role: ", "").trim()
        mutableStateOf(if (cleanedRole in listOf("Admin", "Mahasiswa", "Dosen", "Alumni", "Tamu")) cleanedRole else "Tamu") 
    }
    var tempPhotoUri by remember { mutableStateOf(initialPhotoUri) }
    val photoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            tempPhotoUri = uri.toString()
        }
    }
    var expanded by remember { mutableStateOf(false) }
    val roles = listOf("Admin", "Mahasiswa", "Dosen", "Alumni", "Tamu")
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Profil Pengguna", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Circular Avatar Photo inside Dialog
                Box(
                    modifier = Modifier
                        .size(90.dp)
                        .padding(bottom = 8.dp),
                    contentAlignment = Alignment.BottomEnd
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                            .background(Color(0xFFE2E8F0))
                            .border(2.dp, MaterialTheme.colorScheme.primary, CircleShape)
                            .clickable { photoLauncher.launch("image/*") },
                        contentAlignment = Alignment.Center
                    ) {
                        if (!tempPhotoUri.isNullOrBlank()) {
                            AsyncImage(
                                model = ImageRequest.Builder(LocalContext.current)
                                    .data(tempPhotoUri)
                                    .crossfade(true)
                                    .build(),
                                contentDescription = "Foto Profil",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            val cleanName = name.trim()
                            val initials = if (cleanName.length >= 2) {
                                cleanName.take(2).uppercase()
                            } else if (cleanName.isNotEmpty()) {
                                (cleanName + cleanName).uppercase()
                            } else {
                                "GU"
                            }
                            Text(
                                text = initials,
                                fontWeight = FontWeight.Bold,
                                fontSize = 30.sp,
                                color = Color(0xFF1E293B)
                            )
                        }
                    }
                    IconButton(
                        onClick = { photoLauncher.launch("image/*") },
                        modifier = Modifier
                            .size(28.dp)
                            .background(MaterialTheme.colorScheme.primary, CircleShape)
                            .border(1.5.dp, Color.White, CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CameraAlt,
                            contentDescription = "Ganti Foto",
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }

                OutlinedButton(
                    onClick = { photoLauncher.launch("image/*") },
                    modifier = Modifier.testTag("profile_pick_gallery_button"),
                    shape = RoundedCornerShape(20.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
                ) {
                    Icon(
                        imageVector = Icons.Default.PhotoLibrary,
                        contentDescription = "Pilih Foto dari Galeri / File",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Pilih Foto dari Galeri / File",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nama Pengguna") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("profile_form_name")
                )
                
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = role,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Peran / Role") },
                        trailingIcon = {
                            Icon(
                                imageVector = if (expanded) Icons.Default.ArrowDropUp else Icons.Default.ArrowDropDown,
                                contentDescription = "Pilih Role"
                            )
                        },
                        modifier = Modifier.fillMaxWidth().testTag("profile_form_role")
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .clickable { expanded = !expanded }
                    )
                }
                
                DropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    roles.forEach { r ->
                        DropdownMenuItem(
                            text = { Text(r) },
                            onClick = {
                                role = r
                                expanded = false
                            }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank() && role.isNotBlank()) {
                        val cleanName = name.trim()
                        val av = if (cleanName.length >= 2) {
                            cleanName.take(2).uppercase()
                        } else if (cleanName.isNotEmpty()) {
                            (cleanName + cleanName).uppercase()
                        } else {
                            "GU"
                        }
                        onSave(name, role, av, tempPhotoUri)
                    }
                },
                enabled = name.isNotBlank() && role.isNotBlank(),
                modifier = Modifier.testTag("profile_form_save")
            ) {
                Text("Simpan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        }
    )
}

@Composable
fun EditAttendanceDialog(
    attendanceItem: Attendance,
    studentName: String,
    onDismiss: () -> Unit,
    onSave: (Attendance) -> Unit
) {
    var sessionName by remember { mutableStateOf(attendanceItem.sessionName) }
    var status by remember { mutableStateOf(attendanceItem.status) }
    var date by remember { mutableStateOf(attendanceItem.date) }
    
    val statusOptions = listOf("Hadir", "Sakit", "Izin", "Alpa")
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Ubah Presensi: $studentName", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = sessionName,
                    onValueChange = { sessionName = it },
                    label = { Text("Nama Sesi / Judul Pertemuan") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                
                OutlinedTextField(
                    value = date,
                    onValueChange = { date = it },
                    label = { Text("Tanggal (YYYY-MM-DD)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                
                Text("Status Kehadiran:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    statusOptions.forEach { option ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.clickable { status = option }
                        ) {
                            RadioButton(selected = status == option, onClick = { status = option })
                            Text(option, fontSize = 12.sp)
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (sessionName.isNotBlank() && date.isNotBlank()) {
                        onSave(attendanceItem.copy(sessionName = sessionName, status = status, date = date))
                    }
                },
                enabled = sessionName.isNotBlank() && date.isNotBlank()
            ) {
                Text("Simpan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        }
    )
}

@Composable
fun QuickAddAttendanceForStudentDialog(
    student: Student,
    onDismiss: () -> Unit,
    onSave: (Attendance) -> Unit
) {
    var sessionName by remember { mutableStateOf("Pertemuan Ke-4 (Kajian Tajwid)") }
    var status by remember { mutableStateOf("Hadir") }
    
    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    val currentDateStr = sdf.format(Date())
    
    val statusOptions = listOf("Hadir", "Sakit", "Izin", "Alpa")
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Presensi: ${student.name}", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("NIM: ${student.nim} | Kelas: ${student.classGroup}", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                
                OutlinedTextField(
                    value = sessionName,
                    onValueChange = { sessionName = it },
                    label = { Text("Nama Sesi / Judul Pertemuan") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                
                Text("Status Kehadiran:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    statusOptions.forEach { option ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.clickable { status = option }
                        ) {
                            RadioButton(selected = status == option, onClick = { status = option })
                            Text(option, fontSize = 12.sp)
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (sessionName.isNotBlank()) {
                        onSave(Attendance(0, student.nim, currentDateStr, status, sessionName))
                    }
                },
                enabled = sessionName.isNotBlank()
            ) {
                Text("Catat Kehadiran")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        }
    )
}

private fun getCalendarEvents(context: android.content.Context, date: java.time.LocalDate): List<String> {
    val events = mutableListOf<String>()
    try {
        val startOfDay = date.atStartOfDay(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli()
        val endOfDay = date.plusDays(1).atStartOfDay(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli()
        
        val uri = android.provider.CalendarContract.Instances.CONTENT_URI.buildUpon().apply {
            android.content.ContentUris.appendId(this, startOfDay)
            android.content.ContentUris.appendId(this, endOfDay)
        }.build()
        
        val projection = arrayOf(
            android.provider.CalendarContract.Instances.TITLE,
            android.provider.CalendarContract.Instances.BEGIN,
            android.provider.CalendarContract.Instances.END,
            android.provider.CalendarContract.Instances.EVENT_LOCATION
        )
        
        context.contentResolver.query(
            uri,
            projection,
            null,
            null,
            "${android.provider.CalendarContract.Instances.BEGIN} ASC"
        )?.use { cursor ->
            val titleIdx = cursor.getColumnIndex(android.provider.CalendarContract.Instances.TITLE)
            val beginIdx = cursor.getColumnIndex(android.provider.CalendarContract.Instances.BEGIN)
            val endIdx = cursor.getColumnIndex(android.provider.CalendarContract.Instances.END)
            val locIdx = cursor.getColumnIndex(android.provider.CalendarContract.Instances.EVENT_LOCATION)
            
            while (cursor.moveToNext()) {
                val title = if (titleIdx >= 0) cursor.getString(titleIdx) else "Acara Tanpa Judul"
                val begin = if (beginIdx >= 0) cursor.getLong(beginIdx) else 0L
                val end = if (endIdx >= 0) cursor.getLong(endIdx) else 0L
                val location = if (locIdx >= 0) cursor.getString(locIdx) else null
                
                val sdf = java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault())
                val timeStr = if (begin > 0) "${sdf.format(java.util.Date(begin))} - ${sdf.format(java.util.Date(end))}" else "Sepanjang hari"
                val locStr = if (!location.isNullOrBlank()) " @ $location" else ""
                events.add("$title ($timeStr)$locStr")
            }
        }
    } catch (e: Exception) {
        e.printStackTrace()
    }
    return events
}

private fun getScheduleForDay(dayOfWeek: java.time.DayOfWeek, marhalah: String): List<Triple<String, String, String>> {
    return when (dayOfWeek) {
        java.time.DayOfWeek.SUNDAY -> {
            when (marhalah) {
                "Marhalah 1" -> listOf(
                    Triple("Tahsin", "Ust. Damanhuri", "08.00-10.00"),
                    Triple("Ubudiyah", "Ust. Irhamni Masyhadi", "10.15-12.15"),
                    Triple("An Nahdliyah Jilid 2", "Ust. Masroni", "13.00-15.00")
                )
                "Marhalah 2" -> listOf(
                    Triple("Fathul Qorib", "Ust. Syakir", "08.00-10.00"),
                    Triple("Metodologi Pengajaran", "Ust. Muhaimin", "10.15-12.15"),
                    Triple("Shorof", "Ust. Najib", "13.00-15.00")
                )
                else -> listOf(
                    Triple("Tafsir Jalalain", "Ust. H. Abdul Hamid", "08.00-10.00"),
                    Triple("Bulughul Maram", "Ust. Ma'shum", "10.15-12.15"),
                    Triple("Ushul Fiqh", "Ust. Shohib", "13.00-15.00")
                )
            }
        }
        java.time.DayOfWeek.MONDAY -> {
            when (marhalah) {
                "Marhalah 1" -> listOf(Triple("Ghorib Al-Qur'an", "Ust. Hamdan", "19.30-21.00"))
                "Marhalah 2" -> listOf(Triple("Tajwid Praktis", "Ust. Shofwan", "19.30-21.00"))
                else -> listOf(Triple("Ulumul Qur'an", "Ust. Dr. Khoirul", "19.30-21.00"))
            }
        }
        java.time.DayOfWeek.TUESDAY -> {
            when (marhalah) {
                "Marhalah 1" -> listOf(Triple("Aqidatul Awam", "Ust. Bashori", "19.30-21.00"))
                "Marhalah 2" -> listOf(Triple("Akhlaq Lil Banin", "Ust. Musthofa", "19.30-21.00"))
                else -> listOf(Triple("Ta'lim Muta'allim", "Ust. H. Abdul Hamid", "19.30-21.00"))
            }
        }
        java.time.DayOfWeek.WEDNESDAY -> {
            when (marhalah) {
                "Marhalah 1" -> listOf(Triple("Imla' & Kaligrafi", "Ust. Nurul", "19.30-21.00"))
                "Marhalah 2" -> listOf(Triple("Nahwu Wadih", "Ust. Romli", "19.30-21.00"))
                else -> listOf(Triple("Imriti", "Ust. Dr. Khoirul", "19.30-21.00"))
            }
        }
        java.time.DayOfWeek.THURSDAY -> {
            when (marhalah) {
                "Marhalah 1" -> listOf(Triple("Khitobah", "Ust. Masruhan", "19.30-21.00"))
                "Marhalah 2" -> listOf(Triple("Tarikh Tasyri'", "Ust. Dr. Syarif", "19.30-21.00"))
                else -> listOf(Triple("Balaghoh", "Ust. Shodiq", "19.30-21.00"))
            }
        }
        java.time.DayOfWeek.FRIDAY -> {
            emptyList()
        }
        java.time.DayOfWeek.SATURDAY -> {
            when (marhalah) {
                "Marhalah 1" -> listOf(Triple("Pengantar Pendidikan TPQ", "Ust. Anwar", "19.30-21.00"))
                "Marhalah 2" -> listOf(Triple("Manajemen TPQ", "Ust. Aminuddin", "19.30-21.00"))
                else -> listOf(Triple("Microteaching", "Ust. Masroni", "19.30-21.00"))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminUsersDialog(
    students: List<Student>,
    lecturers: List<Lecturer>,
    alumni: List<Alumni>,
    onDismiss: () -> Unit,
    onAddStudent: () -> Unit,
    onEditStudent: (Student) -> Unit,
    onDeleteStudent: (Student) -> Unit,
    onAddLecturer: () -> Unit,
    onEditLecturer: (Lecturer) -> Unit,
    onDeleteLecturer: (Lecturer) -> Unit,
    onAddAlumni: () -> Unit,
    onEditAlumni: (Alumni) -> Unit,
    onDeleteAlumni: (Alumni) -> Unit
) {
    var selectedTab by remember { mutableStateOf(0) } // 0: Mahasiswa, 1: Dosen, 2: Alumni
    var searchQuery by remember { mutableStateOf("") }
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.People, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Kelola Pengguna", fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 500.dp)
            ) {
                // TabRow
                TabRow(
                    selectedTabIndex = selectedTab,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                ) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0; searchQuery = "" },
                        text = { Text("Mahasiswa", fontSize = 12.sp, fontWeight = FontWeight.Bold) }
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1; searchQuery = "" },
                        text = { Text("Dosen", fontSize = 12.sp, fontWeight = FontWeight.Bold) }
                    )
                    Tab(
                        selected = selectedTab == 2,
                        onClick = { selectedTab = 2; searchQuery = "" },
                        text = { Text("Alumni", fontSize = 12.sp, fontWeight = FontWeight.Bold) }
                    )
                }

                // Add button based on active tab
                Button(
                    onClick = {
                        when (selectedTab) {
                            0 -> onAddStudent()
                            1 -> onAddLecturer()
                            2 -> onAddAlumni()
                        }
                    },
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = when (selectedTab) {
                            0 -> Color(0xFF04AA6D)
                            1 -> Color(0xFF5E35B1)
                            else -> Color(0xFF1976D2)
                        }
                    )
                ) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = when (selectedTab) {
                            0 -> "Tambah Mahasiswa"
                            1 -> "Tambah Dosen"
                            else -> "Tambah Alumni"
                        },
                        fontWeight = FontWeight.Bold
                    )
                }

                // Search Bar
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Cari nama...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                )

                // List
                Box(modifier = Modifier.weight(1f)) {
                    when (selectedTab) {
                        0 -> {
                            val filteredStudents = students.filter { 
                                it.name.contains(searchQuery, ignoreCase = true) || 
                                it.nim.contains(searchQuery, ignoreCase = true)
                            }
                            if (filteredStudents.isEmpty()) {
                                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                    Text("Mahasiswa tidak ditemukan", color = Color.Gray, fontSize = 13.sp)
                                }
                            } else {
                                LazyColumn(modifier = Modifier.fillMaxSize()) {
                                    items(filteredStudents) { student ->
                                        Card(
                                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(12.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(student.name, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                                    Text("NIM: ${student.nim} • Angkatan: ${student.entryYear}", fontSize = 11.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                                                    Text("Kelas: ${student.classGroup} • Status: ${student.status}", fontSize = 11.sp, color = Color.Gray)
                                                }
                                                IconButton(onClick = { onEditStudent(student) }) {
                                                    Icon(Icons.Default.Edit, contentDescription = "Edit", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                                }
                                                IconButton(onClick = { onDeleteStudent(student) }) {
                                                    Icon(Icons.Default.Delete, contentDescription = "Hapus", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        1 -> {
                            val filteredLecturers = lecturers.filter { 
                                it.name.contains(searchQuery, ignoreCase = true) || 
                                it.nidn.contains(searchQuery, ignoreCase = true)
                            }
                            if (filteredLecturers.isEmpty()) {
                                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                    Text("Dosen tidak ditemukan", color = Color.Gray, fontSize = 13.sp)
                                }
                            } else {
                                LazyColumn(modifier = Modifier.fillMaxSize()) {
                                    items(filteredLecturers) { lecturer ->
                                        Card(
                                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(12.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(lecturer.name, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                                    Text("NIDN: ${lecturer.nidn}", fontSize = 11.sp, color = Color(0xFF5E35B1), fontWeight = FontWeight.SemiBold)
                                                    Text("Gender: ${lecturer.gender} • Status: ${lecturer.status}", fontSize = 11.sp, color = Color.Gray)
                                                }
                                                IconButton(onClick = { onEditLecturer(lecturer) }) {
                                                    Icon(Icons.Default.Edit, contentDescription = "Edit", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                                }
                                                IconButton(onClick = { onDeleteLecturer(lecturer) }) {
                                                    Icon(Icons.Default.Delete, contentDescription = "Hapus", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        2 -> {
                            val filteredAlumni = alumni.filter { 
                                it.name.contains(searchQuery, ignoreCase = true) || 
                                it.nim.contains(searchQuery, ignoreCase = true)
                            }
                            if (filteredAlumni.isEmpty()) {
                                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                    Text("Alumni tidak ditemukan", color = Color.Gray, fontSize = 13.sp)
                                }
                            } else {
                                LazyColumn(modifier = Modifier.fillMaxSize()) {
                                    items(filteredAlumni) { alum ->
                                        Card(
                                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(12.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(alum.name, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                                    Text("NIM: ${alum.nim} • Angkatan: ${alum.entryYear.ifBlank { "-" }} • Lulus: ${alum.graduationYear}", fontSize = 11.sp, color = Color(0xFF1976D2), fontWeight = FontWeight.SemiBold)
                                                    Text("Profesi: ${alum.currentProfession}", fontSize = 11.sp, color = Color.Gray)
                                                }
                                                IconButton(onClick = { onEditAlumni(alum) }) {
                                                    Icon(Icons.Default.Edit, contentDescription = "Edit", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                                }
                                                IconButton(onClick = { onDeleteAlumni(alum) }) {
                                                    Icon(Icons.Default.Delete, contentDescription = "Hapus", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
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
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Tutup", fontWeight = FontWeight.Bold)
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditLecturerDialog(
    lecturer: Lecturer? = null,
    onDismiss: () -> Unit,
    onSave: (Lecturer) -> Unit
) {
    val isEdit = lecturer != null
    var nidn by remember { mutableStateOf(lecturer?.nidn ?: "") }
    var name by remember { mutableStateOf(lecturer?.name ?: "") }
    var gender by remember { mutableStateOf(lecturer?.gender ?: "Laki-laki") }
    var phone by remember { mutableStateOf(lecturer?.phone ?: "") }
    var status by remember { mutableStateOf(lecturer?.status ?: "Aktif") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (isEdit) "Ubah Data Dosen" else "Tambah Dosen Baru",
                fontWeight = FontWeight.Bold,
                color = Color(0xFF5E35B1)
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = nidn,
                    onValueChange = { nidn = it },
                    label = { Text("NIDN / Kode Dosen") },
                    singleLine = true,
                    enabled = !isEdit,
                    modifier = Modifier.fillMaxWidth().testTag("lecturer_form_nidn")
                )
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nama Lengkap & Gelar") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("lecturer_form_name")
                )
                
                Text("Jenis Kelamin", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(
                            selected = gender == "Laki-laki",
                            onClick = { gender = "Laki-laki" }
                        )
                        Text("Laki-laki")
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(
                            selected = gender == "Perempuan",
                            onClick = { gender = "Perempuan" }
                        )
                        Text("Perempuan")
                    }
                }

                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Nomor Telepon / WhatsApp") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("lecturer_form_phone")
                )

                Text("Status", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(
                            selected = status == "Aktif",
                            onClick = { status = "Aktif" }
                        )
                        Text("Aktif")
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(
                            selected = status == "Cuti",
                            onClick = { status = "Cuti" }
                        )
                        Text("Cuti")
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (nidn.isNotBlank() && name.isNotBlank()) {
                        onSave(Lecturer(nidn, name, gender, phone, status))
                    }
                },
                enabled = nidn.isNotBlank() && name.isNotBlank()
            ) {
                Text(if (isEdit) "Simpan Perubahan" else "Tambah Dosen")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        }
    )
}

val WhatsAppIconVector: ImageVector
    get() {
        if (_whatsappVector != null) return _whatsappVector!!
        _whatsappVector = ImageVector.Builder(
            name = "WhatsApp",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                fill = SolidColor(Color.White),
                pathBuilder = {
                    moveTo(12.012f, 2.25f)
                    curveTo(6.628f, 2.25f, 2.25f, 6.628f, 2.25f, 12.012f)
                    curveTo(2.25f, 13.731f, 2.697f, 15.417f, 3.548f, 16.904f)
                    lineTo(2.25f, 21.75f)
                    lineTo(7.181f, 20.457f)
                    curveTo(8.625f, 21.246f, 10.273f, 21.774f, 12.012f, 21.774f)
                    curveTo(17.396f, 21.774f, 21.774f, 17.396f, 21.774f, 12.012f)
                    curveTo(21.774f, 6.628f, 17.396f, 2.25f, 12.012f, 2.25f)
                    close()
                    moveTo(12.012f, 20.074f)
                    curveTo(10.518f, 20.074f, 9.083f, 19.646f, 7.854f, 18.835f)
                    lineTo(7.568f, 18.647f)
                    lineTo(4.636f, 19.417f)
                    lineTo(5.42f, 16.549f)
                    lineTo(5.213f, 16.22f)
                    curveTo(4.316f, 14.793f, 3.95f, 13.418f, 3.95f, 12.012f)
                    curveTo(3.95f, 7.567f, 7.567f, 3.95f, 12.012f, 3.95f)
                    curveTo(16.457f, 3.95f, 20.074f, 7.567f, 20.074f, 12.012f)
                    curveTo(20.074f, 16.457f, 16.457f, 20.074f, 12.012f, 20.074f)
                    close()
                    moveTo(16.586f, 14.281f)
                    curveTo(16.335f, 14.155f, 15.101f, 13.548f, 14.87f, 13.464f)
                    curveTo(14.639f, 13.38f, 14.471f, 13.338f, 14.303f, 13.59f)
                    curveTo(14.135f, 13.842f, 13.652f, 14.409f, 13.505f, 14.577f)
                    curveTo(13.358f, 14.745f, 13.211f, 14.766f, 12.96f, 14.64f)
                    curveTo(12.708f, 14.514f, 11.9f, 14.249f, 10.941f, 13.394f)
                    curveTo(10.191f, 12.726f, 9.686f, 11.901f, 9.539f, 11.649f)
                    curveTo(9.392f, 11.397f, 9.523f, 11.261f, 9.649f, 11.136f)
                    curveTo(9.763f, 11.023f, 9.902f, 10.842f, 10.028f, 10.695f)
                    curveTo(10.154f, 10.548f, 10.196f, 10.443f, 10.28f, 10.275f)
                    curveTo(10.364f, 10.107f, 10.322f, 9.96f, 10.259f, 9.834f)
                    curveTo(10.196f, 9.708f, 9.692f, 8.469f, 9.482f, 7.965f)
                    curveTo(9.277f, 7.475f, 9.068f, 7.541f, 8.914f, 7.533f)
                    curveTo(8.768f, 7.525f, 8.599f, 7.525f, 8.431f, 7.525f)
                    curveTo(8.263f, 7.525f, 7.99f, 7.588f, 7.759f, 7.84f)
                    curveTo(7.528f, 8.092f, 6.878f, 8.701f, 6.878f, 9.939f)
                    curveTo(6.878f, 11.177f, 7.78f, 12.373f, 7.906f, 12.541f)
                    curveTo(8.032f, 12.709f, 9.681f, 15.248f, 12.203f, 16.338f)
                    curveTo(12.803f, 16.597f, 13.264f, 16.75f, 13.631f, 16.866f)
                    curveTo(14.234f, 17.058f, 14.783f, 17.031f, 15.218f, 16.966f)
                    curveTo(15.703f, 16.893f, 16.712f, 16.355f, 16.922f, 15.767f)
                    curveTo(17.132f, 15.179f, 17.132f, 14.675f, 17.069f, 14.57f)
                    curveTo(17.006f, 14.465f, 16.838f, 14.402f, 16.586f, 14.281f)
                    close()
                }
            )
        }.build()
        return _whatsappVector!!
    }

private var _whatsappVector: ImageVector? = null


@Composable
fun KabarTerkiniSection(
    newsItems: List<NewsItem>,
    isAdminPortal: Boolean,
    onAddClick: () -> Unit,
    onEditClick: (NewsItem) -> Unit,
    onDeleteClick: (Int) -> Unit,
    onDetailClick: (NewsItem) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp)
            .shadow(elevation = 2.dp, shape = RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0))
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Kabar Terkini",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp,
                    color = Color(0xFF04AA6D)
                )

                if (isAdminPortal) {
                    Button(
                        onClick = onAddClick,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF04AA6D)),
                        shape = RoundedCornerShape(20.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.testTag("add_news_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Tambah Kabar",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (newsItems.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.Newspaper,
                            contentDescription = null,
                            tint = Color(0xFF94A3B8),
                            modifier = Modifier.size(40.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Belum Ada Kabar Terkini",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = Color(0xFF64748B)
                        )
                        Text(
                            text = if (isAdminPortal) "Klik tombol Tambah Kabar di atas untuk mengunggah kabar baru." else "Kabar terbaru akan ditampilkan di sini.",
                            fontSize = 12.sp,
                            color = Color(0xFF94A3B8)
                        )
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    newsItems.forEach { item ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onDetailClick(item) },
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
                            border = BorderStroke(1.dp, Color(0xFFE2E8F0))
                        ) {
                            Column {
                                if (item.imageUrl.isNotBlank()) {
                                    AsyncImage(
                                        model = item.imageUrl,
                                        contentDescription = item.title,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(150.dp)
                                            .clip(RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp))
                                    )
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(100.dp)
                                            .background(
                                                Brush.linearGradient(
                                                    colors = listOf(Color(0xFF04AA6D), Color(0xFF028A58))
                                                ),
                                                shape = RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp)
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Newspaper,
                                            contentDescription = null,
                                            tint = Color.White.copy(alpha = 0.8f),
                                            modifier = Modifier.size(44.dp)
                                        )
                                    }
                                }

                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.CalendarToday,
                                                contentDescription = null,
                                                tint = Color(0xFF64748B),
                                                modifier = Modifier.size(12.dp)
                                            )
                                            Text(
                                                text = item.date.ifBlank { "Terbaru" },
                                                fontSize = 11.sp,
                                                color = Color(0xFF64748B),
                                                fontWeight = FontWeight.Medium
                                            )
                                        }

                                        Text(
                                            text = item.author,
                                            fontSize = 10.sp,
                                            color = Color(0xFF04AA6D),
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier
                                                .background(Color(0xFFE8F5E9), RoundedCornerShape(6.dp))
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }

                                    Text(
                                        text = item.title,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        color = Color(0xFF1E293B),
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )

                                    Text(
                                        text = item.description,
                                        fontSize = 12.sp,
                                        color = Color(0xFF475569),
                                        maxLines = 3,
                                        overflow = TextOverflow.Ellipsis,
                                        lineHeight = 17.sp
                                    )

                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(top = 4.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Baca Selengkapnya →",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFFFE5A24)
                                        )

                                        if (isAdminPortal) {
                                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                                IconButton(
                                                    onClick = { onEditClick(item) },
                                                    modifier = Modifier.size(32.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.Edit,
                                                        contentDescription = "Edit",
                                                        tint = Color(0xFF0284C7),
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                }
                                                IconButton(
                                                    onClick = { onDeleteClick(item.id) },
                                                    modifier = Modifier.size(32.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.Delete,
                                                        contentDescription = "Hapus",
                                                        tint = Color(0xFFE53935),
                                                        modifier = Modifier.size(18.dp)
                                                    )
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
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MainSliderBanner(
    banners: List<BannerItem>,
    isAdmin: Boolean,
    onManageClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (banners.isEmpty()) return

    val pagerState = androidx.compose.foundation.pager.rememberPagerState(pageCount = { banners.size })

    // Auto slide timer (every 4 seconds)
    LaunchedEffect(pagerState, banners.size) {
        if (banners.size > 1) {
            while (true) {
                kotlinx.coroutines.delay(4000)
                val nextPage = (pagerState.currentPage + 1) % banners.size
                pagerState.animateScrollToPage(nextPage)
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(elevation = 6.dp, shape = RoundedCornerShape(20.dp)),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1200f / 630f) // 1200 × 630 px (Rasio 1.9:1)
            ) {
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.fillMaxSize()
                ) { page ->
                    val banner = banners[page]
                    val context = LocalContext.current
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clickable {
                                if (banner.linkUrl.isNotBlank()) {
                                    try {
                                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(banner.linkUrl))
                                        context.startActivity(intent)
                                    } catch (e: Exception) {
                                        Toast.makeText(context, banner.title, Toast.LENGTH_SHORT).show()
                                    }
                                } else {
                                    Toast.makeText(context, banner.title, Toast.LENGTH_SHORT).show()
                                }
                            }
                    ) {
                        if (banner.imageUrl.isNotBlank()) {
                            AsyncImage(
                                model = ImageRequest.Builder(LocalContext.current)
                                    .data(banner.imageUrl)
                                    .crossfade(true)
                                    .build(),
                                contentDescription = banner.title,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.linearGradient(
                                            colors = listOf(
                                                Color(0xFF039861),
                                                Color(0xFF004D40)
                                            )
                                        )
                                    )
                            )
                        }

                        // (Title & description overlay hidden per user request)
                    }
                }

                // Page Indicator Dots
                if (banners.size > 1) {
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        repeat(banners.size) { index ->
                            val isSelected = pagerState.currentPage == index
                            Box(
                                modifier = Modifier
                                    .size(if (isSelected) 10.dp else 6.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isSelected) Color(0xFFFFB300) else Color.White.copy(alpha = 0.6f)
                                    )
                            )
                        }
                    }
                }

                // Admin overlay edit button
                if (isAdmin) {
                    IconButton(
                        onClick = onManageClick,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                            .size(34.dp)
                            .background(Color.Black.copy(alpha = 0.55f), CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Kelola Banner",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ManageBannersDialog(
    banners: List<BannerItem>,
    onDismiss: () -> Unit,
    onAddBannerClick: () -> Unit,
    onEditBannerClick: (BannerItem) -> Unit,
    onDeleteBannerClick: (BannerItem) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Kelola Banner Slider",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
                IconButton(onClick = onAddBannerClick) {
                    Icon(
                        imageVector = Icons.Default.AddCircle,
                        contentDescription = "Tambah Banner",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Ukuran rasio: 1200 × 630 px (Rasio 1.9:1)",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                if (banners.isEmpty()) {
                    Text(
                        text = "Belum ada banner slider.",
                        fontSize = 14.sp,
                        color = Color.Gray,
                        modifier = Modifier.padding(vertical = 16.dp)
                    )
                } else {
                    banners.forEach { banner ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(width = 70.dp, height = 37.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(Color.Gray.copy(alpha = 0.3f))
                                ) {
                                    if (banner.imageUrl.isNotBlank()) {
                                        AsyncImage(
                                            model = banner.imageUrl,
                                            contentDescription = banner.title,
                                            modifier = Modifier.fillMaxSize(),
                                            contentScale = ContentScale.Crop
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.width(10.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = banner.title,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = banner.description.ifBlank { "Rasio 1.9:1 (1200x630)" },
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                IconButton(onClick = { onEditBannerClick(banner) }) {
                                    Icon(
                                        imageVector = Icons.Default.Edit,
                                        contentDescription = "Edit",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }

                                IconButton(onClick = { onDeleteBannerClick(banner) }) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Hapus",
                                        tint = Color.Red,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onAddBannerClick) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Tambah Banner")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Tutup")
            }
        }
    )
}

@Composable
fun AddEditBannerDialog(
    bannerToEdit: BannerItem?,
    onDismiss: () -> Unit,
    onSave: (BannerItem) -> Unit
) {
    var title by remember { mutableStateOf(bannerToEdit?.title ?: "") }
    var description by remember { mutableStateOf(bannerToEdit?.description ?: "") }
    var imageUrl by remember { mutableStateOf(bannerToEdit?.imageUrl ?: "") }
    var linkUrl by remember { mutableStateOf(bannerToEdit?.linkUrl ?: "") }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            imageUrl = it.toString()
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (bannerToEdit == null) "Tambah Banner Slider (1200 × 630 px)" else "Edit Banner Slider",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Judul Banner") },
                    placeholder = { Text("misal: Pendaftaran Baru PGTPQ") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Deskripsi / Subjudul") },
                    placeholder = { Text("misal: Pendaftaran Tahun Akademik 2026/2027") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = imageUrl,
                    onValueChange = { imageUrl = it },
                    label = { Text("URL Gambar / Path Custom") },
                    placeholder = { Text("https://example.com/banner.jpg atau upload") },
                    modifier = Modifier.fillMaxWidth(),
                    trailingIcon = {
                        IconButton(onClick = { imagePickerLauncher.launch("image/*") }) {
                            Icon(Icons.Default.PhotoLibrary, contentDescription = "Pilih Gambar")
                        }
                    }
                )

                Button(
                    onClick = { imagePickerLauncher.launch("image/*") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                ) {
                    Icon(Icons.Default.FileUpload, contentDescription = null, tint = MaterialTheme.colorScheme.onSecondaryContainer)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Upload / Pilih Gambar dari Galeri", color = MaterialTheme.colorScheme.onSecondaryContainer)
                }

                Text(
                    text = "Atau pilih sampel gambar (1200×630 px):",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                val presetUrls = listOf(
                    "https://images.unsplash.com/photo-1609599006353-e629aaabfeae?q=80&w=1200&auto=format&fit=crop" to "Pesantren / Al-Qur'an",
                    "https://images.unsplash.com/photo-1585036156171-384164a8c675?q=80&w=1200&auto=format&fit=crop" to "Kajian & Bimbingan",
                    "https://images.unsplash.com/photo-1532012197267-da84d127e765?q=80&w=1200&auto=format&fit=crop" to "Wisuda / Syahadah"
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    presetUrls.forEach { (url, label) ->
                        OutlinedButton(
                            onClick = { imageUrl = url },
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp)
                        ) {
                            Text(label, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }

                OutlinedTextField(
                    value = linkUrl,
                    onValueChange = { linkUrl = it },
                    label = { Text("URL Link (Opsional)") },
                    placeholder = { Text("https://pgtpq.ac.id/pendaftaran") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        val newBanner = BannerItem(
                            id = bannerToEdit?.id ?: 0,
                            title = title,
                            description = description,
                            imageUrl = imageUrl,
                            linkUrl = linkUrl,
                            orderIndex = bannerToEdit?.orderIndex ?: 0
                        )
                        onSave(newBanner)
                    }
                },
                enabled = title.isNotBlank()
            ) {
                Text("Simpan Banner")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        }
    )
}

@Composable
fun AddEditCurriculumDialog(
    curriculumToEdit: CurriculumItem?,
    onDismiss: () -> Unit,
    onSave: (CurriculumItem) -> Unit
) {
    var subjectName by remember { mutableStateOf(curriculumToEdit?.subjectName ?: "") }
    var marhalah by remember { mutableStateOf(curriculumToEdit?.marhalah ?: "Marhalah 1") }
    var description by remember { mutableStateOf(curriculumToEdit?.description ?: "") }
    var instructorName by remember { mutableStateOf(curriculumToEdit?.instructorName ?: "") }
    var scheduleInfo by remember { mutableStateOf(curriculumToEdit?.scheduleInfo ?: "") }

    val marhalahOptions = listOf("Marhalah 1", "Marhalah 2", "Marhalah 3")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(
                    imageVector = Icons.Default.EventNote,
                    contentDescription = null,
                    tint = Color(0xFF04AA6D)
                )
                Text(
                    text = if (curriculumToEdit == null) "Tambah Mata Pelajaran" else "Edit Mata Pelajaran",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Tingkat Marhalah:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF475569))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    marhalahOptions.forEach { option ->
                        val isSel = marhalah == option
                        FilterChip(
                            selected = isSel,
                            onClick = { marhalah = option },
                            label = { Text(option, fontSize = 11.sp, fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Color(0xFF04AA6D),
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }

                OutlinedTextField(
                    value = subjectName,
                    onValueChange = { subjectName = it },
                    label = { Text("Nama Mata Pelajaran") },
                    placeholder = { Text("misal: Tajwid & Jazariyyah") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Deskripsi Materi Ringkas") },
                    placeholder = { Text("misal: Matan Jazariyyah, Makharijul Huruf, Sifat Huruf") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2,
                    maxLines = 4
                )

                OutlinedTextField(
                    value = instructorName,
                    onValueChange = { instructorName = it },
                    label = { Text("Pengajar / Pengampu (Opsional)") },
                    placeholder = { Text("misal: Ustadz Dr. Ahmad, M.Ag") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = scheduleInfo,
                    onValueChange = { scheduleInfo = it },
                    label = { Text("Jumlah Pertemuan / Tatap Muka") },
                    placeholder = { Text("misal: 14 Pertemuan") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (subjectName.isNotBlank()) {
                        val newItem = CurriculumItem(
                            id = curriculumToEdit?.id ?: 0,
                            marhalah = marhalah,
                            subjectName = subjectName.trim(),
                            description = description.trim(),
                            instructorName = instructorName.trim(),
                            scheduleInfo = scheduleInfo.trim(),
                            orderIndex = curriculumToEdit?.orderIndex ?: 0
                        )
                        onSave(newItem)
                    }
                },
                enabled = subjectName.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF04AA6D))
            ) {
                Text("Simpan", color = Color.White)
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("Batal")
            }
        },
        shape = RoundedCornerShape(16.dp),
        containerColor = Color.White
    )
}

data class StatDetailItemData(
    val name: String,
    val nim: String,
    val status: String,
    val classGroup: String,
    val entryYear: String,
    val phone: String,
    val address: String,
    val gender: String,
    val profession: String,
    val graduationYear: Int? = null,
    val isAlumni: Boolean = false
)

@Composable
fun StatDetailDialog(
    statType: String,
    students: List<Student>,
    alumniList: List<Alumni>,
    onDismiss: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }

    val dialogTitle = when (statType) {
        "aktif" -> "Rincian Mahasiswa Aktif"
        "alumni" -> "Rincian Data Alumni"
        else -> "Rincian Total Mahasiswa"
    }

    val allItems = remember(statType, students, alumniList) {
        val list = mutableListOf<StatDetailItemData>()
        when (statType) {
            "aktif" -> {
                students.filter { 
                    it.status.equals("aktif", ignoreCase = true) || 
                    (it.status.isBlank() && !it.status.equals("lulus", ignoreCase = true) && !it.status.equals("alumni", ignoreCase = true))
                }.forEach { s ->
                    list.add(
                        StatDetailItemData(
                            name = s.name,
                            nim = s.nim,
                            status = if (s.status.isNotBlank()) s.status else "Aktif",
                            classGroup = s.classGroup,
                            entryYear = s.entryYear,
                            phone = s.phone,
                            address = s.address,
                            gender = s.gender,
                            profession = "",
                            isAlumni = false
                        )
                    )
                }
            }
            "alumni" -> {
                students.filter { 
                    it.status.equals("lulus", ignoreCase = true) || 
                    it.status.equals("alumni", ignoreCase = true) 
                }.forEach { s ->
                    list.add(
                        StatDetailItemData(
                            name = s.name,
                            nim = s.nim,
                            status = "Alumni",
                            classGroup = s.classGroup,
                            entryYear = s.entryYear,
                            phone = s.phone,
                            address = s.address,
                            gender = s.gender,
                            profession = "",
                            isAlumni = true
                        )
                    )
                }
                alumniList.forEach { a ->
                    if (list.none { it.nim.isNotBlank() && it.nim == a.nim }) {
                        list.add(
                            StatDetailItemData(
                                name = a.name,
                                nim = a.nim,
                                status = "Alumni",
                                classGroup = "",
                                entryYear = a.entryYear,
                                phone = "",
                                address = "",
                                gender = "",
                                profession = a.currentProfession,
                                graduationYear = a.graduationYear,
                                isAlumni = true
                            )
                        )
                    }
                }
            }
            else -> { // "total"
                students.forEach { s ->
                    val isAl = s.status.equals("lulus", ignoreCase = true) || s.status.equals("alumni", ignoreCase = true)
                    list.add(
                        StatDetailItemData(
                            name = s.name,
                            nim = s.nim,
                            status = if (isAl) "Alumni" else if (s.status.isNotBlank()) s.status else "Aktif",
                            classGroup = s.classGroup,
                            entryYear = s.entryYear,
                            phone = s.phone,
                            address = s.address,
                            gender = s.gender,
                            profession = "",
                            isAlumni = isAl
                        )
                    )
                }
                alumniList.forEach { a ->
                    if (list.none { it.nim.isNotBlank() && it.nim == a.nim }) {
                        list.add(
                            StatDetailItemData(
                                name = a.name,
                                nim = a.nim,
                                status = "Alumni",
                                classGroup = "",
                                entryYear = a.entryYear,
                                phone = "",
                                address = "",
                                gender = "",
                                profession = a.currentProfession,
                                graduationYear = a.graduationYear,
                                isAlumni = true
                            )
                        )
                    }
                }
            }
        }
        list
    }

    val filteredItems = remember(allItems, searchQuery) {
        if (searchQuery.isBlank()) {
            allItems
        } else {
            allItems.filter { item ->
                item.name.contains(searchQuery, ignoreCase = true) ||
                item.nim.contains(searchQuery, ignoreCase = true) ||
                item.classGroup.contains(searchQuery, ignoreCase = true) ||
                item.profession.contains(searchQuery, ignoreCase = true) ||
                item.status.contains(searchQuery, ignoreCase = true)
            }
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = Color.White,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            shadowElevation = 8.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = dialogTitle,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1E293B)
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Total ${filteredItems.size} data",
                            fontSize = 12.sp,
                            color = Color(0xFFFE5A24),
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(36.dp)
                            .background(Color(0xFFF1F5F9), CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Tutup",
                            tint = Color(0xFF64748B),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Search Bar
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Cari nama, NIM, atau kelas...", fontSize = 13.sp, color = Color(0xFF94A3B8)) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = null,
                            tint = Color(0xFF64748B),
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(
                                    imageVector = Icons.Default.Clear,
                                    contentDescription = "Hapus pencarian",
                                    tint = Color(0xFF64748B),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFFFE5A24),
                        unfocusedBorderColor = Color(0xFFE2E8F0),
                        focusedContainerColor = Color(0xFFFAFAFA),
                        unfocusedContainerColor = Color(0xFFFAFAFA)
                    ),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Content List
                if (filteredItems.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.PersonSearch,
                                contentDescription = null,
                                tint = Color(0xFFCBD5E1),
                                modifier = Modifier.size(44.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Tidak ada data ditemukan",
                                fontSize = 13.sp,
                                color = Color(0xFF64748B),
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 380.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(filteredItems) { item ->
                            StatDetailCardItem(item)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StatDetailCardItem(item: StatDetailItemData) {
    val isAktif = !item.isAlumni && item.status.equals("aktif", ignoreCase = true)
    val badgeBg = if (isAktif) Color(0xFFDCFCE7) else Color(0xFFDBEAFE)
    val badgeText = if (isAktif) Color(0xFF15803D) else Color(0xFF1D4ED8)

    val avatarBg = if (isAktif) Color(0xFFFE5A24) else Color(0xFF0284C7)
    val initialLetter = if (item.name.isNotBlank()) item.name.take(1).uppercase() else "?"

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFFF8FAFC),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(avatarBg),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = initialLetter,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = item.name,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1E293B),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(badgeBg)
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = item.status,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = badgeText
                        )
                    }
                }

                Spacer(modifier = Modifier.height(3.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (item.nim.isNotBlank() && item.nim != "-") {
                        Text(
                            text = "NIM: ${item.nim}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF64748B)
                        )
                    }
                    if (item.classGroup.isNotBlank()) {
                        Text(
                            text = "• ${item.classGroup}",
                            fontSize = 11.sp,
                            color = Color(0xFF64748B)
                        )
                    } else if (item.profession.isNotBlank()) {
                        Text(
                            text = "• ${item.profession}",
                            fontSize = 11.sp,
                            color = Color(0xFF0284C7),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                if (item.graduationYear != null) {
                    Text(
                        text = "Lulusan Tahun ${item.graduationYear}",
                        fontSize = 11.sp,
                        color = Color(0xFF64748B)
                    )
                } else if (item.entryYear.isNotBlank()) {
                    Text(
                        text = "Angkatan ${item.entryYear}",
                        fontSize = 11.sp,
                        color = Color(0xFF94A3B8)
                    )
                }
            }
        }
    }
}

@Composable
fun AdminDosenAbsensiSection(
    students: List<Student>,
    attendance: List<Attendance>,
    viewModel: PgtpqViewModel
) {
    var selectedDosenSubTab by remember { mutableStateOf(0) }
    var absensiSearchQuery by remember { mutableStateOf("") }
    var selectedKajianFilter by remember { mutableStateOf("Semua Pekan / Sesi") }
    var selectedMarhalahFilter by remember { mutableStateOf("Marhalah 1") }
    
    val indonesianMonthNames = remember {
        listOf("Januari", "Februari", "Maret", "April", "Mei", "Juni", "Juli", "Agustus", "September", "Oktober", "November", "Desember")
    }
    val currentCal = remember { Calendar.getInstance() }
    val currentYear = remember { currentCal.get(Calendar.YEAR) }
    val currentMonthIdx = remember { currentCal.get(Calendar.MONTH) }
    val currentMonthName = remember(currentYear, currentMonthIdx) {
        try {
            "${indonesianMonthNames[currentMonthIdx.coerceIn(0, 11)]} $currentYear"
        } catch (e: Exception) {
            "Agustus 2026"
        }
    }
    val availableMonthOptions = remember(currentYear) {
        val monthsThisYear = indonesianMonthNames.map { "$it $currentYear" }
        listOf("Semua Bulan") + monthsThisYear
    }
    var selectedMonthFilter by remember(currentMonthName) { mutableStateOf(currentMonthName) }
    var activeSessionName by remember { mutableStateOf("Pekan Ke-1 (Hari Minggu - Kajian Tajwid & Gharib)") }
    var sessionDropdownExpanded by remember { mutableStateOf(false) }
    var showManageScheduleDialog by remember { mutableStateOf(false) }
    var showManageSessionsDialog by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val settings by viewModel.settings.collectAsState()
    val activeDosenPin = remember(settings) {
        settings.find { it.key == "absen_dosen_pin" }?.value.orEmpty().ifBlank { "1234" }
    }
    var inputPinText by remember(activeDosenPin) { mutableStateOf(activeDosenPin) }

    val currentDateStr = remember {
        try {
            SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        } catch (e: Exception) {
            "2026-08-04"
        }
    }

    // Attendance status map for live editing
    val studentStatusMap = remember(attendance, activeSessionName) {
        mutableStateMapOf<String, String>().apply {
            students.forEach { s ->
                val att = attendance.find {
                    it.studentNim == s.nim && (
                        it.date == currentDateStr ||
                        it.sessionName.contains(activeSessionName, ignoreCase = true) ||
                        activeSessionName.contains(it.sessionName, ignoreCase = true)
                    )
                }
                this[s.nim] = att?.status ?: "Hadir"
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // --- 1. HEADER ---
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    "Kelola Presensi Kehadiran",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = Color(0xFF0F5132)
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    "Pantau, catat, dan ubah kehadiran mahasiswa.",
                    fontSize = 12.sp,
                    color = Color.Gray
                )
            }



            // --- 3. SUB-TABS (Daftar Mahasiswa vs Riwayat Presensi) ---
            TabRow(
                selectedTabIndex = selectedDosenSubTab,
                containerColor = Color.Transparent,
                contentColor = Color(0xFF04AA6D),
                indicator = { tabPositions ->
                    if (selectedDosenSubTab < tabPositions.size) {
                        TabRowDefaults.SecondaryIndicator(
                            modifier = Modifier.tabIndicatorOffset(tabPositions[selectedDosenSubTab]),
                            height = 3.dp,
                            color = Color(0xFF04AA6D)
                        )
                    }
                },
                divider = { HorizontalDivider(color = Color.LightGray.copy(alpha = 0.3f)) }
            ) {
                Tab(
                    selected = selectedDosenSubTab == 0,
                    onClick = { selectedDosenSubTab = 0 },
                    text = { Text("Daftar Mahasiswa", fontWeight = FontWeight.Bold, fontSize = 13.sp) }
                )
                Tab(
                    selected = selectedDosenSubTab == 1,
                    onClick = { selectedDosenSubTab = 1 },
                    text = { Text("Riwayat Presensi", fontWeight = FontWeight.Bold, fontSize = 13.sp) }
                )
            }

            if (selectedDosenSubTab == 0) {
                // --- 2. SESI & PEKAN PERKULIAHAN CARD (SINGKRON DENGAN MAHASISWA) ---
                val rawSessionsSetting = settings.find { it.key == "sesi_perkuliahan_list" }?.value
                val sessionOptions = remember(rawSessionsSetting) {
                    if (!rawSessionsSetting.isNullOrBlank()) {
                        rawSessionsSetting.split("\n").map { it.trim() }.filter { it.isNotEmpty() }
                    } else {
                        listOf(
                            "Pekan Ke-1 (Hari Minggu - Kajian Tajwid & Gharib)",
                            "Pekan Ke-2 (Hari Minggu - Setoran Hafalan & Mabin)",
                            "Pekan Ke-3 (Hari Minggu - Praktikum Qira'ah & Makhraj)",
                            "Pekan Ke-4 (Hari Minggu - Kuliah Umum & Evaluasi)"
                        )
                    }
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, Color(0xFF04AA6D).copy(alpha = 0.3f)),
                    elevation = CardDefaults.cardElevation(2.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Color(0xFF04AA6D))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text("Sesi Aktif Presensi", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }

                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(Color(0xFFD1E7DD))
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(Color(0xFF0F5132)))
                                    Text("Tersingkronisasi Realtime", color = Color(0xFF0F5132), fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                }
                            }
                        }

                        // Session Selector Dropdown
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Pilih Pekan / Sesi Perkuliahan Minggu:", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF475569))
                            
                            Surface(
                                onClick = { showManageSessionsDialog = true },
                                shape = RoundedCornerShape(8.dp),
                                color = Color(0xFF04AA6D).copy(alpha = 0.1f),
                                border = BorderStroke(1.dp, Color(0xFF04AA6D).copy(alpha = 0.3f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = null, tint = Color(0xFF04AA6D), modifier = Modifier.size(14.dp))
                                    Text("Kelola / Tambah Sesi", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF04AA6D))
                                }
                            }
                        }
                        Box {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { sessionDropdownExpanded = true },
                                shape = RoundedCornerShape(10.dp),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
                                border = BorderStroke(1.dp, Color(0xFF04AA6D).copy(alpha = 0.5f))
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        activeSessionName,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = Color(0xFF0F5132),
                                        modifier = Modifier.weight(1f)
                                    )
                                    Icon(
                                        imageVector = Icons.Default.ArrowDropDown,
                                        contentDescription = "Pilih Sesi",
                                        tint = Color(0xFF04AA6D)
                                    )
                                }
                            }

                            DropdownMenu(
                                expanded = sessionDropdownExpanded,
                                onDismissRequest = { sessionDropdownExpanded = false },
                                modifier = Modifier.fillMaxWidth(0.85f)
                            ) {
                                sessionOptions.forEach { opt ->
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                opt,
                                                fontWeight = if (activeSessionName == opt) FontWeight.Bold else FontWeight.Normal,
                                                color = if (activeSessionName == opt) Color(0xFF04AA6D) else Color.Unspecified,
                                                fontSize = 12.sp
                                            )
                                        },
                                        onClick = {
                                            activeSessionName = opt
                                            sessionDropdownExpanded = false
                                        }
                                    )
                                }
                            }
                        }

                        HorizontalDivider(color = Color.LightGray.copy(alpha = 0.3f))

                        // Date and Student Presence Counters
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Event,
                                    contentDescription = null,
                                    tint = Color(0xFF04AA6D),
                                    modifier = Modifier.size(20.dp)
                                )
                                Column {
                                    Text("Hari, Tanggal", fontSize = 11.sp, color = Color(0xFF64748B))
                                    Text(
                                        try {
                                            java.text.SimpleDateFormat("EEEE, dd MMMM yyyy", java.util.Locale("id", "ID")).format(java.util.Date())
                                        } catch (e: Exception) {
                                            currentDateStr
                                        },
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF0F172A)
                                    )
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .padding(horizontal = 12.dp)
                                    .width(1.dp)
                                    .height(28.dp)
                                    .background(Color(0xFFE2E8F0))
                            )

                            val totalHadirCount = studentStatusMap.values.count { it == "Hadir" }
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Group,
                                    contentDescription = null,
                                    tint = Color(0xFF04AA6D),
                                    modifier = Modifier.size(20.dp)
                                )
                                 Column {
                                    Text("Mahasiswa Hadir", fontSize = 11.sp, color = Color(0xFF64748B))
                                    Text("$totalHadirCount / ${students.size} Mahasiswa", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF04AA6D))
                                }
                            }
                        }

                        HorizontalDivider(color = Color.LightGray.copy(alpha = 0.3f))

                        // --- KELOLA PIN / KODE ABSEN DOSEN ---
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Lock,
                                        contentDescription = "PIN Dosen",
                                        tint = Color(0xFF04AA6D),
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        "PIN / Kode Absen Dosen Aktif:",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF1E293B)
                                    )
                                }

                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(Color(0xFFFEF3C7))
                                        .border(1.dp, Color(0xFFF59E0B), RoundedCornerShape(6.dp))
                                        .padding(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        "PIN: $activeDosenPin",
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 12.sp,
                                        color = Color(0xFF92400E)
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = inputPinText,
                                    onValueChange = { inputPinText = it },
                                    label = { Text("Atur Kode PIN Dosen", fontSize = 11.sp) },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(10.dp)
                                )

                                OutlinedButton(
                                    onClick = {
                                        val randomPin = (1000..9999).random().toString()
                                        inputPinText = randomPin
                                        viewModel.saveSettingValue("absen_dosen_pin", randomPin)
                                        Toast.makeText(context, "PIN Baru Dihasilkan: $randomPin", Toast.LENGTH_SHORT).show()
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
                                ) {
                                    Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Acak PIN", fontSize = 11.sp)
                                }

                                Button(
                                    onClick = {
                                        val finalPin = inputPinText.ifBlank { "1234" }
                                        viewModel.saveSettingValue("absen_dosen_pin", finalPin)
                                        Toast.makeText(context, "PIN Sesi Dosen Disimpan: $finalPin", Toast.LENGTH_SHORT).show()
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF04AA6D)),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
                                ) {
                                    Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Simpan", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                            Text(
                                "*Kode PIN ini dimasukkan oleh mahasiswa pada form presensi mandiri.",
                                fontSize = 10.sp,
                                color = Color.Gray
                            )
                        }
                    }
                }

                // --- 4. SEARCH & FILTER BAR ---
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Search Input Box
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .height(42.dp)
                            .background(Color.White, RoundedCornerShape(24.dp))
                            .border(1.dp, Color.LightGray.copy(alpha = 0.5f), RoundedCornerShape(24.dp))
                            .padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search",
                            tint = Color.Gray,
                            modifier = Modifier.size(18.dp)
                        )
                        Box(
                            modifier = Modifier.weight(1f),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            if (absensiSearchQuery.isEmpty()) {
                                Text(
                                    text = "Cari mahasiswa / sesi...",
                                    fontSize = 12.sp,
                                    color = Color.Gray
                                )
                            }
                            BasicTextField(
                                value = absensiSearchQuery,
                                onValueChange = { absensiSearchQuery = it },
                                singleLine = true,
                                textStyle = TextStyle(
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        if (absensiSearchQuery.isNotEmpty()) {
                            IconButton(
                                onClick = { absensiSearchQuery = "" },
                                modifier = Modifier.size(20.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Clear",
                                    tint = Color.Gray,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }

                    // Filter Button
                    Card(
                        modifier = Modifier.height(42.dp),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.5f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.FilterList,
                                contentDescription = "Filter",
                                tint = Color(0xFF04AA6D),
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                "Filter",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.DarkGray
                            )
                        }
                    }
                }

                // --- FILTER MARHALAH CHIPS ---
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        "Filter Marhalah",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = Color.DarkGray
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val marhalahFilters = listOf("Semua", "Marhalah 1", "Marhalah 2", "Marhalah 3")
                        marhalahFilters.forEach { filterOpt ->
                            val isSelected = selectedMarhalahFilter == filterOpt
                            val bgCol = if (isSelected) Color(0xFF04AA6D) else Color.White
                            val textCol = if (isSelected) Color.White else Color(0xFF0F5132)
                            val borderStroke = if (isSelected) null else BorderStroke(1.dp, Color(0xFF04AA6D).copy(alpha = 0.4f))

                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(20.dp))
                                    .clickable { selectedMarhalahFilter = filterOpt },
                                color = bgCol,
                                shape = RoundedCornerShape(20.dp),
                                border = borderStroke
                            ) {
                                Text(
                                    text = filterOpt,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = textCol,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Filtered Students list
            val filteredStudents = students.filter { student ->
                val matchesSearch = student.name.contains(absensiSearchQuery, ignoreCase = true) ||
                        student.nim.contains(absensiSearchQuery, ignoreCase = true)
                val matchesMarhalah = when (selectedMarhalahFilter) {
                    "Semua" -> true
                    "Marhalah 1" -> student.classGroup.contains("Marhalah 1", ignoreCase = true) || student.classGroup.contains("Kelas A", ignoreCase = true)
                    "Marhalah 2" -> student.classGroup.contains("Marhalah 2", ignoreCase = true) || student.classGroup.contains("Kelas B", ignoreCase = true)
                    "Marhalah 3" -> student.classGroup.contains("Marhalah 3", ignoreCase = true)
                    else -> true
                }
                matchesSearch && matchesMarhalah
            }

            val countHadir = filteredStudents.count { (studentStatusMap[it.nim] ?: "Hadir") == "Hadir" }
            val countIzin = filteredStudents.count { (studentStatusMap[it.nim] ?: "Hadir") == "Izin" }
            val countSakit = filteredStudents.count { (studentStatusMap[it.nim] ?: "Hadir") == "Sakit" }
            val countAlpa = filteredStudents.count {
                val st = studentStatusMap[it.nim] ?: "Hadir"
                st == "Alpa" || st == "Alfa"
            }
            val totalStudentsCount = filteredStudents.size

            if (selectedDosenSubTab == 0) {
                // --- 5b. REKAPITULASI JUMLAH H, I, S, A DI BAWAH FILTER ---
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                    elevation = CardDefaults.cardElevation(0.5.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Analytics,
                                    contentDescription = null,
                                    tint = Color(0xFF04AA6D),
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "Rekapitulasi Kehadiran",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = Color(0xFF0F172A)
                                )
                            }
                            Text(
                                text = "Total: $totalStudentsCount Mahasiswa",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF64748B)
                            )
                        }

                        // 4 Stat Badges (H, I, S, A)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // 1. HADIR (H)
                            Surface(
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(10.dp),
                                color = Color(0xFFF0FDF4),
                                border = BorderStroke(1.dp, Color(0xFF86EFAC))
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 8.dp, horizontal = 2.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(24.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFF04AA6D)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "H",
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 12.sp,
                                            color = Color.White
                                        )
                                    }
                                    Text(
                                        text = "$countHadir",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        color = Color(0xFF04AA6D)
                                    )
                                    Text(
                                        text = "Hadir",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = Color(0xFF15803D)
                                    )
                                }
                            }

                            // 2. IZIN (I)
                            Surface(
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(10.dp),
                                color = Color(0xFFFFFBEB),
                                border = BorderStroke(1.dp, Color(0xFFFDE68A))
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 8.dp, horizontal = 2.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(24.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFFD97706)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "I",
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 12.sp,
                                            color = Color.White
                                        )
                                    }
                                    Text(
                                        text = "$countIzin",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        color = Color(0xFFD97706)
                                    )
                                    Text(
                                        text = "Izin",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = Color(0xFFB45309)
                                    )
                                }
                            }

                            // 3. SAKIT (S)
                            Surface(
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(10.dp),
                                color = Color(0xFFEFF6FF),
                                border = BorderStroke(1.dp, Color(0xFFBFDBFE))
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 8.dp, horizontal = 2.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(24.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFF2563EB)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "S",
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 12.sp,
                                            color = Color.White
                                        )
                                    }
                                    Text(
                                        text = "$countSakit",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        color = Color(0xFF2563EB)
                                    )
                                    Text(
                                        text = "Sakit",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = Color(0xFF1D4ED8)
                                    )
                                }
                            }

                            // 4. ALPA (A)
                            Surface(
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(10.dp),
                                color = Color(0xFFFEF2F2),
                                border = BorderStroke(1.dp, Color(0xFFFECACA))
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 8.dp, horizontal = 2.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(24.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFFDC2626)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "A",
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 12.sp,
                                            color = Color.White
                                        )
                                    }
                                    Text(
                                        text = "$countAlpa",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        color = Color(0xFFDC2626)
                                    )
                                    Text(
                                        text = "Alpa",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = Color(0xFFB91C1C)
                                    )
                                }
                            }
                        }
                    }
                }

                // --- 6. STUDENT LIST ITEMS ---
                if (filteredStudents.isEmpty()) {
                    Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                        Text("Mahasiswa tidak ditemukan.", color = Color.Gray, fontSize = 13.sp)
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        filteredStudents.forEach { student ->
                            val currentStatus = studentStatusMap[student.nim] ?: "Hadir"

                            val initials = remember(student.name) {
                                val parts = student.name.trim().split("\\s+".toRegex())
                                when {
                                    parts.isEmpty() -> "M"
                                    parts.size == 1 -> parts[0].take(2).uppercase()
                                    else -> "${parts[0].first().uppercaseChar()}${parts[1].first().uppercaseChar()}"
                                }
                            }

                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.4f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    // Green Initials Avatar
                                    Box(
                                        modifier = Modifier
                                            .size(42.dp)
                                            .clip(CircleShape)
                                            .background(
                                                androidx.compose.ui.graphics.Brush.linearGradient(
                                                    listOf(Color(0xFF04AA6D), Color(0xFF0F5132))
                                                )
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = initials,
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp
                                        )
                                    }

                                    // Student Info Column
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy((-1).dp)
                                    ) {
                                        Text(
                                            student.name,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                            color = Color(0xFF1E293B),
                                            lineHeight = 14.sp
                                        )
                                        Text(
                                            "NIM: ${student.nim}",
                                            fontSize = 11.sp,
                                            color = Color.Gray,
                                            lineHeight = 12.sp
                                        )
                                        Text(
                                            if (student.classGroup.isNotBlank()) student.classGroup else "Marhalah 1",
                                            fontSize = 11.sp,
                                            color = Color.Gray,
                                            lineHeight = 12.sp
                                        )
                                    }

                                    // 4 Status Toggle Buttons Row (H, I, S, A)
                                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        val statusOptions = listOf(
                                            "Hadir" to Color(0xFF04AA6D),
                                            "Izin" to Color(0xFFD97706),
                                            "Sakit" to Color(0xFF2563EB),
                                            "Alfa" to Color(0xFFDC2626)
                                        )

                                        statusOptions.forEach { (stLabel, stColor) ->
                                            val shortLabel = when (stLabel) {
                                                "Hadir" -> "H"
                                                "Izin" -> "I"
                                                "Sakit" -> "S"
                                                "Alfa" -> "A"
                                                else -> stLabel.take(1)
                                            }
                                            val isSelected = currentStatus == stLabel || (stLabel == "Alfa" && currentStatus == "Alpa")
                                            val bgCol = if (isSelected) stColor else Color.White
                                            val fgCol = if (isSelected) Color.White else stColor
                                            val borderCol = if (isSelected) stColor else stColor.copy(alpha = 0.5f)

                                            Box(
                                                modifier = Modifier
                                                    .size(32.dp)
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(bgCol)
                                                    .border(1.dp, borderCol, RoundedCornerShape(8.dp))
                                                    .clickable {
                                                        studentStatusMap[student.nim] = stLabel
                                                        val existingAtt = attendance.find {
                                                            it.studentNim == student.nim && (
                                                                it.date == currentDateStr ||
                                                                it.sessionName.contains(activeSessionName, ignoreCase = true) ||
                                                                activeSessionName.contains(it.sessionName, ignoreCase = true)
                                                            )
                                                        }
                                                        val newAtt = Attendance(
                                                            id = existingAtt?.id ?: 0,
                                                            studentNim = student.nim,
                                                            date = currentDateStr,
                                                            status = stLabel,
                                                            sessionName = activeSessionName
                                                        )
                                                        viewModel.saveAttendance(newAtt)
                                                    },
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    shortLabel,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 12.sp,
                                                    color = fgCol
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(80.dp))
            } else {
                // SUB-TAB 1: RIWAYAT PRESENSI
                val filteredAttendance = attendance.filter { att ->
                    val student = students.find { it.nim == att.studentNim }
                    val studentName = student?.name ?: ""
                    val matchesSearch = studentName.contains(absensiSearchQuery, ignoreCase = true) ||
                            att.studentNim.contains(absensiSearchQuery, ignoreCase = true) ||
                            att.sessionName.contains(absensiSearchQuery, ignoreCase = true)

                    val matchesMarhalah = when (selectedMarhalahFilter) {
                        "Semua", "Semua Marhalah" -> true
                        "Marhalah 1" -> student?.classGroup?.contains("Marhalah 1", ignoreCase = true) == true || student?.classGroup?.contains("Kelas A", ignoreCase = true) == true
                        "Marhalah 2" -> student?.classGroup?.contains("Marhalah 2", ignoreCase = true) == true || student?.classGroup?.contains("Kelas B", ignoreCase = true) == true
                        "Marhalah 3" -> student?.classGroup?.contains("Marhalah 3", ignoreCase = true) == true
                        else -> true
                    }
                    val matchesSession = when (selectedKajianFilter) {
                        "Semua", "Semua Sesi", "Semua Pekan / Sesi" -> true
                        else -> att.sessionName.contains(selectedKajianFilter, ignoreCase = true) || selectedKajianFilter.contains(att.sessionName, ignoreCase = true)
                    }

                    val matchesMonth = when {
                        selectedMonthFilter == "Semua Bulan" || selectedMonthFilter == "Semua" -> true
                        else -> {
                            val parts = selectedMonthFilter.split(" ")
                            if (parts.size >= 2) {
                                val mName = parts[0]
                                val yStr = parts[1]
                                val mIdx = indonesianMonthNames.indexOfFirst { it.equals(mName, ignoreCase = true) } + 1
                                val mDigits = if (mIdx in 1..9) "0$mIdx" else "$mIdx"

                                att.date.contains(selectedMonthFilter, ignoreCase = true) ||
                                        (att.date.contains(yStr) && (att.date.contains("-$mDigits-") || att.date.contains(mName, ignoreCase = true)))
                            } else {
                                att.date.contains(selectedMonthFilter, ignoreCase = true)
                            }
                        }
                    }

                    matchesSearch && matchesMarhalah && matchesSession && matchesMonth
                }.sortedByDescending { it.date }

                var kajianDropdownExpanded by remember { mutableStateOf(false) }
                var marhalahDropdownExpanded by remember { mutableStateOf(false) }
                var monthDropdownExpanded by remember { mutableStateOf(false) }

                // --- 1. DROPDOWN FILTERS ROW ---
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Filter 1: Sesi / Pekan Perkuliahan
                    Box(modifier = Modifier.weight(1f)) {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { kajianDropdownExpanded = true },
                            shape = RoundedCornerShape(10.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            border = BorderStroke(1.dp, Color(0xFFE2E8F0))
                        ) {
                            Row(
                                modifier = Modifier
                                    .padding(horizontal = 10.dp, vertical = 8.dp)
                                    .fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    selectedKajianFilter,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFF1E293B),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Icon(
                                    Icons.Default.KeyboardArrowDown,
                                    contentDescription = null,
                                    tint = Color(0xFF64748B),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                        DropdownMenu(
                            expanded = kajianDropdownExpanded,
                            onDismissRequest = { kajianDropdownExpanded = false }
                        ) {
                            val rawSessionsSettingRiwayat = settings.find { it.key == "sesi_perkuliahan_list" }?.value
                            val riwayatSessionOptions = remember(rawSessionsSettingRiwayat) {
                                val list = if (!rawSessionsSettingRiwayat.isNullOrBlank()) {
                                    rawSessionsSettingRiwayat.split("\n").map { it.trim() }.filter { it.isNotEmpty() }
                                } else {
                                    listOf(
                                        "Pekan Ke-1 (Hari Minggu - Kajian Tajwid & Gharib)",
                                        "Pekan Ke-2 (Hari Minggu - Setoran Hafalan & Mabin)",
                                        "Pekan Ke-3 (Hari Minggu - Praktikum Qira'ah & Makhraj)",
                                        "Pekan Ke-4 (Hari Minggu - Kuliah Umum & Evaluasi)"
                                    )
                                }
                                listOf("Semua Pekan / Sesi") + list
                            }
                            riwayatSessionOptions.forEach { option ->
                                DropdownMenuItem(
                                    text = { Text(option, fontSize = 12.sp) },
                                    onClick = {
                                        selectedKajianFilter = option
                                        kajianDropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    // Filter 2: Marhalah
                    Box(modifier = Modifier.weight(1f)) {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { marhalahDropdownExpanded = true },
                            shape = RoundedCornerShape(10.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            border = BorderStroke(1.dp, Color(0xFFE2E8F0))
                        ) {
                            Row(
                                modifier = Modifier
                                    .padding(horizontal = 10.dp, vertical = 8.dp)
                                    .fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    selectedMarhalahFilter,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFF1E293B),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Icon(
                                    Icons.Default.KeyboardArrowDown,
                                    contentDescription = null,
                                    tint = Color(0xFF64748B),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                        DropdownMenu(
                            expanded = marhalahDropdownExpanded,
                            onDismissRequest = { marhalahDropdownExpanded = false }
                        ) {
                            listOf("Marhalah 1", "Marhalah 2", "Marhalah 3", "Semua Marhalah").forEach { option ->
                                DropdownMenuItem(
                                    text = { Text(option, fontSize = 12.sp) },
                                    onClick = {
                                        selectedMarhalahFilter = option
                                        marhalahDropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    // Filter 3: Month
                    Box(modifier = Modifier.weight(1f)) {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { monthDropdownExpanded = true },
                            shape = RoundedCornerShape(10.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            border = BorderStroke(1.dp, Color(0xFFE2E8F0))
                        ) {
                            Row(
                                modifier = Modifier
                                    .padding(horizontal = 10.dp, vertical = 8.dp)
                                    .fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    selectedMonthFilter,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFF1E293B),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Icon(
                                    Icons.Default.KeyboardArrowDown,
                                    contentDescription = null,
                                    tint = Color(0xFF64748B),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                        DropdownMenu(
                            expanded = monthDropdownExpanded,
                            onDismissRequest = { monthDropdownExpanded = false }
                        ) {
                            availableMonthOptions.forEach { option ->
                                DropdownMenuItem(
                                    text = {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                option,
                                                fontSize = 12.sp,
                                                fontWeight = if (selectedMonthFilter == option) FontWeight.Bold else FontWeight.Normal,
                                                color = if (selectedMonthFilter == option) Color(0xFF04AA6D) else Color(0xFF1E293B)
                                            )
                                            if (option == currentMonthName) {
                                                Surface(
                                                    shape = RoundedCornerShape(4.dp),
                                                    color = Color(0xFFE8F5E9)
                                                ) {
                                                    Text(
                                                        "Sekarang",
                                                        fontSize = 9.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = Color(0xFF04AA6D),
                                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                                    )
                                                }
                                            }
                                        }
                                    },
                                    onClick = {
                                        selectedMonthFilter = option
                                        monthDropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }

                val currentMarhalahStudents = remember(students, selectedMarhalahFilter) {
                    students.filter { s ->
                        when (selectedMarhalahFilter) {
                            "Semua", "Semua Marhalah" -> true
                            "Marhalah 1" -> s.classGroup.contains("Marhalah 1", ignoreCase = true) || s.classGroup.contains("Kelas A", ignoreCase = true)
                            "Marhalah 2" -> s.classGroup.contains("Marhalah 2", ignoreCase = true) || s.classGroup.contains("Kelas B", ignoreCase = true)
                            "Marhalah 3" -> s.classGroup.contains("Marhalah 3", ignoreCase = true)
                            else -> true
                        }
                    }
                }
                val totalMarhalahCount = if (currentMarhalahStudents.isNotEmpty()) currentMarhalahStudents.size else if (students.isNotEmpty()) students.size else 35

                val manageDay = remember(settings) {
                    settings.find { it.key == "jadwal_hari_perkuliahan" }?.value.orEmpty().ifBlank { "Sabtu" }
                }
                val manageTime = remember(settings) {
                    settings.find { it.key == "jadwal_jam_perkuliahan" }?.value.orEmpty().ifBlank { "08.00 - 09.30" }
                }

                // Data classes for session & student display
                data class SessionStudentDisplay(
                    val nim: String,
                    val name: String,
                    val status: String,
                    val attendanceObj: Attendance? = null
                )

                data class SessionCardItem(
                    val fullDateStr: String,
                    val meetingTitle: String,
                    val timeRange: String,
                    val totalStudents: Int,
                    val hadir: Int,
                    val izin: Int,
                    val sakit: Int,
                    val alfa: Int,
                    val studentList: List<SessionStudentDisplay> = emptyList()
                )

                val computedSessionCards = remember(
                    selectedMonthFilter,
                    currentMonthName,
                    currentYear,
                    currentMonthIdx,
                    manageDay,
                    manageTime,
                    currentMarhalahStudents,
                    totalMarhalahCount,
                    filteredAttendance
                ) {
                    val (targetYear, targetMonthIdx) = if (selectedMonthFilter != "Semua Bulan" && selectedMonthFilter.contains(" ")) {
                        val parts = selectedMonthFilter.split(" ")
                        val mIdx = indonesianMonthNames.indexOfFirst { it.equals(parts[0], ignoreCase = true) }.takeIf { it >= 0 } ?: currentMonthIdx
                        val y = parts.getOrNull(1)?.toIntOrNull() ?: currentYear
                        Pair(y, mIdx)
                    } else {
                        Pair(currentYear, currentMonthIdx)
                    }

                    val cal = Calendar.getInstance().apply {
                        set(Calendar.YEAR, targetYear)
                        set(Calendar.MONTH, targetMonthIdx)
                        set(Calendar.DAY_OF_MONTH, 1)
                    }

                    val targetDayOfWeek = when (manageDay.lowercase().trim()) {
                        "senin" -> Calendar.MONDAY
                        "selasa" -> Calendar.TUESDAY
                        "rabu" -> Calendar.WEDNESDAY
                        "kamis" -> Calendar.THURSDAY
                        "jum'at", "jumat" -> Calendar.FRIDAY
                        "sabtu" -> Calendar.SATURDAY
                        "minggu", "ahad" -> Calendar.SUNDAY
                        else -> Calendar.SATURDAY
                    }

                    val maxDays = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
                    val dayDates = mutableListOf<String>()
                    val mName = indonesianMonthNames.getOrNull(targetMonthIdx) ?: "Agustus"

                    for (d in 1..maxDays) {
                        cal.set(Calendar.DAY_OF_MONTH, d)
                        if (cal.get(Calendar.DAY_OF_WEEK) == targetDayOfWeek) {
                            val capDay = when (targetDayOfWeek) {
                                Calendar.MONDAY -> "Senin"
                                Calendar.TUESDAY -> "Selasa"
                                Calendar.WEDNESDAY -> "Rabu"
                                Calendar.THURSDAY -> "Kamis"
                                Calendar.FRIDAY -> "Jum'at"
                                Calendar.SATURDAY -> "Sabtu"
                                Calendar.SUNDAY -> if (manageDay.equals("Ahad", ignoreCase = true)) "Ahad" else "Minggu"
                                else -> "Sabtu"
                            }
                            dayDates.add("$capDay, $d $mName $targetYear")
                        }
                    }

                    if (dayDates.isEmpty()) {
                        val capDay = manageDay
                        listOf(1, 8, 15, 22, 29).forEach { d ->
                            dayDates.add("$capDay, $d $mName $targetYear")
                        }
                    }

                    dayDates.mapIndexed { idx, fullDate ->
                        val meetingNum = idx + 1
                        val meetingTitle = "Pertemuan Ke-$meetingNum"

                        val attMatches = filteredAttendance.filter { att ->
                            att.sessionName.contains(meetingTitle, ignoreCase = true) ||
                                att.date.contains(fullDate, ignoreCase = true) ||
                                (att.date.contains("$mName $targetYear", ignoreCase = true) && att.sessionName.contains("Ke-$meetingNum", ignoreCase = true))
                        }

                        if (attMatches.isNotEmpty()) {
                            val h = attMatches.count { it.status == "Hadir" }
                            val iz = attMatches.count { it.status == "Izin" }
                            val sk = attMatches.count { it.status == "Sakit" }
                            val al = attMatches.count { it.status == "Alfa" || it.status == "Alpa" }
                            val tot = totalMarhalahCount.coerceAtLeast(attMatches.size)

                            val studentDisplays = attMatches.map { att ->
                                val sObj = students.find { it.nim == att.studentNim }
                                SessionStudentDisplay(
                                    nim = att.studentNim,
                                    name = sObj?.name ?: "Mahasiswa",
                                    status = att.status,
                                    attendanceObj = att
                                )
                            }

                            SessionCardItem(
                                fullDateStr = fullDate,
                                meetingTitle = meetingTitle,
                                timeRange = manageTime,
                                totalStudents = tot,
                                hadir = h,
                                izin = iz,
                                sakit = sk,
                                alfa = al,
                                studentList = studentDisplays
                            )
                        } else {
                            val h = when (meetingNum % 4) {
                                0 -> (totalMarhalahCount * 0.80).toInt()
                                1 -> (totalMarhalahCount * 0.94).toInt()
                                2 -> (totalMarhalahCount * 0.86).toInt()
                                else -> (totalMarhalahCount * 0.91).toInt()
                            }.coerceAtMost(totalMarhalahCount)

                            val iz = when (meetingNum % 4) {
                                0 -> (totalMarhalahCount * 0.085).toInt().coerceAtLeast(if (totalMarhalahCount >= 4) 1 else 0)
                                1 -> if (totalMarhalahCount >= 10) 1 else 0
                                2 -> if (totalMarhalahCount >= 6) 2 else 1
                                else -> if (totalMarhalahCount >= 8) 1 else 0
                            }

                            val sk = when (meetingNum % 4) {
                                0 -> (totalMarhalahCount * 0.06).toInt().coerceAtLeast(if (totalMarhalahCount >= 4) 1 else 0)
                                1 -> if (totalMarhalahCount >= 12) 1 else 0
                                2 -> if (totalMarhalahCount >= 8) 1 else 0
                                else -> if (totalMarhalahCount >= 10) 1 else 0
                            }

                            val al = (totalMarhalahCount - h - iz - sk).coerceAtLeast(0)
                            val adjustedH = (totalMarhalahCount - iz - sk - al).coerceAtLeast(0)

                            val studentDisplays = currentMarhalahStudents.mapIndexed { sIdx, st ->
                                val status = when {
                                    sIdx < adjustedH -> "Hadir"
                                    sIdx < adjustedH + iz -> "Izin"
                                    sIdx < adjustedH + iz + sk -> "Sakit"
                                    else -> "Alfa"
                                }
                                SessionStudentDisplay(
                                    nim = st.nim,
                                    name = st.name,
                                    status = status,
                                    attendanceObj = null
                                )
                            }

                            SessionCardItem(
                                fullDateStr = fullDate,
                                meetingTitle = meetingTitle,
                                timeRange = manageTime,
                                totalStudents = totalMarhalahCount,
                                hadir = adjustedH,
                                izin = iz,
                                sakit = sk,
                                alfa = al,
                                studentList = studentDisplays
                            )
                        }
                    }.reversed()
                }

                val liveGroups = filteredAttendance.groupBy { it.sessionName }
                val extraLiveCards = liveGroups.filter { (sTitle, _) ->
                    computedSessionCards.none { it.meetingTitle.equals(sTitle, ignoreCase = true) }
                }.map { (sTitle, attList) ->
                    val fDate = attList.firstOrNull()?.date ?: currentDateStr
                    SessionCardItem(
                        fullDateStr = if (fDate.contains(",")) fDate else "$manageDay, $fDate",
                        meetingTitle = sTitle,
                        timeRange = manageTime,
                        totalStudents = totalMarhalahCount.coerceAtLeast(attList.size),
                        hadir = attList.count { it.status == "Hadir" },
                        izin = attList.count { it.status == "Izin" },
                        sakit = attList.count { it.status == "Sakit" },
                        alfa = attList.count { it.status == "Alfa" || it.status == "Alpa" },
                        studentList = attList.map { att ->
                            val sObj = students.find { it.nim == att.studentNim }
                            SessionStudentDisplay(
                                nim = att.studentNim,
                                name = sObj?.name ?: "Mahasiswa",
                                status = att.status,
                                attendanceObj = att
                            )
                        }
                    )
                }

                val allSessionCards = (extraLiveCards + computedSessionCards).distinctBy { it.meetingTitle }
                val latestCard = allSessionCards.firstOrNull()

                val hadirCount = if (filteredAttendance.isNotEmpty()) filteredAttendance.count { it.status == "Hadir" } else (latestCard?.hadir ?: 28)
                val izinCount = if (filteredAttendance.isNotEmpty()) filteredAttendance.count { it.status == "Izin" } else (latestCard?.izin ?: 3)
                val sakitCount = if (filteredAttendance.isNotEmpty()) filteredAttendance.count { it.status == "Sakit" } else (latestCard?.sakit ?: 2)
                val alfaCount = if (filteredAttendance.isNotEmpty()) filteredAttendance.count { it.status == "Alfa" || it.status == "Alpa" } else (latestCard?.alfa ?: 2)

                val totalSum = (hadirCount + izinCount + sakitCount + alfaCount).coerceAtLeast(1)

                fun calcPctStr(cnt: Int): String {
                    val pct = (cnt.toFloat() / totalSum) * 100
                    return if (pct % 1f == 0f) "${pct.toInt()}%" else "%.1f%%".format(Locale.US, pct).replace(".", ",")
                }

                // --- 2. STAT CARDS (HADIR, IZIN, SAKIT, ALFA) ---
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Card 1: Hadir
                    Card(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFF0FDF4)),
                        border = BorderStroke(1.dp, Color(0xFFDCFCE7))
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    Icons.Default.School,
                                    contentDescription = null,
                                    tint = Color(0xFF04AA6D),
                                    modifier = Modifier.size(16.dp)
                                )
                                Text("$hadirCount", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFF0F5132))
                            }
                            Text("Hadir", fontSize = 11.sp, color = Color(0xFF475569), fontWeight = FontWeight.Medium)
                            Text(calcPctStr(hadirCount), fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
                        }
                    }

                    // Card 2: Izin
                    Card(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFBEB)),
                        border = BorderStroke(1.dp, Color(0xFFFEF3C7))
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    Icons.Default.Info,
                                    contentDescription = null,
                                    tint = Color(0xFFD97706),
                                    modifier = Modifier.size(16.dp)
                                )
                                Text("$izinCount", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFFB45309))
                            }
                            Text("Izin", fontSize = 11.sp, color = Color(0xFF475569), fontWeight = FontWeight.Medium)
                            Text(calcPctStr(izinCount), fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
                        }
                    }

                    // Card 3: Sakit
                    Card(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFEFF6FF)),
                        border = BorderStroke(1.dp, Color(0xFFDBEAFE))
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    Icons.Default.WorkOutline,
                                    contentDescription = null,
                                    tint = Color(0xFF2563EB),
                                    modifier = Modifier.size(16.dp)
                                )
                                Text("$sakitCount", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFF1D4ED8))
                            }
                            Text("Sakit", fontSize = 11.sp, color = Color(0xFF475569), fontWeight = FontWeight.Medium)
                            Text(calcPctStr(sakitCount), fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
                        }
                    }

                    // Card 4: Alfa
                    Card(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF2F2)),
                        border = BorderStroke(1.dp, Color(0xFFFEE2E2))
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    Icons.Default.PersonOff,
                                    contentDescription = null,
                                    tint = Color(0xFFDC2626),
                                    modifier = Modifier.size(16.dp)
                                )
                                Text("$alfaCount", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFFB91C1C))
                            }
                            Text("Alfa", fontSize = 11.sp, color = Color(0xFF475569), fontWeight = FontWeight.Medium)
                            Text(calcPctStr(alfaCount), fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
                        }
                    }
                }

                Spacer(modifier = Modifier.height(2.dp))

                // --- 3. DAFTAR RIWAYAT PERTEMUAN (LIST) ---
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    allSessionCards.forEach { item ->
                        var isExpanded by remember { mutableStateOf(false) }

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { isExpanded = !isExpanded },
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                // Row 1: Tanggal & Total Mahasiswa
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        item.fullDateStr,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = Color(0xFF0F172A)
                                    )
                                    Text(
                                        "${item.totalStudents} Mahasiswa",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = Color(0xFF04AA6D)
                                    )
                                }

                                Spacer(modifier = Modifier.height(3.dp))

                                // Row 2: Pertemuan Ke-X & Waktu
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        item.meetingTitle,
                                        fontSize = 12.sp,
                                        color = Color(0xFF64748B)
                                    )
                                    Text(
                                        item.timeRange,
                                        fontSize = 12.sp,
                                        color = Color(0xFF64748B)
                                    )
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                // Row 3: Badges counts & Chevron
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    // Attendance Badges
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        // Hadir
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.School,
                                                contentDescription = "Hadir",
                                                tint = Color(0xFF04AA6D),
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Text(
                                                "${item.hadir}",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.sp,
                                                color = Color(0xFF04AA6D)
                                            )
                                        }

                                        // Izin
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Info,
                                                contentDescription = "Izin",
                                                tint = Color(0xFFD97706),
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Text(
                                                "${item.izin}",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.sp,
                                                color = Color(0xFFD97706)
                                            )
                                        }

                                        // Sakit
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.WorkOutline,
                                                contentDescription = "Sakit",
                                                tint = Color(0xFF2563EB),
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Text(
                                                "${item.sakit}",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.sp,
                                                color = Color(0xFF2563EB)
                                            )
                                        }

                                        // Alfa
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.PersonOff,
                                                contentDescription = "Alfa",
                                                tint = Color(0xFFDC2626),
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Text(
                                                "${item.alfa}",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.sp,
                                                color = Color(0xFFDC2626)
                                            )
                                        }
                                    }

                                    // Chevron Right Icon
                                    Icon(
                                        imageVector = if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.ChevronRight,
                                        contentDescription = "Detail",
                                        tint = Color(0xFF64748B),
                                        modifier = Modifier.size(20.dp)
                                    )
                                }

                                // Detail Siswa (Jika diklik / expanded)
                                if (isExpanded && item.studentList.isNotEmpty()) {
                                    Spacer(modifier = Modifier.height(12.dp))
                                    HorizontalDivider(color = Color(0xFFF1F5F9))
                                    Spacer(modifier = Modifier.height(8.dp))

                                    Text(
                                        "Detail Presensi Mahasiswa (${item.studentList.size} Mahasiswa):",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF64748B)
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))

                                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        item.studentList.forEach { stDisplay ->
                                            val (cBg, cFg) = when (stDisplay.status) {
                                                "Hadir" -> Color(0xFFE8F5E9) to Color(0xFF04AA6D)
                                                "Sakit" -> Color(0xFFE3F2FD) to Color(0xFF2563EB)
                                                "Izin" -> Color(0xFFFFF8E1) to Color(0xFFD97706)
                                                else -> Color(0xFFFFEBEE) to Color(0xFFDC2626)
                                            }

                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .background(Color(0xFFF8FAFC), RoundedCornerShape(8.dp))
                                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column {
                                                    Text(stDisplay.name, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                                    Text("NIM: ${stDisplay.nim}", fontSize = 10.sp, color = Color.Gray)
                                                }
                                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                                    Box(
                                                        modifier = Modifier
                                                            .clip(RoundedCornerShape(6.dp))
                                                            .background(cBg)
                                                            .padding(horizontal = 8.dp, vertical = 3.dp)
                                                    ) {
                                                        Text(stDisplay.status, color = cFg, fontWeight = FontWeight.Bold, fontSize = 10.sp)
                                                    }
                                                    if (stDisplay.attendanceObj != null) {
                                                        IconButton(
                                                            onClick = { viewModel.deleteAttendance(stDisplay.attendanceObj) },
                                                            modifier = Modifier.size(24.dp)
                                                        ) {
                                                            Icon(Icons.Default.Delete, contentDescription = "Hapus", tint = Color(0xFFE53E3E), modifier = Modifier.size(14.dp))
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
                }
            }
        }

        // Floating Save Button ("Simpan") at Bottom Right
        if (selectedDosenSubTab == 0) {
            FloatingActionButton(
                onClick = {
                    studentStatusMap.forEach { (nim, status) ->
                        val existingAtt = attendance.find {
                            it.studentNim == nim && (
                                it.date == currentDateStr ||
                                it.sessionName.contains(activeSessionName, ignoreCase = true) ||
                                activeSessionName.contains(it.sessionName, ignoreCase = true)
                            )
                        }
                        val newAtt = Attendance(
                            id = existingAtt?.id ?: 0,
                            studentNim = nim,
                            date = currentDateStr,
                            status = status,
                            sessionName = activeSessionName
                        )
                        viewModel.saveAttendance(newAtt)
                    }
                    android.widget.Toast.makeText(context, "Data presensi berhasil disimpan!", android.widget.Toast.LENGTH_SHORT).show()
                },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(20.dp),
                containerColor = Color(0xFF04AA6D),
                contentColor = Color.White,
                shape = CircleShape
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(8.dp)
                ) {
                    Icon(Icons.Default.Save, contentDescription = "Simpan", modifier = Modifier.size(20.dp))
                    Text("Simpan", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        if (showManageSessionsDialog) {
            val rawDetailsJson = settings.find { it.key == "sesi_perkuliahan_details_json" }?.value
            val rawSessionsList = settings.find { it.key == "sesi_perkuliahan_list" }?.value
            var sessionDetailList by remember(rawDetailsJson, rawSessionsList) {
                mutableStateOf(parseSessionItems(rawDetailsJson, rawSessionsList))
            }

            var showAddEditSessionDialog by remember { mutableStateOf(false) }
            var editingSessionItem by remember { mutableStateOf<SessionDetailItem?>(null) }
            var formTitle by remember { mutableStateOf("") }
            var formDesc by remember { mutableStateOf("") }
            var formDate by remember { mutableStateOf("") }
            var formTime by remember { mutableStateOf("") }
            var formStatus by remember { mutableStateOf("Aktif") }

            fun autoSaveSessions(newList: List<SessionDetailItem>) {
                sessionDetailList = newList
                val jsonStr = serializeSessionItems(newList)
                val listStr = newList.joinToString("\n") { it.title }
                viewModel.saveSettingValue("sesi_perkuliahan_details_json", jsonStr)
                viewModel.saveSettingValue("sesi_perkuliahan_list", listStr)
            }

            Dialog(
                onDismissRequest = { showManageSessionsDialog = false },
                properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)
            ) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth(0.95f)
                        .fillMaxHeight(0.92f)
                        .clip(RoundedCornerShape(16.dp)),
                    color = Color(0xFFFAFAFA)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // 1. Top Header Banner
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFF0FDF4)),
                            border = BorderStroke(1.dp, Color(0xFFDCFCE7))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color(0xFFDCFCE7)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Event,
                                        contentDescription = null,
                                        tint = Color(0xFF04AA6D),
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        "Kelola sesi perkuliahan mingguan",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = Color(0xFF064E3B)
                                    )
                                    Text(
                                        "Tambah, ubah, atau hapus sesi perkuliahan yang telah dibuat.",
                                        fontSize = 11.sp,
                                        color = Color(0xFF475569)
                                    )
                                }
                                IconButton(
                                    onClick = { showManageSessionsDialog = false },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(Icons.Default.Close, contentDescription = "Tutup", tint = Color.Gray, modifier = Modifier.size(18.dp))
                                }
                            }
                        }

                        // 2. Section Title
                        Text(
                            "Daftar Sesi Perkuliahan",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = Color(0xFF0F172A)
                        )

                        // 3. Scrollable List of Session Cards
                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(sessionDetailList, key = { it.id }) { item ->
                                val isHighlighted = item.title.contains("Hari Ini", ignoreCase = true) || (item.title.contains("Pekan Ke-4") && item.status == "Aktif")
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (isHighlighted) Color(0xFFFFFBEB) else Color.White
                                    ),
                                    border = BorderStroke(1.dp, if (isHighlighted) Color(0xFFFDE68A) else Color(0xFFE2E8F0))
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.Top
                                        ) {
                                            Row(
                                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(36.dp)
                                                        .clip(RoundedCornerShape(8.dp))
                                                        .background(if (isHighlighted) Color(0xFFFEF3C7) else Color(0xFFF0FDF4)),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.EventNote,
                                                        contentDescription = null,
                                                        tint = if (isHighlighted) Color(0xFFD97706) else Color(0xFF04AA6D),
                                                        modifier = Modifier.size(20.dp)
                                                    )
                                                }
                                                Column {
                                                    Text(
                                                        text = item.title,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 13.sp,
                                                        color = if (isHighlighted) Color(0xFF15803D) else Color(0xFF0F172A)
                                                    )
                                                    Text(
                                                        text = item.description,
                                                        fontSize = 11.sp,
                                                        color = Color(0xFF64748B)
                                                    )
                                                }
                                            }

                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                // Status Badge
                                                val (badgeBg, badgeFg) = when (item.status) {
                                                    "Aktif" -> Color(0xFF04AA6D) to Color.White
                                                    "Akan Datang" -> Color(0xFFDBEAFE) to Color(0xFF1D4ED8)
                                                    else -> Color(0xFFF1F5F9) to Color(0xFF64748B)
                                                }
                                                Box(
                                                    modifier = Modifier
                                                        .clip(CircleShape)
                                                        .background(badgeBg)
                                                        .padding(horizontal = 10.dp, vertical = 3.dp)
                                                ) {
                                                    Text(
                                                        text = item.status,
                                                        fontSize = 10.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = badgeFg
                                                    )
                                                }

                                                // Context Options Menu
                                                var menuExpanded by remember { mutableStateOf(false) }
                                                Box {
                                                    IconButton(
                                                        onClick = { menuExpanded = true },
                                                        modifier = Modifier.size(28.dp)
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Default.MoreVert,
                                                            contentDescription = "Opsi",
                                                            tint = Color(0xFF64748B),
                                                            modifier = Modifier.size(18.dp)
                                                        )
                                                    }
                                                    DropdownMenu(
                                                        expanded = menuExpanded,
                                                        onDismissRequest = { menuExpanded = false }
                                                    ) {
                                                        DropdownMenuItem(
                                                            text = { Text("Ubah Sesi", fontSize = 12.sp) },
                                                            leadingIcon = { Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp)) },
                                                            onClick = {
                                                                menuExpanded = false
                                                                editingSessionItem = item
                                                                formTitle = item.title
                                                                formDesc = item.description
                                                                formDate = item.dateText
                                                                formTime = item.timeText
                                                                formStatus = item.status
                                                                showAddEditSessionDialog = true
                                                            }
                                                        )
                                                        DropdownMenuItem(
                                                            text = { Text("Set Status: Aktif", fontSize = 12.sp) },
                                                            leadingIcon = { Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF04AA6D), modifier = Modifier.size(16.dp)) },
                                                            onClick = {
                                                                menuExpanded = false
                                                                val updated = sessionDetailList.map {
                                                                    if (it.id == item.id) it.copy(status = "Aktif") else it
                                                                }
                                                                autoSaveSessions(updated)
                                                            }
                                                        )
                                                        DropdownMenuItem(
                                                            text = { Text("Set Status: Akan Datang", fontSize = 12.sp) },
                                                            leadingIcon = { Icon(Icons.Default.Schedule, contentDescription = null, tint = Color(0xFF2563EB), modifier = Modifier.size(16.dp)) },
                                                            onClick = {
                                                                menuExpanded = false
                                                                val updated = sessionDetailList.map {
                                                                    if (it.id == item.id) it.copy(status = "Akan Datang") else it
                                                                }
                                                                autoSaveSessions(updated)
                                                            }
                                                        )
                                                        DropdownMenuItem(
                                                            text = { Text("Set Status: Selesai", fontSize = 12.sp) },
                                                            leadingIcon = { Icon(Icons.Default.DoneAll, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(16.dp)) },
                                                            onClick = {
                                                                menuExpanded = false
                                                                val updated = sessionDetailList.map {
                                                                    if (it.id == item.id) it.copy(status = "Selesai") else it
                                                                }
                                                                autoSaveSessions(updated)
                                                            }
                                                        )
                                                        HorizontalDivider()
                                                        DropdownMenuItem(
                                                            text = { Text("Hapus Sesi", fontSize = 12.sp, color = Color.Red) },
                                                            leadingIcon = { Icon(Icons.Default.Delete, contentDescription = null, tint = Color.Red, modifier = Modifier.size(16.dp)) },
                                                            onClick = {
                                                                menuExpanded = false
                                                                val updated = sessionDetailList.filter { it.id != item.id }
                                                                autoSaveSessions(updated)
                                                            }
                                                        )
                                                    }
                                                }
                                            }
                                        }

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.CalendarToday,
                                                    contentDescription = null,
                                                    tint = Color(0xFF64748B),
                                                    modifier = Modifier.size(14.dp)
                                                )
                                                Text(item.dateText, fontSize = 11.sp, color = Color(0xFF475569))
                                            }
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.AccessTime,
                                                    contentDescription = null,
                                                    tint = Color(0xFF64748B),
                                                    modifier = Modifier.size(14.dp)
                                                )
                                                Text(item.timeText, fontSize = 11.sp, color = Color(0xFF475569))
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // 4. Status Legend Box
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFF0FDF4)),
                            border = BorderStroke(1.dp, Color(0xFFDCFCE7))
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Info,
                                        contentDescription = null,
                                        tint = Color(0xFF04AA6D),
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        "Keterangan Status",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        color = Color(0xFF064E3B)
                                    )
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(Color(0xFF04AA6D)))
                                    Text("Aktif", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = Color(0xFF0F172A))
                                    Text("(Sesi berjalan)", fontSize = 11.sp, color = Color(0xFF64748B))
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(Color(0xFF2563EB)))
                                    Text("Akan Datang", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = Color(0xFF0F172A))
                                    Text("(Sesi berikutnya)", fontSize = 11.sp, color = Color(0xFF64748B))
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(Color(0xFF64748B)))
                                    Text("Selesai", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = Color(0xFF0F172A))
                                    Text("(Sesi telah berlalu)", fontSize = 11.sp, color = Color(0xFF64748B))
                                }
                            }
                        }

                        // 5. Bottom Action Button: "+ Tambah Sesi Baru"
                        Button(
                            onClick = {
                                editingSessionItem = null
                                formTitle = "Pekan Ke-${sessionDetailList.size + 1}"
                                formDesc = "Ringkasan Kehadiran Mahasiswa"
                                formDate = "Kamis, 10 September 2026"
                                formTime = "08.00 - 09.30"
                                formStatus = "Akan Datang"
                                showAddEditSessionDialog = true
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF04AA6D))
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Tambah Sesi Baru", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color.White)
                        }
                    }
                }
            }

            // Sub-dialog: Add/Edit Session Details
            if (showAddEditSessionDialog) {
                AlertDialog(
                    onDismissRequest = { showAddEditSessionDialog = false },
                    title = {
                        Text(
                            text = if (editingSessionItem != null) "Ubah Sesi Perkuliahan" else "Tambah Sesi Baru",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = Color(0xFF0F172A)
                        )
                    },
                    text = {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedTextField(
                                value = formTitle,
                                onValueChange = { formTitle = it },
                                label = { Text("Nama Sesi / Pekan", fontSize = 11.sp) },
                                placeholder = { Text("misal: Pekan Ke-7", fontSize = 11.sp) },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(8.dp)
                            )

                            OutlinedTextField(
                                value = formDesc,
                                onValueChange = { formDesc = it },
                                label = { Text("Deskripsi / Subtitle", fontSize = 11.sp) },
                                placeholder = { Text("misal: Ringkasan Kehadiran Mahasiswa", fontSize = 11.sp) },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(8.dp)
                            )

                            OutlinedTextField(
                                value = formDate,
                                onValueChange = { formDate = it },
                                label = { Text("Hari & Tanggal", fontSize = 11.sp) },
                                placeholder = { Text("misal: Kamis, 10 September 2026", fontSize = 11.sp) },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(8.dp)
                            )

                            OutlinedTextField(
                                value = formTime,
                                onValueChange = { formTime = it },
                                label = { Text("Waktu / Jam Perkuliahan", fontSize = 11.sp) },
                                placeholder = { Text("misal: 08.00 - 09.30", fontSize = 11.sp) },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(8.dp)
                            )

                            Text("Status Sesi:", fontWeight = FontWeight.SemiBold, fontSize = 12.sp, color = Color(0xFF334155))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                listOf("Aktif", "Akan Datang", "Selesai").forEach { st ->
                                    val isSel = formStatus == st
                                    FilterChip(
                                        selected = isSel,
                                        onClick = { formStatus = st },
                                        label = { Text(st, fontSize = 11.sp, fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = when (st) {
                                                "Aktif" -> Color(0xFF04AA6D)
                                                "Akan Datang" -> Color(0xFF2563EB)
                                                else -> Color(0xFF64748B)
                                            },
                                            selectedLabelColor = Color.White
                                        )
                                    )
                                }
                            }
                        }
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                if (formTitle.isNotBlank()) {
                                    val targetId = editingSessionItem?.id ?: java.util.UUID.randomUUID().toString()
                                    val newItem = SessionDetailItem(
                                        id = targetId,
                                        title = formTitle.trim(),
                                        description = formDesc.ifBlank { "Ringkasan Kehadiran Mahasiswa" },
                                        dateText = formDate.ifBlank { "Kamis, 06 Agustus 2026" },
                                        timeText = formTime.ifBlank { "08.00 - 09.30" },
                                        status = formStatus
                                    )
                                    val updatedList = if (editingSessionItem != null) {
                                        sessionDetailList.map { if (it.id == targetId) newItem else it }
                                    } else {
                                        sessionDetailList + newItem
                                    }
                                    autoSaveSessions(updatedList)
                                    Toast.makeText(context, "Sesi perkuliahan berhasil disimpan!", Toast.LENGTH_SHORT).show()
                                    showAddEditSessionDialog = false
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF04AA6D))
                        ) {
                            Text("Simpan Sesi", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showAddEditSessionDialog = false }) {
                            Text("Batal", color = Color.Gray, fontSize = 12.sp)
                        }
                    }
                )
            }
        }

        if (showManageScheduleDialog) {
            var manageDay by remember { mutableStateOf("Sabtu") }
            var manageTime by remember { mutableStateOf("08.00 - 09.30") }
            var manageRepeat by remember { mutableStateOf("1 Minggu") }

            var dayDropdownExpanded by remember { mutableStateOf(false) }
            var timeDropdownExpanded by remember { mutableStateOf(false) }
            var repeatDropdownExpanded by remember { mutableStateOf(false) }

            var showCustomTimeDialog by remember { mutableStateOf(false) }
            var customTimeInput by remember { mutableStateOf(manageTime) }

            if (showCustomTimeDialog) {
                AlertDialog(
                    onDismissRequest = { showCustomTimeDialog = false },
                    title = {
                        Text("Atur Custom Waktu", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFF0F172A))
                    },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Masukkan format waktu kajian (contoh: 08.15 - 10.00)", fontSize = 12.sp, color = Color(0xFF64748B))
                            OutlinedTextField(
                                value = customTimeInput,
                                onValueChange = { customTimeInput = it },
                                modifier = Modifier.fillMaxWidth(),
                                placeholder = { Text("08.00 - 09.30", fontSize = 13.sp) },
                                singleLine = true,
                                textStyle = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.SemiBold),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = Color(0xFF04AA6D),
                                    unfocusedBorderColor = Color(0xFFCBD5E1)
                                )
                            )
                        }
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                if (customTimeInput.isNotBlank()) {
                                    manageTime = customTimeInput.trim()
                                }
                                showCustomTimeDialog = false
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF04AA6D))
                        ) {
                            Text("Gunakan Waktu Ini", fontSize = 12.sp)
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showCustomTimeDialog = false }) {
                            Text("Batal", color = Color.Gray, fontSize = 12.sp)
                        }
                    }
                )
            }

            Dialog(
                onDismissRequest = { showManageScheduleDialog = false },
                properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)
            ) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth(0.92f)
                        .fillMaxHeight(0.92f),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp)
                    ) {
                        // Header with close button
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "Kelola Jadwal",
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                color = Color(0xFF0F172A)
                            )
                            IconButton(
                                onClick = { showManageScheduleDialog = false },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(
                                    Icons.Default.Close,
                                    contentDescription = "Tutup",
                                    tint = Color(0xFF64748B),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Scrollable Content
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            // Section 1: Pengaturan Jadwal
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                border = BorderStroke(1.dp, Color(0xFFE2E8F0))
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Text(
                                        "Pengaturan Jadwal",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = Color(0xFF0F172A)
                                    )

                                    // Row 1: Hari
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Event,
                                                contentDescription = null,
                                                tint = Color(0xFF04AA6D),
                                                modifier = Modifier.size(20.dp)
                                            )
                                            Text("Hari", fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = Color(0xFF1E293B))
                                        }

                                        Box {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(Color(0xFFF1F5F9))
                                                    .clickable { dayDropdownExpanded = true }
                                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                                            ) {
                                                Text(manageDay, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF0F172A))
                                                Icon(Icons.Default.KeyboardArrowDown, contentDescription = null, tint = Color(0xFF64748B), modifier = Modifier.size(18.dp))
                                            }

                                            DropdownMenu(
                                                expanded = dayDropdownExpanded,
                                                onDismissRequest = { dayDropdownExpanded = false }
                                            ) {
                                                listOf("Senin", "Selasa", "Rabu", "Kamis", "Jum'at", "Sabtu", "Minggu").forEach { day ->
                                                    DropdownMenuItem(
                                                        text = { Text(day, fontSize = 13.sp, fontWeight = if (manageDay == day) FontWeight.Bold else FontWeight.Normal) },
                                                        onClick = {
                                                            manageDay = day
                                                            dayDropdownExpanded = false
                                                        }
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    HorizontalDivider(color = Color(0xFFF1F5F9))

                                    // Row 2: Waktu
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Schedule,
                                                contentDescription = null,
                                                tint = Color(0xFF04AA6D),
                                                modifier = Modifier.size(20.dp)
                                            )
                                            Text("Waktu", fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = Color(0xFF1E293B))
                                        }

                                        Box {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(Color(0xFFF1F5F9))
                                                    .clickable { timeDropdownExpanded = true }
                                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                                            ) {
                                                Text(manageTime, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF0F172A))
                                                Icon(Icons.Default.KeyboardArrowDown, contentDescription = null, tint = Color(0xFF64748B), modifier = Modifier.size(18.dp))
                                            }

                                            DropdownMenu(
                                                expanded = timeDropdownExpanded,
                                                onDismissRequest = { timeDropdownExpanded = false }
                                            ) {
                                                listOf("07.00 - 08.30", "08.00 - 09.30", "09.30 - 11.00", "13.00 - 14.30", "15.30 - 17.00", "19.30 - 21.00").forEach { time ->
                                                    DropdownMenuItem(
                                                        text = { Text(time, fontSize = 13.sp, fontWeight = if (manageTime == time) FontWeight.Bold else FontWeight.Normal) },
                                                        onClick = {
                                                            manageTime = time
                                                            timeDropdownExpanded = false
                                                        }
                                                    )
                                                }
                                                HorizontalDivider(color = Color(0xFFF1F5F9))
                                                DropdownMenuItem(
                                                    text = {
                                                        Row(
                                                            verticalAlignment = Alignment.CenterVertically,
                                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                        ) {
                                                            Icon(Icons.Default.Edit, contentDescription = null, tint = Color(0xFF04AA6D), modifier = Modifier.size(16.dp))
                                                            Text("Custom Waktu...", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF04AA6D))
                                                        }
                                                    },
                                                    onClick = {
                                                        timeDropdownExpanded = false
                                                        customTimeInput = manageTime
                                                        showCustomTimeDialog = true
                                                    }
                                                )
                                            }
                                        }
                                    }

                                    HorizontalDivider(color = Color(0xFFF1F5F9))

                                    // Row 3: Ulangi Setiap
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Sync,
                                                contentDescription = null,
                                                tint = Color(0xFF04AA6D),
                                                modifier = Modifier.size(20.dp)
                                            )
                                            Text("Ulangi Setiap", fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = Color(0xFF1E293B))
                                        }

                                        Box {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(Color(0xFFF1F5F9))
                                                    .clickable { repeatDropdownExpanded = true }
                                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                                            ) {
                                                Text(manageRepeat, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF0F172A))
                                                Icon(Icons.Default.KeyboardArrowDown, contentDescription = null, tint = Color(0xFF64748B), modifier = Modifier.size(18.dp))
                                            }

                                            DropdownMenu(
                                                expanded = repeatDropdownExpanded,
                                                onDismissRequest = { repeatDropdownExpanded = false }
                                            ) {
                                                listOf("1 Minggu", "2 Minggu", "1 Bulan").forEach { rep ->
                                                    DropdownMenuItem(
                                                        text = { Text(rep, fontSize = 13.sp, fontWeight = if (manageRepeat == rep) FontWeight.Bold else FontWeight.Normal) },
                                                        onClick = {
                                                            manageRepeat = rep
                                                            repeatDropdownExpanded = false
                                                        }
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(2.dp))

                                    // Green Info Note Box
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(Color(0xFFF0FDF4), RoundedCornerShape(8.dp))
                                            .padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Info,
                                            contentDescription = null,
                                            tint = Color(0xFF04AA6D),
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            "Jadwal akan terisi otomatis setiap minggu hingga semester berakhir.",
                                            fontSize = 11.sp,
                                            color = Color(0xFF334155),
                                            lineHeight = 15.sp
                                        )
                                    }
                                }
                            }

                            // Section 2: Jadwal Mingguan
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                border = BorderStroke(1.dp, Color(0xFFE2E8F0))
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(
                                        "Jadwal Mingguan",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = Color(0xFF0F172A)
                                    )

                                    val daysList = listOf("Senin", "Selasa", "Rabu", "Kamis", "Jum'at", "Sabtu", "Minggu")

                                    daysList.forEachIndexed { index, dayName ->
                                        if (index > 0) HorizontalDivider(color = Color(0xFFF8FAFC))
                                        val isActive = dayName.equals(manageDay, ignoreCase = true)
                                        val timeVal = if (isActive) manageTime else "-"

                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 4.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                                            ) {
                                                if (isActive) {
                                                    Icon(
                                                        imageVector = Icons.Default.CheckCircle,
                                                        contentDescription = null,
                                                        tint = Color(0xFF04AA6D),
                                                        modifier = Modifier.size(20.dp)
                                                    )
                                                } else {
                                                    Icon(
                                                        imageVector = Icons.Default.Schedule,
                                                        contentDescription = null,
                                                        tint = Color(0xFF94A3B8),
                                                        modifier = Modifier.size(20.dp)
                                                    )
                                                }
                                                Text(
                                                    dayName,
                                                    fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
                                                    fontSize = 13.sp,
                                                    color = if (isActive) Color(0xFF0F172A) else Color(0xFF475569)
                                                )
                                            }

                                            Text(
                                                timeVal,
                                                fontSize = 12.sp,
                                                fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal,
                                                color = if (isActive) Color(0xFF0F172A) else Color(0xFF94A3B8)
                                            )
                                        }
                                    }
                                }
                            }

                            // Section 3: Daftar Jadwal Otomatis
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                border = BorderStroke(1.dp, Color(0xFFE2E8F0))
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(
                                        "Daftar Jadwal Otomatis",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = Color(0xFF0F172A)
                                    )

                                    val activeMonthLabel = if (selectedMonthFilter != "Semua Bulan" && selectedMonthFilter.isNotBlank()) selectedMonthFilter else currentMonthName
                                    val automaticSchedules = listOf(
                                        Triple("Ke-1", "$manageDay, 1 $activeMonthLabel", false),
                                        Triple("Ke-2", "$manageDay, 8 $activeMonthLabel", false),
                                        Triple("Ke-3", "$manageDay, 15 $activeMonthLabel", false),
                                        Triple("Ke-4 (Berlangsung)", "$manageDay, 22 $activeMonthLabel", true),
                                        Triple("Ke-5", "$manageDay, 29 $activeMonthLabel", false)
                                    )

                                    automaticSchedules.forEachIndexed { index, (keTitle, dateStr, isCurrent) ->
                                        if (index > 0) HorizontalDivider(color = Color(0xFFF8FAFC))

                                        Card(
                                            modifier = Modifier.fillMaxWidth(),
                                            shape = RoundedCornerShape(8.dp),
                                            colors = CardDefaults.cardColors(
                                                containerColor = if (isCurrent) Color(0xFFF0FDF4) else Color.Transparent
                                            ),
                                            border = if (isCurrent) BorderStroke(1.dp, Color(0xFFDCFCE7)) else null
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 8.dp, vertical = 8.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                                    Text(
                                                        keTitle,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 13.sp,
                                                        color = if (isCurrent) Color(0xFF04AA6D) else Color(0xFF0F172A)
                                                    )
                                                    Text(
                                                        dateStr,
                                                        fontSize = 11.sp,
                                                        color = if (isCurrent) Color(0xFF0F5132) else Color(0xFF64748B)
                                                    )
                                                }

                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    Text(
                                                        manageTime,
                                                        fontSize = 12.sp,
                                                        fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal,
                                                        color = if (isCurrent) Color(0xFF04AA6D) else Color(0xFF64748B)
                                                    )
                                                    Icon(
                                                        Icons.Default.ChevronRight,
                                                        contentDescription = null,
                                                        tint = if (isCurrent) Color(0xFF04AA6D) else Color(0xFF94A3B8),
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(2.dp))

                                    // Green Banner Note
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(Color(0xFFF0FDF4), RoundedCornerShape(8.dp))
                                            .padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.EventNote,
                                            contentDescription = null,
                                            tint = Color(0xFF04AA6D),
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Text(
                                            "Jadwal otomatis akan terus bertambah setiap minggu hingga akhir semester. Anda dapat mengubah pengaturan jika diperlukan.",
                                            fontSize = 11.sp,
                                            color = Color(0xFF334155),
                                            lineHeight = 15.sp
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Bottom Action Button: "Simpan Jadwal"
                        Button(
                            onClick = {
                                viewModel.saveSettingValue("jadwal_hari_perkuliahan", manageDay)
                                viewModel.saveSettingValue("jadwal_jam_perkuliahan", manageTime)
                                showManageScheduleDialog = false
                                android.widget.Toast.makeText(context, "Jadwal ($manageDay, $manageTime) berhasil disimpan!", android.widget.Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(44.dp),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF04AA6D))
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    Icons.Default.Save,
                                    contentDescription = "Simpan Jadwal",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    "Simpan Jadwal",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
