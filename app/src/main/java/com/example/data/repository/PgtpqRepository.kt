package com.example.data.repository

import com.example.data.local.PgtpqDao
import com.example.data.model.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

class PgtpqRepository(private val pgtpqDao: PgtpqDao) {

    val allStudents: Flow<List<Student>> = pgtpqDao.getAllStudents()
    val allGrades: Flow<List<Grade>> = pgtpqDao.getAllGrades()
    val allAttendance: Flow<List<Attendance>> = pgtpqDao.getAllAttendance()
    val allAlumni: Flow<List<Alumni>> = pgtpqDao.getAllAlumni()
    val allInquiries: Flow<List<GuestInquiry>> = pgtpqDao.getAllInquiries()
    val allSettings: Flow<List<AppSetting>> = pgtpqDao.getAllSettings()
    val allSchedules: Flow<List<AcademicSchedule>> = pgtpqDao.getAllSchedules()
    val allLecturers: Flow<List<Lecturer>> = pgtpqDao.getAllLecturers()
    val allNews: Flow<List<NewsItem>> = pgtpqDao.getAllNews()
    val allBanners: Flow<List<BannerItem>> = pgtpqDao.getAllBanners()
    val allCurriculumItems: Flow<List<CurriculumItem>> = pgtpqDao.getAllCurriculumItems()

    // OkHttp Client with timeout settings
    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .writeTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .build()

    fun getGradesForStudent(studentNim: String): Flow<List<Grade>> = pgtpqDao.getGradesForStudent(studentNim)
    fun getAttendanceForStudent(studentNim: String): Flow<List<Attendance>> = pgtpqDao.getAttendanceForStudent(studentNim)

    suspend fun getStudentByNim(nim: String): Student? = pgtpqDao.getStudentByNim(nim)

    // Writes
    suspend fun insertStudent(student: Student) = withContext(Dispatchers.IO) {
        pgtpqDao.insertStudent(student)
    }

    suspend fun deleteStudentByNim(nim: String) = withContext(Dispatchers.IO) {
        pgtpqDao.deleteStudentByNim(nim)
    }

    suspend fun insertGrade(grade: Grade) = withContext(Dispatchers.IO) {
        pgtpqDao.insertGrade(grade)
    }

    suspend fun insertGradesBulk(grades: List<Grade>) = withContext(Dispatchers.IO) {
        pgtpqDao.insertGradesBulk(grades)
    }

    suspend fun deleteGrade(id: Int) = withContext(Dispatchers.IO) {
        pgtpqDao.deleteGrade(id)
    }

    suspend fun insertAttendance(attendance: Attendance) = withContext(Dispatchers.IO) {
        pgtpqDao.insertAttendance(attendance)
    }

    suspend fun deleteAttendance(id: Int) = withContext(Dispatchers.IO) {
        pgtpqDao.deleteAttendance(id)
    }

    suspend fun insertAlumni(alumni: Alumni) = withContext(Dispatchers.IO) {
        pgtpqDao.insertAlumni(alumni)
    }

    suspend fun deleteAlumni(id: Int) = withContext(Dispatchers.IO) {
        pgtpqDao.deleteAlumni(id)
    }

    suspend fun insertInquiry(inquiry: GuestInquiry) = withContext(Dispatchers.IO) {
        pgtpqDao.insertInquiry(inquiry)
    }

    suspend fun insertSetting(key: String, value: String) = withContext(Dispatchers.IO) {
        pgtpqDao.insertSetting(AppSetting(key, value))
    }

    suspend fun getSettingValue(key: String): String {
        return withContext(Dispatchers.IO) {
            pgtpqDao.getSettingValue(key)?.value ?: ""
        }
    }

    suspend fun insertSchedule(schedule: AcademicSchedule) = withContext(Dispatchers.IO) {
        pgtpqDao.insertSchedule(schedule)
    }

    suspend fun deleteSchedule(id: Int) = withContext(Dispatchers.IO) {
        pgtpqDao.deleteSchedule(id)
    }

    // --- Lecturer Operations ---
    suspend fun insertLecturer(lecturer: Lecturer) = withContext(Dispatchers.IO) {
        pgtpqDao.insertLecturer(lecturer)
    }

    suspend fun deleteLecturerByNidn(nidn: String) = withContext(Dispatchers.IO) {
        pgtpqDao.deleteLecturerByNidn(nidn)
    }

    // --- News Operations ---
    suspend fun insertNews(newsItem: NewsItem) = withContext(Dispatchers.IO) {
        pgtpqDao.insertNews(newsItem)
    }

    suspend fun deleteNews(id: Int) = withContext(Dispatchers.IO) {
        pgtpqDao.deleteNews(id)
    }

    // --- Banner Operations ---
    suspend fun insertBanner(banner: BannerItem) = withContext(Dispatchers.IO) {
        pgtpqDao.insertBanner(banner)
    }

