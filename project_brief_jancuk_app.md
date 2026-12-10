# Project Brief: J.A.N.C.U.K. App (Jaringan Asisten Cerdas Untuk Konferensi)

## 1. Project Overview & Objective

**J.A.N.C.U.K. (Jaringan Asisten Cerdas Untuk Konferensi)** adalah aplikasi *demo showcase* eksklusif berbasis **Native Android** yang berperan sebagai asisten pintar bagi peserta konferensi DevFest Surabaya. Tujuan utamanya adalah membuktikan dua kapabilitas utama *Agentic Android* modern tanpa ketergantungan pada *WebView*:

1. **In-App Generative UI (Jancuk App $\rightarrow$ Gemini Model $\rightarrow$ A2UI):** Pengguna berinteraksi langsung di dalam Jancuk App, lalu agen mengeksekusi fungsi lokal dan menyusun antarmuka *native* dinamis menggunakan katalog komponen **A2UI Atomic Design** (lihat dokumen pendamping: `brief_a2ui_atomic_catalog.md`).
2. **Bi-Directional Cross-App Integration (Gemini App $\leftrightarrow$ Jancuk App):** Pengguna dapat memerintahkan aplikasi **Google Gemini** di perangkat Android untuk menyimpan maupun membaca ulang catatan di dalam Jancuk App via **Jetpack AppFunctions**, dan sebaliknya Jancuk App dapat meneruskan konteks/pertanyaan lanjutan ke aplikasi Google Gemini via **Cross-App Intent**.

### 1.1. Platform Exclusivity (Why 100% Native Android?)

* **Jetpack AppFunctions (OS-Level IPC):** Memungkinkan aplikasi Google Gemini menemukan dan mengeksekusi fungsi lokal di dalam Jancuk App di *background* secara dua arah (*request–response*).
* **Native Jetpack Compose & A2UI Atomic Catalog:** Merender aliran JSON A2UI menjadi komponen Compose Material 3 dengan gaya visual yang konsisten.
* **Lightweight Hybrid AI Routing:** Mengandalkan **Firebase AI Logic (Gemini Flash)** sebagai jalur utama yang ringan dan stabil di emulator maupun perangkat *non-Tensor*, sekaligus siap memanfaatkan **AICore** saat dijalankan pada perangkat *flagship* yang mendukung.

### 1.2. Target Audience & Demo Environment

* **Primary User (Stage Demo):** Pembicara di atas panggung menggunakan *Android Studio Emulator* (dengan *Firebase AI Logic* dan aplikasi *Google Gemini* terinstal) atau perangkat fisik Android.
* **End-User (Concept):** Peserta DevFest Surabaya (*Arek-arek Dev*) yang membutuhkan perbandingan rute & harga transportasi ke *venue*, pencatatan materi sesi (baik lewat foto *slide* di dalam aplikasi maupun perintah suara lewat Gemini App), serta pengisian *feedback form* otomatis.

### 1.3. Scope & Boundaries

* **In-Scope:**
  * Satu layar utama (*Single-Activity Agent Workspace*) dengan *input bar* (teks + *image picker*).
  * Area *rendering* A2UI dinamis (`A2UISurface`) menggunakan 9 primitif atomic dari `JancukA2UICatalog`.
  * 4 fungsi lokal beranotasi `@AppFunction` (`getRideEstimate`, `saveSessionNote`, `getSessionNotes`, `submitEventFeedback`) untuk mendukung komunikasi baca/tulis dua arah dengan Gemini App.
  * *Cross-App Intent* (`HANDOFF_GEMINI`) dari Jancuk App menuju aplikasi Google Gemini.
  * Dukungan perbandingan *multi-provider ride-hailing* populer di Indonesia (**Gojek, Grab, MyBluebird, dan Maxim**) beserta *intent launcher*-nya.
  * Integrasi langsung ke 1 Google Form publik untuk simulasi *feedback* panitia.
* **Out-of-Scope:**
  * Autentikasi pengguna (Login/Register).
  * Integrasi API *pricing* resmi masing-masing *provider* (menggunakan *deterministic mock calculation* + *Package Launch Intent* agar 100% stabil saat *live demo*).
  * Jadwal lengkap seluruh pembicara DevFest dan halaman pengaturan kompleks.

## 2. Feature Brief & Architecture Diagrams

