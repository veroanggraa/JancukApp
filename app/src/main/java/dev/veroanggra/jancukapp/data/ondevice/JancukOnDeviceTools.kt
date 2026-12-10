package dev.veroanggra.jancukapp.data.ondevice

import androidx.appfunctions.AppFunctionDeclaration
import dev.veroanggra.jancukapp.domain.model.DynamicFormSchemaResult
import dev.veroanggra.jancukapp.domain.model.DynamicFormSubmitResult
import dev.veroanggra.jancukapp.domain.model.FeedbackResult
import dev.veroanggra.jancukapp.domain.model.MultiRideEstimateResult
import dev.veroanggra.jancukapp.domain.model.NoteSaveResult
import dev.veroanggra.jancukapp.domain.usecase.GetRideEstimateUseCase
import dev.veroanggra.jancukapp.domain.usecase.GetSessionNotesUseCase
import dev.veroanggra.jancukapp.domain.usecase.LoadFeedbackFormUseCase
import dev.veroanggra.jancukapp.domain.usecase.SaveSessionNoteUseCase
import dev.veroanggra.jancukapp.domain.usecase.SubmitDynamicFeedbackUseCase
import dev.veroanggra.jancukapp.domain.usecase.SubmitEventFeedbackUseCase

/**
 * Tool surface for ML Kit's on-device Agent API (AICore / Gemini Nano). A
 * plain class — no AppFunctionService, no manifest entry, no Hilt — the
 * Agent API discovers these in-process via [AppFunctionDeclaration] (see
 * `OnDeviceAgentDataSource`'s `enableAppFunctions(true)` +
 * `addAppFunctionIds(...)`). Delegates to the same domain use cases the
 * cloud path (`AgentRepositoryImpl`) uses, so behavior stays identical
 * regardless of which path actually ran.
 */
class JancukOnDeviceTools(
    private val getRideEstimate: GetRideEstimateUseCase,
    private val saveSessionNote: SaveSessionNoteUseCase,
    private val getSessionNotes: GetSessionNotesUseCase,
    private val submitEventFeedback: SubmitEventFeedbackUseCase,
    private val loadFeedbackForm: LoadFeedbackFormUseCase,
    private val submitDynamicFeedback: SubmitDynamicFeedbackUseCase
) {
    /**
     * Membandingkan estimasi jarak dan tarif Gojek, Grab, Maxim, dan
     * Bluebird menuju lokasi acara.
     *
     * @param origin Lokasi keberangkatan user, misal "Stasiun Gubeng".
     * @param destination Lokasi tujuan; kosongkan untuk default venue DevFest Surabaya.
     */
    @AppFunctionDeclaration(isDescribedByKDoc = true)
    fun getRideEstimate(origin: String, destination: String): MultiRideEstimateResult =
        getRideEstimate.invoke(origin, destination)

    /**
     * Menyimpan rangkuman poin penting dari foto slide materi sesi ke
     * penyimpanan lokal.
     *
     * @param sessionTitle Judul topik atau sesi dari slide.
     * @param keyPoints Daftar poin penting hasil rangkuman (3-5 poin).
     */
    @AppFunctionDeclaration(isDescribedByKDoc = true)
    suspend fun saveSessionNote(sessionTitle: String, keyPoints: List<String>): NoteSaveResult =
        saveSessionNote.invoke(sessionTitle, keyPoints)

    /**
     * Mengambil semua catatan sesi yang sudah tersimpan di Jancuk App.
     */
    @AppFunctionDeclaration(isDescribedByKDoc = true)
    suspend fun getSessionNotes(): List<NoteSaveResult> =
        getSessionNotes.invoke()

    /**
     * Mengirim feedback peserta (nama sesi, rating 1-5, komentar) ke
     * Google Form panitia.
     *
     * @param sessionName Nama sesi atau pembicara yang dinilai.
     * @param rating Nilai rating dari 1 sampai 5.
     * @param comment Komentar atau ulasan peserta.
     */
    @AppFunctionDeclaration(isDescribedByKDoc = true)
    suspend fun submitEventFeedback(sessionName: String, rating: Int, comment: String): FeedbackResult =
        submitEventFeedback.invoke(sessionName, rating, comment)

    /**
     * Membaca pertanyaan & entry ID dari Google Form feedback panitia apa
     * pun, dari URL hasil scan QR code (struktur form tidak diketahui
     * sebelumnya).
     *
     * @param formUrl URL Google Form hasil scan QR code panitia.
     */
    @AppFunctionDeclaration(isDescribedByKDoc = true)
    suspend fun loadFeedbackForm(formUrl: String): DynamicFormSchemaResult =
        loadFeedbackForm.invoke(formUrl)

    /**
     * Mengirim jawaban ke Google Form feedback panitia yang strukturnya
     * sudah dibaca lewat loadFeedbackForm.
     *
     * @param formUrl URL form, persis sama dari hasil loadFeedbackForm.
     * @param formTitle Judul form, persis sama dari hasil loadFeedbackForm.
     * @param answersJson String JSON object yang memetakan entryId ke nilai jawaban.
     */
    @AppFunctionDeclaration(isDescribedByKDoc = true)
    suspend fun submitDynamicFeedback(formUrl: String, formTitle: String, answersJson: String): DynamicFormSubmitResult =
        submitDynamicFeedback.invoke(formUrl, formTitle, answersJson)
}
