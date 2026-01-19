package ro.pub.cs.systems.eim.practicaltest2026

import android.content.Context
import android.util.Log
import android.widget.TextView
import android.widget.Toast
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.PrintWriter
import java.net.Socket


class ClientThread (
    private val clientAddress: String,
    private val clientPort: String,
    private val word: String,
    private val autocompleteTextView: TextView,
    private val context: Context
): Thread() {

    // var socket = Socket(clientAddress, clientPort.toInt())
    private var socket: Socket? = null

    override fun run() {
        try {
            socket = Socket(clientAddress, clientPort.toInt())
            val bufferReader = BufferedReader(InputStreamReader(socket?.getInputStream()))
            val printWriter = PrintWriter(socket?.getOutputStream(), true)

            printWriter.println(word)
            printWriter.flush()

            var anagram: String

            autocompleteTextView.post(Runnable { autocompleteTextView.setText("") }) // clear înainte
            while ((bufferReader.readLine().also { anagram = it }) != null) {
                val finalizedAnagram = anagram
                autocompleteTextView.post(Runnable { // autocompleteTextView.append(finalizedAnagram + "\n")
                    Toast.makeText(context, finalizedAnagram, Toast.LENGTH_LONG).show()
                }
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
            Log.e("[CLIENT THREAD]", "An exception has occurred: ${e.message}")
        } finally {
            socket?.close()
            Log.v("[CLIENT THREAD]", "Connection closed")
        }

    }
}
