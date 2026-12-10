package dev.veroanggra.jancukapp.data.network

import dev.veroanggra.jancukapp.domain.model.DynamicFormField
import dev.veroanggra.jancukapp.domain.model.DynamicFormSchemaResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

/**
 * Reads an arbitrary public Google Form's questions straight off its
 * `viewform` HTML page, and posts answers to it the same way the form's own
 * submit button does — no Forms API/OAuth, so it works for any form a
 * committee hands out via QR code, not just one hardcoded in advance (see
 * [GoogleFormRemoteDataSource] for that simpler, single-form path).
 *
 * The parsing targets `FB_PUBLIC_LOAD_DATA_`, the JS blob Google's own form
 * renderer reads from — undocumented and unofficial, reverse-engineered
 * from real form HTML (see comments on [parseItem]). Google can change this
 * shape without notice, so every step here fails soft: [fetchSchema]
 * degrades to an empty field list ([DynamicFormSchemaResult.fetchSucceeded]
 * = false) instead of throwing when the structure doesn't match what's
 * expected, per the brief's demo-reliability principle (NFR-01).
 */
class DynamicFormRemoteDataSource {

    suspend fun fetchSchema(formUrl: String): NetworkResult<DynamicFormSchemaResult> = networkCall {
        withContext(Dispatchers.IO) {
            val connection = (URL(formUrl.trim()).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                instanceFollowRedirects = true
                setRequestProperty("User-Agent", BROWSER_USER_AGENT)
                connectTimeout = 10_000
                readTimeout = 10_000
            }
            val html = connection.inputStream.bufferedReader().use { it.readText() }
            // After following forms.gle-style redirects, `connection.url` is
            // the real docs.google.com link — use that (not the raw QR
            // text) so the later submitAnswers() call targets the right form.
            val resolvedUrl = connection.url.toString()
            connection.disconnect()
            parseForm(html, resolvedUrl)
        }
    }

    suspend fun submitAnswers(formUrl: String, answers: Map<String, String>): NetworkResult<Unit> = networkCall {
        withContext(Dispatchers.IO) {
            val actionUrl = toFormResponseUrl(formUrl)
            val body = answers.entries.joinToString("&") { (entryId, value) ->
                "entry.$entryId=${URLEncoder.encode(value, "UTF-8")}"
            }
            val connection = (URL(actionUrl).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                doOutput = true
                setRequestProperty("Content-Type", "application/x-www-form-urlencoded")
                setRequestProperty("User-Agent", BROWSER_USER_AGENT)
                connectTimeout = 10_000
                readTimeout = 10_000
            }
            connection.outputStream.use { it.write(body.toByteArray()) }
            // Same caveat as GoogleFormRemoteDataSource: Google Forms answers
            // 200 even for a wrong entry ID, so this only confirms the
            // request reached Google, not that every field actually matched.
            val responseCode = connection.responseCode
            connection.disconnect()
            if (responseCode !in 200..299) {
                throw IOException("Form POST failed with HTTP $responseCode")
            }
        }
    }

    private fun parseForm(html: String, resolvedUrl: String): DynamicFormSchemaResult {
        val fallback = DynamicFormSchemaResult(
            formUrl = resolvedUrl,
            formTitle = "Form Feedback",
            fields = emptyList(),
            fetchSucceeded = false
        )
        val blob = FB_PUBLIC_LOAD_DATA_REGEX.find(html)?.groupValues?.get(1) ?: return fallback
        return try {
            val root = JSONArray(blob)
            val formData = root.getJSONArray(1)
            val title = formData.optString(8).ifBlank { "Form Feedback" }
            val itemsArray = formData.optJSONArray(1) ?: JSONArray()
            val fields = mutableListOf<DynamicFormField>()
            for (i in 0 until itemsArray.length()) {
                val item = itemsArray.optJSONArray(i) ?: continue
                parseItem(item)?.let { fields.add(it) }
            }
            DynamicFormSchemaResult(
                formUrl = resolvedUrl,
                formTitle = title,
                fields = fields,
                fetchSucceeded = fields.isNotEmpty()
            )
        } catch (e: Exception) {
            fallback
        }
    }

    /**
     * One item = [fieldId, questionTitle, description, questionTypeCode,
     * entries, ...]. `entries[0]` = [entryId, options-or-null, isRequired,
     * ...]; each option is itself `[label, ...]`. Confirmed against real
     * Google Forms HTML (short-answer, paragraph, multiple-choice, and
     * linear-scale questions) while building this — section headers, grids,
     * dates, times, file-upload, and checkboxes (multi-value per entry,
     * which this single entryId->value submit model can't express) are
     * deliberately skipped rather than guessed at.
     */
    private fun parseItem(item: JSONArray): DynamicFormField? {
        val typeCode = item.optInt(3, -1)
        val fieldType = when (typeCode) {
            0, 1 -> "TEXT"
            2, 3 -> "CHOICE"
            5 -> "SCALE"
            else -> return null
        }
        return try {
            val questionText = item.optString(1).ifBlank { return null }
            val entry = item.optJSONArray(4)?.optJSONArray(0) ?: return null
            val entryId = entry.optLong(0).takeIf { it != 0L }?.toString() ?: return null
            val options = mutableListOf<String>()
            entry.optJSONArray(1)?.let { optionsArray ->
                for (j in 0 until optionsArray.length()) {
                    val label = optionsArray.optJSONArray(j)?.optString(0).orEmpty()
                    if (label.isNotBlank()) options.add(label)
                }
            }
            DynamicFormField(entryId, questionText, fieldType, options)
        } catch (e: Exception) {
            null
        }
    }

    companion object {
        private const val BROWSER_USER_AGENT =
            "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/125.0 Mobile Safari/537.36"
        private val FB_PUBLIC_LOAD_DATA_REGEX =
            Regex("""var FB_PUBLIC_LOAD_DATA_\s*=\s*(\[.*?\])\s*;\s*</script>""", RegexOption.DOT_MATCHES_ALL)
        private val FORM_ID_REGEX = Regex("""forms/d/(e/)?([a-zA-Z0-9_-]+)""")

        private fun toFormResponseUrl(formUrl: String): String {
            val match = FORM_ID_REGEX.find(formUrl) ?: throw IOException("URL form tidak dikenali: $formUrl")
            val id = match.groupValues[2]
            return if (match.groupValues[1].isNotEmpty()) {
                "https://docs.google.com/forms/d/e/$id/formResponse"
            } else {
                "https://docs.google.com/forms/d/$id/formResponse"
            }
        }
    }
}
