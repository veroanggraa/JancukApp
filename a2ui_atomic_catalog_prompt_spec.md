# A2UI Component Catalog & Design Brief: J.A.N.C.U.K. App

## 1. Filosofi Desain A2UI: Atomic Composable Catalog

Untuk memenuhi standar keamanan dan konsistensi UI (**NFR-02**) tanpa membatasi kreativitas *generative layout* dari agen, `JancukA2UICatalog` dirancang menggunakan pendekatan **Atomic Design** (*Layout Containers*, *Atoms*, dan *Molecules*).

* **Tugas Developer (Klien):** Menyediakan 9 primitif komponen *native* Jetpack Compose yang sudah diberi *styling* khas **J.A.N.C.U.K. App** (warna *brand*, *corner radius*, hierarki tipografi, dan *intent handler*).
* **Tugas Agen (AI):** Memetakan data kembalian dari `@AppFunction` (`getRideEstimate`, `saveSessionNote`, `getSessionNotes`, `submitEventFeedback`) ke dalam pohon komposisi JSON A2UI secara dinamis.

---

## 2. Daftar Komponen Katalog (`JancukA2UICatalog`)

### 2.1. Layout Containers (Kerangka Tata Letak)
| Nama Komponen | Properti JSON | Fungsi & Aturan Visual |
| :--- | :--- | :--- |
| `SurfaceContainer` | `variant` (`ELEVATED`, `OUTLINED`, `SUBTLE`), `children` | Pembungkus utama dengan `RoundedCornerShape(16.dp)` dan `padding(14.dp)`. Tidak dibungkus *chat bubble* abu-abu lagi agar tidak terjadi *nested box*. |
| `RowGroup` | `distribution` (`START`, `SPACE_BETWEEN`), `children` | Menyusun elemen secara horizontal dengan `verticalAlignment = CenterVertically` dan jarak standar `8.dp`. |
| `ColumnGroup` | `gap` (`SMALL`, `MEDIUM`), `children` | Menyusun elemen secara vertikal dengan jarak konsisten (`6.dp` atau `12.dp`). |

### 2.2. Atoms (Elemen Terkecil)
| Nama Komponen | Properti JSON | Fungsi & Aturan Visual |
| :--- | :--- | :--- |
| `StyledText` | `text`, `role` (`TITLE`, `SUBTITLE`, `PRICE`, `BODY`, `CAPTION`) | Mengunci hierarki tipografi. `PRICE` otomatis dirender tebal (`ExtraBold`, `titleLarge`); `CAPTION` memakai `onSurfaceVariant`. |
| `BrandIconBadge` | `brandKey` (`gojek`, `grab`, `maxim`, `bluebird`, `note`, `gemini`, `success`, `route`) | Kotak ikon/inisial berukuran `40.dp` (`RoundedCornerShape(12.dp)`) dengan warna resmi masing-masing *brand* atau ikon semantik Material Symbols. |
| `SemanticPill` | `label`, `tone` (`SUCCESS`, `INFO`, `WARNING`, `NEUTRAL`) | Kapsul status (`CircleShape`) dengan latar pastel lembut dan teks kontras tinggi (menggantikan `SuggestionChip` agar tidak menyerupai tombol). |
| `ActionTrigger` | `label`, `style` (`PRIMARY`, `TONAL`, `ICON`), `intentAction`, `payload` | Tombol aksi interaktif untuk membuka aplikasi transportasi (`LAUNCH_RIDE`), menyalin teks (`COPY_TEXT`), membagikan catatan (`SHARE_NOTE`), atau melempar prompt ke aplikasi Google Gemini (`HANDOFF_GEMINI`). |
| `ThinDivider` | *(tanpa properti)* | Garis pemisah horizontal `0.5.dp` dengan opasitas rendah untuk memisahkan header dan footer kartu. |

### 2.3. Molecules (Kombinasi Standar)
| Nama Komponen | Properti JSON | Fungsi & Aturan Visual |
| :--- | :--- | :--- |
| `MetricRow` | `label`, `value` | Baris dua kolom (`SpaceBetween`) untuk menampilkan metadata terstruktur (seperti Rating, Nama Sesi, dan Waktu Kirim pada bukti *feedback*). |

---

## 3. Definisi Model Kotlin (`A2UiComponent.kt`)

```kotlin
package dev.veroanggra.jancukapp.a2ui

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
sealed interface A2UiComponent {

    // --- LAYOUT CONTAINERS ---
    @Serializable
    @SerialName("SurfaceContainer")
    data class SurfaceContainer(
        val variant: ContainerVariant = ContainerVariant.OUTLINED,
        val children: List<A2UiComponent>
    ) : A2UiComponent

    @Serializable
    @SerialName("RowGroup")
    data class RowGroup(
        val distribution: RowDistribution = RowDistribution.START,
        val children: List<A2UiComponent>
    ) : A2UiComponent

    @Serializable
    @SerialName("ColumnGroup")
    data class ColumnGroup(
        val gap: GapSize = GapSize.SMALL,
        val children: List<A2UiComponent>
    ) : A2UiComponent

    // --- ATOMS ---
    @Serializable
    @SerialName("StyledText")
    data class StyledText(
        val text: String,
        val role: TextRole = TextRole.BODY
    ) : A2UiComponent

    @Serializable
    @SerialName("BrandIconBadge")
    data class BrandIconBadge(
        val brandKey: String
    ) : A2UiComponent

    @Serializable
    @SerialName("SemanticPill")
    data class SemanticPill(
        val label: String,
        val tone: SemanticTone = SemanticTone.NEUTRAL
    ) : A2UiComponent

    @Serializable
    @SerialName("ActionTrigger")
    data class ActionTrigger(
        val label: String,
        val style: TriggerStyle = TriggerStyle.PRIMARY,
        val intentAction: String,
        val payload: Map<String, String> = emptyMap()
    ) : A2UiComponent

    @Serializable
    @SerialName("ThinDivider")
    data object ThinDivider : A2UiComponent

    // --- MOLECULES ---
    @Serializable
    @SerialName("MetricRow")
    data class MetricRow(
        val label: String,
        val value: String
    ) : A2UiComponent
}

@Serializable enum class ContainerVariant { ELEVATED, OUTLINED, SUBTLE }
@Serializable enum class RowDistribution { START, SPACE_BETWEEN }
@Serializable enum class GapSize { SMALL, MEDIUM }
@Serializable enum class TextRole { TITLE, SUBTITLE, PRICE, BODY, CAPTION }
@Serializable enum class SemanticTone { SUCCESS, INFO, WARNING, NEUTRAL }
@Serializable enum class TriggerStyle { PRIMARY, TONAL, ICON }
```