### 2.1. High-Level Bi-Directional Agentic Architecture

```mermaid
graph TD
    subgraph External_Gemini ["1. Android OS & Google Gemini App"]
        GeminiApp["Google Gemini App\n(com.google.android.apps.bard)"]
        OS_IPC["Android AppFunctions Service\n(OS-Level Discovery & IPC)"]
    end

    subgraph User_Interface ["2. The Stage (Jancuk App UI - Jetpack Compose)"]
        Input["User Input Bar\n(Teks: 'Mau minta bantuan apa, Cuk?' + Photo Picker)"]
        Surface["A2UISurface\n(Dynamic Atomic UI Renderer)"]
        Catalog["JancukA2UICatalog\n(9 Atomic & Molecular Compose Primitives)"]
    end

    subgraph Orchestration_Brain ["3. Orchestration & Model Execution"]
        Runner["AgentRunner + Firebase AI Logic\n(Gemini Flash / Hybrid Router)"]
    end

    subgraph Muscle ["4. The Muscle (Jetpack AppFunctions & Local DB)"]
        F1["@AppFunction\ngetRideEstimate()"]
        F2["@AppFunction\nsaveSessionNote()"]
        F3["@AppFunction\ngetSessionNotes()"]
        F4["@AppFunction\nsubmitEventFeedback()"]
        RoomDB[("Local Room Database\n(Session Notes)")]
    end

    %% Komunikasi Bolak-balik Gemini App <-> Jancuk App
    GeminiApp -- "1. Perintah User ('Simpan / Cek catatan di Jancuk')" --> OS_IPC
    OS_IPC -- "2. Invoke IPC di Background" --> F2 & F3
    F2 & F3 <--> RoomDB
    F2 & F3 -- "3. Return Result Payload" --> OS_IPC
    OS_IPC -- "4. Render Konfirmasi / Daftar Catatan" --> GeminiApp

    %% Handoff Jancuk App -> Gemini App
    Surface -. "Handoff Prompt (Intent.ACTION_SEND)" .-> GeminiApp

    %% In-App Agentic Flow
    Input --> Runner
    Runner <--> F1 & F2 & F3 & F4
    Runner -- "Stream Atomic A2UI JSON" --> Surface
    Catalog -. "Provides Compose Nodes" .-> Surface
```

### 2.2. Mekanisme Komunikasi Dua Arah

| Arah Komunikasi | Mekanisme Teknis | Contoh Alur Demo |
| :--- | :--- | :--- |
| **Gemini App $\rightarrow$ Jancuk App $\rightarrow$ Gemini App** | **Jetpack AppFunctions (`@AppFunction`)** via Android OS IPC. | User berkata di aplikasi Google Gemini: *"Simpan catatan ke Jancuk App: A2UI pakai protokol JSON"* $\rightarrow$ Jancuk App menyimpan ke Room DB dan membalas `NoteSaveResult`. User lalu bertanya: *"Apa saja catatanku di Jancuk App?"* $\rightarrow$ Gemini memanggil `getSessionNotes()` dan menampilkan hasilnya. |
| **Jancuk App $\rightarrow$ Gemini App** | **Android Explicit Share/Prompt Intent** (`Intent.ACTION_SEND` ke `com.google.android.apps.bard`). | Di dalam kartu catatan pada Jancuk App, user menekan tombol **"Tanya Gemini"** (`HANDOFF_GEMINI`) untuk melempar poin rangkuman *slide* langsung ke aplikasi Google Gemini. |
| **Jancuk App $\leftrightarrow$ Gemini Model** | **Firebase AI Logic (`GenerativeModel`)** + **A2UI Protocol**. | User berinteraksi di dalam layar Jancuk App; model memanggil `AppFunctions` dan merakit antarmuka kartu interaktif menggunakan komponen atomic `JancukA2UICatalog`. |

### 2.3. Tiga Skenario Fitur Utama

1. **Multi-Provider Ride & Venue Estimator (`getRideEstimate`):**
   * User menanyakan ongkos transportasi menuju *venue* DevFest Surabaya.
   * Agen memanggil `getRideEstimate(origin, destination)` yang mengembalikan perbandingan tarif **Gojek, Grab, Maxim, dan Bluebird**.
   * UI merakit daftar kartu perbandingan menggunakan komponen atomic A2UI lengkap dengan tombol aksi *Package Launch Intent* (dengan *fallback* ke Google Maps).
