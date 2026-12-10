package dev.veroanggra.jancukapp.demo

import dev.veroanggra.jancukapp.a2ui.A2UiComponent
import dev.veroanggra.jancukapp.a2ui.A2UiComponent.ActionTrigger
import dev.veroanggra.jancukapp.a2ui.A2UiComponent.BrandIconBadge
import dev.veroanggra.jancukapp.a2ui.A2UiComponent.ColumnGroup
import dev.veroanggra.jancukapp.a2ui.A2UiComponent.MetricRow
import dev.veroanggra.jancukapp.a2ui.A2UiComponent.RowGroup
import dev.veroanggra.jancukapp.a2ui.A2UiComponent.SemanticPill
import dev.veroanggra.jancukapp.a2ui.A2UiComponent.StyledText
import dev.veroanggra.jancukapp.a2ui.A2UiComponent.SurfaceContainer
import dev.veroanggra.jancukapp.a2ui.A2UiComponent.ThinDivider
import dev.veroanggra.jancukapp.a2ui.ContainerVariant
import dev.veroanggra.jancukapp.a2ui.GapSize
import dev.veroanggra.jancukapp.a2ui.RowDistribution
import dev.veroanggra.jancukapp.a2ui.SemanticTone
import dev.veroanggra.jancukapp.a2ui.TextRole
import dev.veroanggra.jancukapp.a2ui.TriggerStyle
import dev.veroanggra.jancukapp.domain.model.AgentReply
import dev.veroanggra.jancukapp.domain.model.NoteSaveResult
import dev.veroanggra.jancukapp.domain.usecase.GetSessionNotesUseCase
import dev.veroanggra.jancukapp.domain.usecase.SaveSessionNoteUseCase

/**
 * Canned, zero-network replies for the rehearsed stage-demo storyline:
 * photograph a slide -> get a note, ask about a term you didn't catch ->
 * get it explained -> ask to save that explanation too, check that a note
 * "handed off" from the Gemini app is already there, and close the day by
 * having several sessions' feedback filled from one sentence.
 *
 * Session notes still go through the real [SaveSessionNoteUseCase] /
 * [GetSessionNotesUseCase] (plain Room reads/writes, nothing network-bound),
 * so that part of the story stays genuinely consistent instead of faked —
 * only the LLM round trip is replaced.
 *
 * Returns null for anything outside the script so [HybridAgentRepositoryImpl]
 * can fall through to the real on-device/cloud agent for off-script
 * questions during a live Q&A.
 */
