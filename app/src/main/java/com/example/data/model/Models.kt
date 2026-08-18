package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.io.Serializable

@Entity(tableName = "students")
data class Student(
    @PrimaryKey val nim: String,
    val name: String,
    val gender: String,
    val phone: String,
    val address: String,
    val classGroup: String, // e.g. "Kelas A", "Kelas B"
    val status: String, // "Aktif", "Lulus", "Cuti"
    val avatarUrl: String = "",
    val entryYear: String = "2024"
) : Serializable

@Entity(tableName = "grades")
data class Grade(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val studentNim: String,
    val subjectName: String, // "Tajwid", "Gharib", "Fasholah", "Microteaching", "Metodologi Qiraati"
    val score: Double,
    val gradeLetter: String, // "A", "B", "C", "D", "E"
    val notes: String = ""
) : Serializable

@Entity(tableName = "attendance")
data class Attendance(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val studentNim: String,
    val date: String, // YYYY-MM-DD
    val status: String, // "Hadir", "Sakit", "Izin", "Alpa"
    val sessionName: String // "Pertemuan 1", "Sesi Tajwid", etc.
) : Serializable

@Entity(tableName = "alumni")
data class Alumni(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val nim: String,
    val name: String,
    val graduationYear: Int,
    val currentProfession: String,
    val achievement: String = "",
    val testimony: String = "",
    val entryYear: String = "2021"
) : Serializable

@Entity(tableName = "guest_inquiries")
data class GuestInquiry(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val emailOrPhone: String,
    val interest: String = "Pendaftaran Baru",
    val message: String = "",
    val tempatLahir: String = "",
    val tanggalLahir: String = "",
    val jenisKelamin: String = "",
    val alamat: String = "",
    val kortanKecamatan: String = "",
    val pendidikanTerakhir: String = "",
    val namaAyah: String = "",
    val namaIbu: String = "",
    val alasanMotivasi: String = "",
    val timestamp: Long = System.currentTimeMillis()
) : Serializable

@Entity(tableName = "app_settings")
data class AppSetting(
    @PrimaryKey val key: String,
    val value: String
) : Serializable

@Entity(tableName = "schedules")
data class AcademicSchedule(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val subjectName: String,     // e.g. "Tahsin"
    val instructorName: String,  // e.g. "Ust. Damanhuri"
    val classGroup: String,      // e.g. "Marhalah 1", "Marhalah 2", "Marhalah 3"
    val timeRange: String,       // e.g. "08.00-10.00"
    val executionDate: String    // YYYY-MM-DD
) : Serializable

@Entity(tableName = "lecturers")
data class Lecturer(
    @PrimaryKey val nidn: String,
    val name: String,
    val gender: String,
    val phone: String,
    val status: String = "Aktif" // "Aktif", "Cuti"
) : Serializable

@Entity(tableName = "news_items")
data class NewsItem(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val description: String,
    val imageUrl: String = "",
    val date: String = "",
    val author: String = "Admin PGTPQ",
    val timestamp: Long = System.currentTimeMillis()
) : Serializable

@Entity(tableName = "banners")
data class BannerItem(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val description: String = "",
    val imageUrl: String = "",
    val linkUrl: String = "",
    val orderIndex: Int = 0,
    val isEnabled: Boolean = true
) : Serializable

@Entity(tableName = "curriculum_items")
data class CurriculumItem(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val marhalah: String,           // "Marhalah 1", "Marhalah 2", "Marhalah 3"
    val subjectName: String,        // "Tahsin & Tajwid Al-Qur'an"
    val instructorName: String = "", // "Ust. Damanhuri"
    val scheduleInfo: String = "",  // "Ahad (08.00 - 10.00)"
    val description: String = "",   // "Penguasaan makhraj, sifat huruf & tajwid dasar"
    val orderIndex: Int = 0
) : Serializable


