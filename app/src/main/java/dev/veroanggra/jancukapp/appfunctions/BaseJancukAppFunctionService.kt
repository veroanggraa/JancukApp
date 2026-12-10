package dev.veroanggra.jancukapp.appfunctions

import androidx.annotation.RequiresApi
import androidx.appfunctions.AppFunctionDeclaration
import androidx.appfunctions.AppFunctionService
import androidx.appfunctions.AppFunctionServiceEntryPoint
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
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

/**
 * Exposes Jancuk App's four local actions to the Android OS (API 36+) so an
 * external app — the Google Gemini app, specifically — can discover and
 * invoke them via Jetpack AppFunctions IPC. This is the "Gemini app calls
 * Jancuk App" half of the brief's bidirectional integration; the other half
 * (Jancuk App -> Gemini app) is the HANDOFF_GEMINI intent in ActionTrigger.
 *
 * KoinComponent + by inject(), not Hilt: Android instantiates the
 * KSP-generated concrete subclass of this service directly from the
 * manifest, outside Koin's own graph — exactly the scenario KoinComponent
 * exists for, and avoids running two DI frameworks side by side.
 */
@RequiresApi(36)
@AppFunctionServiceEntryPoint(
    serviceName = "JancukAppFunctionService",
    appFunctionXmlFileName = "jancuk_app_function_service"
)
abstract class BaseJancukAppFunctionService : AppFunctionService(), KoinComponent {

    private val getRideEstimateUseCase: GetRideEstimateUseCase by inject()
    private val saveSessionNoteUseCase: SaveSessionNoteUseCase by inject()
    private val getSessionNotesUseCase: GetSessionNotesUseCase by inject()
    private val submitEventFeedbackUseCase: SubmitEventFeedbackUseCase by inject()
    private val loadFeedbackFormUseCase: LoadFeedbackFormUseCase by inject()
    private val submitDynamicFeedbackUseCase: SubmitDynamicFeedbackUseCase by inject()

    /**
     * Membandingkan estimasi jarak dan tarif Gojek, Grab, Maxim, dan
     * Bluebird menuju lokasi acara.
     *
     * @param origin Lokasi keberangkatan user, misal "Stasiun Gubeng".
     * @param destination Lokasi tujuan; kosongkan untuk default venue DevFest Surabaya.
     */
    @AppFunctionDeclaration(isDescribedByKDoc = true)
    fun getRideEstimate(origin: String, destination: String): MultiRideEstimateResult =
        getRideEstimateUseCase(origin, destination)

    /**
     * Menyimpan catatan materi sesi konferensi ke database lokal Jancuk App.
     *
     * @param sessionTitle Judul topik atau sesi.
     * @param keyPoints Daftar poin penting hasil rangkuman.
     */
    @AppFunctionDeclaration(isDescribedByKDoc = true)
    suspend fun saveSessionNote(sessionTitle: String, keyPoints: List<String>): NoteSaveResult =
        saveSessionNoteUseCase(sessionTitle, keyPoints)

    /**
     * Mengambil semua catatan sesi yang sudah tersimpan di Jancuk App.
     */
    @AppFunctionDeclaration(isDescribedByKDoc = true)
    suspend fun getSessionNotes(): List<NoteSaveResult> =
        getSessionNotesUseCase()

    /**
     * Mengirim feedback peserta ke Google Form panitia.
     *
     * @param sessionName Nama sesi atau pembicara yang dinilai.
     * @param rating Nilai rating dari 1 sampai 5.
     * @param comment Komentar atau ulasan peserta.
     */
    @AppFunctionDeclaration(isDescribedByKDoc = true)
    suspend fun submitEventFeedback(sessionName: String, rating: Int, comment: String): FeedbackResult =
        submitEventFeedbackUseCase(sessionName, rating, comment)

    /**
     * Membaca pertanyaan & entry ID dari Google Form feedback panitia apa
     * pun, dari URL hasil scan QR code (struktur form tidak diketahui
     * sebelumnya).
     *
     * @param formUrl URL Google Form hasil scan QR code panitia.
     */
    @AppFunctionDeclaration(isDescribedByKDoc = true)
    suspend fun loadFeedbackForm(formUrl: String): DynamicFormSchemaResult =
        loadFeedbackFormUseCase(formUrl)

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
        submitDynamicFeedbackUseCase(formUrl, formTitle, answersJson)
}
