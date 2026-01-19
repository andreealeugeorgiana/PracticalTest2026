package ro.pub.cs.systems.eim.practicaltest2026
import android.util.Log
import okhttp3.OkHttpClient
import org.json.JSONArray
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.PrintWriter
import java.net.Socket
import java.net.URLEncoder


class CommunicationThread (
    private val serverThread: ServerThread,
    private val socket: Socket
): Thread() {

    public override fun run() {
        try {
            val bufferReader = BufferedReader(InputStreamReader(socket.getInputStream()))
            val printWriter = PrintWriter(socket.getOutputStream(), true)

            Log.d("[COMMUNICATION THREAD]", "Waiting for word from client... ")
            val word: String = bufferReader.readLine()

            if (word.isNullOrEmpty()) {
                Log.d("[COMMUNICATION THREAD]", "Word is null or empty!")
                return
            }
            Log.d("[COMMUNICATION THREAD]", "Word received from client: $word")

            // connect to http
            val httpClient = OkHttpClient()
            val url =
                "https://www.google.com/complete/search?client=chrome&q=" +
                        URLEncoder.encode(word, "UTF-8")
            val request = okhttp3.Request.Builder().url(url).get().build()
            val response = httpClient.newCall(request).execute()
            val autocomplete = response.body.string()

            Log.d("[COMMUNICATION THREAD]", "Autocomplete received from server: $autocomplete")

            val rootArray = JSONArray(autocomplete)
            val suggestionsArray = rootArray.getJSONArray(1)

            val result = StringBuilder()
            for (i in 0 until suggestionsArray.length()) {
                val suggestion = suggestionsArray.getString(i)
                result.append(suggestion).append("\n")
            }

            Log.d("[COMMUNICATION THREAD]", "Result: $result")

            printWriter.println(result.toString())

        } catch (e: Exception) {
            Log.e("[COMMUNICATION THREAD]", "An exception has occurred: ${e.message}")
        }
    }

}