    suspend fun deleteBanner(id: Int) = withContext(Dispatchers.IO) {
        pgtpqDao.deleteBanner(id)
    }

    // --- Curriculum Operations ---
    suspend fun insertCurriculumItem(item: CurriculumItem) = withContext(Dispatchers.IO) {
        pgtpqDao.insertCurriculumItem(item)
    }

    suspend fun deleteCurriculumItem(id: Int) = withContext(Dispatchers.IO) {
        pgtpqDao.deleteCurriculumItem(id)
    }


    // --- First Launch Seeding ---
    suspend fun initializeDatabaseIfEmpty() = withContext(Dispatchers.IO) {
        val currentStudents = allStudents.first()
        if (currentStudents.isEmpty()) {
            // Seed Students
            val defaultStudents = listOf(
                Student("20241001", "Ahmad Mujahid", "Laki-laki", "081234567890", "Jl. Diponegoro No. 45, Surabaya", "Kelas A (Reguler)", "Aktif", entryYear = "2024"),
                Student("20241002", "Siti Humairah", "Perempuan", "082345678901", "Gg. Barakah No. 12, Sidoarjo", "Kelas A (Reguler)", "Aktif", entryYear = "2024"),
                Student("20241003", "Zainal Arifin", "Laki-laki", "083456789012", "Perum Indah B-15, Gresik", "Kelas B (Karyawan)", "Aktif", entryYear = "2024"),
                Student("20241004", "Khairunnisa", "Perempuan", "084567890123", "Jl. Melati No. 8, Mojokerto", "Kelas B (Karyawan)", "Aktif", entryYear = "2024"),
                Student("20241005", "Lukman Hakim", "Laki-laki", "085678901234", "Jl. Dharmahusada No. 10, Surabaya", "Marhalah 3", "Aktif", entryYear = "2024"),
                Student("20241006", "Fatimah Azzahra", "Perempuan", "086789012345", "Jl. Kertajaya Indah No. 5, Surabaya", "Marhalah 3", "Aktif", entryYear = "2024"),
                Student("20231015", "Muhammad Fadhil", "Laki-laki", "085678901234", "Jl. Wahid Hasyim, Pasuruan", "Kelas A (Reguler)", "Lulus", entryYear = "2023")
            )
            pgtpqDao.insertStudentsBulk(defaultStudents)

            // Seed Grades
            val defaultGrades = listOf(
                // Ahmad Mujahid
                Grade(0, "20241001", "Tajwid (Teori)", 88.5, "A", "Menguasai makharijul huruf dengan baik"),
                Grade(0, "20241001", "Gharib wal Musykilat", 85.0, "A", "Lancar membaca saktah & imalah"),
                Grade(0, "20241001", "Fasholah & Adab", 92.0, "A", "Tajwid sangat tartil & tenang"),
                Grade(0, "20241001", "Microteaching", 86.0, "A", "Penyampaian asyik & interaktif"),
                Grade(0, "20241001", "Metodologi Qiraati", 89.0, "A", "Menguasai peraga jilid dasar"),

                // Siti Humairah
                Grade(0, "20241002", "Tajwid (Teori)", 94.0, "A", "Sempurna dalam teori hukum mad"),
                Grade(0, "20241002", "Gharib wal Musykilat", 92.5, "A", "Sangat teliti membaca isymam"),
                Grade(0, "20241002", "Fasholah & Adab", 95.0, "A", "Lafal sangat fasih dan merdu"),
                Grade(0, "20241002", "Microteaching", 90.0, "A", "Sangat sabar membimbing anak-anak"),
                Grade(0, "20241002", "Metodologi Qiraati", 93.0, "A", "Paham teknik klasikal individual"),

                // Zainal Arifin
                Grade(0, "20241003", "Tajwid (Teori)", 78.0, "B", "Perlu penguatan di bab sifatul huruf"),
                Grade(0, "20241003", "Gharib wal Musykilat", 80.0, "B", "Cukup baik, tasyhil perlu diperbaiki"),
                Grade(0, "20241003", "Fasholah & Adab", 82.0, "B", "Bacaan lancar dan tertib"),
                Grade(0, "20241003", "Microteaching", 84.0, "B", "Rencana pengajaran cukup terstruktur"),
                Grade(0, "20241003", "Metodologi Qiraati", 80.5, "B", "Pengelolaan kelas perlu ditingkatkan"),

                // Khairunnisa
                Grade(0, "20241004", "Tajwid (Teori)", 85.0, "A", "Pemahaman waqaf & ibtida sangat baik"),
                Grade(0, "20241004", "Gharib wal Musykilat", 81.5, "B", "Hafalan ghorib sudah mantap"),
                Grade(0, "20241004", "Fasholah & Adab", 87.0, "A", "Suara lantang dan makhraj fasih"),
                Grade(0, "20241004", "Microteaching", 88.0, "A", "Kreatif menggunakan media kartu huruf"),
                Grade(0, "20241004", "Metodologi Qiraati", 86.0, "A", "Lulus ujian peraga jilid 4-6"),

                // Muhammad Fadhil
                Grade(0, "20231015", "Tajwid (Teori)", 91.0, "A", "Sangat memahami waqaf ibtida'"),
                Grade(0, "20231015", "Gharib wal Musykilat", 88.0, "A", "Sudah lulus tashih ustadz pembina"),
                Grade(0, "20231015", "Fasholah & Adab", 90.0, "A", "Fasih, tartil standar guru Qiraati"),
                Grade(0, "20231015", "Microteaching", 95.0, "A", "Sangat mahir memimpin kelas besar"),
                Grade(0, "20231015", "Metodologi Qiraati", 92.0, "A", "Menguasai manajemen TPQ mandiri")
            )
            pgtpqDao.insertGradesBulk(defaultGrades)

            // Seed Attendance
            val defaultAttendance = listOf(
                Attendance(0, "20241001", "2026-07-01", "Hadir", "Pertemuan 1 - Pengantar Tajwid"),
                Attendance(0, "20241001", "2026-07-08", "Hadir", "Pertemuan 2 - Makharijul Huruf"),
                Attendance(0, "20241001", "2026-07-15", "Hadir", "Pertemuan 3 - Sifatul Huruf"),
                Attendance(0, "20241002", "2026-07-01", "Hadir", "Pertemuan 1 - Pengantar Tajwid"),
                Attendance(0, "20241002", "2026-07-08", "Hadir", "Pertemuan 2 - Makharijul Huruf"),
                Attendance(0, "20241002", "2026-07-15", "Izin", "Pertemuan 3 - Sifatul Huruf"),
                Attendance(0, "20241003", "2026-07-01", "Hadir", "Pertemuan 1 - Pengantar Tajwid"),
                Attendance(0, "20241003", "2026-07-08", "Sakit", "Pertemuan 2 - Makharijul Huruf"),
                Attendance(0, "20241003", "2026-07-15", "Hadir", "Pertemuan 3 - Sifatul Huruf"),
                Attendance(0, "20241004", "2026-07-01", "Hadir", "Pertemuan 1 - Pengantar Tajwid"),
                Attendance(0, "20241004", "2026-07-08", "Hadir", "Pertemuan 2 - Makharijul Huruf"),
                Attendance(0, "20241004", "2026-07-15", "Hadir", "Pertemuan 3 - Sifatul Huruf")
            )
            pgtpqDao.insertAttendanceBulk(defaultAttendance)

            // Seed Alumni
            val defaultAlumni = listOf(
                Alumni(0, "20221010", "Lukman Hakim, S.Pd.I", 2025, "Kepala Unit TPQ Al-Amin Sidoarjo", "Lulusan Terbaik PGTPQ 2025", "PGTPQ memberikan bekal luar biasa bagi kami dalam mengajar Al-Qur'an secara tartil, tepat, dan bersanad.", entryYear = "2022"),
                Alumni(0, "20211022", "Fatimah Az-Zahra, S.Ag", 2024, "Ustadzah Utama TPQ Ar-Rahmah Surabaya", "Penyusun Modul Praktis Tajwid Anak", "Sangat bersyukur belajar di sini. Kurikulum pengajarannya lengkap dan para dosen pembimbingnya sangat kompeten.", entryYear = "2021")
            )
            pgtpqDao.insertAlumniBulk(defaultAlumni)

            // Seed default settings
            pgtpqDao.insertSetting(AppSetting("sheet_id", "1BxiMVs0XRA5nFMdKv1aDBxj3r-K5vLGT_SgD8f4S_4A"))
            pgtpqDao.insertSetting(AppSetting("web_app_url", ""))
            pgtpqDao.insertSetting(AppSetting("last_sync_time", "Belum pernah disinkronkan"))
            pgtpqDao.insertSetting(AppSetting("pendaftaran_ta", "TA 2024 / 2025"))
            pgtpqDao.insertSetting(AppSetting("pendaftaran_status", "Gelombang 2 DIBUKA"))
            pgtpqDao.insertSetting(AppSetting("pendaftaran_title", "Pendaftaran Mahasiswa Baru PGTPQ"))
            pgtpqDao.insertSetting(AppSetting("pendaftaran_desc", "Pendidikan Guru Taman Pendidikan Al-Qur'an dengan Kurikulum Bersanad Qiraati & Metodologi Pengajaran Modern."))
            pgtpqDao.insertSetting(AppSetting("pendaftaran_syarat", "Fotokopi Ijazah Terakhir / KTP / Kartu Identitas\nPas foto terbaru ukuran 3x4 (2 lembar)\nMengisi Formulir Pendaftaran Online / Luring\nMengikuti Tes Pemetaan Kemampuan Baca Al-Qur'an\nBersedia mengikuti seluruh rangkaian perkuliahan PGTPQ"))
            pgtpqDao.insertSetting(AppSetting("pendaftaran_wa", "6281234567890"))

            // Seed Lecturers (Dosen)
            val defaultLecturers = listOf(
                Lecturer("DSN001", "Ust. H. Abdul Hamid, Lc", "Laki-laki", "08123456701", "Aktif"),
                Lecturer("DSN002", "Ustd. Hj. Shofiah, S.Ag", "Perempuan", "08123456702", "Aktif"),
                Lecturer("DSN003", "Ust. M. Ilyas, M.Pd", "Laki-laki", "08123456703", "Aktif"),
                Lecturer("DSN004", "Ust. Damanhuri", "Laki-laki", "08123456704", "Aktif"),
                Lecturer("DSN005", "Ust. Irhamni Masyhadi", "Laki-laki", "08123456705", "Aktif"),
                Lecturer("DSN006", "Ust. Masroni", "Laki-laki", "08123456706", "Aktif"),
                Lecturer("DSN007", "Ust. Sholihan", "Laki-laki", "08123456707", "Aktif"),
                Lecturer("DSN008", "Ustadzah Hamidah", "Perempuan", "08123456708", "Aktif"),
                Lecturer("DSN009", "Ust. Ali Akbar", "Laki-laki", "08123456709", "Aktif")
            )
            pgtpqDao.insertLecturersBulk(defaultLecturers)
        } else {
            // If database is already seeded but Marhalah 3 is empty, insert default Marhalah 3 students
            val hasMarhalah3 = currentStudents.any { s -> 
                val cg = s.classGroup.lowercase()
                cg.contains("marhalah 3")
            }
            if (!hasMarhalah3) {
                val m3Students = listOf(
                    Student("20241005", "Lukman Hakim", "Laki-laki", "085678901234", "Jl. Dharmahusada No. 10, Surabaya", "Marhalah 3", "Aktif", entryYear = "2024"),
                    Student("20241006", "Fatimah Azzahra", "Perempuan", "086789012345", "Jl. Kertajaya Indah No. 5, Surabaya", "Marhalah 3", "Aktif", entryYear = "2024")
                )
                pgtpqDao.insertStudentsBulk(m3Students)
            }
        }

        // Check and seed schedules
        val currentSchedules = allSchedules.first()
        if (currentSchedules.isEmpty()) {
            val defaultSchedules = listOf(
                AcademicSchedule(0, "Tahsin", "Ust. Damanhuri", "Marhalah 1", "08.00-10.00", "2026-07-12"),
                AcademicSchedule(0, "Ubudiyah", "Ust. Irhamni Masyhadi", "Marhalah 1", "10.00-12.00", "2026-07-12"),
                AcademicSchedule(0, "An Nahdliyah Jilid 2", "Ust. Masroni", "Marhalah 1", "13.00-15.00", "2026-07-12"),
                
                AcademicSchedule(0, "Tahsin", "Ust. Damanhuri", "Marhalah 1", "08.00-10.00", "2026-07-19"),
                AcademicSchedule(0, "Ubudiyah", "Ust. Irhamni Masyhadi", "Marhalah 1", "10.00-12.00", "2026-07-19"),
                AcademicSchedule(0, "An Nahdliyah Jilid 2", "Ust. Masroni", "Marhalah 1", "13.00-15.00", "2026-07-19"),
                
                AcademicSchedule(0, "Tahsin", "Ust. Damanhuri", "Marhalah 1", "08.00-10.00", "2026-07-26"),
                AcademicSchedule(0, "Ubudiyah", "Ust. Irhamni Masyhadi", "Marhalah 1", "10.00-12.00", "2026-07-26"),
                AcademicSchedule(0, "An Nahdliyah Jilid 2", "Ust. Masroni", "Marhalah 1", "13.00-15.00", "2026-07-26"),
                
                AcademicSchedule(0, "Gharib wal Musykilat", "Ust. Sholihan", "Marhalah 2", "08.00-10.00", "2026-07-19"),
                AcademicSchedule(0, "Metodologi Qiraati", "Ustadzah Hamidah", "Marhalah 2", "10.00-12.00", "2026-07-19"),

                AcademicSchedule(0, "Microteaching", "Ust. Ali Akbar", "Marhalah 3", "08.00-10.00", "2026-07-19"),
                AcademicSchedule(0, "Fasholah & Adab", "Ust. Masroni", "Marhalah 3", "10.00-12.00", "2026-07-19")
            )
            pgtpqDao.insertSchedulesBulk(defaultSchedules)
        }

        // Check and seed news (Kabar Terkini)
        val currentNews = allNews.first()
        if (currentNews.isEmpty()) {
            val defaultNews = listOf(
                NewsItem(
                    title = "Penerimaan Mahasiswa Baru PGTPQ Tahun Akademik 2026/2027 Resmi Dibuka",
                    description = "Pendidikan Guru TPQ (PGTPQ) kembali membuka pendaftaran bagi calon mahasiswa & guru TPQ. Program studi berfokus pada sanad Al-Qur'an, tajwid, dan metodologi pengajaran praktis.",
                    imageUrl = "https://images.unsplash.com/photo-1577896851231-70ef18881754?auto=format&fit=crop&w=800&q=80",
                    date = "23 Juli 2026",
                    author = "Admin PGTPQ"
                ),
                NewsItem(
                    title = "Pelatihan Metodologi Pembelajaran Al-Qur'an An-Nahdliyah & Qiraati",
                    description = "Pelatihan khusus peningkatan mutu kompetensi pengajar TPQ bagi para dosen, ustaz, ustazah, dan mahasiswa PGTPQ se-Jawa Timur.",
                    imageUrl = "https://images.unsplash.com/photo-1524178232363-1fb2b075b655?auto=format&fit=crop&w=800&q=80",
                    date = "20 Juli 2026",
                    author = "Admin PGTPQ"
                ),
                NewsItem(
                    title = "Jadwal Perkuliahan Bimbingan Tatap Muka Ahad Hari Ini",
                    description = "Perkuliahan tatap muka rutin dilaksanakan setiap hari Ahad pukul 08.00 WIB. Diharapkan seluruh mahasiswa hadir tepat waktu dengan membawa kitab & perlengkapan catat.",
                    imageUrl = "https://images.unsplash.com/photo-1427504494785-3a9ca7044f45?auto=format&fit=crop&w=800&q=80",
                    date = "15 Juli 2026",
                    author = "Admin PGTPQ"
                )
            )
            pgtpqDao.insertNewsBulk(defaultNews)
        }

        // Check and seed Slider Banners
        val currentBanners = allBanners.first()
        if (currentBanners.isEmpty()) {
            val defaultBanners = listOf(
                BannerItem(
                    title = "Pendaftaran Mahasiswa Baru PGTPQ",
                    description = "Perkuliahan Al-Qur'an Bersanad & Metodologi Pengajaran Qiraati",
                    imageUrl = "https://images.unsplash.com/photo-1609599006353-e629aaabfeae?q=80&w=1200&auto=format&fit=crop",
                    linkUrl = "https://pgtpq.ac.id",
                    orderIndex = 1
                ),
                BannerItem(
                    title = "Kajian Rutin & Bimbingan Tartil",
                    description = "Bimbingan Fasholah, Tajwid Teori, & Gharib wal Musykilat",
                    imageUrl = "https://images.unsplash.com/photo-1585036156171-384164a8c675?q=80&w=1200&auto=format&fit=crop",
                    linkUrl = "",
                    orderIndex = 2
                ),
                BannerItem(
                    title = "Wisuda Syahadah Pengajar TPQ",
                    description = "Mencetak Ustadz & Ustadzah TPQ yang Berkompeten dan Berakhlakul Karimah",
                    imageUrl = "https://images.unsplash.com/photo-1532012197267-da84d127e765?q=80&w=1200&auto=format&fit=crop",
                    linkUrl = "",
                    orderIndex = 3
                )
            )
            pgtpqDao.insertBannersBulk(defaultBanners)
        }

        // Check and seed Kalender Pendidikan / Kurikulum Marhalah
        val currentCurriculum = allCurriculumItems.first()
        if (currentCurriculum.isEmpty()) {
            val defaultCurriculum = listOf(
                // Marhalah 1
                CurriculumItem(marhalah = "Marhalah 1", subjectName = "Tahsin & Makharijul Huruf", instructorName = "Ust. Damanhuri", scheduleInfo = "16 Pertemuan", description = "Pemberantasan salah ucap huruf, fasholah, dan pembiasaan makhraj yang benar.", orderIndex = 1),
                CurriculumItem(marhalah = "Marhalah 1", subjectName = "Ubudiyah & Praktik Shalat", instructorName = "Ust. Irhamni Masyhadi", scheduleInfo = "14 Pertemuan", description = "Kajian tata cara bersuci (thaharah), wudhu, dan shalat fardhu/sunnah.", orderIndex = 2),
                CurriculumItem(marhalah = "Marhalah 1", subjectName = "An-Nahdliyah Jilid 1 & 2", instructorName = "Ust. Masroni", scheduleInfo = "14 Pertemuan", description = "Metodologi dasar pengenalan huruf cepat dan ritmik untuk TPQ.", orderIndex = 3),
                CurriculumItem(marhalah = "Marhalah 1", subjectName = "Ghorib Al-Qur'an", instructorName = "Ust. Hamdan", scheduleInfo = "12 Pertemuan", description = "Pembacaan ayat-ayat asing/khusus seperti Imalah, Isymam, Tashil, & Saktah.", orderIndex = 4),
                CurriculumItem(marhalah = "Marhalah 1", subjectName = "Aqidatul Awam", instructorName = "Ust. Bashori", scheduleInfo = "12 Pertemuan", description = "Dasar-dasar aqidah Ahlussunnah wal Jama'ah melalui bait-bait Nadhom.", orderIndex = 5),
                CurriculumItem(marhalah = "Marhalah 1", subjectName = "Imla' & Kaligrafi Hijaiyah", instructorName = "Ust. Nurul", scheduleInfo = "10 Pertemuan", description = "Teknik penulisan huruf Arab, Imla' standar, dan dasar Khat Naskhi.", orderIndex = 6),

                // Marhalah 2
                CurriculumItem(marhalah = "Marhalah 2", subjectName = "Fathul Qorib (Fiqih Ibadah)", instructorName = "Ust. Syakir", scheduleInfo = "16 Pertemuan", description = "Pendalaman syariat fiqih ibadah, bersuci, shalat berjamaah, dan puasa.", orderIndex = 1),
                CurriculumItem(marhalah = "Marhalah 2", subjectName = "Metodologi Qiraati TPQ", instructorName = "Ust. Muhaimin", scheduleInfo = "14 Pertemuan", description = "Pendalaman metode Qiraati bersanad dan manajemen kelas mahasiswa.", orderIndex = 2),
                CurriculumItem(marhalah = "Marhalah 2", subjectName = "Shorof & Tashrif", instructorName = "Ust. Najib", scheduleInfo = "14 Pertemuan", description = "Perubahan bentuk kosa kata Arab untuk pemahaman makna Al-Qur'an.", orderIndex = 3),
                CurriculumItem(marhalah = "Marhalah 2", subjectName = "Tajwid Praktis & Tartil", instructorName = "Ust. Shofwan", scheduleInfo = "12 Pertemuan", description = "Kaidah hukum Nun sukun, Mim sukun, Mad, dan Waqaf Ibtida'.", orderIndex = 4),
                CurriculumItem(marhalah = "Marhalah 2", subjectName = "Akhlaq Lil Banin / Banat", instructorName = "Ust. Musthofa", scheduleInfo = "12 Pertemuan", description = "Pembentukan adab ustadz/ustadzah, tata krama, dan keteladanan mengajar.", orderIndex = 5),
                CurriculumItem(marhalah = "Marhalah 2", subjectName = "Nahwu Wadih", instructorName = "Ust. Romli", scheduleInfo = "12 Pertemuan", description = "Kaidah struktur tata bahasa Arab dasar dan kedudukan kata dalam kalimat.", orderIndex = 6),

                // Marhalah 3
                CurriculumItem(marhalah = "Marhalah 3", subjectName = "Tafsir Jalalain", instructorName = "Ust. H. Abdul Hamid", scheduleInfo = "16 Pertemuan", description = "Penafsiran ayat-ayat Al-Qur'an pilihan dan pemahaman kandungan hukum.", orderIndex = 1),
                CurriculumItem(marhalah = "Marhalah 3", subjectName = "Bulughul Maram (Hadits Ahkam)", instructorName = "Ust. Ma'shum", scheduleInfo = "14 Pertemuan", description = "Kajian hadits-hadits hukum Islam sebagai landasan amaliah sehari-hari.", orderIndex = 2),
                CurriculumItem(marhalah = "Marhalah 3", subjectName = "Ushul Fiqh Dasar", instructorName = "Ust. Shohib", scheduleInfo = "12 Pertemuan", description = "Kaidah penggalian hukum Islam dari Al-Qur'an dan As-Sunnah.", orderIndex = 3),
                CurriculumItem(marhalah = "Marhalah 3", subjectName = "Ulumul Qur'an & Sanad", instructorName = "Ust. Dr. Khoirul", scheduleInfo = "12 Pertemuan", description = "Sejarah penulisan Al-Qur'an, Qira'at Sab'ah, dan keotentikan sanad.", orderIndex = 4),
                CurriculumItem(marhalah = "Marhalah 3", subjectName = "Ta'lim Muta'allim", instructorName = "Ust. H. Abdul Hamid", scheduleInfo = "12 Pertemuan", description = "Kunci sukses menuntut ilmu, etika mengajar, dan niat ikhlas berjuang.", orderIndex = 5),
                CurriculumItem(marhalah = "Marhalah 3", subjectName = "Microteaching & Ke-TPQ-an", instructorName = "Ust. Masroni & Ust. Aminuddin", scheduleInfo = "10 Pertemuan", description = "Praktik simulasi mengajar, ujian munaqasyah, & tata kelola administrasi TPQ.", orderIndex = 6)
            )
            pgtpqDao.insertCurriculumItemsBulk(defaultCurriculum)
        }
    }


