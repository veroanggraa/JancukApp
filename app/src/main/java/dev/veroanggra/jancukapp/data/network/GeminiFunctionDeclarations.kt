package dev.veroanggra.jancukapp.data.network

import com.google.firebase.ai.type.FunctionDeclaration
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.Tool

private val getRideEstimateDeclaration = FunctionDeclaration(
    "getRideEstimate",
    "Membandingkan estimasi jarak dan tarif Gojek, Grab, Maxim, dan Bluebird menuju venue.",
    mapOf(
        "origin" to Schema.string("Lokasi keberangkatan user, misal 'Stasiun Gubeng'."),
        "destination" to Schema.string("Lokasi tujuan; kosongkan untuk default venue DevFest Surabaya.")
    )
)

private val saveSessionNoteDeclaration = FunctionDeclaration(
    "saveSessionNote",
    "Menyimpan rangkuman poin penting dari foto slide materi sesi ke penyimpanan lokal.",
    mapOf(
        "sessionTitle" to Schema.string("Judul topik atau sesi dari slide."),
        "keyPoints" to Schema.array(
            Schema.string("Satu poin penting."),
            description = "3-5 poin penting hasil rangkuman dari foto slide."
        )
    )
)

private val getSessionNotesDeclaration = FunctionDeclaration(
    "getSessionNotes",
    "Mengambil semua catatan sesi yang sudah tersimpan di Jancuk App.",
    emptyMap()
)

private val submitEventFeedbackDeclaration = FunctionDeclaration(
    "submitEventFeedback",
    "Mengirim feedback peserta (nama sesi, rating 1-5, komentar) ke Google Form panitia.",
    mapOf(
        "sessionName" to Schema.string("Nama sesi atau pembicara yang dinilai."),
        "rating" to Schema.integer("Nilai rating dari 1 sampai 5."),
        "comment" to Schema.string("Komentar atau ulasan peserta.")
    )
)

private val loadFeedbackFormDeclaration = FunctionDeclaration(
    "loadFeedbackForm",
    "Membaca pertanyaan & entry ID dari Google Form feedback panitia apa pun, dari URL hasil scan QR code (tidak diketahui strukturnya sebelumnya).",
    mapOf(
        "formUrl" to Schema.string("URL Google Form hasil scan QR code panitia.")
    )
)

private val submitDynamicFeedbackDeclaration = FunctionDeclaration(
    "submitDynamicFeedback",
    "Mengirim jawaban ke Google Form feedback panitia yang strukturnya sudah dibaca lewat loadFeedbackForm, berdasarkan pemetaan entryId ke nilai jawaban.",
    mapOf(
        "formUrl" to Schema.string("URL form, persis sama dari hasil loadFeedbackForm sebelumnya."),
        "formTitle" to Schema.string("Judul form, persis sama dari hasil loadFeedbackForm sebelumnya."),
        "answersJson" to Schema.string(
            "String JSON object yang memetakan entryId (key string) ke nilai jawaban (value string), contoh: {\"2001797947\":\"5\"}."
        )
    )
)

val JANCUK_TOOLS: List<Tool> = listOf(
    Tool.functionDeclarations(
        listOf(
            getRideEstimateDeclaration,
            saveSessionNoteDeclaration,
            getSessionNotesDeclaration,
            submitEventFeedbackDeclaration,
            loadFeedbackFormDeclaration,
            submitDynamicFeedbackDeclaration
        )
    )
)
