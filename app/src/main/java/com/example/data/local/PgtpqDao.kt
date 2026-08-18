package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.model.*
import kotlinx.coroutines.flow.Flow

@Dao
interface PgtpqDao {

    // --- Students ---
    @Query("SELECT * FROM students ORDER BY name ASC")
    fun getAllStudents(): Flow<List<Student>>

    @Query("SELECT * FROM students WHERE nim = :nim LIMIT 1")
    suspend fun getStudentByNim(nim: String): Student?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStudent(student: Student)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStudentsBulk(students: List<Student>)

    @Query("DELETE FROM students WHERE nim = :nim")
    suspend fun deleteStudentByNim(nim: String)

    // --- Grades ---
    @Query("SELECT * FROM grades ORDER BY id DESC")
    fun getAllGrades(): Flow<List<Grade>>

    @Query("SELECT * FROM grades WHERE studentNim = :studentNim")
    fun getGradesForStudent(studentNim: String): Flow<List<Grade>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGrade(grade: Grade)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGradesBulk(grades: List<Grade>)

    @Query("DELETE FROM grades WHERE id = :id")
    suspend fun deleteGrade(id: Int)

    // --- Attendance ---
    @Query("SELECT * FROM attendance ORDER BY date DESC, id DESC")
    fun getAllAttendance(): Flow<List<Attendance>>

    @Query("SELECT * FROM attendance WHERE studentNim = :studentNim")
    fun getAttendanceForStudent(studentNim: String): Flow<List<Attendance>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttendance(attendance: Attendance)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttendanceBulk(attendanceList: List<Attendance>)

    @Query("DELETE FROM attendance WHERE id = :id")
    suspend fun deleteAttendance(id: Int)

    // --- Alumni ---
    @Query("SELECT * FROM alumni ORDER BY graduationYear DESC, name ASC")
    fun getAllAlumni(): Flow<List<Alumni>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAlumni(alumni: Alumni)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAlumniBulk(alumniList: List<Alumni>)

    @Query("DELETE FROM alumni WHERE id = :id")
    suspend fun deleteAlumni(id: Int)

    // --- Guest Inquiries ---
    @Query("SELECT * FROM guest_inquiries ORDER BY timestamp DESC")
    fun getAllInquiries(): Flow<List<GuestInquiry>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInquiry(inquiry: GuestInquiry)

    // --- App Settings ---
    @Query("SELECT * FROM app_settings")
    fun getAllSettings(): Flow<List<AppSetting>>

    @Query("SELECT * FROM app_settings WHERE `key` = :key LIMIT 1")
    suspend fun getSettingValue(key: String): AppSetting?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSetting(setting: AppSetting)

    // --- Academic Schedules ---
    @Query("SELECT * FROM schedules ORDER BY executionDate DESC, id ASC")
    fun getAllSchedules(): Flow<List<AcademicSchedule>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSchedule(schedule: AcademicSchedule)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSchedulesBulk(schedules: List<AcademicSchedule>)

    @Query("DELETE FROM schedules WHERE id = :id")
    suspend fun deleteSchedule(id: Int)

    // --- Lecturers (Dosen) ---
    @Query("SELECT * FROM lecturers ORDER BY name ASC")
    fun getAllLecturers(): Flow<List<Lecturer>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLecturer(lecturer: Lecturer)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLecturersBulk(lecturers: List<Lecturer>)

    @Query("DELETE FROM lecturers WHERE nidn = :nidn")
    suspend fun deleteLecturerByNidn(nidn: String)

    // --- News Items (Kabar Terkini) ---
    @Query("SELECT * FROM news_items ORDER BY timestamp DESC")
    fun getAllNews(): Flow<List<NewsItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNews(newsItem: NewsItem)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNewsBulk(newsList: List<NewsItem>)

    @Query("DELETE FROM news_items WHERE id = :id")
    suspend fun deleteNews(id: Int)

    // --- Slider Banners ---
    @Query("SELECT * FROM banners ORDER BY orderIndex ASC, id DESC")
    fun getAllBanners(): Flow<List<BannerItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBanner(banner: BannerItem)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBannersBulk(banners: List<BannerItem>)

    @Query("DELETE FROM banners WHERE id = :id")
    suspend fun deleteBanner(id: Int)

    // --- Kalender Pendidikan / Kurikulum Marhalah ---
    @Query("SELECT * FROM curriculum_items ORDER BY orderIndex ASC, id ASC")
    fun getAllCurriculumItems(): Flow<List<CurriculumItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCurriculumItem(item: CurriculumItem)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCurriculumItemsBulk(items: List<CurriculumItem>)

    @Query("DELETE FROM curriculum_items WHERE id = :id")
    suspend fun deleteCurriculumItem(id: Int)
}


