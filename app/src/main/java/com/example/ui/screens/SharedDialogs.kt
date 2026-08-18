package com.example.ui.screens

import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import com.example.R
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.foundation.shape.CircleShape

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AcademicSchedule
import com.example.data.model.Attendance
import com.example.data.model.Grade
import com.example.data.model.Student
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

import android.content.Context
import android.content.Intent
import android.content.ClipboardManager
import android.content.ClipData
import android.widget.Toast
import android.net.Uri
import android.webkit.WebView
import android.webkit.WebViewClient
import android.print.PrintManager
import android.print.PrintAttributes
import androidx.compose.ui.platform.LocalContext
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Refresh
import java.io.File
import java.io.FileOutputStream
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.example.ui.theme.KfgqpcUthmanicFontFamily

val QuranFontFamily = KfgqpcUthmanicFontFamily
val LpmqFontFamily = KfgqpcUthmanicFontFamily


fun calculatePredicateText(score: Double): String {
    val norm = if (score > 4.0) score / 25.0 else score
    return when {
        norm >= 3.50 -> "Mumtaz"
        norm >= 3.15 -> "Jayyid Jiddan"
        norm >= 2.70 -> "Jayyid"
        norm >= 2.00 -> "Maqbul"
        norm >= 1.00 -> "Dha'if"
        else -> "E"
    }
}

fun printTranscriptPdf(
    context: Context,
    student: Student?,
    grades: List<Grade>,
    selectedSemester: String,
    semesterSubjects: List<String>
) {
    val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager
    val name = (student?.name ?: "MUTHIAH").uppercase()
    val nim = student?.nim ?: "072.01.2015"
    val classGroup = student?.classGroup ?: "Marhalah 3"
    val dateStr = SimpleDateFormat("dd MMMM yyyy", Locale("id", "ID")).format(Date())

    val logoBase64 = try {
        context.assets.open("LOGO_PG.png").use { inputStream ->
            val bytes = inputStream.readBytes()
            android.util.Base64.encodeToString(bytes, android.util.Base64.NO_WRAP)
        }
    } catch (e: Exception) {
        ""
    }

    val signatureBase64 = try {
        context.assets.open("tanda tangan terbaru.png").use { inputStream ->
            val bytes = inputStream.readBytes()
            android.util.Base64.encodeToString(bytes, android.util.Base64.NO_WRAP)
        }
    } catch (e: Exception) {
        try {
            context.assets.open("tanda tangan KH.PNG").use { inputStream ->
                val bytes = inputStream.readBytes()
                android.util.Base64.encodeToString(bytes, android.util.Base64.NO_WRAP)
            }
        } catch (e2: Exception) {
            ""
        }
    }

    val studentGrades = grades.filter { it.studentNim == student?.nim }

    var totalScore = 0.0
    var validCount = 0

    val rowsHtml = StringBuilder()
    semesterSubjects.forEachIndexed { index, subject ->
        val g = studentGrades.find { it.subjectName.equals(subject, ignoreCase = true) }
        val scoreVal = g?.score
        val scoreStr = if (scoreVal != null) String.format(Locale.US, "%.2f", scoreVal) else "-"
        val letter = if (scoreVal != null) calculateGradeLetter(scoreVal) else "-"

        if (scoreVal != null) {
            totalScore += scoreVal
            validCount++
        }

        rowsHtml.append("""
            <tr>
                <td style="border: 1.5px solid #000; padding: 15px 8px; text-align: center;">${index + 1}</td>
                <td style="border: 1.5px solid #000; padding: 15px 10px; text-align: center; font-weight: 500;">${subject.uppercase()}</td>
                <td style="border: 1.5px solid #000; padding: 15px 8px; text-align: center;">$scoreStr</td>
                <td style="border: 1.5px solid #000; padding: 15px 8px; text-align: center;">$letter</td>
            </tr>
        """.trimIndent())
    }

    val avgScore = if (validCount > 0) totalScore / validCount else 0.0
    val avgScoreStr = if (validCount > 0) String.format(Locale.US, "%.2f", avgScore) else "-"
    val avgPredicateText = if (validCount > 0) calculatePredicateText(avgScore) else "-"

    val htmlContent = """
        <!DOCTYPE html>
        <html>
        <head>
            <meta charset="utf-8">
            <style>
                @page { size: A4; margin: 12mm 15mm 12mm 15mm; }
                body { font-family: 'Times New Roman', 'Arial', sans-serif; margin: 0; padding: 10px; color: #000; background: #fff; position: relative; }
                .watermark { position: absolute; top: 380px; left: 50%; transform: translateX(-50%); width: 360px; height: 360px; opacity: 0.10; z-index: -1; pointer-events: none; }
                
                .kop-container { position: relative; text-align: center; margin-bottom: 2px; }
                .kop-logo { position: absolute; left: 0px; top: 0px; width: 75px; height: 75px; }
                .kop-title1 { font-size: 13px; font-weight: bold; color: #000; letter-spacing: 0.5px; font-family: 'Arial', sans-serif; }
                .kop-title2 { font-size: 32px; font-weight: 900; color: #000; letter-spacing: 6px; margin: 2px 0; font-family: 'Arial', sans-serif; }
                .kop-title3 { font-size: 13px; font-weight: bold; color: #000; letter-spacing: 0.5px; font-family: 'Arial', sans-serif; }
                .black-bar { background-color: #000; color: #fff; text-align: center; font-size: 9px; font-weight: bold; padding: 4px 5px; margin-top: 6px; margin-bottom: 20px; font-family: 'Arial', sans-serif; }
                
                .transcript-title { text-align: center; font-weight: bold; font-size: 16px; margin-bottom: 25px; letter-spacing: 1px; font-family: 'Arial', sans-serif; }
                
                .info-table { width: 100%; max-width: 380px; margin-bottom: 22px; font-size: 14px; font-weight: bold; border-collapse: collapse; line-height: 1.8; font-family: 'Arial', sans-serif; }
                .info-table td { vertical-align: top; }
                
                table.grades-table { width: 100%; border-collapse: collapse; margin-bottom: 25px; font-size: 13.5px; border: 2px solid #000; font-family: 'Arial', sans-serif; }
                table.grades-table th { background-color: #72A852; color: #000; font-weight: bold; text-align: center; border: 2px solid #000; padding: 14px 10px; font-size: 14px; }
                table.grades-table td { border: 1.5px solid #000; padding: 14px 10px; }
                
                .footer-container { width: 100%; margin-top: 15px; font-size: 12.5px; font-family: 'Arial', sans-serif; }
                .scale-box { float: left; width: 45%; }
                .sig-box { float: right; width: 50%; text-align: center; }
                .scale-table { font-size: 12.5px; font-weight: bold; border-collapse: collapse; line-height: 1.6; margin-top: 6px; }
                .scale-table td { padding-right: 18px; }
            </style>
        </head>
        <body>
            <!-- Background Watermark -->
            <div class="watermark">
                ${if (logoBase64.isNotEmpty()) """<img src="data:image/png;base64,$logoBase64" style="width: 360px; height: 360px; object-fit: contain;" />""" else """
                <svg viewBox="0 0 200 200" width="360" height="360">
                    <circle cx="100" cy="100" r="92" fill="none" stroke="#04AA6D" stroke-width="5"/>
                    <circle cx="100" cy="100" r="80" fill="none" stroke="#04AA6D" stroke-width="2.5"/>
                    <path d="M 50 110 Q 100 80 150 110 M 60 120 Q 100 95 140 120" stroke="#04AA6D" stroke-width="2" fill="none"/>
                    <text x="100" y="52" font-size="9" font-weight="bold" text-anchor="middle" fill="#04AA6D">PENDIDIKAN GURU TAMAN PENDIDIKAN AL-QUR'AN</text>
                    <text x="100" y="105" font-size="32" font-weight="900" text-anchor="middle" fill="#04AA6D">PGTPQ</text>
                    <text x="100" y="158" font-size="11" font-weight="bold" text-anchor="middle" fill="#04AA6D">MABIN LANGITAN</text>
                </svg>
                """}
            </div>

            <div class="kop-container">
                <div class="kop-logo">
                    ${if (logoBase64.isNotEmpty()) """<img src="data:image/png;base64,$logoBase64" style="width: 75px; height: 75px; object-fit: contain;" />""" else """
                    <svg viewBox="0 0 100 100" width="75" height="75">
                        <circle cx="50" cy="50" r="46" fill="#04AA6D" stroke="#025E3B" stroke-width="3"/>
                        <circle cx="50" cy="50" r="38" fill="#FFF" stroke="#04AA6D" stroke-width="2"/>
                        <polygon points="50,22 28,38 72,38" fill="#025E3B"/>
                        <rect x="35" y="38" width="30" height="25" fill="#04AA6D"/>
                        <path d="M 30 65 Q 50 55 70 65 Q 50 75 30 65 Z" fill="#E2E8F0" stroke="#025E3B" stroke-width="1.5"/>
                        <text x="50" y="86" font-size="9" font-weight="bold" text-anchor="middle" fill="#000">PGTPQ</text>
                    </svg>
                    """}
                </div>
                <div class="kop-title1">PENDIDIKAN GURU TAMAN PENDIDIKAN AL-QUR'AN</div>
                <div class="kop-title2">P G T P Q</div>
                <div class="kop-title3">YAYASAN MABIN AN NAHDLIYAH LANGITAN</div>
            </div>

            <div class="black-bar">
                Jln. Raya Babat -Tuban No. 2010, Mandungan, Widang Kec. Widang Kab. Tuban, 62383 email : pgtpqymal@gmail.com
            </div>

            <div class="transcript-title">
                TRANSKRIP NILAI SEMESTER
            </div>

            <table class="info-table">
                <tr>
                    <td width="110">NAMA</td>
                    <td width="15">:</td>
                    <td>$name</td>
                </tr>
                <tr>
                    <td>NIM</td>
                    <td>:</td>
                    <td>$nim</td>
                </tr>
                <tr>
                    <td>KELAS</td>
                    <td>:</td>
                    <td>$classGroup</td>
                </tr>
                <tr>
                    <td>SEMESTER</td>
                    <td>:</td>
                    <td>$selectedSemester</td>
                </tr>
            </table>

            <table class="grades-table">
                <thead>
                    <tr>
                        <th width="10%">NO</th>
                        <th width="52%">MATA KULIAH</th>
                        <th width="19%">NILAI</th>
                        <th width="19%">PREDIKAT</th>
                    </tr>
                </thead>
                <tbody>
                    $rowsHtml
                    <tr style="font-weight: bold; text-align: center;">
                        <td colspan="2" style="border: 2.5px solid #000; padding: 15px 10px; text-align: center;">NILAI RATA-RATA</td>
                        <td style="border: 2.5px solid #000; padding: 15px 10px;">$avgScoreStr</td>
                        <td style="border: 2.5px solid #000; padding: 15px 10px;">$avgPredicateText</td>
                    </tr>
                </tbody>
            </table>

            <div class="footer-container">
                <div class="scale-box">
                    <div style="font-weight: bold; margin-bottom: 6px;">Nilai Bobot Arti :</div>
                    <table class="scale-table">
                        <tr>
                            <td>A : 4,00</td>
                            <td>C+ : 2,30</td>
                        </tr>
                        <tr>
                            <td>A- : 3,70</td>
                            <td>C : 2,00</td>
                        </tr>
                        <tr>
                            <td>B+ : 3,30</td>
                            <td>C- : 1,70</td>
                        </tr>
                        <tr>
                            <td>B : 3,00</td>
                            <td>D : 1,00</td>
                        </tr>
                        <tr>
                            <td>B- : 2,70</td>
                            <td></td>
                        </tr>
                    </table>
                </div>

                <div class="sig-box">
                    <div>Langitan, $dateStr</div>
                    <div style="font-weight: bold; margin-top: 6px;">Mudir PGTPQ Mabin Langitan</div>
                    <div style="height: 110px; display: flex; align-items: center; justify-content: center; margin: 2px 0; position: relative;">
                        ${if (signatureBase64.isNotEmpty()) """
                        <img src="data:image/png;base64,$signatureBase64" style="max-height: 110px; max-width: 280px; height: 105px; object-fit: contain;" />
                        """ else """
                        <svg width="220" height="75" viewBox="0 0 220 75">
                            <!-- Blue Official Stamp -->
                            <g transform="translate(45, 8)">
                                <circle cx="30" cy="30" r="28" stroke="#1D4ED8" stroke-width="2" fill="none" opacity="0.85"/>
                                <circle cx="30" cy="30" r="23" stroke="#1D4ED8" stroke-width="1.2" fill="none" opacity="0.85"/>
                                <path d="M 12 30 Q 30 20 48 30 M 15 35 Q 30 25 45 35" stroke="#1D4ED8" stroke-width="1" fill="none" opacity="0.85"/>
                                <text x="30" y="21" font-size="4.2" text-anchor="middle" fill="#1D4ED8" font-weight="bold">PENDIDIKAN GURU TAMAN</text>
                                <text x="30" y="32" font-size="7" font-weight="900" text-anchor="middle" fill="#1D4ED8">PGTPQ</text>
                                <text x="30" y="42" font-size="4.2" font-weight="bold" text-anchor="middle" fill="#1D4ED8">MABIN LANGITAN</text>
                            </g>
                            <!-- Signature vector -->
                            <path d="M 50 55 C 70 18, 95 8, 115 32 S 160 18, 180 32 C 195 45, 150 62, 130 50" stroke="#000000" stroke-width="2.6" fill="none"/>
                            <path d="M 100 38 L 170 48" stroke="#000000" stroke-width="2.2" fill="none"/>
                        </svg>
                        """}
                    </div>
                    <div style="font-weight: bold; text-decoration: underline; font-size: 13px;">Dr. KH. AHSAN GHOZALI, M.A.</div>
                </div>
            </div>
        </body>
        </html>
    """.trimIndent()

    val webView = WebView(context)
    webView.webViewClient = object : WebViewClient() {
        override fun onPageFinished(view: WebView?, url: String?) {
            if (printManager != null) {
                val printAdapter = webView.createPrintDocumentAdapter("Transkrip_$nim")
                printManager.print("Transkrip_$nim", printAdapter, PrintAttributes.Builder().build())
            }
        }
    }
    webView.loadDataWithBaseURL(null, htmlContent, "text/html", "UTF-8", null)
}

