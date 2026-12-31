
package com.orvix.assistant

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.widget.*
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import kotlin.concurrent.thread

class MainActivity : Activity() {

    private val brainUrl =
        "https://orvix-ai-brain.jrishwar7475.workers.dev/"

    private lateinit var chat: LinearLayout
    private lateinit var input: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(20, 25, 20, 15)
            setBackgroundColor(Color.rgb(12, 17, 30))
        }

        val title = TextView(this).apply {
            text = "ORVIX AI"
            textSize = 28f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            setPadding(0, 15, 0, 20)
        }

        chat = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        val scroll = ScrollView(this)
        scroll.addView(chat)

        input = EditText(this).apply {
            hint = "Bro, ORVIX ko kaam batao..."
            setTextColor(Color.WHITE)
            setHintTextColor(Color.LTGRAY)
        }

        val send = Button(this).apply {
            text = "SEND TASK"
            setOnClickListener {
                val message = input.text.toString().trim()
                if (message.isNotEmpty()) {
                    input.setText("")
                    addMessage("YOU: $message")
                    sendTask(message)
                }
            }
        }

        root.addView(title)
        root.addView(
            scroll,
            LinearLayout.LayoutParams(-1, 0, 1f)
        )
        root.addView(input)
        root.addView(send)

        setContentView(root)
        addMessage("ORVIX: Namaste bro! Main ready hoon.")
    }

    private fun addMessage(message: String) {
        runOnUiThread {
            val text = TextView(this).apply {
                this.text = message
                textSize = 16f
                setTextColor(Color.WHITE)
                setPadding(10, 12, 10, 12)
            }
            chat.addView(text)
        }
    }

    private fun sendTask(message: String) {
        addMessage("ORVIX: Kaam samajh raha hoon...")

        thread {
            try {
                val connection =
                    URL(brainUrl).openConnection() as HttpURLConnection

                connection.requestMethod = "POST"
                connection.connectTimeout = 20000
                connection.readTimeout = 30000
                connection.doOutput = true
                connection.setRequestProperty(
                    "Content-Type", "application/json"
                )

                val body = JSONObject()
                    .put("message", message)
                    .toString()

                connection.outputStream.use {
                    it.write(body.toByteArray(Charsets.UTF_8))
                }

                val response = connection.inputStream
                    .bufferedReader().use { it.readText() }

                val answer = JSONObject(response)
                    .optString("answer", "No answer received")

                addMessage("ORVIX: $answer")
                connection.disconnect()

            } catch (e: Exception) {
                addMessage("ORVIX: Error: ${e.message}")
            }
        }
    }
}
