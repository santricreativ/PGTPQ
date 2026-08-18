package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.model.*
import com.example.data.repository.PgtpqRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers

enum class UserRole {
    ADMIN,
    MAHASISWA,
    DOSEN,
    ALUMNI,
    TAMU
}

sealed interface SyncState {
    object Idle : SyncState
    data class Syncing(val step: String, val progress: Float) : SyncState
    data class Success(val message: String) : SyncState
    data class Error(val error: String) : SyncState
}

class PgtpqViewModel(private val repository: PgtpqRepository) : ViewModel() {

    // --- State Observables from DB ---
    val students: StateFlow<List<Student>> = repository.allStudents
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val grades: StateFlow<List<Grade>> = repository.allGrades
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val attendance: StateFlow<List<Attendance>> = repository.allAttendance
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val alumni: StateFlow<List<Alumni>> = repository.allAlumni
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val inquiries: StateFlow<List<GuestInquiry>> = repository.allInquiries
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val settings: StateFlow<List<AppSetting>> = repository.allSettings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val schedules: StateFlow<List<AcademicSchedule>> = repository.allSchedules
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val lecturers: StateFlow<List<Lecturer>> = repository.allLecturers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val newsItems: StateFlow<List<NewsItem>> = repository.allNews
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val banners: StateFlow<List<BannerItem>> = repository.allBanners
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val curriculumItems: StateFlow<List<CurriculumItem>> = repository.allCurriculumItems
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())



    // --- Role and Session States ---
    private val _currentRole = MutableStateFlow(UserRole.TAMU)
    val currentRole: StateFlow<UserRole> = _currentRole.asStateFlow()

    private val _loggedInStudent = MutableStateFlow<Student?>(null)
    val loggedInStudent: StateFlow<Student?> = _loggedInStudent.asStateFlow()

    private val _loggedInLecturerName = MutableStateFlow("")
    val loggedInLecturerName: StateFlow<String> = _loggedInLecturerName.asStateFlow()

    // --- Sync and Operations UI States ---
    private val _syncState = MutableStateFlow<SyncState>(SyncState.Idle)
    val syncState: StateFlow<SyncState> = _syncState.asStateFlow()

    private val _statusMessage = MutableSharedFlow<String>()
    val statusMessage = _statusMessage.asSharedFlow()

    // Configuration states
    private val _sheetId = MutableStateFlow("")
    val sheetId: StateFlow<String> = _sheetId.asStateFlow()

    private val _webAppUrl = MutableStateFlow("")
    val webAppUrl: StateFlow<String> = _webAppUrl.asStateFlow()

    private val _lastSyncTime = MutableStateFlow("Belum pernah disinkronkan")
    val lastSyncTime: StateFlow<String> = _lastSyncTime.asStateFlow()

    init {
        viewModelScope.launch {
            // Seed DB if empty
            repository.initializeDatabaseIfEmpty()
            
            // Load Settings
            val loadedSheetId = repository.getSettingValue("sheet_id")
            val targetSheetId = if (loadedSheetId.isBlank() || loadedSheetId == "1BxiMVs0XRA5nFMdKv1aDBxj3r-K5vLGT_SgD8f4S_4A") {
                "19AGOBRrqhlluwfvp2yDEQ7ADP4MRnJJ3ahojyp0yKpI"
            } else {
                loadedSheetId
            }
            _sheetId.value = targetSheetId
            if (loadedSheetId != targetSheetId) {
                repository.insertSetting("sheet_id", targetSheetId)
            }
            _webAppUrl.value = repository.getSettingValue("web_app_url").ifBlank { "https://script.google.com/macros/s/AKfycbweQfGQXa6zAp2eYbFij5qKP2XhZY-9-6kjVhavrx60STMxHmjUSvaT7cUTPwq-lQbE/exec" }
            _lastSyncTime.value = repository.getSettingValue("last_sync_time").ifBlank { "Belum pernah disinkronkan" }
        }
    }

    // --- Role Management ---
    fun selectRole(role: UserRole, studentNim: String = "", lecturerName: String = "") {
        viewModelScope.launch {
            _currentRole.value = role
            if (role == UserRole.MAHASISWA) {
                val student = repository.getStudentByNim(studentNim)
                if (student != null) {
                    _loggedInStudent.value = student
                    _statusMessage.emit("Login berhasil sebagai Mahasiswa: ${student.name}")
                } else {
                    // Try to generate temporary student if they enter a random NIM, or set custom
                    val newStudent = Student(
                        nim = studentNim.ifBlank { "20241001" },
                        name = "Mahasiswa PGTPQ",
                        gender = "Laki-laki",
                        phone = "08123456789",
                        address = "Alamat Mahasiswa",
                        classGroup = "Kelas A (Reguler)",
                        status = "Aktif"
                    )
                    _loggedInStudent.value = newStudent
                    _statusMessage.emit("Profil NIM ${newStudent.nim} disimulasikan.")
                }
            } else if (role == UserRole.DOSEN) {
                _loggedInLecturerName.value = lecturerName.ifBlank { "Ust. H. Abdul Hamid, Lc" }
                _statusMessage.emit("Login berhasil sebagai Dosen: ${_loggedInLecturerName.value}")
            } else {
                _loggedInStudent.value = null
                _loggedInLecturerName.value = ""
                _statusMessage.emit("Masuk sebagai ${role.name.lowercase().replaceFirstChar { it.uppercase() }}")
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            _currentRole.value = UserRole.TAMU
            _loggedInStudent.value = null
            _loggedInLecturerName.value = ""
            _statusMessage.emit("Logout berhasil")
        }
    }

    // --- Auto-Sync Helpers ---
    private fun autoSyncSheets() {
        if (_webAppUrl.value.isNotBlank() && _sheetId.value.isNotBlank()) {
            viewModelScope.launch(Dispatchers.IO) {
                val result = repository.syncWithGoogleSheets(_webAppUrl.value, _sheetId.value)
                result.onSuccess {
                    _lastSyncTime.value = repository.getSettingValue("last_sync_time")
                }
            }
        }
    }

    private fun autoSyncFirebase() {
        viewModelScope.launch(Dispatchers.IO) {
            repository.syncWithFirebase()
        }
    }

    // --- Student Actions ---
    fun saveStudent(student: Student) {
        viewModelScope.launch {
            repository.insertStudent(student)
            _statusMessage.emit("Data Mahasiswa ${student.name} berhasil disimpan")
            autoSyncFirebase()
            autoSyncSheets()
        }
    }

    fun deleteStudent(student: Student) {
        viewModelScope.launch {
            repository.deleteStudentByNim(student.nim)
            _statusMessage.emit("Data Mahasiswa ${student.name} dihapus")
            autoSyncFirebase()
            autoSyncSheets()
        }
    }

    // --- Grade Actions ---
    fun saveGrade(grade: Grade) {
        viewModelScope.launch {
            repository.insertGrade(grade)
            _statusMessage.emit("Nilai pelajaran ${grade.subjectName} disimpan")
            autoSyncSheets()
        }
    }

    fun saveGradesBulk(grades: List<Grade>) {
        viewModelScope.launch {
            repository.insertGradesBulk(grades)
            _statusMessage.emit("${grades.size} Nilai mata pelajaran berhasil disimpan")
            autoSyncSheets()
        }
    }

    fun deleteGrade(grade: Grade) {
        viewModelScope.launch {
            repository.deleteGrade(grade.id)
            _statusMessage.emit("Nilai berhasil dihapus")
            autoSyncSheets()
        }
    }

    // --- Attendance Actions ---
    fun saveAttendance(attendance: Attendance) {
        viewModelScope.launch {
            repository.insertAttendance(attendance)
            _statusMessage.emit("Absensi ${attendance.status} dicatat untuk NIM ${attendance.studentNim}")
            autoSyncSheets()
        }
    }

    fun deleteAttendance(attendance: Attendance) {
        viewModelScope.launch {
            repository.deleteAttendance(attendance.id)
            _statusMessage.emit("Absensi berhasil dihapus")
            autoSyncSheets()
        }
    }

    // --- News Actions ---
    fun saveNews(newsItem: NewsItem) {
        viewModelScope.launch {
            repository.insertNews(newsItem)
            _statusMessage.emit("Kabar Terkini '${newsItem.title}' berhasil disimpan")
        }
    }

    fun deleteNews(id: Int) {
        viewModelScope.launch {
            repository.deleteNews(id)
            _statusMessage.emit("Kabar Terkini berhasil dihapus")
        }
    }

    // --- Slider Banner Actions ---
    fun saveBanner(banner: BannerItem) {
        viewModelScope.launch {
            repository.insertBanner(banner)
            _statusMessage.emit("Banner Slider '${banner.title}' berhasil disimpan")
        }
    }

    fun deleteBanner(banner: BannerItem) {
        viewModelScope.launch {
            repository.deleteBanner(banner.id)
            _statusMessage.emit("Banner Slider '${banner.title}' berhasil dihapus")
        }
    }

    // --- Alumni Actions ---

    fun saveAlumni(alumni: Alumni) {
        viewModelScope.launch {
            repository.insertAlumni(alumni)
            _statusMessage.emit("Data Alumni ${alumni.name} berhasil disimpan")
            autoSyncFirebase()
        }
    }

    fun deleteAlumni(alumni: Alumni) {
        viewModelScope.launch {
            repository.deleteAlumni(alumni.id)
            _statusMessage.emit("Data Alumni ${alumni.name} dihapus")
            autoSyncFirebase()
        }
    }

    // --- Academic Schedule Actions ---
    fun saveSchedule(schedule: AcademicSchedule) {
        viewModelScope.launch {
            repository.insertSchedule(schedule)
            _statusMessage.emit("Jadwal Kuliah ${schedule.subjectName} berhasil disimpan")
            autoSyncFirebase()
        }
    }

    fun deleteSchedule(schedule: AcademicSchedule) {
        viewModelScope.launch {
            repository.deleteSchedule(schedule.id)
            _statusMessage.emit("Jadwal Kuliah ${schedule.subjectName} berhasil dihapus")
            autoSyncFirebase()
        }
    }

    // --- Lecturer Actions ---
    fun saveLecturer(lecturer: Lecturer) {
        viewModelScope.launch {
            repository.insertLecturer(lecturer)
            _statusMessage.emit("Data Dosen ${lecturer.name} berhasil disimpan")
            autoSyncFirebase()
        }
    }

    fun deleteLecturer(lecturer: Lecturer) {
        viewModelScope.launch {
            repository.deleteLecturerByNidn(lecturer.nidn)
            _statusMessage.emit("Data Dosen ${lecturer.name} berhasil dihapus")
            autoSyncFirebase()
        }
    }

    // --- Guest Inquiry & Registration ---
    fun submitInquiry(name: String, emailOrPhone: String, interest: String, message: String) {
        viewModelScope.launch {
            val inquiry = GuestInquiry(
                name = name,
                emailOrPhone = emailOrPhone,
                interest = interest,
                message = message
            )
            repository.insertInquiry(inquiry)
            _statusMessage.emit("Terima kasih $name, pesan Anda telah terkirim ke Admin PGTPQ!")
            autoSyncFirebase()
        }
    }

    fun submitRegistration(
        namaLengkap: String,
        tempatLahir: String,
        tanggalLahir: String,
        jenisKelamin: String,
        alamat: String,
        kortanKecamatan: String,
        pendidikanTerakhir: String,
        nomorWa: String,
        namaAyah: String,
        namaIbu: String,
        alasanMotivasi: String
    ) {
        viewModelScope.launch {
            val inquiry = GuestInquiry(
                name = namaLengkap,
                emailOrPhone = nomorWa,
                interest = "Pendaftaran Baru",
                message = alasanMotivasi,
                tempatLahir = tempatLahir,
                tanggalLahir = tanggalLahir,
                jenisKelamin = jenisKelamin,
                alamat = alamat,
                kortanKecamatan = kortanKecamatan,
                pendidikanTerakhir = pendidikanTerakhir,
                namaAyah = namaAyah,
                namaIbu = namaIbu,
                alasanMotivasi = alasanMotivasi
            )
            repository.insertInquiry(inquiry)

            val webAppUrl = settings.value.find { it.key == "web_app_url" }?.value ?: ""
            val sheetId = settings.value.find { it.key == "sheet_id" }?.value ?: ""
            if (webAppUrl.isNotBlank()) {
                val result = repository.postSingleRegistrationToSheets(webAppUrl, sheetId, inquiry)
                if (result.isSuccess) {
                    _statusMessage.emit("Pendaftaran atas nama $namaLengkap tersimpan dan terkirim ke Google Sheets!")
                } else {
                    _statusMessage.emit("Pendaftaran $namaLengkap tersimpan lokal.")
                }
            } else {
                _statusMessage.emit("Pendaftaran atas nama $namaLengkap berhasil disimpan secara lokal.")
            }
            autoSyncFirebase()
        }
    }

    // --- Config Settings Actions ---
    fun saveSettings(sheetId: String, webAppUrl: String) {
        viewModelScope.launch {
            _sheetId.value = sheetId
            _webAppUrl.value = webAppUrl
            repository.insertSetting("sheet_id", sheetId)
            repository.insertSetting("web_app_url", webAppUrl)
            _statusMessage.emit("Konfigurasi Google Sheets berhasil disimpan")
        }
    }

    fun saveSettingValue(key: String, value: String) {
        viewModelScope.launch {
            repository.insertSetting(key, value)
            _statusMessage.emit("Informasi $key berhasil disimpan")
        }
    }

    // --- Google Sheets Sync Triggers ---
    fun triggerLiveSync() {
        viewModelScope.launch {
            _syncState.value = SyncState.Syncing("Menghubungkan ke Google API...", 0.1f)
            delay(1000)
            
            _syncState.value = SyncState.Syncing("Mengecek kredensial dan spreadsheet...", 0.3f)
            delay(800)

            _syncState.value = SyncState.Syncing("Mengupload data Mahasiswa, Nilai, & Absen...", 0.6f)
            
            val result = repository.syncWithGoogleSheets(_webAppUrl.value, _sheetId.value)
            
            result.onSuccess { msg ->
                val timeStr = java.text.SimpleDateFormat("dd MMM yyyy HH:mm:ss", java.util.Locale.getDefault()).format(java.util.Date())
                _lastSyncTime.value = timeStr
                _syncState.value = SyncState.Success("Sinkronisasi Selesai! $msg")
                _statusMessage.emit("Sinkronisasi sukses: $msg")
            }.onFailure { err ->
                _syncState.value = SyncState.Error(err.localizedMessage ?: "Gagal menyambung ke Google Sheets")
            }
        }
    }

    fun triggerSimulatedSync() {
        viewModelScope.launch {
            _syncState.value = SyncState.Syncing("Menginisialisasi Jaringan Sinkronisasi...", 0.1f)
            delay(1000)

            _syncState.value = SyncState.Syncing("Menghubungkan ke Google Drive API...", 0.25f)
            delay(1200)

            _syncState.value = SyncState.Syncing("Mencocokkan Tabel 'students', 'grades' & 'attendance'...", 0.45f)
            delay(1500)

            val studentCount = students.value.size
            val gradeCount = grades.value.size
            val attendanceCount = attendance.value.size

            _syncState.value = SyncState.Syncing("Mengunggah $studentCount Mahasiswa, $gradeCount Nilai, & $attendanceCount Absensi...", 0.75f)
            delay(1800)

            _syncState.value = SyncState.Syncing("Menulis rekap lembar kerja ke Google Sheet ID [${_sheetId.value.take(10)}...] ...", 0.9f)
            delay(1200)

            val timeStr = java.text.SimpleDateFormat("dd MMM yyyy HH:mm:ss", java.util.Locale.getDefault()).format(java.util.Date())
            _lastSyncTime.value = timeStr
            repository.insertSetting("last_sync_time", timeStr)

            _syncState.value = SyncState.Success("Simulasi Sukses! Berhasil menyinkronkan data ke Google Sheet.")
            _statusMessage.emit("Simulasi Sinkronisasi ke Google Sheets Berhasil!")
        }
    }

    // --- Firebase Firestore Sync Trigger ---
    fun triggerFirebaseSync() {
        viewModelScope.launch {
            _syncState.value = SyncState.Syncing("Menghubungkan ke Firebase Firestore...", 0.1f)
            delay(1200)

            _syncState.value = SyncState.Syncing("Mempersiapkan koleksi 'students', 'grades', 'attendance', 'alumni'...", 0.4f)
            delay(1000)

            _syncState.value = SyncState.Syncing("Mengirim seluruh data database ke Firebase Cloud...", 0.7f)

            val result = repository.syncWithFirebase()

            result.onSuccess { msg ->
                val timeStr = java.text.SimpleDateFormat("dd MMM yyyy HH:mm:ss", java.util.Locale.getDefault()).format(java.util.Date())
                _lastSyncTime.value = timeStr
                repository.insertSetting("last_sync_time", timeStr)
                _syncState.value = SyncState.Success("Firebase Berhasil! $msg")
                _statusMessage.emit("Sinkronisasi Firebase Sukses!")
            }.onFailure { err ->
                _syncState.value = SyncState.Error(err.localizedMessage ?: "Gagal menyambung ke Firebase")
            }
        }
    }

    fun clearSyncState() {
        _syncState.value = SyncState.Idle
    }

    // --- Curriculum Operations ---
    fun addOrUpdateCurriculumItem(item: CurriculumItem) {
        viewModelScope.launch {
            repository.insertCurriculumItem(item)
            _statusMessage.emit("Berhasil menyimpan mata pelajaran Kalender Pendidikan!")
        }
    }

    fun deleteCurriculumItem(id: Int) {
        viewModelScope.launch {
            repository.deleteCurriculumItem(id)
            _statusMessage.emit("Mata pelajaran berhasil dihapus.")
        }
    }
}

class PgtpqViewModelFactory(private val repository: PgtpqRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(PgtpqViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return PgtpqViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