fun calculateGradeLetter(score: Double): String {
    return when {
        score <= 4.0 -> when {
            score >= 3.85 -> "A"
            score >= 3.50 -> "A-"
            score >= 3.15 -> "B+"
            score >= 2.85 -> "B"
            score >= 2.50 -> "B-"
            score >= 2.15 -> "C+"
            score >= 1.85 -> "C"
            score >= 1.35 -> "C-"
            score >= 1.00 -> "D"
            else -> "E"
        }
        else -> when {
            score >= 85.0 -> "A"
            score >= 80.0 -> "A-"
            score >= 75.0 -> "B+"
            score >= 70.0 -> "B"
            score >= 65.0 -> "B-"
            score >= 60.0 -> "C+"
            score >= 55.0 -> "C"
            score >= 50.0 -> "C-"
            score >= 40.0 -> "D"
            else -> "E"
        }
    }
}

data class SubjectScoreInput(
    var subjectName: String,
    var scoreStr: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SemesterGradeTableView(
    students: List<Student>,
    gradesList: List<Grade>,
    initialNim: String = "",
    isEditable: Boolean = false,
    onSaveGrade: ((Grade) -> Unit)? = null,
    onSaveGradesBulk: ((List<Grade>) -> Unit)? = null,
    webAppUrl: String = "",
    modifier: Modifier = Modifier
) {
    var searchNim by remember { mutableStateOf(initialNim) }
    var selectedSemester by remember { mutableStateOf("Semester 1") }
    var semesterDropdownExpanded by remember { mutableStateOf(false) }
    var studentDropdownExpanded by remember { mutableStateOf(false) }

    val matchedStudent = remember(searchNim, students) {
        if (searchNim.isBlank()) students.firstOrNull()
        else students.find { it.nim.contains(searchNim, ignoreCase = true) || it.name.contains(searchNim, ignoreCase = true) } ?: students.firstOrNull()
    }

    val currentNim = matchedStudent?.nim ?: searchNim.ifBlank { "25463" }

    val semesterSubjects = remember(selectedSemester) {
        when (selectedSemester) {
            "Semester 1" -> listOf(
                "Jilid 1-3",
                "Tauhid Tasawuf",
                "Makhorijul Huruf",
                "Manajemen Pengelolaan PBP"
            )
            "Semester 2" -> listOf(
                "Jilid 4-6",
                "Micro Teaching",
                "Teknik Evaluasi PBP",
                "Ujian Lisan"
            )
            "Semester 3" -> listOf(
                "Manajemen Pengelolaan PSQ",
                "Quantum Teaching",
                "Ilmu Tajwid",
                "Psikologi Anak"
            )
            "Semester 4" -> listOf(
                "Waqof Wal Ibtida’",
                "Teknik Evaluasi PSQ",
                "Psikologi Pendidikan",
                "Ujian Lisan"
            )
            "Semester 5" -> listOf(
                "Psikologi Anak",
                "Manajemen Classroom",
                "Ghoroibul Qiro’ah",
                "Ulumul Qur’an"
            )
            "Semester 6" -> listOf(
                "Tafsir",
                "Qiro’ah Sab’ah",
                "Ujian Lisan",
                "Skripsi"
            )
            else -> listOf(
                "Jilid 1-3",
                "Tauhid Tasawuf",
                "Makhorijul Huruf",
                "Manajemen Pengelolaan PBP"
            )
        }
    }

    val studentGrades = remember(gradesList, currentNim) {
        gradesList.filter { it.studentNim == currentNim }
    }

    val editScores = remember(selectedSemester, currentNim, studentGrades) {
        mutableStateMapOf<String, String>().apply {
            semesterSubjects.forEach { sub ->
                val g = studentGrades.find { it.subjectName.equals(sub, ignoreCase = true) }
                if (g != null) {
                    put(sub, if (g.score % 1.0 == 0.0) String.format(Locale.US, "%.2f", g.score) else String.format(Locale.US, "%.2f", g.score))
                }
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Label + Filter Mahasiswa Dropdown
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = "Filter Mahasiswa",
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = Color(0xFF0F172A)
            )

            Box(modifier = Modifier.fillMaxWidth()) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = Color(0xFFF8FAFC),
                    border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { studentDropdownExpanded = true }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = matchedStudent?.let { "${it.name} (${it.nim})" } ?: searchNim.ifBlank { "Pilih Mahasiswa" },
                            fontSize = 14.sp,
                            color = Color(0xFF0F172A)
                        )
                        Icon(
                            imageVector = Icons.Default.KeyboardArrowDown,
                            contentDescription = "Pilih Mahasiswa",
                            tint = Color.DarkGray
                        )
                    }
                }

                DropdownMenu(
                    expanded = studentDropdownExpanded,
                    onDismissRequest = { studentDropdownExpanded = false }
                ) {
                    students.forEach { std ->
                        DropdownMenuItem(
                            text = { Text("${std.name} (${std.nim})", fontSize = 13.sp) },
                            onClick = {
                                searchNim = std.nim
                                studentDropdownExpanded = false
                            }
                        )
                    }
                }
            }
        }

        // 2. Label + Filter Semester Dropdown
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = "Filter Semester",
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = Color(0xFF0F172A)
            )

            Box(modifier = Modifier.fillMaxWidth()) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = Color(0xFFF8FAFC),
                    border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { semesterDropdownExpanded = true }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = selectedSemester,
                            fontSize = 14.sp,
                            color = Color(0xFF0F172A)
                        )
                        Icon(
                            imageVector = Icons.Default.KeyboardArrowDown,
                            contentDescription = "Pilih Semester",
                            tint = Color.DarkGray
                        )
                    }
                }

                DropdownMenu(
                    expanded = semesterDropdownExpanded,
                    onDismissRequest = { semesterDropdownExpanded = false }
                ) {
                    listOf("Semester 1", "Semester 2", "Semester 3", "Semester 4", "Semester 5", "Semester 6").forEach { sem ->
                        DropdownMenuItem(
                            text = { Text(sem, fontSize = 13.sp) },
                            onClick = {
                                selectedSemester = sem
                                semesterDropdownExpanded = false
                            }
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(2.dp))

        // 3. Centered Green Title (Hasil Nilai Semester X)
        Text(
            text = "Hasil Nilai $selectedSemester",
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            color = Color(0xFF04AA6D),
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(2.dp))

        // 4. Bordered Table Layout
        Surface(
            shape = RoundedCornerShape(8.dp),
            border = BorderStroke(1.dp, Color(0xFFCBD5E1)),
            color = Color.White,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Table Header Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFF8FAFC)),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .weight(2.2f)
                            .padding(vertical = 10.dp, horizontal = 12.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Text(
                            text = "Mata Pelajaran",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = Color(0xFF0F172A)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(38.dp)
                            .background(Color(0xFFCBD5E1))
                    )

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .padding(vertical = 10.dp, horizontal = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Angka",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = Color(0xFF0F172A)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(38.dp)
                            .background(Color(0xFFCBD5E1))
                    )

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .padding(vertical = 10.dp, horizontal = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Predikat",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = Color(0xFF0F172A)
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(Color(0xFFCBD5E1))
                )

                // Table Rows
                semesterSubjects.forEachIndexed { index, subject ->
                    val existingGrade = studentGrades.find { it.subjectName.equals(subject, ignoreCase = true) }
                    val currentEditScoreStr = editScores[subject] ?: ""

                    val scoreVal = currentEditScoreStr.toDoubleOrNull() ?: existingGrade?.score
                    val displayScore = when {
                        isEditable && currentEditScoreStr.isNotBlank() -> currentEditScoreStr
                        scoreVal != null -> String.format(Locale.US, "%.2f", scoreVal)
                        else -> "-"
                    }

                    val displayLetter = when {
                        scoreVal != null -> calculateGradeLetter(scoreVal)
                        existingGrade != null -> existingGrade.gradeLetter
                        else -> "-"
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(if (index % 2 == 1) Color(0xFFFAFBFD) else Color.White),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Col 1: Subject Name
                        Box(
                            modifier = Modifier
                                .weight(2.2f)
                                .padding(vertical = 10.dp, horizontal = 12.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            Text(
                                text = subject,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Normal,
                                color = Color(0xFF334155)
                            )
                        }

                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(42.dp)
                                .background(Color(0xFFE2E8F0))
                        )

                        // Col 2: Angka
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .padding(vertical = 6.dp, horizontal = 4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isEditable) {
                                BasicTextField(
                                    value = editScores[subject] ?: "",
                                    onValueChange = { newVal ->
                                        editScores[subject] = newVal
                                    },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    textStyle = LocalTextStyle.current.copy(
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        textAlign = TextAlign.Center,
                                        color = Color(0xFF0F172A)
                                    ),
                                    decorationBox = { innerTextField ->
                                        Box(
                                            modifier = Modifier
                                                .background(Color(0xFFF1F5F9), RoundedCornerShape(4.dp))
                                                .padding(vertical = 4.dp, horizontal = 6.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            if ((editScores[subject] ?: "").isEmpty()) {
                                                Text("-", color = Color.Gray, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                            }
                                            innerTextField()
                                        }
                                    }
                                )
                            } else {
                                Text(
                                    text = displayScore,
                                    fontSize = 13.sp,
                                    fontWeight = if (displayScore != "-") FontWeight.Bold else FontWeight.Normal,
                                    color = if (displayScore != "-") Color(0xFF0F172A) else Color.Gray,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(42.dp)
                                .background(Color(0xFFE2E8F0))
                        )

                        // Col 3: Predikat
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .padding(vertical = 10.dp, horizontal = 4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = displayLetter,
                                fontSize = 13.sp,
                                fontWeight = if (displayLetter != "-") FontWeight.Bold else FontWeight.Normal,
                                color = if (displayLetter != "-") Color(0xFF0F172A) else Color.Gray,
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    if (index < semesterSubjects.size - 1) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(1.dp)
                                .background(Color(0xFFE2E8F0))
                        )
                    }
                }

                // Calculate average & predicate for summary row
                val validScores = semesterSubjects.mapNotNull { sub ->
                    val currentEditScoreStr = editScores[sub] ?: ""
                    val existingGrade = studentGrades.find { it.subjectName.equals(sub, ignoreCase = true) }
                    currentEditScoreStr.toDoubleOrNull() ?: existingGrade?.score
                }
                val avgScoreVal = if (validScores.isNotEmpty()) validScores.average() else 0.0
                val avgScoreDisplay = if (validScores.isNotEmpty()) String.format(Locale.US, "%.2f", avgScoreVal) else "-"
                val avgPredicateDisplay = if (validScores.isNotEmpty()) calculatePredicateText(avgScoreVal) else "-"

                // Summary Row: Rata-Rata Nilai & Predikat Akhir
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(2.dp)
                        .background(Color(0xFFCBD5E1))
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFF1F5F9)),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .weight(2.2f)
                            .padding(vertical = 10.dp, horizontal = 12.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Text(
                            text = "NILAI RATA-RATA",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF0F172A)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(42.dp)
                            .background(Color(0xFFCBD5E1))
                    )

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .padding(vertical = 10.dp, horizontal = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = avgScoreDisplay,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (avgScoreDisplay != "-") Color(0xFF04AA6D) else Color.Gray,
                            textAlign = TextAlign.Center
                        )
                    }

                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(42.dp)
                            .background(Color(0xFFCBD5E1))
                    )

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .padding(vertical = 10.dp, horizontal = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = avgPredicateDisplay,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (avgPredicateDisplay != "-") Color(0xFF04AA6D) else Color.Gray,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }

        val context = LocalContext.current

        // 5. Save Action for Editable Mode (Admin & Dosen) - Prominent position right below table
        if (isEditable && (onSaveGradesBulk != null || onSaveGrade != null)) {
            Button(
                onClick = {
                    val newGrades = semesterSubjects.mapNotNull { sub ->
                        val strVal = editScores[sub] ?: ""
                        val dVal = strVal.toDoubleOrNull()
                        if (dVal != null) {
                            val existing = studentGrades.find { it.subjectName.equals(sub, ignoreCase = true) }
                            Grade(
                                id = existing?.id ?: 0,
                                studentNim = currentNim,
                                subjectName = sub,
                                score = dVal,
                                gradeLetter = calculateGradeLetter(dVal),
                                notes = "Nilai $selectedSemester"
                            )
                        } else null
                    }
                    if (newGrades.isNotEmpty()) {
                        if (onSaveGradesBulk != null) {
                            onSaveGradesBulk(newGrades)
                        } else {
                            newGrades.forEach { onSaveGrade?.invoke(it) }
                        }
                        Toast.makeText(context, "Nilai $selectedSemester untuk ${matchedStudent?.name ?: currentNim} berhasil disimpan!", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(context, "Silakan isi nilai angka terlebih dahulu", Toast.LENGTH_SHORT).show()
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF04AA6D)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Save,
                    contentDescription = "Simpan Nilai",
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Simpan Nilai $selectedSemester",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }
        }

        // 6. Action Buttons: Admin/Dosen see Cetak/Simpan & Google Docs, Mahasiswa see single Unduh Transkrip (PDF)
        if (isEditable) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = {
                        printTranscriptPdf(
                            context = context,
                            student = matchedStudent,
                            grades = gradesList,
                            selectedSemester = selectedSemester,
                            semesterSubjects = semesterSubjects
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0F172A)),
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(vertical = 10.dp, horizontal = 10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.PictureAsPdf,
                        contentDescription = "Cetak PDF",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Cetak / Simpan PDF", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }

                if (webAppUrl.isNotBlank()) {
                    OutlinedButton(
                        onClick = {
                            val targetUrl = if (webAppUrl.contains("?")) "$webAppUrl&action=pdf&nim=$currentNim" else "$webAppUrl?action=pdf&nim=$currentNim"
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(targetUrl))
                            context.startActivity(intent)
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, Color(0xFF04AA6D)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF04AA6D)),
                        contentPadding = PaddingValues(vertical = 10.dp, horizontal = 10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.OpenInNew,
                            contentDescription = "Google Docs PDF",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Google Docs PDF", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        } else {
            // Role Mahasiswa: cetak/simpan pdf dan google docs dihilangkan, cukup dengan unduh transkrip pdf
            Button(
                onClick = {
                    printTranscriptPdf(
                        context = context,
                        student = matchedStudent,
                        grades = gradesList,
                        selectedSemester = selectedSemester,
                        semesterSubjects = semesterSubjects
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF04AA6D)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Download,
                    contentDescription = "Unduh Transkrip PDF",
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Unduh Transkrip (PDF)", fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddGradeDialog(
    students: List<Student>,
    gradeToEdit: Grade? = null,
    onDismiss: () -> Unit,
    onSave: (Grade) -> Unit,
    onSaveMultiple: ((List<Grade>) -> Unit)? = null
) {
    var selectedStudent by remember { mutableStateOf<Student?>(
        gradeToEdit?.let { g -> students.find { it.nim == g.studentNim } } ?: students.firstOrNull()
    ) }
    var studentDropdownExpanded by remember { mutableStateOf(false) }

    // Semester selection
    val semesterList = listOf("Semester 1", "Semester 2", "Semester 3", "Semester 4", "Semester 5", "Semester 6", "Kustom")
    var selectedSemester by remember { mutableStateOf("Semester 1") }
    var semesterDropdownExpanded by remember { mutableStateOf(false) }

    // Helper to get default subject items for selected semester
    fun getPresetSubjects(sem: String): List<SubjectScoreInput> {
        return when (sem) {
            "Semester 1" -> listOf(
                SubjectScoreInput("Jilid 1-3", ""),
                SubjectScoreInput("Tauhid Tasawuf", ""),
                SubjectScoreInput("Makhorijul Huruf", ""),
                SubjectScoreInput("Manajemen Pengelolaan PBP", "")
            )
            "Semester 2" -> listOf(
                SubjectScoreInput("Jilid 4-6", ""),
                SubjectScoreInput("Micro Teaching", ""),
                SubjectScoreInput("Teknik Evaluasi PBP", ""),
                SubjectScoreInput("Ujian Lisan", "")
            )
            "Semester 3" -> listOf(
                SubjectScoreInput("Manajemen Pengelolaan PSQ", ""),
                SubjectScoreInput("Quantum Teaching", ""),
                SubjectScoreInput("Ilmu Tajwid", ""),
                SubjectScoreInput("Psikologi Anak", "")
            )
            "Semester 4" -> listOf(
                SubjectScoreInput("Waqof Wal Ibtida’", ""),
                SubjectScoreInput("Teknik Evaluasi PSQ", ""),
                SubjectScoreInput("Psikologi Pendidikan", ""),
                SubjectScoreInput("Ujian Lisan", "")
            )
            "Semester 5" -> listOf(
                SubjectScoreInput("Psikologi Anak", ""),
                SubjectScoreInput("Manajemen Classroom", ""),
                SubjectScoreInput("Ghoroibul Qiro’ah", ""),
                SubjectScoreInput("Ulumul Qur’an", "")
            )
            "Semester 6" -> listOf(
                SubjectScoreInput("Tafsir", ""),
                SubjectScoreInput("Qiro’ah Sab’ah", ""),
                SubjectScoreInput("Ujian Lisan", ""),
                SubjectScoreInput("Skripsi", "")
            )
            else -> listOf(
                SubjectScoreInput("Mata Pelajaran 1", "")
            )
        }
    }

    // State for subject inputs
    val subjectInputs = remember {
        mutableStateListOf<SubjectScoreInput>().apply {
            if (gradeToEdit != null) {
                add(SubjectScoreInput(
                    subjectName = gradeToEdit.subjectName,
                    scoreStr = if (gradeToEdit.score % 1.0 == 0.0) gradeToEdit.score.toInt().toString() else String.format(Locale.US, "%.2f", gradeToEdit.score)
                ))
            } else {
                addAll(getPresetSubjects("Semester 1"))
            }
        }
    }

    var notes by remember { mutableStateOf(gradeToEdit?.notes ?: "") }

    // Calculate filled valid grades summary
    val validGrades = remember(subjectInputs.toList(), selectedStudent, notes) {
        val std = selectedStudent
        if (std == null) emptyList()
        else {
            subjectInputs.mapNotNull { item ->
                val s = item.scoreStr.toDoubleOrNull()
                if (s != null && item.subjectName.isNotBlank()) {
                    val letter = calculateGradeLetter(s)
                    Grade(
                        id = gradeToEdit?.id ?: 0,
                        studentNim = std.nim,
                        subjectName = item.subjectName,
                        score = s,
                        gradeLetter = letter,
                        notes = notes
                    )
                } else null
            }
        }
    }

    val avgScore = if (validGrades.isNotEmpty()) validGrades.map { it.score }.average() else 0.0
    val avgLetter = calculateGradeLetter(avgScore)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text(
                    text = if (gradeToEdit != null) "Edit Nilai Mahasiswa" else "Input Nilai Semester (Multi-Mapel)",
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp
                )
                Text(
                    text = if (gradeToEdit != null) "Perbarui nilai mata pelajaran" else "Input beberapa nilai mata pelajaran sekaligus per semester",
                    fontSize = 11.sp,
                    color = Color.Gray
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Dropdown untuk Pilih Mahasiswa
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = selectedStudent?.let { "${it.name} (${it.nim})" } ?: "Pilih Mahasiswa",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Mahasiswa") },
                        trailingIcon = {
                            IconButton(onClick = { studentDropdownExpanded = true }) {
                                Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                            }
                        },
                        modifier = Modifier.fillMaxWidth().clickable { studentDropdownExpanded = true }
                    )
                    DropdownMenu(
                        expanded = studentDropdownExpanded,
                        onDismissRequest = { studentDropdownExpanded = false }
                    ) {
                        students.forEach { std ->
                            DropdownMenuItem(
                                text = { Text("${std.name} (${std.nim})", fontSize = 13.sp) },
                                onClick = {
                                    selectedStudent = std
                                    studentDropdownExpanded = false
                                }
                            )
                        }
                    }
                }

                // Dropdown untuk Pilih Semester (hanya tampil jika bukan mode edit single grade)
                if (gradeToEdit == null) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = selectedSemester,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Paket Semester") },
                            trailingIcon = {
                                IconButton(onClick = { semesterDropdownExpanded = true }) {
                                    Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                                }
                            },
                            modifier = Modifier.fillMaxWidth().clickable { semesterDropdownExpanded = true }
                        )
                        DropdownMenu(
                            expanded = semesterDropdownExpanded,
                            onDismissRequest = { semesterDropdownExpanded = false }
                        ) {
                            semesterList.forEach { sem ->
                                DropdownMenuItem(
                                    text = { Text(sem, fontSize = 13.sp) },
                                    onClick = {
                                        selectedSemester = sem
                                        semesterDropdownExpanded = false
                                        subjectInputs.clear()
                                        subjectInputs.addAll(getPresetSubjects(sem))
                                    }
                                )
                            }
                        }
                    }
                }

                Text(
                    text = "Daftar Mata Pelajaran & Nilai:",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(top = 4.dp)
                )

                // Render Subject Rows
                subjectInputs.forEachIndexed { index, item ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Mapel #${index + 1}",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                if (subjectInputs.size > 1) {
                                    IconButton(
                                        onClick = { subjectInputs.removeAt(index) },
                                        modifier = Modifier.size(24.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = "Hapus Baris",
                                            tint = Color.Red,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }

                            // Nama Mata Pelajaran
                            OutlinedTextField(
                                value = item.subjectName,
                                onValueChange = { newName ->
                                    subjectInputs[index] = item.copy(subjectName = newName)
                                },
                                label = { Text("Nama Mata Pelajaran") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )

                            // Skor Angka & Auto-Converted Grade Badge
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = item.scoreStr,
                                    onValueChange = { newScore ->
                                        subjectInputs[index] = item.copy(scoreStr = newScore)
                                    },
                                    label = { Text("Skor (0-100 / 4.00)") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    modifier = Modifier.weight(1.5f)
                                )

                                val sVal = item.scoreStr.toDoubleOrNull()
                                val letter = if (sVal != null) calculateGradeLetter(sVal) else "-"
                                val badgeColor = when {
                                    letter.startsWith("A") -> Color(0xFF16A34A)
                                    letter.startsWith("B") -> Color(0xFF2563EB)
                                    letter.startsWith("C") -> Color(0xFFD97706)
                                    letter == "-" -> Color.Gray
                                    else -> Color(0xFFDC2626)
                                }

                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = badgeColor.copy(alpha = 0.15f),
                                    modifier = Modifier.weight(1f).height(56.dp)
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center,
                                        modifier = Modifier.padding(4.dp)
                                    ) {
                                        Text(text = "Predikat", fontSize = 9.sp, color = Color.Gray)
                                        Text(text = letter, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = badgeColor)
                                    }
                                }
                            }
                        }
                    }
                }

                // Button Tambah Mata Pelajaran (jika bukan mode edit)
                if (gradeToEdit == null) {
                    OutlinedButton(
                        onClick = {
                            subjectInputs.add(SubjectScoreInput("Mata Pelajaran Kustom", ""))
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("+ Tambah Baris Mata Pelajaran", fontSize = 12.sp)
                    }
                }

                // Informational scale hint
                Text(
                    text = "💡 Panduan Skala: 4.00=A, 3.70=A-, 3.30=B+, 3.00=B, 2.70=B-, 2.30=C+, 2.00=C, 1.70=C-, 1.00=D",
                    fontSize = 10.sp,
                    color = Color.Gray
                )

                // Catatan umum
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Catatan / Keterangan Tambahan") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                // Rangkuman Jumlah Nilai & IPK Rata-Rata
                if (validGrades.isNotEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Total ${validGrades.size} Nilai Terisi",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Rata-Rata: ${String.format(Locale.US, "%.2f", avgScore)}",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.primary
                            ) {
                                Text(
                                    text = "Predikat: $avgLetter",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val std = selectedStudent
                    if (std != null && validGrades.isNotEmpty()) {
                        val finalGrades = validGrades.map { it.copy(notes = notes) }
                        if (onSaveMultiple != null) {
                            onSaveMultiple(finalGrades)
                        } else {
                            finalGrades.forEach { onSave(it) }
                        }
                    }
                },
                enabled = selectedStudent != null && validGrades.isNotEmpty()
            ) {
                Text(
                    text = if (gradeToEdit != null) "Simpan Perubahan" else "Simpan ${validGrades.size} Nilai",
                    fontWeight = FontWeight.Bold
                )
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
fun AddAttendanceDialog(
    students: List<Student>,
    onDismiss: () -> Unit,
    onSave: (Attendance) -> Unit
) {
    var selectedStudent by remember { mutableStateOf<Student?>(students.firstOrNull()) }
    var dropdownExpanded by remember { mutableStateOf(false) }
    
    var status by remember { mutableStateOf("Hadir") }
    var statusDropdownExpanded by remember { mutableStateOf(false) }
    val statuses = listOf("Hadir", "Sakit", "Izin", "Alpa")
    
    var sessionName by remember { mutableStateOf("Sesi Kuliah") }
    var sessionDropdownExpanded by remember { mutableStateOf(false) }
    val commonSessions = listOf("Sesi Kuliah", "Tajwid Teori", "Gharib Praktik", "Microteaching", "Fasholah", "Pertemuan Evaluasi")
    
    val todayDate = remember { SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Catat Absen Mahasiswa", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Dropdown Mahasiswa
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = selectedStudent?.let { "${it.name} (${it.nim})" } ?: "Pilih Mahasiswa",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Mahasiswa") },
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
                        students.forEach { std ->
                            DropdownMenuItem(
                                text = { Text("${std.name} (${std.nim})", fontSize = 13.sp) },
                                onClick = {
                                    selectedStudent = std
                                    dropdownExpanded = false
                                }
                            )
                        }
                    }
                }

                // Dropdown Status Kehadiran
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = status,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Status Kehadiran") },
                        trailingIcon = {
                            IconButton(onClick = { statusDropdownExpanded = true }) {
                                Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                            }
                        },
                        modifier = Modifier.fillMaxWidth().clickable { statusDropdownExpanded = true }
                    )
                    DropdownMenu(
                        expanded = statusDropdownExpanded,
                        onDismissRequest = { statusDropdownExpanded = false }
                    ) {
                        statuses.forEach { s ->
                            DropdownMenuItem(
                                text = { Text(s, fontSize = 13.sp) },
                                onClick = {
                                    status = s
                                    statusDropdownExpanded = false
                                }
                            )
                        }
                    }
                }

                // Dropdown Nama Sesi
                Box(modifier = Modifier.fillMaxWidth()) {
                    var inputSessionValue by remember { mutableStateOf(sessionName) }
                    OutlinedTextField(
                        value = sessionName,
                        onValueChange = { 
                            sessionName = it 
                            inputSessionValue = it
                        },
                        label = { Text("Sesi / Pertemuan") },
                        trailingIcon = {
                            IconButton(onClick = { sessionDropdownExpanded = true }) {
                                Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                    DropdownMenu(
                        expanded = sessionDropdownExpanded,
                        onDismissRequest = { sessionDropdownExpanded = false }
                    ) {
                        commonSessions.forEach { cs ->
                            DropdownMenuItem(
                                text = { Text(cs, fontSize = 13.sp) },
                                onClick = {
                                    sessionName = cs
                                    sessionDropdownExpanded = false
                                }
                            )
                        }
                    }
                }

                // Preview Tanggal
                OutlinedTextField(
                    value = todayDate,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Tanggal") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val std = selectedStudent
                    if (std != null) {
                        onSave(
                            Attendance(
                                studentNim = std.nim,
                                date = todayDate,
                                status = status,
                                sessionName = sessionName
                            )
                        )
                    }
                },
                enabled = selectedStudent != null && sessionName.isNotBlank()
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddScheduleDialog(
    onDismiss: () -> Unit,
    onSave: (AcademicSchedule) -> Unit
) {
    var subjectName by remember { mutableStateOf("Tajwid Teori") }
    var subjectDropdownExpanded by remember { mutableStateOf(false) }
    val subjects = listOf("Tajwid Teori", "Gharib wal Musykilat", "Fasholah & Adab", "Microteaching & Magang", "Metodologi Klasikal Qiraati")
    
    var instructorName by remember { mutableStateOf("Ust. H. Abdul Hamid, Lc") }
    var instructorDropdownExpanded by remember { mutableStateOf(false) }
    val instructors = listOf("Ust. H. Abdul Hamid, Lc", "Ustd. Hj. Shofiah, S.Ag", "Ust. M. Ilyas, M.Pd", "Ust. Dr. Ahmad Fauzi")
    
    var classGroup by remember { mutableStateOf("Marhalah 1") }
    var classGroupDropdownExpanded by remember { mutableStateOf(false) }
    val classGroups = listOf("Marhalah 1", "Marhalah 2", "Marhalah 3")
    
    var timeRange by remember { mutableStateOf("08.00-10.00") }
    var startHour by remember { mutableStateOf("08") }
    var startMinute by remember { mutableStateOf("00") }
    var endHour by remember { mutableStateOf("10") }
    var endMinute by remember { mutableStateOf("00") }

    fun updateFromText(text: String) {
        timeRange = text
        try {
            val parts = text.split("-")
            if (parts.size == 2) {
                val startParts = parts[0].trim().split(".")
                if (startParts.size == 2) {
                    if (startParts[0].length <= 2) startHour = startParts[0].padStart(2, '0')
                    if (startParts[1].length <= 2) startMinute = startParts[1].padStart(2, '0')
                }
                val endParts = parts[1].trim().split(".")
                if (endParts.size == 2) {
                    if (endParts[0].length <= 2) endHour = endParts[0].padStart(2, '0')
                    if (endParts[1].length <= 2) endMinute = endParts[1].padStart(2, '0')
                }
            }
        } catch (e: Exception) {
            // Ignore malformed text parsing
        }
    }
    
    // Default to the next Sunday (Hari Ahad)
    val nextSundayDate = remember {
        val cal = java.util.Calendar.getInstance()
        while (cal.get(java.util.Calendar.DAY_OF_WEEK) != java.util.Calendar.SUNDAY) {
            cal.add(java.util.Calendar.DAY_OF_YEAR, 1)
        }
        SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(cal.time)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Tambah Jadwal Kuliah Ahad", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Dropdown Mata Kuliah
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = subjectName,
                        onValueChange = { subjectName = it },
                        label = { Text("Mata Kuliah") },
                        trailingIcon = {
                            IconButton(onClick = { subjectDropdownExpanded = true }) {
                                Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                    DropdownMenu(
                        expanded = subjectDropdownExpanded,
                        onDismissRequest = { subjectDropdownExpanded = false }
                    ) {
                        subjects.forEach { sub ->
                            DropdownMenuItem(
                                text = { Text(sub, fontSize = 13.sp) },
                                onClick = {
                                    subjectName = sub
                                    subjectDropdownExpanded = false
                                }
                            )
                        }
                    }
                }

                // Dropdown Dosen Pengampu
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = instructorName,
                        onValueChange = { instructorName = it },
                        label = { Text("Dosen Pengampu") },
                        trailingIcon = {
                            IconButton(onClick = { instructorDropdownExpanded = true }) {
                                Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                    DropdownMenu(
                        expanded = instructorDropdownExpanded,
                        onDismissRequest = { instructorDropdownExpanded = false }
                    ) {
                        instructors.forEach { inst ->
                            DropdownMenuItem(
                                text = { Text(inst, fontSize = 13.sp) },
                                onClick = {
                                    instructorName = inst
                                    instructorDropdownExpanded = false
                                }
                            )
                        }
                    }
                }

                // Dropdown Marhalah / Kelas
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = classGroup,
                        onValueChange = { classGroup = it },
                        label = { Text("Marhalah / Kelas") },
                        trailingIcon = {
                            IconButton(onClick = { classGroupDropdownExpanded = true }) {
                                Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                    DropdownMenu(
                        expanded = classGroupDropdownExpanded,
                        onDismissRequest = { classGroupDropdownExpanded = false }
                    ) {
                        classGroups.forEach { cg ->
                            DropdownMenuItem(
                                text = { Text(cg, fontSize = 13.sp) },
                                onClick = {
                                    classGroup = cg
                                    classGroupDropdownExpanded = false
                                }
                            )
                        }
                    }
                }

                // Waktu Kuliah Section (Jam Bebas sesuai kebutuhan)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Atur Waktu Kuliah (Bebas)",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    
                    OutlinedTextField(
                        value = timeRange,
                        onValueChange = { updateFromText(it) },
                        label = { Text("Waktu Kuliah (Format: HH.mm-HH.mm)") },
                        leadingIcon = {
                            Icon(Icons.Default.AccessTime, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // START TIME COLUMN
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Jam Mulai", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                // Start Hour Dropdown
                                var shExpanded by remember { mutableStateOf(false) }
                                Box(modifier = Modifier.weight(1f)) {
                                    OutlinedButton(
                                        onClick = { shExpanded = true },
                                        contentPadding = PaddingValues(horizontal = 4.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(startHour, fontSize = 12.sp)
                                        Icon(Icons.Default.ArrowDropDown, contentDescription = null, modifier = Modifier.size(14.dp))
                                    }
                                    DropdownMenu(
                                        expanded = shExpanded,
                                        onDismissRequest = { shExpanded = false },
                                        modifier = Modifier.heightIn(max = 240.dp)
                                    ) {
                                        (0..23).map { String.format("%02d", it) }.forEach { hr ->
                                            DropdownMenuItem(
                                                text = { Text(hr, fontSize = 12.sp) },
                                                onClick = {
                                                    startHour = hr
                                                    shExpanded = false
                                                    timeRange = "$startHour.$startMinute-$endHour.$endMinute"
                                                }
                                            )
                                        }
                                    }
                                }
                                
                                // Start Minute Dropdown
                                var smExpanded by remember { mutableStateOf(false) }
                                Box(modifier = Modifier.weight(1f)) {
                                    OutlinedButton(
                                        onClick = { smExpanded = true },
                                        contentPadding = PaddingValues(horizontal = 4.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(startMinute, fontSize = 12.sp)
                                        Icon(Icons.Default.ArrowDropDown, contentDescription = null, modifier = Modifier.size(14.dp))
                                    }
                                    DropdownMenu(
                                        expanded = smExpanded,
                                        onDismissRequest = { smExpanded = false },
                                        modifier = Modifier.heightIn(max = 240.dp)
                                    ) {
                                        listOf("00", "05", "10", "15", "20", "25", "30", "35", "40", "45", "50", "55").forEach { min ->
                                            DropdownMenuItem(
                                                text = { Text(min, fontSize = 12.sp) },
                                                onClick = {
                                                    startMinute = min
                                                    smExpanded = false
                                                    timeRange = "$startHour.$startMinute-$endHour.$endMinute"
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        
                        // Separator
                        Box(
                            modifier = Modifier.padding(top = 16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("-", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                        }
                        
                        // END TIME COLUMN
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Jam Selesai", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                // End Hour Dropdown
                                var ehExpanded by remember { mutableStateOf(false) }
                                Box(modifier = Modifier.weight(1f)) {
                                    OutlinedButton(
                                        onClick = { ehExpanded = true },
                                        contentPadding = PaddingValues(horizontal = 4.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(endHour, fontSize = 12.sp)
                                        Icon(Icons.Default.ArrowDropDown, contentDescription = null, modifier = Modifier.size(14.dp))
                                    }
                                    DropdownMenu(
                                        expanded = ehExpanded,
                                        onDismissRequest = { ehExpanded = false },
                                        modifier = Modifier.heightIn(max = 240.dp)
                                    ) {
                                        (0..23).map { String.format("%02d", it) }.forEach { hr ->
                                            DropdownMenuItem(
                                                text = { Text(hr, fontSize = 12.sp) },
                                                onClick = {
                                                    endHour = hr
                                                    ehExpanded = false
                                                    timeRange = "$startHour.$startMinute-$endHour.$endMinute"
                                                }
                                            )
                                        }
                                    }
                                }
                                
                                // End Minute Dropdown
                                var emExpanded by remember { mutableStateOf(false) }
                                Box(modifier = Modifier.weight(1f)) {
                                    OutlinedButton(
                                        onClick = { emExpanded = true },
                                        contentPadding = PaddingValues(horizontal = 4.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(endMinute, fontSize = 12.sp)
                                        Icon(Icons.Default.ArrowDropDown, contentDescription = null, modifier = Modifier.size(14.dp))
                                    }
                                    DropdownMenu(
                                        expanded = emExpanded,
                                        onDismissRequest = { emExpanded = false },
                                        modifier = Modifier.heightIn(max = 240.dp)
                                    ) {
                                        listOf("00", "05", "10", "15", "20", "25", "30", "35", "40", "45", "50", "55").forEach { min ->
                                            DropdownMenuItem(
                                                text = { Text(min, fontSize = 12.sp) },
                                                onClick = {
                                                    endMinute = min
                                                    emExpanded = false
                                                    timeRange = "$startHour.$startMinute-$endHour.$endMinute"
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Preview Tanggal Kuliah (Hari Ahad Depan)
                OutlinedTextField(
                    value = nextSundayDate,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Tanggal Pelaksanaan (Hari Ahad)") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (subjectName.isNotBlank() && instructorName.isNotBlank()) {
                        onSave(
                            AcademicSchedule(
                                subjectName = subjectName,
                                instructorName = instructorName,
                                classGroup = classGroup,
                                timeRange = timeRange,
                                executionDate = nextSundayDate
                            )
                        )
                    }
                },
                enabled = subjectName.isNotBlank() && instructorName.isNotBlank()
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
fun PdfRenderView(
    pdfFile: File,
    modifier: Modifier = Modifier
) {
    var bitmaps by remember(pdfFile) { mutableStateOf<List<Bitmap>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(pdfFile) {
        withContext(Dispatchers.IO) {
            try {
                if (!pdfFile.exists() || pdfFile.length() == 0L) {
                    errorMessage = "File PDF tidak ditemukan atau kosong"
                    isLoading = false
                    return@withContext
                }
                val fileDescriptor = ParcelFileDescriptor.open(pdfFile, ParcelFileDescriptor.MODE_READ_ONLY)
                val renderer = PdfRenderer(fileDescriptor)
                val pageCount = renderer.pageCount
                val list = mutableListOf<Bitmap>()
                for (i in 0 until pageCount) {
                    val page = renderer.openPage(i)
                    val bitmap = Bitmap.createBitmap(page.width * 2, page.height * 2, Bitmap.Config.ARGB_8888)
                    page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                    page.close()
                    list.add(bitmap)
                }
                renderer.close()
                fileDescriptor.close()
                bitmaps = list
            } catch (e: Exception) {
                e.printStackTrace()
                errorMessage = "Gagal memproses file PDF: ${e.localizedMessage}"
            } finally {
                isLoading = false
            }
        }
    }

    if (isLoading) {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                CircularProgressIndicator(color = Color(0xFF04AA6D))
                Spacer(modifier = Modifier.height(8.dp))
                Text("Memuat halaman PDF...", fontSize = 13.sp, color = Color.Gray)
            }
        }
    } else if (errorMessage != null) {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(errorMessage ?: "Error", color = Color.Red, fontSize = 13.sp, textAlign = TextAlign.Center)
        }
    } else {
        LazyColumn(
            modifier = modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 16.dp)
        ) {
            items(bitmaps) { bmp ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Image(
                        bitmap = bmp.asImageBitmap(),
                        contentDescription = "Halaman PDF",
                        modifier = Modifier.fillMaxWidth(),
                        contentScale = ContentScale.FillWidth
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WadhifahYaumiyahDialog(
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var fontSize by remember { mutableStateOf(20) }

    val customPdfFile = remember { File(context.filesDir, "wadhifah_custom.pdf") }
    val assetPdfFile = remember { File(context.filesDir, "wadhifah_asset.pdf") }
    
    var hasCustomPdf by remember { mutableStateOf(customPdfFile.exists() && customPdfFile.length() > 0L) }
    var hasAssetPdf by remember { mutableStateOf(assetPdfFile.exists() && assetPdfFile.length() > 0L) }
    var pdfKey by remember { mutableStateOf(System.currentTimeMillis()) }

    LaunchedEffect(Unit) {
        withContext(Dispatchers.IO) {
            try {
                // Check and copy PDF from assets if available
                val assetList = context.assets.list("") ?: emptyArray()
                val targetAssetName = assetList.firstOrNull { it.contains("Wadlifah", ignoreCase = true) || it.contains("Wadhifah", ignoreCase = true) }
                    ?: "Wadlifah Yaumiyah apk.pdf"

                context.assets.open(targetAssetName).use { inputStream ->
                    FileOutputStream(assetPdfFile).use { outputStream ->
                        inputStream.copyTo(outputStream)
                    }
                }
                hasAssetPdf = assetPdfFile.exists() && assetPdfFile.length() > 0L
                pdfKey = System.currentTimeMillis()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    val pdfPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                context.contentResolver.openInputStream(uri)?.use { inputStream ->
                    FileOutputStream(customPdfFile).use { outputStream ->
                        inputStream.copyTo(outputStream)
                    }
                }
                hasCustomPdf = true
                pdfKey = System.currentTimeMillis()
                Toast.makeText(context, "File PDF baru berhasil disisipkan!", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                e.printStackTrace()
                Toast.makeText(context, "Gagal membaca file PDF: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    val activePdfFile = when {
        hasCustomPdf -> customPdfFile
        hasAssetPdf -> assetPdfFile
        else -> null
    }

    val fullArabicText = remember {
        """
بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّحِيمِ

يَآ أَيُّهَا الَّذِينَ آمَنُوا اتَّقُوا اللّٰهَ وَلْتَنْظُرْ نَفْسٌ مَا قَدَّمَتْ لِغَدٍ وَاتَّقُوا اللّٰهَ إِنَّ اللّٰهَ خَبِيرٌ بِمَا تَعْمَلُونَ ﴿١٨﴾

وَلَا تَكُونُوا كَالَّذِينَ نَسُوا اللّٰهَ فَأَنْسَاهُمْ أَنْفُسَهُمْ أُولَٰئِكَ هُمُ الْفَاسِقُونَ ﴿١٩﴾

لَا يَسْتَوِي أَصْحَابُ النَّارِ وَأَصْحَابُ الْجَنَّةِ أَصْحَابُ الْجَنَّةِ هُمُ الْفَائِزُونَ ﴿٢٠﴾

لَوْ أَنْزَلْنَا هٰذَا الْقُرْآنَ عَلَىٰ جَبَلٍ لَرَأَيْتَهُ خَاشِعًا مُتَصَدِّعًا مِنْ خَشْيَةِ اللّٰهِ وَتِلْكَ الْأَمْثَالُ نَضْرِبُهَا لِلنَّاسِ لَعَلَّهُمْ يَتَفَكَّرُونَ ﴿٢١﴾

هُوَ اللّٰهُ الَّذِي لَا إِلٰهَ إِلَّا هُوَ عَالِمُ الْغَيْبِ وَالشَّهَادَةِ هُوَ الرَّحْمٰنُ الرَّحِيمُ ﴿٢٢﴾

هُوَ اللّٰهُ الَّذِي لَا إِلٰهَ إِلَّا هُوَ الْمَلِكُ الْقُدُّوسُ السَّلَامُ الْمُؤْمِنُ الْمُهَيْمِنُ الْعَزِيزُ الْجَبَّارُ الْمُتَكَبِّرُ سُبْحَانَ اللّٰهِ عَمَّا يُشْرِكُونَ ﴿٢٣﴾

هُوَ اللّٰهُ الْخَالِقُ الْبَارِئُ الْمُصَوِّرُ لَهُ الْأَسْمَاءُ الْحُسْنَىٰ يُسَبِّحُ لَهُ مَا فِي السَّمَاوَاتِ وَالْأَرْضِ وَهُوَ الْعَزِيزُ الْحَكِيمُ ﴿٢٤﴾

يَآ أَرْحَمَ الرَّاحِمِينَ إِرْحَمْنَا (٣×)
يَا ذَا الْجَلَالِ وَالْإِكْرَامِ

رَبَّنَا مَا خَلَقْتَ هٰذَا بَاطِلًا سُبْحَانَكَ فَقِنَا عَذَابَ النَّارِ ﴿١٩١﴾

رَبَّنَا إِنَّكَ مَنْ تُدْخِلِ النَّارَ فَقَدْ أَخْزَيْتَهُ وَمَا لِلظَّالِمِينَ مِنْ أَنْصَارٍ ﴿١٩٢﴾

رَبَّنَا إِنَّنَا سَمِعْنَا مُنَادِيًا يُنَادِي لِلإِيمَانِ أَنْ آمِنُوا بِرَبِّكُمْ فَآمَنَّا رَبَّنَا فَاغْفِرْ لَنَا ذُنُوبَنَا وَكَفِّرْ عَنَّا سَيِّئَاتِنَا وَتَوَفَّنَا مَعَ الْأَبْرَارِ (٣×) ﴿١٩٣﴾

رَبَّنَا وَآتِنَا مَا وَعَدْتَنَا عَلَىٰ رُسُلِكَ وَلَا تُخْزِنَا يَوْمَ الْقِيَامَةِ إِنَّكَ لَا تُخْلِفُ الْمِيعَادَ ﴿١٩٤﴾

يَآ أَرْحَمَ الرَّاحِمِينَ إِرْحَمْنَا (٣×)
يَا ذَا الْجَلَالِ وَالْإِكْرَامِ
        """.trimIndent()
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .fillMaxHeight(0.92f),
            shape = RoundedCornerShape(20.dp),
            color = Color(0xFFFAFAFA)
        ) {
            Column(
                modifier = Modifier.fillMaxSize()
            ) {
                // Header
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            brush = androidx.compose.ui.graphics.Brush.horizontalGradient(
                                colors = listOf(Color(0xFF04AA6D), Color(0xFF025E3B))
                            )
                        )
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            val yaumHeaderBitmap = remember(context) {
                                try {
                                    context.assets.open("yaum.PNG").use { inputStream ->
                                        android.graphics.BitmapFactory.decodeStream(inputStream)?.asImageBitmap()
                                    }
                                } catch (e: Exception) {
                                    try {
                                        context.assets.open("yaum.png").use { inputStream ->
                                            android.graphics.BitmapFactory.decodeStream(inputStream)?.asImageBitmap()
                                        }
                                    } catch (e2: Exception) {
                                        null
                                    }
                                }
                            }
                            if (yaumHeaderBitmap != null) {
                                Image(
                                    bitmap = yaumHeaderBitmap,
                                    contentDescription = "Wadhifah Yaumiyah Icon",
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.size(44.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = "Wadhifah Yaumiyah",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp
                                )
                                Text(
                                    text = "PGTPQ Mabin Langitan",
                                    color = Color(0xFFE2E8F0),
                                    fontSize = 12.sp
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            if (activePdfFile == null) {
                                IconButton(
                                    onClick = { if (fontSize > 14) fontSize -= 2 },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Text("A-", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                }
                                IconButton(
                                    onClick = { if (fontSize < 32) fontSize += 2 },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Text("A+", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                }
                            }
                            IconButton(
                                onClick = onDismiss,
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(Icons.Default.Close, contentDescription = "Tutup", tint = Color.White)
                            }
                        }
                    }
                }

                // Main Content View (PDF or Text)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    if (activePdfFile != null) {
                        key(pdfKey, activePdfFile.path) {
                            PdfRenderView(pdfFile = activePdfFile)
                        }
                    } else {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                        ) {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(20.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = fullArabicText,
                                        fontSize = fontSize.sp,
                                        lineHeight = (fontSize * 1.85).sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color(0xFF0F172A),
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                }

                // Bottom Actions Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White)
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = onDismiss,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF04AA6D)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Tutup", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KhizibKhofiDialog(
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val assetPdfFile = remember { File(context.filesDir, "khizib_khofi_asset.pdf") }
    var hasAssetPdf by remember { mutableStateOf(assetPdfFile.exists() && assetPdfFile.length() > 0L) }
    var pdfKey by remember { mutableStateOf(System.currentTimeMillis()) }

    LaunchedEffect(Unit) {
        withContext(Dispatchers.IO) {
            try {
                val assetList = context.assets.list("") ?: emptyArray()
                val targetAssetName = assetList.firstOrNull { 
                    it.contains("Khizib", ignoreCase = true) || it.contains("Hizib", ignoreCase = true) || it.contains("Khofi", ignoreCase = true)
                } ?: "Khizib Khofi apk.pdf"

                context.assets.open(targetAssetName).use { inputStream ->
                    FileOutputStream(assetPdfFile).use { outputStream ->
                        inputStream.copyTo(outputStream)
                    }
                }
                hasAssetPdf = assetPdfFile.exists() && assetPdfFile.length() > 0L
                pdfKey = System.currentTimeMillis()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .fillMaxHeight(0.92f),
            shape = RoundedCornerShape(20.dp),
            color = Color(0xFFFAFAFA)
        ) {
            Column(
                modifier = Modifier.fillMaxSize()
            ) {
                // Header
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            brush = androidx.compose.ui.graphics.Brush.horizontalGradient(
                                colors = listOf(Color(0xFF04AA6D), Color(0xFF025E3B))
                            )
                        )
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            val khizibHeaderBitmap = remember(context) {
                                try {
                                    context.assets.open("khizib.PNG").use { inputStream ->
                                        android.graphics.BitmapFactory.decodeStream(inputStream)?.asImageBitmap()
                                    }
                                } catch (e: Exception) {
                                    try {
                                        context.assets.open("khizib.png").use { inputStream ->
                                            android.graphics.BitmapFactory.decodeStream(inputStream)?.asImageBitmap()
                                        }
                                    } catch (e2: Exception) {
                                        null
                                    }
                                }
                            }
                            if (khizibHeaderBitmap != null) {
                                Image(
                                    bitmap = khizibHeaderBitmap,
                                    contentDescription = "Khizib Khofi Icon",
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.size(44.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = "Khizib Khofi",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp
                                )
                                Text(
                                    text = "PGTPQ Mabin Langitan",
                                    color = Color(0xFFE2E8F0),
                                    fontSize = 12.sp
                                )
                            }
                        }

                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(Icons.Default.Close, contentDescription = "Tutup", tint = Color.White)
                        }
                    }
                }

                // Main Content View (PDF)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    if (hasAssetPdf && assetPdfFile.exists()) {
                        key(pdfKey, assetPdfFile.path) {
                            PdfRenderView(pdfFile = assetPdfFile)
                        }
                    } else {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = Color(0xFF04AA6D))
                        }
                    }
                }

                // Bottom Actions Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White)
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = onDismiss,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF04AA6D)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Tutup", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SuratPilihanDialog(
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var selectedSurah by remember { mutableStateOf<String?>(null) }
    var fontSize by remember { mutableStateOf(20) }

    val surahList = listOf(
        Triple("Surat Yasin", "Surah ke-36 • 83 Ayat", "Keutamaan: Jantung Al-Qur'an & Penentram Hati"),
        Triple("Surat Al-Waqi'ah", "Surah ke-56 • 96 Ayat", "Keutamaan: Pembuka Rezeki & Keberkahan"),
        Triple("Surat Al-Mulk", "Surah ke-67 • 30 Ayat", "Keutamaan: Pelindung Siksa Kubur"),
        Triple("Surat Al-Kahfi", "Surah ke-18 • 110 Ayat", "Keutamaan: Cahaya di Antara Dua Jum'at"),
        Triple("Surat Ar-Rahman", "Surah ke-55 • 78 Ayat", "Keutamaan: Pengingat Nikmat Allah SWT")
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            shape = RoundedCornerShape(20.dp),
            color = Color.White
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF1B7A4E))
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (selectedSurah != null) {
                            IconButton(
                                onClick = { selectedSurah = null },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Default.ArrowBack,
                                    contentDescription = "Kembali",
                                    tint = Color.White
                                )
                            }
                        } else {
                            val suratHeaderBitmap = remember(context) {
                                try {
                                    context.assets.open("surat.PNG").use { inputStream ->
                                        android.graphics.BitmapFactory.decodeStream(inputStream)?.asImageBitmap()
                                    }
                                } catch (e: Exception) {
                                    try {
                                        context.assets.open("surat.png").use { inputStream ->
                                            android.graphics.BitmapFactory.decodeStream(inputStream)?.asImageBitmap()
                                        }
                                    } catch (e2: Exception) {
                                        null
                                    }
                                }
                            }
                            if (suratHeaderBitmap != null) {
                                Image(
                                    bitmap = suratHeaderBitmap,
                                    contentDescription = "Surat Pilihan Icon",
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.size(44.dp)
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.2f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Bookmark,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }

                        Column {
                            Text(
                                text = selectedSurah ?: "Surat Pilihan",
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                color = Color.White
                            )
                            Text(
                                text = if (selectedSurah != null) "Ayat 1 s/d Selesai (Lengkap)" else "Pilih Surat Utama",
                                fontSize = 11.sp,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Tutup",
                            tint = Color.White
                        )
                    }
                }

                if (selectedSurah == null) {
                    // SELECTION VIEW (3 CHOICES)
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = "Silakan pilih surat yang ingin dibaca:",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF64748B)
                        )

                        surahList.forEachIndexed { index, (name, detail, virtue) ->
                            val greenBorder = Color(0xFF86EFAC)
                            val greenBadge = Color(0xFF22C55E)
                            val greenText = Color(0xFF16A34A)

                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        selectedSurah = name
                                        Toast.makeText(context, "Membuka $name lengkap", Toast.LENGTH_SHORT).show()
                                    },
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                border = BorderStroke(1.5.dp, greenBorder),
                                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(CircleShape)
                                            .background(greenBadge),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "${index + 1}",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 18.sp,
                                            color = Color.White
                                        )
                                    }

                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = name,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 17.sp,
                                            color = Color(0xFF0F172A)
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = detail,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = greenText
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = virtue,
                                            fontSize = 11.sp,
                                            color = Color(0xFF475569)
                                        )
                                    }

                                    Icon(
                                        imageVector = Icons.Default.ChevronRight,
                                        contentDescription = null,
                                        tint = greenText
                                    )
                                }
                            }
                        }
                    }
                } else {
                    // READING VIEW FOR SELECTED SURAH (COMPLETE VERSES 1 TO END)
                    val versesList = when (selectedSurah) {
                        "Surat Yasin" -> SuratPilihanData.yasinVerses
                        "Surat Al-Waqi'ah" -> SuratPilihanData.waqiahVerses
                        "Surat Al-Mulk" -> SuratPilihanData.mulkVerses
                        "Surat Al-Kahfi" -> SuratPilihanData.kahfiVerses
                        "Surat Ar-Rahman" -> SuratPilihanData.rahmanVerses
                        else -> SuratPilihanData.yasinVerses
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(12.dp)
                    ) {
                        // Font Size Controls & Total Info
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFFF1F5F9), RoundedCornerShape(12.dp))
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Lengkap: ${versesList.size} Ayat",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1B7A4E)
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("Teks:", fontSize = 11.sp, color = Color(0xFF475569))
                                IconButton(onClick = { if (fontSize > 16) fontSize -= 2 }) {
                                    Text("A-", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                }
                                Text("$fontSize sp", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                IconButton(onClick = { if (fontSize < 32) fontSize += 2 }) {
                                    Text("A+", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        val abjadFontSize = (fontSize * 0.62f).coerceAtLeast(13f)
                        val terjemahFontSize = (fontSize * 0.60f).coerceAtLeast(13f)
                        val arabicFontSize = abjadFontSize * 1.50f
                        val basmalahFontSize = arabicFontSize * 1.15f

                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                            contentPadding = PaddingValues(bottom = 16.dp)
                        ) {
                            // Basmalah Header
                            item {
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFBEB)),
                                    border = BorderStroke(1.dp, Color(0xFFFDE68A)),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(14.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                         Text(
                                            text = "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ",
                                            fontFamily = QuranFontFamily,
                                            fontSize = basmalahFontSize.sp,
                                            lineHeight = (basmalahFontSize * 2.3f).sp,
                                            fontWeight = FontWeight.Normal,
                                            color = Color(0xFF92400E),
                                            modifier = Modifier.padding(vertical = 4.dp)
                                        )
                                    }
                                }
                            }

                            // All Verses
                            items(versesList, key = { it.number }) { verse ->
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
                                    border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(28.dp)
                                                    .clip(CircleShape)
                                                    .background(Color(0xFF1B7A4E)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = "${verse.number}",
                                                    color = Color.White,
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }

                                            Text(
                                                text = "Ayat ${verse.number}",
                                                fontSize = 11.sp,
                                                color = Color(0xFF64748B),
                                                fontWeight = FontWeight.Medium
                                            )
                                        }

                                        Text(
                                            text = verse.arabic,
                                            fontFamily = QuranFontFamily,
                                            fontSize = arabicFontSize.sp,
                                            fontWeight = FontWeight.Normal,
                                            color = Color(0xFF0F172A),
                                            textAlign = TextAlign.End,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 6.dp),
                                            lineHeight = (arabicFontSize * 2.35f).sp
                                        )

                                        if (verse.latin.isNotBlank()) {
                                            Text(
                                                text = verse.latin,
                                                fontSize = abjadFontSize.sp,
                                                color = Color(0xFF0284C7),
                                                fontStyle = FontStyle.Italic,
                                                lineHeight = (abjadFontSize * 1.4f).sp
                                            )
                                        }

                                        if (verse.translation.isNotBlank()) {
                                            Text(
                                                text = verse.translation,
                                                fontSize = terjemahFontSize.sp,
                                                color = Color(0xFF334155),
                                                lineHeight = (terjemahFontSize * 1.45f).sp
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JuzAmmaDialog(
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var selectedSurahNumber by remember { mutableStateOf<Int?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var fontSize by remember { mutableStateOf(20) }

    val allSurahs = remember { JuzAmmaData.surahList }
    val filteredSurahs = remember(searchQuery) {
        if (searchQuery.isBlank()) {
            allSurahs
        } else {
            allSurahs.filter { 
                it.name.contains(searchQuery, ignoreCase = true) || 
                it.detail.contains(searchQuery, ignoreCase = true) ||
                it.subtitle.contains(searchQuery, ignoreCase = true) ||
                it.number.toString().contains(searchQuery)
            }
        }
    }

    val selectedSurahItem = remember(selectedSurahNumber) {
        allSurahs.find { it.number == selectedSurahNumber }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            shape = RoundedCornerShape(20.dp),
            color = Color.White
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF1B7A4E))
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (selectedSurahItem != null) {
                            IconButton(
                                onClick = { selectedSurahNumber = null },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Default.ArrowBack,
                                    contentDescription = "Kembali",
                                    tint = Color.White
                                )
                            }
                        } else {
                            val juzHeaderBitmap = remember(context) {
                                try {
                                    context.assets.open("juz.PNG").use { inputStream ->
                                        android.graphics.BitmapFactory.decodeStream(inputStream)?.asImageBitmap()
                                    }
                                } catch (e: Exception) {
                                    try {
                                        context.assets.open("juz.png").use { inputStream ->
                                            android.graphics.BitmapFactory.decodeStream(inputStream)?.asImageBitmap()
                                        }
                                    } catch (e2: Exception) {
                                        null
                                    }
                                }
                            }
                            if (juzHeaderBitmap != null) {
                                Image(
                                    bitmap = juzHeaderBitmap,
                                    contentDescription = "Juz Amma Icon",
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.size(44.dp)
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.2f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Bookmark,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }

                        Column {
                            Text(
                                text = selectedSurahItem?.name ?: "Juz 'Amma (Juz 30)",
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                color = Color.White
                            )
                            Text(
                                text = if (selectedSurahItem != null) "Ayat 1 s/d Selesai (Lengkap)" else "Surat An-Naba' s/d An-Nas (37 Surat)",
                                fontSize = 11.sp,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Tutup",
                            tint = Color.White
                        )
                    }
                }

                if (selectedSurahItem == null) {
                    // SELECTION LIST VIEW (MATCHES SURAT PILIHAN GREEN CARDS)
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Search bar
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text("Cari surat di Juz 'Amma...", fontSize = 13.sp) },
                            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Color(0xFF16A34A)) },
                            trailingIcon = {
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { searchQuery = "" }) {
                                        Icon(Icons.Default.Close, contentDescription = "Clear", tint = Color.Gray)
                                    }
                                }
                            },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFF16A34A),
                                unfocusedBorderColor = Color(0xFFCBD5E1)
                            )
                        )

                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            contentPadding = PaddingValues(bottom = 16.dp)
                        ) {
                            items(filteredSurahs, key = { it.number }) { surah ->
                                val greenBorder = Color(0xFF86EFAC)
                                val greenBadge = Color(0xFF22C55E)
                                val greenText = Color(0xFF16A34A)

                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            selectedSurahNumber = surah.number
                                            Toast.makeText(context, "Membuka ${surah.name} lengkap", Toast.LENGTH_SHORT).show()
                                        },
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = Color.White),
                                    border = BorderStroke(1.5.dp, greenBorder),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(16.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(44.dp)
                                                .clip(CircleShape)
                                                .background(greenBadge),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "${surah.number}",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 15.sp,
                                                color = Color.White
                                            )
                                        }

                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = surah.name,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 17.sp,
                                                color = Color(0xFF0F172A)
                                            )
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = surah.detail,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = greenText
                                            )
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = surah.subtitle,
                                                fontSize = 11.sp,
                                                color = Color(0xFF475569)
                                            )
                                        }

                                        Icon(
                                            imageVector = Icons.Default.ChevronRight,
                                            contentDescription = null,
                                            tint = greenText
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else {
                    // READING VIEW FOR SELECTED SURAH
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(12.dp)
                    ) {
                        // Font controls & verse count
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFFF1F5F9), RoundedCornerShape(12.dp))
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Lengkap: ${selectedSurahItem.verses.size} Ayat",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1B7A4E)
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("Teks:", fontSize = 11.sp, color = Color(0xFF475569))
                                IconButton(onClick = { if (fontSize > 16) fontSize -= 2 }) {
                                    Text("A-", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                }
                                Text("$fontSize sp", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                IconButton(onClick = { if (fontSize < 32) fontSize += 2 }) {
                                    Text("A+", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        val abjadFontSize = (fontSize * 0.62f).coerceAtLeast(13f)
                        val terjemahFontSize = (fontSize * 0.60f).coerceAtLeast(13f)
                        val arabicFontSize = abjadFontSize * 1.50f
                        val basmalahFontSize = arabicFontSize * 1.15f

                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                            contentPadding = PaddingValues(bottom = 16.dp)
                        ) {
                            // Basmalah Header
                            item {
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFBEB)),
                                    border = BorderStroke(1.dp, Color(0xFFFDE68A)),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(14.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ",
                                            fontFamily = QuranFontFamily,
                                            fontSize = basmalahFontSize.sp,
                                            lineHeight = (basmalahFontSize * 2.3f).sp,
                                            fontWeight = FontWeight.Normal,
                                            color = Color(0xFF92400E),
                                            modifier = Modifier.padding(vertical = 4.dp)
                                        )
                                    }
                                }
                            }

                            // Verses List
                            items(selectedSurahItem.verses, key = { it.number }) { verse ->
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
                                    border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(28.dp)
                                                    .clip(CircleShape)
                                                    .background(Color(0xFF1B7A4E)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = "${verse.number}",
                                                    color = Color.White,
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }

                                            Text(
                                                text = "Ayat ${verse.number}",
                                                fontSize = 11.sp,
                                                color = Color(0xFF64748B),
                                                fontWeight = FontWeight.Medium
                                            )
                                        }

                                        Text(
                                            text = verse.arabic,
                                            fontFamily = QuranFontFamily,
                                            fontSize = arabicFontSize.sp,
                                            fontWeight = FontWeight.Normal,
                                            color = Color(0xFF0F172A),
                                            textAlign = TextAlign.End,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 6.dp),
                                            lineHeight = (arabicFontSize * 2.35f).sp
                                        )

                                        if (verse.latin.isNotBlank()) {
                                            Text(
                                                text = verse.latin,
                                                fontSize = abjadFontSize.sp,
                                                color = Color(0xFF0284C7),
                                                fontStyle = FontStyle.Italic,
                                                lineHeight = (abjadFontSize * 1.4f).sp
                                            )
                                        }

                                        if (verse.translation.isNotBlank()) {
                                            Text(
                                                text = verse.translation,
                                                fontSize = terjemahFontSize.sp,
                                                color = Color(0xFF334155),
                                                lineHeight = (terjemahFontSize * 1.45f).sp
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