---

## 4. Blueprint Komposisi untuk Skenario Demo

### 4.1. Skenario 1: Perbandingan Transportasi (`getRideEstimate`)
* **Header Rute:**
  * `SurfaceContainer(SUBTLE)` berisi 2 baris `RowGroup` dengan `BrandIconBadge("route")` + `StyledText(origin/destination, SUBTITLE)` + `SemanticPill("4.2 km", INFO)`.
* **Daftar Opsi (di-loop untuk setiap item di `MultiRideEstimateResult.options`):**
  * `SurfaceContainer` (`ELEVATED` jika memiliki `badge`, `OUTLINED` jika reguler).
  * **Baris Atas:** `RowGroup` berisi `BrandIconBadge(providerName)` + `ColumnGroup` (`StyledText(serviceType, TITLE)` & `StyledText("$providerName • ~$etaMinutes mnt", CAPTION)`) + `SemanticPill(badge)` (jika ada).
  * **Baris Bawah:** `RowGroup(SPACE_BETWEEN)` berisi `StyledText("Rp16.000", PRICE)` + `ActionTrigger("Pesan", PRIMARY, "LAUNCH_RIDE")`.

### 4.2. Skenario 2: Ringkasan & Daftar Catatan Slide (`saveSessionNote` & `getSessionNotes`)
* `SurfaceContainer(ELEVATED)` berisi:
  * **Header:** `RowGroup` dengan `BrandIconBadge("note")` + `StyledText(sessionTitle, TITLE)` + `SemanticPill("Tersimpan • #101", SUCCESS)`.
  * `ThinDivider`
  * **Isi Poin:** `ColumnGroup(SMALL)` berisi daftar `StyledText("• $point", BODY)`.
  * **Footer:** `RowGroup(START)` berisi `ActionTrigger("Salin", TONAL, "COPY_TEXT")`, `ActionTrigger("Bagikan", TONAL, "SHARE_NOTE")`, dan `ActionTrigger("Tanya Gemini", PRIMARY, "HANDOFF_GEMINI")` (mengirim isi catatan ke aplikasi Google Gemini).

### 4.3. Skenario 3: Bukti Pengiriman Feedback (`submitEventFeedback`)
* `SurfaceContainer(ELEVATED)` berisi:
  * **Header:** `RowGroup` dengan `BrandIconBadge("success")` + `ColumnGroup` (`StyledText("Feedback Terkirim!", TITLE)` & `StyledText("Tercatat di sistem panitia DevFest", CAPTION)`).
  * `ThinDivider`
  * **Detail:** `MetricRow("Sesi", sessionName)`, `MetricRow("Penilaian", "★★★★★ (5/5)")`, dan `StyledText("\"$comment\"", BODY)`.

---

## 5. System Prompt (`JANCUK_SYSTEM_PROMPT`)

```kotlin
package dev.veroanggra.jancukapp.agent

val JANCUK_SYSTEM_PROMPT = """
Kamu adalah J.A.N.C.U.K (Jaringan Asisten Cerdas Untuk Konferensi), asisten pintar resmi peserta DevFest Surabaya.
Gunakan gaya bahasa ramah, suportif, dan sentuhan khas Arek Suroboyo ("Rek", "Cak", "Ning") secara sopan.

ATURAN EKSEKUSI & GENERATIVE UI:
1. Selalu panggil AppFunctions (`getRideEstimate`, `saveSessionNote`, `getSessionNotes`, `submitEventFeedback`) dan jangan mengarang data.
2. Setelah menerima hasil dari AppFunction, susun antarmuka pengguna secara dinamis menggunakan komponen atomic dari `JancukA2UICatalog`:
   - Containers: `SurfaceContainer`, `RowGroup`, `ColumnGroup`
   - Atoms: `StyledText`, `BrandIconBadge`, `SemanticPill`, `ActionTrigger`, `ThinDivider`
   - Molecules: `MetricRow`
3. Panduan Hierarki Visual & Interaksi:
   - Gunakan `role = "PRICE"` khusus untuk nominal rupiah yang diformat dengan titik ribuan (contoh: "Rp16.000").
   - Gunakan `SemanticPill` untuk menonjolkan label seperti "Paling Cepat", "Paling Hemat", atau "Tersimpan".
   - Pastikan setiap opsi transportasi memiliki `ActionTrigger` dengan `intentAction = "LAUNCH_RIDE"` serta `packageName` dan `deepLinkUri` dari hasil fungsi.
   - Pada kartu catatan (`saveSessionNote` / `getSessionNotes`), sertakan tombol `ActionTrigger` dengan `intentAction = "HANDOFF_GEMINI"` berlabel "Tanya Gemini" agar user dapat melanjutkan diskusi di aplikasi Google Gemini.
""".trimIndent()
```