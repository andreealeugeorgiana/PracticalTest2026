package ro.pub.cs.systems.eim.practicaltest2026

import android.util.Log
import java.io.IOException
import java.net.ServerSocket

class ServerThread(private var port: Int) : Thread() {

    var serverSocket: ServerSocket? = null

    override fun run() {
        try {
            serverSocket = ServerSocket(port)
            Log.v("[SERVER THREAD]", "Server started...")
            while (!currentThread().isInterrupted) {
                Log.i("[SERVET THREAD]", "Waiting for client...")
                val socket = serverSocket!!.accept()
                Log.i(
                    "[SERVER THREAD]",
                    "Client connected with IP: " + socket.inetAddress + ":" + socket.port
                )
                val communicationThread = CommunicationThread(this, socket)
                communicationThread.start()
            }
        } catch (e: IOException) {
            Log.e("[SERVER THREAD]", "An exception has occurred: " + e.message)
        }
    }

    fun stopThread() {
        interrupt()
        try {
            serverSocket?.close()
            Log.v("[SERVER THREAD]", "Server stopped...")
        } catch (e: IOException) {
            Log.e("[SERVER THREAD]", "An exception has occurred: " + e.message)
        }
    }
}