2. **Multimodal Slide Note-Taker & Cross-App Sync (`saveSessionNote` & `getSessionNotes`):**
   * User memfoto *slide* presentasi di dalam Jancuk App (atau memberi perintah suara lewat aplikasi Google Gemini).
   * Agen mengekstrak poin penting dan menyimpannya ke Room DB melalui `saveSessionNote()`, lalu merender kartu rangkuman beserta tombol **Salin**, **Bagikan**, dan **Tanya Gemini**.
3. **One-Shot Automated Feedback Submitter (`submitEventFeedback`):**
   * User memberikan penilaian sesi secara kasual (contoh: *"Isikan feedback sesi AICore & A2UI bintang 5, materinya daging pol!"*).
   * Agen memanggil `submitEventFeedback()` yang melakukan *HTTP POST* langsung ke *endpoint* Google Forms panitia dan merender kartu bukti pengiriman.

## 3. Functional & Non-Functional Requirements

### 3.1. Functional Requirements (FR)
* **FR-01 (`getRideEstimate`):** Mengembalikan estimasi jarak, waktu tempuh, serta daftar harga dari Gojek, Grab, MyBluebird, dan Maxim, lalu merender komposisi kartu A2UI dengan tombol peluncur aplikasi terkait.
* **FR-02 (`saveSessionNote` & `getSessionNotes`):** Menyimpan dan membaca kembali catatan sesi ke Room DB baik saat dipanggil dari dalam Jancuk App maupun saat dipicu dari aplikasi Google Gemini via `AppFunctions`.
* **FR-03 (`HANDOFF_GEMINI` Intent):** Memungkinkan pengguna mengirim konteks rangkuman catatan dari Jancuk App langsung ke aplikasi Google Gemini (`com.google.android.apps.bard`).
* **FR-04 (`submitEventFeedback`):** Mengekstrak `sessionName`, `rating` ($1\text{--}5$), dan `comment`, mengirim *HTTP POST* ke Google Forms panitia, dan menampilkan bukti pengiriman via A2UI.

### 3.2. Non-Functional Requirements (NFR)
* **NFR-01 (Demo Reliability):** Estimasi transportasi dan penyimpanan catatan berjalan 100% lokal (*mock/Room DB*) agar bebas dari kegagalan API pihak ketiga saat *live demo*.
* **NFR-02 (Strict UI Guardrails):** Model AI hanya diizinkan menyusun antarmuka dari 9 primitif atomic yang terdaftar pada `JancukA2UICatalog`.
* **NFR-03 (Emulator & Device Compatibility):** Menggunakan **Firebase AI Logic** sebagai jalur inferensi utama agar ringan di laptop/emulator tanpa bergantung pada akselerator NPU fisik.

## 4. Tech Stack & Manifest Configuration

### 4.1. Architecture & Library Matrix

| Layer | Teknologi / Library | Peran dalam Aplikasi |
| :--- | :--- | :--- |
| **Core & Build** | Kotlin 2.1+ & KSP | Bahasa utama dan pemrosesan anotasi untuk *AppFunctions* serta *Room*. |
| **UI & Design** | Jetpack Compose (Material 3) | Membangun *Single-Activity Workspace* dan 9 primitif atomic katalog UI. |
| **Generative UI** | A2UI Compose + Kotlinx Serialization | Merender *stream* protokol JSON atomic dari agen menjadi komponen *Compose*. |
| **Cross-App Tools** | Jetpack AppFunctions (`1.0.0-alpha`) | Mengekspos fungsi baca/tulis lokal ke sistem Android dan aplikasi Google Gemini. |
| **AI Routing** | Firebase AI Logic (Gemini Flash) | Orkestrasi agen, ekstraksi VLM gambar *slide*, dan *tool calling* yang ringan di emulator. |
| **Data & Network** | Room DB & Ktor/Retrofit | Penyimpanan catatan sesi lokal dan pengiriman *HTTP POST* otomatis ke Google Forms. |

### 4.2. Package Visibility (`AndroidManifest.xml`)