    // --- Live Google Sheets Synchronization ---
    // This utilizes a Google Apps Script Web App deployed as API, taking a JSON payload
    // containing students, grades, and attendance data.
    suspend fun syncWithGoogleSheets(
        webAppUrl: String,
        spreadsheetId: String
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            if (webAppUrl.isBlank()) {
                return@withContext Result.failure(Exception("Alamat URL Web App Google Sheets belum dikonfigurasi!"))
            }

            // Prepare local datasets
            val students = allStudents.first()
            val grades = allGrades.first()
            val attendances = allAttendance.first()
            val alumni = allAlumni.first()
            val inquiries = allInquiries.first()

            // Construct JSON Payload
            val payload = JSONObject().apply {
                put("action", "sync_all")
                put("spreadsheetId", spreadsheetId)
                
                val studArr = JSONArray()
                students.forEach { s ->
                    studArr.put(JSONObject().apply {
                        put("nim", s.nim)
                        put("name", s.name)
                        put("gender", s.gender)
                        put("phone", s.phone)
                        put("address", s.address)
                        put("classGroup", s.classGroup)
                        put("status", s.status)
                        put("entryYear", s.entryYear)
                    })
                }
                put("students", studArr)

                val grArr = JSONArray()
                grades.forEach { g ->
                    grArr.put(JSONObject().apply {
                        put("studentNim", g.studentNim)
                        put("subjectName", g.subjectName)
                        put("score", g.score)
                        put("gradeLetter", g.gradeLetter)
                        put("notes", g.notes)
                    })
                }
                put("grades", grArr)

                val attArr = JSONArray()
                attendances.forEach { a ->
                    attArr.put(JSONObject().apply {
                        put("studentNim", a.studentNim)
                        put("date", a.date)
                        put("status", a.status)
                        put("sessionName", a.sessionName)
                    })
                }
                put("attendance", attArr)

                val alumArr = JSONArray()
                alumni.forEach { al ->
                    alumArr.put(JSONObject().apply {
                        put("nim", al.nim)
                        put("name", al.name)
                        put("graduationYear", al.graduationYear)
                        put("currentProfession", al.currentProfession)
                        put("achievement", al.achievement)
                        put("testimony", al.testimony)
                        put("entryYear", al.entryYear)
                    })
                }
                put("alumni", alumArr)

                val inqArr = JSONArray()
                inquiries.forEach { inq ->
                    inqArr.put(JSONObject().apply {
                        put("id", inq.id)
                        put("namaLengkap", inq.name)
                        put("tempatLahir", inq.tempatLahir)
                        put("tanggalLahir", inq.tanggalLahir)
                        put("jenisKelamin", inq.jenisKelamin)
                        put("alamat", inq.alamat)
                        put("kortanKecamatan", inq.kortanKecamatan)
                        put("pendidikanTerakhir", inq.pendidikanTerakhir)
                        put("nomorWa", inq.emailOrPhone)
                        put("namaAyah", inq.namaAyah)
                        put("namaIbu", inq.namaIbu)
                        put("alasanMotivasi", inq.alasanMotivasi)
                        put("interest", inq.interest)
                        put("message", inq.message)
                        put("timestamp", inq.timestamp)
                    })
                }
                put("registrations", inqArr)
                put("inquiries", inqArr)
            }

            val requestBody = payload.toString().toRequestBody("application/json; charset=utf-8".toMediaType())
            val request = Request.Builder()
                .url(webAppUrl)
                .post(requestBody)
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    return@withContext Result.failure(Exception("HTTP Error: ${response.code} ${response.message}"))
                }
                val bodyStr = response.body?.string() ?: ""
                val jsonResponse = JSONObject(bodyStr)
                if (jsonResponse.optString("status") == "success") {
                    val message = jsonResponse.optString("message", "Sinkronisasi berhasil!")
                    val timeStr = java.text.SimpleDateFormat("dd MMM yyyy HH:mm:ss", java.util.Locale.getDefault()).format(java.util.Date())
                    pgtpqDao.insertSetting(AppSetting("last_sync_time", timeStr))
                    return@withContext Result.success(message)
                } else {
                    val errorMsg = jsonResponse.optString("message", "Gagal disinkronkan oleh Google Sheets script.")
                    return@withContext Result.failure(Exception(errorMsg))
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
            return@withContext Result.failure(e)
        }
    }

    // --- Live Firebase Firestore Synchronization ---
    suspend fun syncWithFirebase(): Result<String> = withContext(Dispatchers.IO) {
        try {
            // Check if Firebase is initialized
            try {
                com.google.firebase.FirebaseApp.getInstance()
            } catch (e: IllegalStateException) {
                return@withContext Result.failure(Exception("Firebase SDK belum siap. Pastikan file 'google-services.json' Anda yang valid sudah dimasukkan ke folder 'app' proyek ini."))
            }

            val db = com.google.firebase.firestore.FirebaseFirestore.getInstance()

            // Prepare local datasets
            val students = allStudents.first()
            val grades = allGrades.first()
            val attendances = allAttendance.first()
            val alumni = allAlumni.first()
            val inquiries = allInquiries.first()

            // Sync Students
            students.forEach { s ->
                val data = mapOf(
                    "nim" to s.nim,
                    "name" to s.name,
                    "gender" to s.gender,
                    "phone" to s.phone,
                    "address" to s.address,
                    "classGroup" to s.classGroup,
                    "status" to s.status,
                    "entryYear" to s.entryYear
                )
                db.collection("students").document(s.nim).set(data).awaitTask()
            }

            // Sync Grades
            grades.forEach { g ->
                val data = mapOf(
                    "id" to g.id,
                    "studentNim" to g.studentNim,
                    "subjectName" to g.subjectName,
                    "score" to g.score,
                    "gradeLetter" to g.gradeLetter,
                    "notes" to g.notes
                )
                db.collection("grades").document(g.id.toString()).set(data).awaitTask()
            }

            // Sync Attendance
            attendances.forEach { a ->
                val data = mapOf(
                    "id" to a.id,
                    "studentNim" to a.studentNim,
                    "date" to a.date,
                    "status" to a.status,
                    "sessionName" to a.sessionName
                )
                db.collection("attendance").document(a.id.toString()).set(data).awaitTask()
            }

            // Sync Alumni
            alumni.forEach { al ->
                val data = mapOf(
                    "id" to al.id,
                    "nim" to al.nim,
                    "name" to al.name,
                    "graduationYear" to al.graduationYear,
                    "currentProfession" to al.currentProfession,
                    "achievement" to al.achievement,
                    "testimony" to al.testimony,
                    "entryYear" to al.entryYear
                )
                db.collection("alumni").document(al.id.toString()).set(data).awaitTask()
            }

            // Sync Inquiries
            inquiries.forEach { inq ->
                val data = mapOf(
                    "id" to inq.id,
                    "name" to inq.name,
                    "emailOrPhone" to inq.emailOrPhone,
                    "interest" to inq.interest,
                    "message" to inq.message,
                    "timestamp" to inq.timestamp
                )
                db.collection("inquiries").document(inq.id.toString()).set(data).awaitTask()
            }

            val timeStr = java.text.SimpleDateFormat("dd MMM yyyy HH:mm:ss", java.util.Locale.getDefault()).format(java.util.Date())
            pgtpqDao.insertSetting(AppSetting("last_sync_time", timeStr))

            Result.success("Sinkronisasi Firebase berhasil! Mengunggah ${students.size} Mahasiswa, ${grades.size} Nilai, ${attendances.size} Absensi, ${alumni.size} Alumni, dan ${inquiries.size} Pesan Masuk ke Firestore.")
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure(e)
        }
    }

    suspend fun postSingleRegistrationToSheets(
        webAppUrl: String,
        spreadsheetId: String,
        inquiry: GuestInquiry
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            if (webAppUrl.isBlank()) {
                return@withContext Result.failure(Exception("URL Web App Google Sheets belum disetting"))
            }
            val payload = JSONObject().apply {
                put("action", "add_registration")
                put("spreadsheetId", spreadsheetId)
                put("registration", JSONObject().apply {
                    put("id", inquiry.id)
                    put("namaLengkap", inquiry.name)
                    put("tempatLahir", inquiry.tempatLahir)
                    put("tanggalLahir", inquiry.tanggalLahir)
                    put("jenisKelamin", inquiry.jenisKelamin)
                    put("alamat", inquiry.alamat)
                    put("kortanKecamatan", inquiry.kortanKecamatan)
                    put("pendidikanTerakhir", inquiry.pendidikanTerakhir)
                    put("nomorWa", inquiry.emailOrPhone)
                    put("namaAyah", inquiry.namaAyah)
                    put("namaIbu", inquiry.namaIbu)
                    put("alasanMotivasi", inquiry.alasanMotivasi)
                    put("interest", inquiry.interest)
                    put("timestamp", inquiry.timestamp)
                })
            }
            val requestBody = payload.toString().toRequestBody("application/json; charset=utf-8".toMediaType())
            val request = Request.Builder()
                .url(webAppUrl)
                .post(requestBody)
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    return@withContext Result.failure(Exception("HTTP Error: ${response.code}"))
                }
                val bodyStr = response.body?.string() ?: ""
                val jsonResponse = JSONObject(bodyStr)
                if (jsonResponse.optString("status") == "success") {
                    return@withContext Result.success("Pendaftaran berhasil terkirim ke Google Sheets!")
                } else {
                    val errorMsg = jsonResponse.optString("message", "Tersimpan di HP, namun Google Sheets gagal.")
                    return@withContext Result.failure(Exception(errorMsg))
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
            return@withContext Result.failure(e)
        }
    }

    // Helper to suspend until a Task completes
    private suspend fun <T> com.google.android.gms.tasks.Task<T>.awaitTask(): T = kotlin.coroutines.suspendCoroutine { continuation ->
        addOnCompleteListener { task ->
            if (task.isSuccessful) {
                continuation.resume(task.result)
            } else {
                continuation.resumeWithException(task.exception ?: Exception("Task Firebase Gagal"))
            }
        }
    }
}
