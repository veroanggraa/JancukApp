package dev.veroanggra.jancukapp.data.network

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Posts straight to a public Google Form's `formResponse` endpoint — the
 * same request the form's own submit button makes — so no Forms API/OAuth
 * is needed.
 *
 * TODO replace [formId] and the three entry IDs with your real form's values:
 * open the form, "..." menu > "Get pre-filled link", fill dummy answers,
 * generate the link, and read the `entry.NNNNNNNNN` params from its URL.
 * The form ID is the long string in the form's own edit/view URL.
 */
class GoogleFormRemoteDataSource(
    private val formId: String = "REPLACE_WITH_REAL_FORM_ID",
    private val entrySessionName: String = "entry.111111111",
    private val entryRating: String = "entry.222222222",
    private val entryComment: String = "entry.333333333"
) {
    suspend fun postFeedback(sessionName: String, rating: Int, comment: String): NetworkResult<Unit> =
        networkCall {
            withContext(Dispatchers.IO) {
                val url = URL("https://docs.google.com/forms/d/e/$formId/formResponse")
                val body = listOf(
                    entrySessionName to sessionName,
                    entryRating to rating.toString(),
                    entryComment to comment
                ).joinToString("&") { (key, value) -> "$key=${URLEncoder.encode(value, "UTF-8")}" }

                val connection = (url.openConnection() as HttpURLConnection).apply {
                    requestMethod = "POST"
                    doOutput = true
                    setRequestProperty("Content-Type", "application/x-www-form-urlencoded")
                    connectTimeout = 10_000
                    readTimeout = 10_000
                }
                connection.outputStream.use { it.write(body.toByteArray()) }
                // Google Forms answers 200 even for a wrong entry ID, so this
                // only confirms the request reached Google, not a field match.
                val responseCode = connection.responseCode
                connection.disconnect()
                if (responseCode !in 200..299) {
                    throw IOException("Form POST failed with HTTP $responseCode")
                }
            }
        }

    companion object {
        fun timestampNow(): String =
            SimpleDateFormat("d MMM yyyy, HH:mm", Locale("id", "ID")).format(Date())
    }
}