```xml
<queries>
    <!-- Aplikasi Google Gemini untuk Cross-App Handoff -->
    <package android:name="com.google.android.apps.bard" />

    <!-- Layanan Ride-Hailing Indonesia -->
    <package android:name="com.gojek.app" />
    <package android:name="com.grabtaxi.passenger" />
    <package android:name="com.seatech.bluebird" />
    <package android:name="com.taxsee.taxsee" />
    <package android:name="com.google.android.apps.maps" />
</queries>
```

### 4.3. AppFunctions & Cross-App Handoff Blueprint (`JancukAgentFunctions.kt`)

```kotlin
package dev.veroanggra.jancukapp.agent

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.appfunctions.AppFunction
import androidx.appfunctions.AppFunctionContext

class JancukAgentFunctions(
    private val noteRepository: NoteRepository,
    private val formClient: GoogleFormClient
) {
    /**
     * Menghitung perbandingan estimasi tarif dan waktu tempuh transportasi online
     * (Gojek, Grab, Maxim, Bluebird) menuju venue DevFest Surabaya.
     */
    @AppFunction
    suspend fun getRideEstimate(
        appFunctionContext: AppFunctionContext,
        origin: String,
        destination: String = "Venue DevFest Surabaya"
    ): MultiRideEstimateResult {
        return RideMockCalculator.calculate(origin, destination)
    }

    /**
     * Menyimpan catatan materi sesi konferensi ke dalam database lokal Jancuk App.
     * Dapat dipanggil langsung dari Jancuk App maupun melalui asisten Google Gemini.
     */
    @AppFunction
    suspend fun saveSessionNote(
        appFunctionContext: AppFunctionContext,
        sessionTitle: String,
        keyPoints: List<String>
    ): NoteSaveResult {
        val id = noteRepository.insertNote(sessionTitle, keyPoints)
        return NoteSaveResult(noteId = id, title = sessionTitle, points = keyPoints, isSaved = true)
    }

    /**
     * Mengambil daftar catatan sesi yang sudah tersimpan di dalam Jancuk App
     * untuk ditampilkan kembali kepada pengguna di Jancuk App atau Google Gemini.
     */
    @AppFunction
    suspend fun getSessionNotes(
        appFunctionContext: AppFunctionContext
    ): List<NoteSaveResult> {
        return noteRepository.getAllNotes()
    }

    /**
     * Mengirimkan form evaluasi/feedback peserta DevFest Surabaya ke Google Forms panitia.
     */
    @AppFunction
    suspend fun submitEventFeedback(
        appFunctionContext: AppFunctionContext,
        sessionName: String,
        rating: Int,
        comment: String
    ): FeedbackResult {
        val success = formClient.postToGoogleForm(sessionName, rating.coerceIn(1, 5), comment)
        return FeedbackResult(
            success = success,
            sessionName = sessionName,
            rating = rating,
            submittedComment = comment
        )
    }
}

fun handoffPromptToGeminiApp(context: Context, promptText: String) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, promptText)
        setPackage("com.google.android.apps.bard")
    }
    try {
        context.startActivity(intent)
    } catch (e: ActivityNotFoundException) {
        Toast.makeText(context, "Aplikasi Google Gemini belum terinstal", Toast.LENGTH_SHORT).show()
    }
}
```

## 5. Implementation Roadmap

* **Phase 1: A2UI Atomic Catalog & Workspace UI**
  * Implementasikan 9 komponen atomic dari `brief_a2ui_atomic_catalog.md` ke dalam `JancukA2UICatalog`.
  * Uji *rendering* setiap skenario menggunakan *mock JSON A2UI*.
* **Phase 2: AppFunctions (Read/Write) & Google Forms Integration**
  * Implementasikan `getRideEstimate`, `saveSessionNote`, `getSessionNotes`, dan `submitEventFeedback` dengan anotasi `@AppFunction`.
  * Uji pemanggilan langsung dari aplikasi **Google Gemini** di emulator/perangkat fisik untuk memastikan komunikasi dua arah berjalan mulus.
* **Phase 3: AgentRunner, Firebase AI Logic & Gemini Handoff Wiring**
  * Hubungkan `AgentRunner` dengan **Firebase AI Logic** menggunakan `JANCUK_SYSTEM_PROMPT`.
  * Uji fitur *handoff* (`HANDOFF_GEMINI`) dari kartu catatan ke aplikasi Google Gemini.
* **Phase 4: Polish & Demo Backup**
  * Rekam video cadangan untuk seluruh alur demo (in-app A2UI maupun cross-app Gemini App).