class DemoScript(
    private val saveSessionNote: SaveSessionNoteUseCase,
    private val getSessionNotes: GetSessionNotesUseCase
) {
    private var lastExplainedTerm: Explanation? = null

    suspend fun match(text: String): AgentReply? {
        val t = text.lowercase()
        return when {
            "halo" in t || "kamu isok opo" in t || "kamu bisa apa" in t -> greetingCard()
            isShowNotesRequest(t) -> notesCard(getSessionNotes())
            isAddExplanationToNoteRequest(t) -> lastExplainedTerm?.let { saveExplanationAsNote(it) }
            isBulkFeedbackRequest(t) -> bulkFeedbackCard(text)
            isSlideCaptureRequest(t) -> slideNoteCard(t)
            else -> explanationFor(t)?.also { lastExplainedTerm = it }?.let { AgentReply.PlainText(it.body) }
        }
    }

    private fun isShowNotesRequest(t: String) =
        ("catat" in t || "catet" in t) && ("tampil" in t || "delok" in t || "lihat" in t || "tunjuk" in t)

    private fun isAddExplanationToNoteRequest(t: String) =
        "tambah" in t && ("catat" in t || "catet" in t)

    private fun isBulkFeedbackRequest(t: String) =
        "puas" in t || (("feedback" in t || "isi" in t) && ("kabeh" in t || "semua" in t))

    private fun isSlideCaptureRequest(t: String) =
        "catat" in t || "catet" in t || "rangkum" in t

    private data class Explanation(val term: String, val body: String)

    private val explanations = listOf(
        Explanation(
            term = "AICore",
            body = "AICore iku layanan sistem Android sing nyimpen lan nganterke model Gemini Nano " +
                "langsung nang HP, dadi AI-ne mlaku on-device tanpa nembak server. Tapi iki mung mlaku " +
                "nang device flagship tertentu (Pixel 8 munggah), emulator karo HP liyane otomatis fallback nang cloud."
        ),
        Explanation(
            term = "A2UI",
            body = "A2UI iku protokol generative UI: model AI ga ngirim kode HTML/JS, tapi ngirim JSON " +
                "deklaratif sing dirender dadi komponen native — koyo kartu-kartu sing muncul nang chat iki."
        ),
        Explanation(
            term = "AppFunctions",
            body = "AppFunctions iku cara Android supaya aplikasi Google Gemini isa nemokke lan manggil " +
                "fungsi lokal nang Jancuk App iki, dadi kowe isok kongkon Gemini simpen utowo wacakno catatan " +
                "tanpa kudu mbukak Jancuk App dhisik."
        )
    )

    private fun explanationFor(t: String): Explanation? {
        val looksLikeQuestion = "opo" in t || "jelasno" in t || "maksud" in t || "artine" in t
        if (!looksLikeQuestion) return null
        return explanations.firstOrNull { it.term.lowercase() in t }
    }

    private suspend fun saveExplanationAsNote(explanation: Explanation): AgentReply {
        val result = saveSessionNote(explanation.term, listOf(explanation.body))
        return singleNoteCard(result)
    }

    private val slideNotes = listOf(
        "aicore" to ("AICore & Gemini Nano" to listOf(
            "Device flagship doang (Pixel 8+), emulator ga iso",
            "Mlaku on-device, privasi lan latency luwih apik",
            "Fallback otomatis nang cloud nek AICore ga available"
        )),
        "a2ui" to ("A2UI Dasar" to listOf(
            "A2UI pakai JSON aman",
            "9 primitif atomic",
            "Digenerate oleh Gemini"
        )),
        "firebase" to ("Firebase AI Logic" to listOf(
            "Satu SDK untuk Gemini Developer API & Vertex AI",
            "Function calling untuk hybrid AppFunctions",
            "Streaming response + multimodal input",
            "App Check melindungi API key di client"
        ))
    )

    private suspend fun slideNoteCard(t: String): AgentReply {
        val (title, points) = slideNotes.firstOrNull { (keyword, _) -> keyword in t }?.second
            ?: ("Catatan Sesi" to listOf("Poin penting wis dicathet soko slide iki"))
        val result = saveSessionNote(title, points)
        return singleNoteCard(result)
    }

    private fun greetingCard(): AgentReply = AgentReply.Structured(
        SurfaceContainer(
            variant = ContainerVariant.SUBTLE,
            children = listOf(
                RowGroup(
                    children = listOf(
                        BrandIconBadge("gemini"),
                        ColumnGroup(
                            gap = GapSize.SMALL,
                            children = listOf(
                                StyledText("Halo, aku J.A.N.C.U.K!", TextRole.TITLE),
                                StyledText("Asisten DevFest Surabaya kamu", TextRole.CAPTION)
                            )
                        )
                    )
                ),
                ThinDivider,
                ColumnGroup(
                    gap = GapSize.SMALL,
                    children = listOf(
                        quickActionRow("route", "Cek ongkos ride-hailing ke venue", "Cek ongkos ride-hailing ke venue DevFest Surabaya dong"),
                        quickActionRow("note", "Catat & rangkum poin materi sesi", "Tampilno kabeh catetan sesi sing wis tak simpen"),
                        quickActionRow("success", "Kirim feedback acara via QR form", "Aku arep ngisi feedback acara, tapi durung scan QR form-e")
                    )
                )
            )
        )
    )

    private fun quickActionRow(brandKey: String, label: String, prompt: String) = RowGroup(
        children = listOf(
            BrandIconBadge(brandKey),
            StyledText(label, TextRole.BODY),
            ActionTrigger(style = TriggerStyle.ICON, intentAction = "SEND_PROMPT", payload = mapOf("text" to prompt))
        )
    )

    private fun singleNoteCard(note: NoteSaveResult): AgentReply = AgentReply.Structured(noteContainer(note))

    private fun notesCard(notes: List<NoteSaveResult>): AgentReply {
        if (notes.isEmpty()) return AgentReply.PlainText("Durung ono catatan sing kesimpen, Cuk.")
        if (notes.size == 1) return AgentReply.Structured(noteContainer(notes.first()))
        return AgentReply.Structured(
            ColumnGroup(gap = GapSize.MEDIUM, children = notes.map { noteContainer(it) })
        )
    }

    private fun noteContainer(note: NoteSaveResult): A2UiComponent {
        val noteText = (listOf(note.title) + note.points).joinToString("\n")
        return SurfaceContainer(
            variant = ContainerVariant.ELEVATED,
            children = listOf(
                RowGroup(
                    children = listOf(
                        BrandIconBadge("note"),
                        StyledText(note.title, TextRole.TITLE),
                        SemanticPill("Tersimpan • #${note.noteId}", SemanticTone.SUCCESS)
                    )
                ),
                ThinDivider,
                ColumnGroup(
                    gap = GapSize.SMALL,
                    children = note.points.map { StyledText("• $it", TextRole.BODY) }
                ),
                RowGroup(
                    distribution = RowDistribution.START,
                    children = listOf(
                        ActionTrigger("Salin Teks", TriggerStyle.TONAL, "COPY_TEXT", mapOf("text" to noteText)),
                        ActionTrigger("Bagikan", TriggerStyle.TONAL, "SHARE_NOTE", mapOf("text" to noteText)),
                        ActionTrigger("Tanya Gemini", TriggerStyle.PRIMARY, "HANDOFF_GEMINI", mapOf("text" to noteText))
                    )
                )
            )
        )
    }

    private val demoSessions = listOf(
        "Keynote Pembukaan",
        "Gemini Nano & Gemma 4",
        "A2UI untuk Android"
    )

    private fun bulkFeedbackCard(userStory: String): AgentReply = AgentReply.Structured(
        SurfaceContainer(
            variant = ContainerVariant.ELEVATED,
            children = listOf(
                RowGroup(
                    children = listOf(
                        BrandIconBadge("success"),
                        ColumnGroup(
                            gap = GapSize.SMALL,
                            children = listOf(
                                StyledText("Feedback Terkirim ke ${demoSessions.size} Sesi!", TextRole.TITLE),
                                StyledText("Tercatat di sistem panitia DevFest", TextRole.CAPTION)
                            )
                        )
                    )
                ),
                ThinDivider,
                ColumnGroup(
                    gap = GapSize.SMALL,
                    children = demoSessions.map { session -> MetricRow(session, "★★★★★ (5/5)") }
                ),
                ThinDivider,
                StyledText("\"${userStory.trim()}\"", TextRole.BODY)
            )
        )
    )
}
